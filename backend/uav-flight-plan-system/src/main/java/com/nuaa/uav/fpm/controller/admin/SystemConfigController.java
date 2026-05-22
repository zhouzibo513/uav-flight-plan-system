package com.nuaa.uav.fpm.controller.admin;

import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.config.SystemConfigBundle;
import com.nuaa.uav.fpm.entity.SystemConfig;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "系统配置", description = "管理员系统参数、告警阈值和备份维护配置接口")
@RestController
@RequestMapping("/api/admin/system-config")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @Autowired
    private UserMapper userMapper;

    // 获取系统配置面板数据
    @Operation(summary = "获取系统配置")
    @GetMapping
    public Result<SystemConfigBundle> getConfig(@AuthenticationPrincipal Object principal,
                                                Authentication authentication) {
        if (!isAdmin(principal, authentication)) {
            return Result.error(401, "未认证");
        }
        return Result.ok(systemConfigService.getBundle());
    }

    // 保存系统配置面板数据
    @Operation(summary = "保存系统配置")
    @OperationLogRecord(operation = "SYSTEM_CONFIG_UPDATE", logArgs = false)
    @PutMapping
    public Result<SystemConfigBundle> saveConfig(@AuthenticationPrincipal Object principal,
                                                 Authentication authentication,
                                                 @RequestBody SystemConfigBundle bundle) {
        if (!isAdmin(principal, authentication)) {
            return Result.error(401, "未认证");
        }
        try {
            return Result.ok(systemConfigService.saveBundle(bundle));
        } catch (IllegalArgumentException ex) {
            return Result.error(400, ex.getMessage());
        }
    }

    // 清理 Redis 缓存
    @Operation(summary = "清理缓存")
    @OperationLogRecord(operation = "CACHE_CLEAR", logArgs = false)
    @PostMapping("/cache/clear")
    public Result<Void> clearCache(@AuthenticationPrincipal Object principal,
                                   Authentication authentication) {
        if (!isAdmin(principal, authentication)) {
            return Result.error(401, "未认证");
        }
        systemConfigService.clearCache();
        return Result.ok();
    }

    // 获取系统配置原始表记录
    @Operation(summary = "获取系统配置原始记录")
    @GetMapping("/rows")
    public Result<List<SystemConfig>> rows(@AuthenticationPrincipal Object principal,
                                           Authentication authentication) {
        if (!isAdmin(principal, authentication)) {
            return Result.error(401, "未认证");
        }
        return Result.ok(systemConfigService.listAllRows());
    }

    // 判断当前用户是否为管理员
    private boolean isAdmin(Object principal, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser authenticatedUser) {
            userId = authenticatedUser.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) {
                userId = user.getUserId();
            }
        }

        if (userId == null) {
            return false;
        }

        String role = userMapper.findRoleCodeByUserId(userId);
        return role != null && role.equalsIgnoreCase("ADMIN");
    }
}
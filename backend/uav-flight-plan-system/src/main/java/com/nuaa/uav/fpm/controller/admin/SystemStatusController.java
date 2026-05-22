package com.nuaa.uav.fpm.controller.admin;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.SystemStatus;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.SystemStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "系统状态", description = "系统运行状态面板（管理员可见）")
@RestController
@RequestMapping("/api/admin/system")
public class SystemStatusController {

    @Autowired
    private SystemStatusService systemStatusService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "获取系统状态")
    @GetMapping("/status")
    public Result<SystemStatus> status(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                       Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");

        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String role = userMapper.findRoleCodeByUserId(userId);
        if (role == null || !role.equalsIgnoreCase("ADMIN")) return Result.error(403, "角色不匹配");

        SystemStatus s = systemStatusService.getStatus();
        return Result.ok(s);
    }
}

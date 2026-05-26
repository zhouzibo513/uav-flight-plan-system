package com.nuaa.uav.fpm.controller.operator;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.CreateUavRequest;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.security.AuthenticatedUser;
import com.nuaa.uav.fpm.service.UavService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.nuaa.uav.fpm.entity.Uav;
import java.util.List;

@Tag(name = "操作员无人机接口", description = "操作员新增并绑定无人机")
@RestController
@RequestMapping("/api/operator/uav")
public class UavController {

    @Autowired
    private UavService uavService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "新增无人机并绑定当前用户", description = "创建无人机后，自动将其绑定到当前用户对应的驾驶员档案")
    @OperationLogRecord(operation = "UAV_CREATE", logArgs = true)
    @PostMapping("/create")
    public Result<Long> create(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @Valid @RequestBody CreateUavRequest request) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = resolveCurrentUserId(principal, authentication);
        if (userId == null) {
            return Result.error(401, "未认证");
        }

        try {
            Long uavId = uavService.createUavAndBindToCurrentUser(userId, request);
            return Result.ok(uavId);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "解除无人机绑定", description = "将指定无人机与当前用户对应的驾驶员解除关联")
    @OperationLogRecord(operation = "UAV_UNBIND", logArgs = true)
    @PostMapping("/unbind")
    public Result<Void> unbind(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @RequestParam("uavId") Long uavId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = resolveCurrentUserId(principal, authentication);
        if (userId == null) {
            return Result.error(401, "未认证");
        }

        try {
            uavService.unbindUavFromCurrentUser(userId, uavId);
            return Result.ok();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    private Long resolveCurrentUserId(Object principal, Authentication authentication) {
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getUserId();
        }
        if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            return user != null ? user.getUserId() : null;
        }
        if (authentication == null) {
            return null;
        }
        String username = authentication.getName();
        var user = userMapper.findByUsername(username);
        return user != null ? user.getUserId() : null;
    }

    @Operation(summary = "查看当前操作员绑定的无人机", description = "仅操作员可查看自己绑定的无人机列表，包含基本信息")
    @GetMapping("/my")
    public Result<List<Uav>> myUavs(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                    Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = resolveCurrentUserId(principal, authentication);
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = null;
        if (principal instanceof AuthenticatedUser au) {
            actualRole = au.getRole();
        }
        if (actualRole == null) {
            actualRole = userMapper.findRoleCodeByUserId(userId);
        }
        if (actualRole == null || !actualRole.equalsIgnoreCase("operator")) {
            return Result.error(403, "角色不匹配");
        }

        try {
            List<Uav> list = uavService.listUavsBoundToUser(userId);
            return Result.ok(list);
        } catch (RuntimeException ex) {
            return Result.error(ex.getMessage());
        }
    }
}
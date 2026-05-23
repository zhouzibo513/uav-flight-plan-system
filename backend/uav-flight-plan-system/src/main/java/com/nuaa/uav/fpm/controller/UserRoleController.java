package com.nuaa.uav.fpm.controller;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.dto.RoleAssignRequest;
import com.nuaa.uav.fpm.dto.UpdateProfileRequest;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.security.AuthenticatedUser;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.service.UserService;
import com.nuaa.uav.fpm.service.UserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "用户角色相关接口", description = "用户角色相关接口")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRoleController {
    private final UserRoleService userRoleService;
    private final UserService userService;
    private final PilotMapper pilotMapper;

    @Operation(summary = "为用户分配角色，同时更新 user_role 和 user.role_code")
    @PutMapping("/{userId}/role")
    public Result<Void> assignRole(@PathVariable Long userId, @Valid @RequestBody RoleAssignRequest request) {
        try {
            userRoleService.assignRoleToUser(userId, request.getRoleCode());
            return Result.ok();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "根据用户ID查询用户信息", description = "管理员可查询任意用户，非管理员只能查询自己的信息")
    @GetMapping("/{userId}")
    public Result<User> getUserById(@PathVariable Long userId,
                                    @AuthenticationPrincipal Object principal,
                                    Authentication authentication) {
        try {
            if (!isAdmin(principal, authentication)) {
                Long currentUserId = resolveCurrentUserId(principal, authentication);
                if (currentUserId == null || !currentUserId.equals(userId)) {
                    return Result.error(403, "无权限查看其他用户信息");
                }
            }

            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }
            return Result.ok(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取当前用户的飞行员信息", description = "仅操作员可查看自己对应的飞行员档案")
    @GetMapping("/pilot")
    public Result<Pilot> getCurrentPilot(@AuthenticationPrincipal Object principal,
                                         Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return Result.error(401, "未认证");
            }

            Long userId = resolveCurrentUserId(principal, authentication);
            if (userId == null) {
                return Result.error(401, "未认证");
            }

            String role = resolveRole(principal, authentication);
            if (role == null) {
                role = userService.getUserById(userId) != null ? userService.getUserById(userId).getRoleCode() : null;
            }
            if (role == null || !role.equalsIgnoreCase("OPERATOR")) {
                return Result.error(403, "角色不匹配");
            }

            Pilot pilot = pilotMapper.findByUserId(userId);
            if (pilot == null) {
                return Result.error(404, "未找到飞行员信息");
            }
            return Result.ok(pilot);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "修改个人资料", description = "仅修改真实姓名、手机号和邮箱，不包含账号、密码、角色和头像")
    @OperationLogRecord(operation = "USER_UPDATE_PROFILE", logArgs = true)
    @PutMapping("/me/profile")
    public Result<Void> updateMyProfile(@AuthenticationPrincipal Object principal,
                                        Authentication authentication,
                                        @Valid @RequestBody UpdateProfileRequest request) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return Result.error(401, "未认证");
            }

            Long userId = resolveCurrentUserId(principal, authentication);
            if (userId == null) {
                return Result.error(401, "未认证");
            }

            userService.updateProfile(userId, request);
            return Result.ok();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private boolean isAdmin(Object principal, Authentication authentication) {
        String role = resolveRole(principal, authentication);
        return "ADMIN".equalsIgnoreCase(role);
    }

    private Long resolveCurrentUserId(Object principal, Authentication authentication) {
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getUserId();
        }
        if (authentication == null) {
            return null;
        }
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        return user != null ? user.getUserId() : null;
    }

    private String resolveRole(Object principal, Authentication authentication) {
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getRole();
        }
        if (authentication == null) {
            return null;
        }
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        return user != null ? user.getRoleCode() : null;
    }
}

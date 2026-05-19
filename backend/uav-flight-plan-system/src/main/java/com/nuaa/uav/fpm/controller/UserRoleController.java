package com.nuaa.uav.fpm.controller;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.RoleAssignRequest;
import com.nuaa.uav.fpm.service.UserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRoleController {
    private final UserRoleService userRoleService;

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
}

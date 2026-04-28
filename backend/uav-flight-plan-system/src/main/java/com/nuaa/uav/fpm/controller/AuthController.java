package com.nuaa.uav.fpm.controller;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.LoginRequest;
import com.nuaa.uav.fpm.dto.LoginResponse;
import com.nuaa.uav.fpm.dto.RegisterRequest;
import com.nuaa.uav.fpm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "登录注册相关接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户注册", description = "注册新用户")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        try {
            userService.register(request);
            return Result.ok();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "用户登录", description = "用户登录获取Token")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return Result.ok(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "用户登出", description = "注销当前Token")
    @PostMapping("/logout")
    public Result<Void> logout(Authentication authentication) {
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                // 简化处理，实际项目中应调用 service 层删除 Redis Token
                return Result.ok();
            }
            return Result.error("未登录");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

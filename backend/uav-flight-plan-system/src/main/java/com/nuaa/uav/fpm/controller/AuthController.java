package com.nuaa.uav.fpm.controller;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.LoginRequest;
import com.nuaa.uav.fpm.dto.LoginResponse;
import com.nuaa.uav.fpm.dto.RegisterRequest;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "用户注册", description = "注册新用户账号，角色为OPERATOR，APPROVER，MONITOR，ADMIN")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "注册成功", 
                    content = @Content(mediaType = "application/json", 
                            examples = @ExampleObject(value = "{\"code\":200,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "500", description = "注册失败，用户名可能已存在",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"code\":500,\"message\":\"用户名已存在\",\"data\":null}")))
    })
    @PostMapping("/register")
    public Result<Void> register(
            @Parameter(description = "注册信息", required = true)
            @Valid @RequestBody RegisterRequest request) {
        try {
            userService.register(request);
            return Result.ok();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "用户登录", description = "用户登录获取JWT Token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功，返回Token",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"code\":200,\"message\":\"操作成功\",\"data\":{\"token\":\"eyJhbGci...\",\"username\":\"admin\",\"userId\":1}}"))),
            @ApiResponse(responseCode = "500", description = "登录失败，用户名或密码错误",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"code\":500,\"message\":\"用户名或密码错误\",\"data\":null}")))
    })
    @PostMapping("/login")
    public Result<LoginResponse> login(
            @Parameter(description = "登录信息", required = true)
            @Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return Result.ok(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "用户登出", description = "注销当前Token，使Token失效")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登出成功",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"code\":200,\"message\":\"操作成功\",\"data\":null}"))),
            @ApiResponse(responseCode = "500", description = "登出失败",
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(value = "{\"code\":500,\"message\":\"登出失败\",\"data\":null}")))
    })
    @PostMapping("/logout")
    public Result<Void> logout(
            @Parameter(description = "当前认证信息")
            Authentication authentication) {
        try {
            if (authentication != null && authentication.isAuthenticated()) {
                String username = authentication.getName();
                User user = userMapper.findByUsername(username);
                if (user != null) {
                    userService.logout(user.getUserId());
                    return Result.ok();
                }
            }
            return Result.error("未登录");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

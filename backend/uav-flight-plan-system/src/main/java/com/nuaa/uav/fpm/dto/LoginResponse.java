package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "登录响应对象")
public class LoginResponse {
    @Schema(description = "JWT令牌", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;
    
    @Schema(description = "用户名", example = "admin")
    private String username;
    
    @Schema(description = "用户ID", example = "1")
    private Long userId;  // user_id
    
    @Schema(description = "用户角色", example = "OPERATOR")
    private String role;  // 用户角色代码
}

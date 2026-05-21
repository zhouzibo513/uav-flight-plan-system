package com.nuaa.uav.fpm.security;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "经过认证的用户信息（放入Principal）")
public class AuthenticatedUser {
    private Long userId;
    private String username;
    private String role;
}

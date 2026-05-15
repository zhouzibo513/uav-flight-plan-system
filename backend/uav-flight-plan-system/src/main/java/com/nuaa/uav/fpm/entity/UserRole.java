package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户角色关联实体类
 */
@Data
@Schema(description = "用户角色关联信息")
public class UserRole {
    @Schema(description = "关联ID", example = "1")
    private Long id;
    
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Schema(description = "角色ID", example = "1")
    private Integer roleId;
}

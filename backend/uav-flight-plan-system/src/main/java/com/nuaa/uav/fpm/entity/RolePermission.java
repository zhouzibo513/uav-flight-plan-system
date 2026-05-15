package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色权限关联实体类
 */
@Data
@Schema(description = "角色权限关联信息")
public class RolePermission {
    @Schema(description = "关联ID", example = "1")
    private Long id;
    
    @Schema(description = "角色ID", example = "1")
    private Integer roleId;
    
    @Schema(description = "权限ID", example = "1")
    private Integer permId;
}

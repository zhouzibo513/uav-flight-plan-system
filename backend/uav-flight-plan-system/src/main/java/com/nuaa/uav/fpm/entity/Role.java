package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色实体类
 */
@Data
@Schema(description = "角色信息")
public class Role {
    @Schema(description = "角色ID", example = "1")
    private Integer roleId;
    
    @Schema(description = "角色名称", example = "管理员")
    private String roleName;
    
    @Schema(description = "角色编码", example = "ADMIN")
    private String roleCode;
    
    @Schema(description = "角色描述", example = "系统管理员角色")
    private String description;
}

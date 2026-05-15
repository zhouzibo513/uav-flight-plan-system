package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 权限实体类
 */
@Data
@Schema(description = "权限信息")
public class Permission {
    @Schema(description = "权限ID", example = "1")
    private Integer permId;
    
    @Schema(description = "权限名称", example = "用户管理")
    private String permName;
    
    @Schema(description = "权限标识符", example = "user:manage")
    private String permCode;
    
    @Schema(description = "父权限ID", example = "0")
    private Integer parentId;
}

package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "为用户分配角色请求")
public class RoleAssignRequest {
    @NotBlank(message = "roleCode 不能为空")
    @Schema(description = "角色编码", example = "OPERATOR", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleCode;
}

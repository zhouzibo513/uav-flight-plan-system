package com.nuaa.uav.fpm.dto.approver;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "审批操作请求")
public class ApprovalRequest {
    @NotNull(message = "审批意见不能为空")
    @Schema(description = "审批意见", example = "同意执行")
    private String opinion;
}

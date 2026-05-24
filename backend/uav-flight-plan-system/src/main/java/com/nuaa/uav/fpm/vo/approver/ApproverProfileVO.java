package com.nuaa.uav.fpm.vo.approver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "审批人员个人统计")
public class ApproverProfileVO {
    @Schema(description = "待审批数")
    private Integer pending;

    @Schema(description = "已处理数")
    private Integer completed;

    @Schema(description = "通过率(百分比)")
    private Integer passRate;

    @Schema(description = "在线状态")
    private String onlineStatus;
}

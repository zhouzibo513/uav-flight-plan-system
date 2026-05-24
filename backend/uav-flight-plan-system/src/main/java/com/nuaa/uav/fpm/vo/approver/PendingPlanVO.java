package com.nuaa.uav.fpm.vo.approver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "待审批计划列表项")
public class PendingPlanVO {
    @Schema(description = "计划ID")
    private Long planId;

    @Schema(description = "计划编号")
    private String code;

    @Schema(description = "计划名称")
    private String name;

    @Schema(description = "任务类型")
    private String type;

    @Schema(description = "提交人")
    private String submitter;

    @Schema(description = "飞行区域")
    private String area;

    @Schema(description = "飞行高度(米)")
    private Double height;

    @Schema(description = "提交时间")
    private String submitTime;

    @Schema(description = "风险等级")
    private String riskLevel;

    @Schema(description = "风险标签类型")
    private String riskTag;
}

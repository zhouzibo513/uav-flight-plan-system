package com.nuaa.uav.fpm.dto.operator;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "我的计划列表项")
public class MyPlanItem {
    @Schema(description = "计划ID")
    private Long planId;

    @Schema(description = "计划编号")
    private String code;

    @Schema(description = "计划名称")
    private String name;

    @Schema(description = "任务类型")
    private String type;

    @Schema(description = "飞行区域")
    private String area;

    @Schema(description = "提交时间")
    private String submitTime;

    @Schema(description = "审批状态")
    private String status;

    @Schema(description = "状态标签")
    private String tag;

    @Schema(description = "状态码")
    private Integer statusCode;
}

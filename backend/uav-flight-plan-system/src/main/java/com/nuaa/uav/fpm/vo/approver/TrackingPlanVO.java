package com.nuaa.uav.fpm.vo.approver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "流程跟踪计划列表项")
public class TrackingPlanVO {
    @Schema(description = "计划ID")
    private Long planId;

    @Schema(description = "计划编号")
    private String code;

    @Schema(description = "计划名称")
    private String name;

    @Schema(description = "提交人")
    private String submitter;

    @Schema(description = "状态文本")
    private String status;

    @Schema(description = "状态标签类型")
    private String statusTag;

    @Schema(description = "状态码")
    private Integer statusCode;
}

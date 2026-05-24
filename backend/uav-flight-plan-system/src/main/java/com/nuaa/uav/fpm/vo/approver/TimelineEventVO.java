package com.nuaa.uav.fpm.vo.approver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "审批流程时间线事件")
public class TimelineEventVO {
    @Schema(description = "事件时间")
    private String time;

    @Schema(description = "事件标题")
    private String title;

    @Schema(description = "事件描述")
    private String description;

    @Schema(description = "时间线节点类型：primary/success/warning/danger")
    private String type;

    @Schema(description = "状态文本")
    private String status;

    @Schema(description = "状态标签类型")
    private String statusTag;

    @Schema(description = "是否空心节点")
    private Boolean hollow;
}

package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "创建飞行计划请求")
public class CreateFlightPlanRequest {
    @Schema(description = "计划名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String planName;

    @Schema(description = "任务类型：0-测绘 1-巡检 2-物流 3-其他", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer taskType;

    @Schema(description = "飞行高度(米)")
    private BigDecimal flightHeight;

    @Schema(description = "开始时间，格式：2024-01-01T08:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @Schema(description = "结束时间，格式：2024-01-01T10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    @Schema(description = "无人机ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long uavId;

    @Schema(description = "任务备注")
    private String taskRemark;

    @Schema(description = "计划状态：0-草稿 1-待审批，其他不允许，默认 1")
    private Integer status = 1;

    @Schema(description = "飞行区域，WKT 格式的 POLYGON 字符串，可选，例如: 'POLYGON((lng lat, ...))'")
    private String flightArea;
}

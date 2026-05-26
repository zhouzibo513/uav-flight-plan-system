package com.nuaa.uav.fpm.dto.simulation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "创建测试用飞行计划（跳过审批，直接为已通过）")
public class CreateTestPlanRequest {
    @Schema(description = "计划名称")
    private String planName;

    @Schema(description = "无人机ID，默认1")
    private Long uavId = 1L;

    @Schema(description = "驾驶员ID，默认1")
    private Long pilotId = 1L;

    @Schema(description = "飞行高度")
    private BigDecimal flightHeight = new BigDecimal("120.0");
}

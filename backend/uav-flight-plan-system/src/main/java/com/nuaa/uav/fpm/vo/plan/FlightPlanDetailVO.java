package com.nuaa.uav.fpm.vo.plan;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "飞行计划详情")
public class FlightPlanDetailVO {
    @Schema(description = "计划ID")
    private Long planId;

    @Schema(description = "计划编号")
    private String planNo;

    @Schema(description = "计划名称")
    private String planName;

    @Schema(description = "任务类型")
    private Integer taskType;

    @Schema(description = "任务类型名称")
    private String taskTypeName;

    @Schema(description = "飞行区域")
    private String flightArea;

    @Schema(description = "飞行高度")
    private BigDecimal flightHeight;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "无人机ID")
    private Long uavId;

    @Schema(description = "驾驶员ID")
    private Long pilotId;

    @Schema(description = "任务备注")
    private String taskRemark;

    @Schema(description = "状态码")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "空域检查结果")
    private Integer airspaceCheckResult;

    @Schema(description = "空域驳回原因")
    private String airspaceRejectReason;

    @Schema(description = "审批意见（驳回/退回时审批人的补充说明）")
    private String auditOpinion;

    @Schema(description = "提交人姓名")
    private String submitter;

    @Schema(description = "提交时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "版本号")
    private Integer version;
}
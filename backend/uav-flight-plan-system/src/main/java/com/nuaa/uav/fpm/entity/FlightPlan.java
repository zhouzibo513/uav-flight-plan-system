package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 飞行计划主表实体类
 */
@Data
@Schema(description = "飞行计划信息")
public class FlightPlan {
    @Schema(description = "计划内部ID", example = "1")
    private Long planId;
    
    @Schema(description = "计划编号", example = "FP20240001")
    private String planNo;
    
    @Schema(description = "计划名称", example = "城市巡检任务")
    private String planName;
    
    @Schema(description = "任务类型：0-测绘 1-巡检 2-物流 3-其他", example = "1")
    private Integer taskType;
    
    @Schema(description = "飞行区域(GEO数据)", hidden = true)
    private byte[] flightArea;
    
    @Schema(description = "飞行高度(米)", example = "120.0")
    private BigDecimal flightHeight;
    
    @Schema(description = "开始时间", example = "2024-01-01T08:00:00")
    private LocalDateTime startTime;
    
    @Schema(description = "结束时间", example = "2024-01-01T10:00:00")
    private LocalDateTime endTime;
    
    @Schema(description = "无人机ID", example = "1")
    private Long uavId;
    
    @Schema(description = "驾驶员ID", example = "1")
    private Long pilotId;

    
    @Schema(description = "任务备注", example = "重点巡检电力塔、高压线区域")
    private String taskRemark;
    
    @Schema(description = "状态：0-草稿 1-待审批 2-通过 3-驳回 4-退回补充 5-同步 6-监控中 7-完成", example = "1")
    private Integer status;
    
    @Schema(description = "空域检查结果：0-通过 1-驳回 2-待审核", example = "0")
    private Integer airspaceCheckResult;
    
    @Schema(description = "驳回原因", example = "飞行区域受限")
    private String airspaceRejectReason;
    
    @Schema(description = "提交时间", example = "2024-01-01T00:00:00")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间", example = "2024-01-01T00:00:00")
    private LocalDateTime updateTime;
    
    @Schema(description = "乐观锁版本号", example = "0")
    private Integer version;
}

package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 告警记录实体类
 */
@Data
@Schema(description = "告警记录信息")
public class AlertRecord {
    @Schema(description = "告警ID", example = "1")
    private Long alertId;

    @Schema(description = "计划ID", example = "1")
    private Long planId;

    @Schema(description = "无人机编号", example = "UAV001")
    private String uavCode;

    @Schema(description = "告警类型：1-超区域 2-超高度 3-低电量 4-信号丢失 5-故障", example = "3")
    private Integer alertType;

    @Schema(description = "告警详情", example = "无人机电量低于10%，请及时返航")
    private String alertDetail;

    @Schema(description = "处理状态：0-未处理 1-已确认 2-已解决", example = "0")
    private Integer handleStatus;

    @Schema(description = "触发时间", example = "2024-01-01T10:30:00")
    private LocalDateTime triggerTime;

    @Schema(description = "处理时间", example = "2024-01-01T10:35:00")
    private LocalDateTime resolveTime;

    @Schema(description = "处理人", example = "王监控")
    private String processor;

    @Schema(description = "处理备注", example = "已通知操作员返航")
    private String resolveRemark;

    // 非数据库字段，用于前端展示
    @Schema(description = "计划编号（关联查询）", example = "FP-20240520-12345")
    private String planNo;
}

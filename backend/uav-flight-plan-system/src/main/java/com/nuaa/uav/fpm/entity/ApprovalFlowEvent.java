package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 审批流程事件实体类
 */
@Data
@Schema(description = "审批流程事件信息")
public class ApprovalFlowEvent {
    @Schema(description = "流程事件ID", example = "1")
    private Long eventId;

    @Schema(description = "飞行计划ID", example = "1")
    private Long planId;

    @Schema(description = "步骤编码：SUBMIT-提交, SYSTEM_CHECK-系统初审, RISK_ASSESS-风险研判, APPROVE-审批通过, REJECT-审批驳回, RETURN-退回补充", example = "SUBMIT")
    private String stepCode;

    @Schema(description = "步骤名称", example = "提交计划")
    private String stepName;

    @Schema(description = "动作：提交、审核、驳回、退回、补充、完成", example = "提交")
    private String action;

    @Schema(description = "结果：通过、驳回、待处理、已完成", example = "已完成")
    private String result;

    @Schema(description = "执行人ID，系统动作可为空", example = "1")
    private Long actorId;

    @Schema(description = "执行人姓名或系统标识", example = "系统")
    private String actorName;

    @Schema(description = "风险等级：低风险、中风险、高风险", example = "中风险")
    private String riskLevel;

    @Schema(description = "风险原因或说明", example = "飞行区域靠近机场净空区")
    private String riskReason;

    @Schema(description = "补充说明", example = "已记录审批意见")
    private String remark;

    @Schema(description = "事件发生时间", example = "2024-01-01T10:30:00")
    private LocalDateTime createdTime;

    @Schema(description = "同一计划内的事件排序值", example = "1")
    private Integer sortOrder;
}
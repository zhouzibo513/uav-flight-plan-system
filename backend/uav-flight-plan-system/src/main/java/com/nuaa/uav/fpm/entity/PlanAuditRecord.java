package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 审批记录实体类
 */
@Data
@Schema(description = "审批记录信息")
public class PlanAuditRecord {
    @Schema(description = "记录ID", example = "1")
    private Long recordId;
    
    @Schema(description = "计划ID", example = "1")
    private Long planId;
    
    @Schema(description = "审批人ID", example = "1")
    private Long auditorId;
    
    @Schema(description = "操作：0-通过 1-驳回 2-退回", example = "0")
    private Integer action;
    
    @Schema(description = "审批意见", example = "同意执行")
    private String opinion;
    
    @Schema(description = "审批时间", example = "2024-01-01T00:00:00")
    private LocalDateTime createTime;
}

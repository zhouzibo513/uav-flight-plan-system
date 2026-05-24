package com.nuaa.uav.fpm.vo.approver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "审批记录列表项")
public class AuditRecordVO {
    @Schema(description = "记录ID")
    private Long recordId;

    @Schema(description = "计划ID")
    private Long planId;

    @Schema(description = "计划编号")
    private String code;

    @Schema(description = "计划名称")
    private String name;

    @Schema(description = "任务类型")
    private String type;

    @Schema(description = "提交人")
    private String submitter;

    @Schema(description = "飞行区域")
    private String area;

    @Schema(description = "审批时间")
    private String auditTime;

    @Schema(description = "审批结果显示文本")
    private String result;

    @Schema(description = "审批结果标签类型")
    private String resultTag;

    @Schema(description = "审批意见")
    private String remark;
}

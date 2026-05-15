package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息通知实体类
 */
@Data
@Schema(description = "消息通知信息")
public class Notification {
    @Schema(description = "通知ID", example = "1")
    private Long notifId;
    
    @Schema(description = "接收人ID", example = "1")
    private Long userId;
    
    @Schema(description = "标题", example = "飞行计划审批通知")
    private String title;
    
    @Schema(description = "内容", example = "您的飞行计划FP20240001已通过审批")
    private String content;
    
    @Schema(description = "类型：0-站内 1-短信 2-邮件", example = "0")
    private Integer type;
    
    @Schema(description = "是否已读：0-未读 1-已读", example = "0")
    private Integer isRead;
    
    @Schema(description = "发送时间", example = "2024-01-01T10:30:00")
    private LocalDateTime createTime;
}

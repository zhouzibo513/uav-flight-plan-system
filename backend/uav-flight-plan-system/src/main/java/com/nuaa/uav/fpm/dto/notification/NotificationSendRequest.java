package com.nuaa.uav.fpm.dto.notification;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "消息通知发送请求")
public class NotificationSendRequest {
    @NotNull
    @Schema(description = "接收人ID", example = "1")
    private Long userId;

    @NotBlank
    @Size(max = 128)
    @Schema(description = "通知标题", example = "飞行计划审批通知")
    private String title;

    @NotBlank
    @Size(max = 512)
    @Schema(description = "通知内容", example = "您的飞行计划已通过审批")
    private String content;

    @Schema(description = "类型：0-站内 1-短信 2-邮件", example = "0")
    private Integer type = 0;
}
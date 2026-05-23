package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "操作日志分页项")
public class OperationLogPageItem {
    @Schema(description = "日志ID")
    private Long logId;

    @Schema(description = "操作用户ID")
    private Long userId;

    @Schema(description = "操作用户名")
    private String username;

    @Schema(description = "操作类型")
    private String operation;

    @Schema(description = "方法")
    private String method;

    @Schema(description = "请求参数")
    private String params;

    @Schema(description = "IP")
    private String ip;

    @Schema(description = "结果")
    private String result;

    @Schema(description = "耗时(毫秒)")
    private Integer durationMs;

    @Schema(description = "操作时间")
    private LocalDateTime createTime;
}

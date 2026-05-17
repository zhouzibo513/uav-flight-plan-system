package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
@Data
@Schema(description = "操作日志信息")
public class OperationLog {
    @Schema(description = "日志ID", example = "1")
    private Long logId;
    
    @Schema(description = "操作用户ID", example = "1")
    private Long userId;
    
    @Schema(description = "操作类型", example = "USER_LOGIN")
    private String operation;
    
    @Schema(description = "方法路径", example = "com.nuaa.uav.fpm.controller.AuthController.login")
    private String method;
    
    @Schema(description = "请求参数", example = "{\"username\":\"admin\"}")
    private String params;
    
    @Schema(description = "IP地址", example = "192.168.1.100")
    private String ip;
    
    @Schema(description = "操作结果", example = "SUCCESS")
    private String result;
    
    @Schema(description = "耗时(毫秒)", example = "150")
    private Integer durationMs;
    
    @Schema(description = "操作时间", example = "2024-01-01T10:30:00")
    private LocalDateTime createTime;
}

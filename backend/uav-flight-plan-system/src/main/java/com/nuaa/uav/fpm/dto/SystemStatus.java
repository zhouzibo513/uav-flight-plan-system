package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统状态信息")
public class SystemStatus {
    @Schema(description = "服务器状态", example = "运行中")
    private String serverStatus;

    @Schema(description = "数据库连接", example = "已连接")
    private String dbConnection;

    @Schema(description = "Redis 缓存", example = "正常")
    private String redisStatus;

    @Schema(description = "当前版本", example = "v1.0.0")
    private String currentVersion;

    @Schema(description = "最后备份时间", example = "2024-05-19 02:00:00")
    private String lastBackup;

    @Schema(description = "运行时长", example = "15天 6小时")
    private String uptime;

    @Schema(description = "CPU 使用率", example = "23%")
    private String cpuUsage;

    @Schema(description = "内存使用率", example = "45%")
    private String memoryUsage;
}

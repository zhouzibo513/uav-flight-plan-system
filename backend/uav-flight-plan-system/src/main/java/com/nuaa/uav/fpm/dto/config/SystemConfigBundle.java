package com.nuaa.uav.fpm.dto.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统设置配置包")
public class SystemConfigBundle {

    @Schema(description = "系统参数配置")
    private SystemSection system;

    @Schema(description = "告警阈值配置")
    private AlertSection alert;

    @Schema(description = "备份与维护配置")
    private BackupSection backup;

    @Data
    @Schema(description = "系统参数配置项")
    public static class SystemSection {
        @Schema(description = "系统名称")
        private String systemName;

        @Schema(description = "日期格式")
        private String dateFormat;

        @Schema(description = "时间格式")
        private String timeFormat;

        @Schema(description = "数据保留时长(天)")
        private Integer dataRetention;

        @Schema(description = "接口超时时间(秒)")
        private Integer apiTimeout;

        @Schema(description = "批量导出上限")
        private Integer exportLimit;
    }

    @Data
    @Schema(description = "告警阈值配置项")
    public static class AlertSection {
        @Schema(description = "低电量阈值")
        private Integer lowBattery;

        @Schema(description = "紧急电量阈值")
        private Integer criticalBattery;

        @Schema(description = "信号弱阈值")
        private Integer signalWeak;

        @Schema(description = "信号丢失阈值(秒)")
        private Integer signalLossSeconds;

        @Schema(description = "超区域检测")
        private Boolean outOfArea;

        @Schema(description = "超高度检测")
        private Boolean overHeight;

        @Schema(description = "偏离路线阈值(米)")
        private Integer routeDeviation;

        @Schema(description = "站内信通知")
        private Boolean notifyInApp;

        @Schema(description = "短信通知")
        private Boolean notifySms;

        @Schema(description = "邮件通知")
        private Boolean notifyEmail;

        @Schema(description = "告警声音")
        private Boolean alertSound;
    }

    @Data
    @Schema(description = "备份与维护配置项")
    public static class BackupSection {
        @Schema(description = "是否自动备份")
        private Boolean autoBackup;

        @Schema(description = "备份周期")
        private String backupCycle;

        @Schema(description = "备份类型")
        private String backupType;

        @Schema(description = "备份时间")
        private String backupTime;

        @Schema(description = "备份日期")
        private Integer backupDay;

        @Schema(description = "备份保留天数")
        private Integer retentionDays;

        @Schema(description = "备份存储路径")
        private String backupPath;
    }
}
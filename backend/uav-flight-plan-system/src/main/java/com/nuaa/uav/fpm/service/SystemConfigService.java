package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.config.SystemConfigBundle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class SystemConfigService {

    private static final String TOKEN_KEY_PREFIX = "token:";

    private static final String KEY_SYSTEM_NAME = "system.systemName";
    private static final String KEY_DATE_FORMAT = "system.dateFormat";
    private static final String KEY_TIME_FORMAT = "system.timeFormat";
    private static final String KEY_DATA_RETENTION = "system.dataRetention";
    private static final String KEY_API_TIMEOUT = "system.apiTimeout";
    private static final String KEY_EXPORT_LIMIT = "system.exportLimit";

    private static final String KEY_LOW_BATTERY = "alert.lowBattery";
    private static final String KEY_CRITICAL_BATTERY = "alert.criticalBattery";
    private static final String KEY_SIGNAL_WEAK = "alert.signalWeak";
    private static final String KEY_SIGNAL_LOSS_SECONDS = "alert.signalLossSeconds";
    private static final String KEY_OUT_OF_AREA = "alert.outOfArea";
    private static final String KEY_OVER_HEIGHT = "alert.overHeight";
    private static final String KEY_ROUTE_DEVIATION = "alert.routeDeviation";
    private static final String KEY_NOTIFY_IN_APP = "alert.notifyInApp";
    private static final String KEY_NOTIFY_SMS = "alert.notifySms";
    private static final String KEY_NOTIFY_EMAIL = "alert.notifyEmail";
    private static final String KEY_ALERT_SOUND = "alert.alertSound";

    private static final String KEY_AUTO_BACKUP = "backup.autoBackup";
    private static final String KEY_BACKUP_CYCLE = "backup.backupCycle";
    private static final String KEY_BACKUP_TYPE = "backup.backupType";
    private static final String KEY_BACKUP_TIME = "backup.backupTime";
    private static final String KEY_BACKUP_DAY = "backup.backupDay";
    private static final String KEY_RETENTION_DAYS = "backup.retentionDays";
    private static final String KEY_BACKUP_PATH = "backup.backupPath";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    // 读取系统设置、告警设置和备份设置
    public SystemConfigBundle getBundle() {
        SystemConfigBundle bundle = new SystemConfigBundle();
        bundle.setSystem(buildSystemSection());
        bundle.setAlert(buildAlertSection());
        bundle.setBackup(buildBackupSection());
        return bundle;
    }

    // 保存系统设置、告警设置和备份设置
    @Transactional(rollbackFor = Exception.class)
    public SystemConfigBundle saveBundle(SystemConfigBundle bundle) {
        if (bundle == null) {
            throw new IllegalArgumentException("配置不能为空");
        }
        saveSystemSection(bundle.getSystem());
        saveAlertSection(bundle.getAlert());
        saveBackupSection(bundle.getBackup());
        return getBundle();
    }

    // 清理 Redis 缓存
    public void clearCache() {
        if (redisTemplate == null) {
            return;
        }

        Set<String> keys = redisTemplate.keys("*");
        if (keys == null || keys.isEmpty()) {
            return;
        }

        for (String key : keys) {
            if (!key.startsWith(TOKEN_KEY_PREFIX)) {
                redisTemplate.delete(key);
            }
        }
    }

    // 构造系统设置分组
    private SystemConfigBundle.SystemSection buildSystemSection() {
        SystemConfigBundle.SystemSection section = new SystemConfigBundle.SystemSection();
        section.setSystemName(getString(KEY_SYSTEM_NAME, "无人机飞行计划管理系统"));
        section.setDateFormat(getString(KEY_DATE_FORMAT, "YYYY-MM-DD"));
        section.setTimeFormat(getString(KEY_TIME_FORMAT, "24h"));
        section.setDataRetention(getInt(KEY_DATA_RETENTION, 180));
        section.setApiTimeout(getInt(KEY_API_TIMEOUT, 10));
        section.setExportLimit(getInt(KEY_EXPORT_LIMIT, 5000));
        return section;
    }

    // 构造告警设置分组
    private SystemConfigBundle.AlertSection buildAlertSection() {
        SystemConfigBundle.AlertSection section = new SystemConfigBundle.AlertSection();
        section.setLowBattery(getInt(KEY_LOW_BATTERY, 20));
        section.setCriticalBattery(getInt(KEY_CRITICAL_BATTERY, 10));
        section.setSignalWeak(getInt(KEY_SIGNAL_WEAK, -70));
        section.setSignalLossSeconds(getInt(KEY_SIGNAL_LOSS_SECONDS, 30));
        section.setOutOfArea(getBoolean(KEY_OUT_OF_AREA, true));
        section.setOverHeight(getBoolean(KEY_OVER_HEIGHT, true));
        section.setRouteDeviation(getInt(KEY_ROUTE_DEVIATION, 50));
        section.setNotifyInApp(getBoolean(KEY_NOTIFY_IN_APP, true));
        section.setNotifySms(getBoolean(KEY_NOTIFY_SMS, false));
        section.setNotifyEmail(getBoolean(KEY_NOTIFY_EMAIL, true));
        section.setAlertSound(getBoolean(KEY_ALERT_SOUND, true));
        return section;
    }

    // 构造备份设置分组
    private SystemConfigBundle.BackupSection buildBackupSection() {
        SystemConfigBundle.BackupSection section = new SystemConfigBundle.BackupSection();
        section.setAutoBackup(getBoolean(KEY_AUTO_BACKUP, true));
        section.setBackupCycle(getString(KEY_BACKUP_CYCLE, "daily"));
        section.setBackupType(getString(KEY_BACKUP_TYPE, "full"));
        section.setBackupTime(getString(KEY_BACKUP_TIME, "02:00"));
        section.setBackupDay(getInt(KEY_BACKUP_DAY, 1));
        section.setRetentionDays(getInt(KEY_RETENTION_DAYS, 30));
        section.setBackupPath(getString(KEY_BACKUP_PATH, "/data/backup/"));
        return section;
    }

    // 保存系统设置分组
    private void saveSystemSection(SystemConfigBundle.SystemSection section) {
        if (section == null) {
            return;
        }
        putString(KEY_SYSTEM_NAME, section.getSystemName(), "系统名称");
        putString(KEY_DATE_FORMAT, section.getDateFormat(), "日期格式");
        putString(KEY_TIME_FORMAT, section.getTimeFormat(), "时间格式");
        putString(KEY_DATA_RETENTION, section.getDataRetention(), "数据保留时长");
        putString(KEY_API_TIMEOUT, section.getApiTimeout(), "接口超时时间");
        putString(KEY_EXPORT_LIMIT, section.getExportLimit(), "批量导出上限");
    }

    // 保存告警设置分组
    private void saveAlertSection(SystemConfigBundle.AlertSection section) {
        if (section == null) {
            return;
        }
        putString(KEY_LOW_BATTERY, section.getLowBattery(), "低电量阈值");
        putString(KEY_CRITICAL_BATTERY, section.getCriticalBattery(), "紧急电量阈值");
        putString(KEY_SIGNAL_WEAK, section.getSignalWeak(), "信号弱阈值");
        putString(KEY_SIGNAL_LOSS_SECONDS, section.getSignalLossSeconds(), "信号丢失阈值");
        putString(KEY_OUT_OF_AREA, section.getOutOfArea(), "超区域检测");
        putString(KEY_OVER_HEIGHT, section.getOverHeight(), "超高度检测");
        putString(KEY_ROUTE_DEVIATION, section.getRouteDeviation(), "偏离路线阈值");
        putString(KEY_NOTIFY_IN_APP, section.getNotifyInApp(), "站内信通知");
        putString(KEY_NOTIFY_SMS, section.getNotifySms(), "短信通知");
        putString(KEY_NOTIFY_EMAIL, section.getNotifyEmail(), "邮件通知");
        putString(KEY_ALERT_SOUND, section.getAlertSound(), "告警声音");
    }

    // 保存备份设置分组
    private void saveBackupSection(SystemConfigBundle.BackupSection section) {
        if (section == null) {
            return;
        }
        putString(KEY_AUTO_BACKUP, section.getAutoBackup(), "是否自动备份");
        putString(KEY_BACKUP_CYCLE, section.getBackupCycle(), "备份周期");
        putString(KEY_BACKUP_TYPE, section.getBackupType(), "备份类型");
        putString(KEY_BACKUP_TIME, section.getBackupTime(), "备份时间");
        putString(KEY_BACKUP_DAY, section.getBackupDay(), "备份日期");
        putString(KEY_RETENTION_DAYS, section.getRetentionDays(), "备份保留天数");
        putString(KEY_BACKUP_PATH, section.getBackupPath(), "备份存储路径");
    }

    // 读取字符串配置
    private String getString(String key, String defaultValue) {
        String value = jdbcTemplate.query(
                "SELECT config_value FROM system_config WHERE config_key = ?",
                rs -> rs.next() ? rs.getString(1) : null,
                key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    // 读取整数配置
    private Integer getInt(String key, Integer defaultValue) {
        String value = getString(key, null);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    // 读取布尔配置
    private Boolean getBoolean(String key, Boolean defaultValue) {
        String value = getString(key, null);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Boolean.valueOf(value);
    }

    // 写入配置键值
    private void putString(String key, Object value, String description) {
        String sql = "INSERT INTO system_config (config_key, config_value, description) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), description = VALUES(description)";
        String stringValue = value == null ? null : value.toString();
        jdbcTemplate.update(sql, key, stringValue, description);
    }

    // 读取全部系统配置记录
    public List<com.nuaa.uav.fpm.entity.SystemConfig> listAllRows() {
        return jdbcTemplate.query(
                "SELECT config_id, config_key, config_value, description FROM system_config ORDER BY config_key",
                (rs, rowNum) -> {
                    com.nuaa.uav.fpm.entity.SystemConfig config = new com.nuaa.uav.fpm.entity.SystemConfig();
                    config.setConfigId(rs.getInt("config_id"));
                    config.setConfigKey(rs.getString("config_key"));
                    config.setConfigValue(rs.getString("config_value"));
                    config.setDescription(rs.getString("description"));
                    return config;
                });
    }
}
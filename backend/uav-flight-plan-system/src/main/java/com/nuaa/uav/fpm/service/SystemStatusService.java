package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.SystemStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.sun.management.OperatingSystemMXBean;

@Service
public class SystemStatusService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired(required = false)
    private RedisConnectionFactory redisConnectionFactory;

    public SystemStatus getStatus() {
        SystemStatus s = new SystemStatus();
        s.setServerStatus("运行中");

        // DB connectivity
        try {
            Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            s.setDbConnection((one != null && one == 1) ? "已连接" : "异常");
        } catch (Exception ex) {
            s.setDbConnection("未连接");
        }

        // Redis connectivity
        try {
            if (redisConnectionFactory != null) {
                try (RedisConnection conn = redisConnectionFactory.getConnection()) {
                    String pong = conn.ping();
                    s.setRedisStatus(pong != null ? "正常" : "异常");
                }
            } else if (redisTemplate != null) {
                RedisConnectionFactory cf = redisTemplate.getConnectionFactory();
                if (cf != null) {
                    try (RedisConnection conn = cf.getConnection()) {
                        String pong = conn.ping();
                        s.setRedisStatus(pong != null ? "正常" : "异常");
                    }
                } else {
                    s.setRedisStatus("未配置");
                }
            } else {
                s.setRedisStatus("未配置");
            }
        } catch (Exception ex) {
            s.setRedisStatus("未连接");
        }

        // version
        String v = this.getClass().getPackage().getImplementationVersion();
        if (v == null || v.isBlank()) v = "0.0.1";
        s.setCurrentVersion("v" + v);

        // last backup (try to read from backup_record table)
        try {
            Timestamp ts = jdbcTemplate.queryForObject(
                    "SELECT backup_time FROM backup_record ORDER BY backup_time DESC LIMIT 1",
                    Timestamp.class);
            if (ts != null) {
                s.setLastBackup(ts.toLocalDateTime().atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } else {
                s.setLastBackup("-");
            }
        } catch (Exception ex) {
            s.setLastBackup("-");
        }

        // uptime
        try {
            RuntimeMXBean rb = ManagementFactory.getRuntimeMXBean();
            long uptimeMs = rb.getUptime();
            s.setUptime(formatUptime(uptimeMs));
        } catch (Exception ex) {
            s.setUptime("-");
        }

        // CPU and memory
        try {
            OperatingSystemMXBean os = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
            double cpuLoad = os.getCpuLoad();
            if (cpuLoad < 0) {
                s.setCpuUsage("-");
            } else {
                int pct = (int) Math.round(cpuLoad * 100);
                s.setCpuUsage(pct + "%");
            }

            long total = os.getTotalMemorySize();
            long free = os.getFreeMemorySize();
            if (total > 0) {
                int memPct = (int) Math.round((double) (total - free) / total * 100);
                s.setMemoryUsage(memPct + "%");
            } else {
                s.setMemoryUsage("-");
            }
        } catch (Throwable ex) {
            // fallback to JVM memory
            Runtime r = Runtime.getRuntime();
            long used = r.totalMemory() - r.freeMemory();
            long max = r.maxMemory();
            if (max > 0) {
                int memPct = (int) Math.round((double) used / max * 100);
                s.setMemoryUsage(memPct + "%");
            } else {
                s.setMemoryUsage("-");
            }
            s.setCpuUsage("-");
        }

        return s;
    }

    private String formatUptime(long ms) {
        long seconds = ms / 1000;
        long days = seconds / (24 * 3600);
        long hours = (seconds % (24 * 3600)) / 3600;
        if (days > 0) return String.format(Locale.ROOT, "%d天 %d小时", days, hours);
        if (hours > 0) return String.format(Locale.ROOT, "%d小时 %d分钟", hours, (seconds % 3600) / 60);
        return String.format(Locale.ROOT, "%d分钟", (seconds % 3600) / 60);
    }
}

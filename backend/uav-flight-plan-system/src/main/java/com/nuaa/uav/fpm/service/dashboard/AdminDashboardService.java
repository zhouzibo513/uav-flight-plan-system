package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.AdminDashboard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Service
public class AdminDashboardService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public AdminDashboard getStats(Long userId) {
        AdminDashboard ad = new AdminDashboard();
        ad.setTotalPlans(countLong("SELECT COUNT(1) FROM flight_plan"));
        ad.setSystemAlerts(countLong("SELECT COUNT(1) FROM alert_record WHERE resolve_time IS NULL"));
        ad.setTodayActive(countLong("SELECT COUNT(DISTINCT user_id) FROM operation_log WHERE operation = 'USER_LOGIN' AND create_time >= CURDATE()"));
        ad.setTotalUsers(countLong("SELECT COUNT(1) FROM `user`"));
        ad.setOperationCount(countLong("SELECT COUNT(1) FROM operation_log").longValue());
        ad.setRoleCount(countInt("SELECT COUNT(1) FROM `role`"));
        ad.setSystemScore(calculateSystemScore());
        ad.setAdminDuration(calculateAdminDuration(userId));
        return ad;
    }

    private Integer calculateSystemScore() {
        int score = 100;
        // 扣分：未处理的告警
        Integer alertCount = countLong("SELECT COUNT(1) FROM alert_record WHERE resolve_time IS NULL");
        if (alertCount != null && alertCount > 0) {
            score -= Math.min(alertCount * 5, 30);
        }
        // 扣分：数据库连接异常（通过检查表是否存在来判断）
        try {
            jdbcTemplate.queryForObject("SELECT 1 FROM `user` LIMIT 1", Integer.class);
        } catch (Exception e) {
            score -= 20;
        }
        return Math.max(score, 0);
    }

    private Long calculateAdminDuration(Long userId) {
        if (userId == null) return 0L;
        try {
            LocalDateTime createTime = jdbcTemplate.queryForObject(
                "SELECT create_time FROM `user` WHERE user_id = ?",
                LocalDateTime.class,
                userId
            );
            if (createTime == null) return 0L;
            return ChronoUnit.DAYS.between(createTime.toLocalDate(), LocalDate.now());
        } catch (Exception e) {
            return 0L;
        }
    }

    private Integer countLong(@NonNull String sql) {
        Objects.requireNonNull(sql, "sql must not be null");
        Long value = jdbcTemplate.queryForObject(sql, Long.class);
        return value == null ? 0 : value.intValue();
    }

    private Integer countInt(@NonNull String sql) {
        Objects.requireNonNull(sql, "sql must not be null");
        Integer value = jdbcTemplate.queryForObject(sql, Integer.class);
        return value == null ? 0 : value;
    }
}

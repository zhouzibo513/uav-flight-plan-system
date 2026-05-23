package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.AdminDashboard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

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
        return ad;
    }

    private Integer countLong(@NonNull String sql) {
        Objects.requireNonNull(sql, "sql must not be null");
        Long value = jdbcTemplate.queryForObject(sql, Long.class);
        return value == null ? 0 : value.intValue();
    }
}

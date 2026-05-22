package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.AdminDashboard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private AdminDashboardService adminDashboardService;

    @Test
    void getStats_returnsAggregatedCounts() {
        when(jdbcTemplate.queryForObject("SELECT COUNT(1) FROM flight_plan", Long.class)).thenReturn(1256L);
        when(jdbcTemplate.queryForObject("SELECT COUNT(1) FROM alert_record WHERE resolve_time IS NULL", Long.class)).thenReturn(3L);
        when(jdbcTemplate.queryForObject("SELECT COUNT(DISTINCT user_id) FROM operation_log WHERE operation = 'USER_LOGIN' AND create_time >= CURDATE()", Long.class)).thenReturn(18L);
        when(jdbcTemplate.queryForObject("SELECT COUNT(1) FROM `user`", Long.class)).thenReturn(42L);

        AdminDashboard stats = adminDashboardService.getStats(1L);

        assertEquals(1256, stats.getTotalPlans());
        assertEquals(3, stats.getSystemAlerts());
        assertEquals(18, stats.getTodayActive());
        assertEquals(42, stats.getTotalUsers());
    }
}

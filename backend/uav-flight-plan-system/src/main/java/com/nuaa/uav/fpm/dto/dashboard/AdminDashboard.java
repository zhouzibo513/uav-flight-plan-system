package com.nuaa.uav.fpm.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员仪表盘统计")
public class AdminDashboard {
    private Integer totalPlans;
    private Integer pending;
    private Integer approved;
    private Integer airspaceChecks;
    private Integer systemAlerts;
    private Integer activeUsers;
}

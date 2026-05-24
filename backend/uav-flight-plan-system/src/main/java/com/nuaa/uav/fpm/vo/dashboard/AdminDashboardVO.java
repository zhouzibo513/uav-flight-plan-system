package com.nuaa.uav.fpm.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员仪表盘视图对象")
public class AdminDashboardVO {
    private Integer totalUsers;
    private Integer todayActive;
    private Integer systemAlerts;
    private Integer totalPlans;
    private Long operationCount;
    private Integer roleCount;
    private Integer systemScore;
    private Long adminDuration;
}

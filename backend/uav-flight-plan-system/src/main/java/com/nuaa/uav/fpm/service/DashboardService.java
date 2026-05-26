package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.service.dashboard.AdminDashboardService;
import com.nuaa.uav.fpm.service.dashboard.ApproverDashboardService;
import com.nuaa.uav.fpm.service.dashboard.MonitorDashboardService;
import com.nuaa.uav.fpm.service.dashboard.OperatorDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    @Autowired
    private OperatorDashboardService operatorDashboardService;

    @Autowired
    private ApproverDashboardService approverDashboardService;

    @Autowired
    private AdminDashboardService adminDashboardService;

    @Autowired
    private MonitorDashboardService monitorDashboardService;

    public Object getStats(Long userId, String role) {
        if (role == null) role = "operator";
        return switch (role.toLowerCase()) {
            case "operator" -> operatorDashboardService.getStats(userId);
            case "approver" -> approverDashboardService.getStats(userId);
            case "admin" -> adminDashboardService.getStats(userId);
            case "monitor" -> monitorDashboardService.getStats(userId);
            default -> operatorDashboardService.getStats(userId);
        };
    }
}

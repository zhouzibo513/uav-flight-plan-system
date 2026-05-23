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
        switch (role.toLowerCase()) {
            case "operator":
                return operatorDashboardService.getStats(userId);
            case "approver":
                return approverDashboardService.getStats(userId);
            case "admin":
                return adminDashboardService.getStats(userId);
            case "monitor":
                return monitorDashboardService.getStats(userId);
            default:
                return operatorDashboardService.getStats(userId);
        }
    }
}

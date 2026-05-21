package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.AdminDashboard;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardService {

    public AdminDashboard getStats(Long userId) {
        AdminDashboard ad = new AdminDashboard();
        ad.setTotalPlans(2048);
        ad.setPending(120);
        ad.setApproved(1900);
        ad.setAirspaceChecks(800);
        ad.setSystemAlerts(3);
        ad.setActiveUsers(128);
        return ad;
    }
}

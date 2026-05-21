package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.MonitorDashboard;
import org.springframework.stereotype.Service;

@Service
public class MonitorDashboardService {

    public MonitorDashboard getStats(Long userId) {
        MonitorDashboard md = new MonitorDashboard();
        md.setTotalPlans(300);
        md.setPending(2);
        md.setApproved(290);
        md.setAirspaceChecks(1024);
        md.setInFlightCount(7);
        md.setIncidentsToday(0);
        return md;
    }
}

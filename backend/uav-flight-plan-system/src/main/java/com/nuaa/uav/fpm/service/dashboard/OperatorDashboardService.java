package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.OperatorDashboard;
import org.springframework.stereotype.Service;

@Service
public class OperatorDashboardService {

    public OperatorDashboard getStats(Long userId) {
        OperatorDashboard op = new OperatorDashboard();
        op.setTotalPlans(128);
        op.setPending(5);
        op.setApproved(112);
        op.setAirspaceChecks(156);
        return op;
    }
}

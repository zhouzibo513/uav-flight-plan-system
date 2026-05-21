package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.OperatorDashboard;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.entity.Pilot;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;

@Service
public class OperatorDashboardService {

    @Autowired
    private PilotMapper pilotMapper;

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    public OperatorDashboard getStats(Long userId) {
        OperatorDashboard op = new OperatorDashboard();

        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            op.setTotalPlans(0);
            op.setPending(0);
            op.setApproved(0);
            op.setAirspaceChecks(0);
            op.setRecentPlans(Collections.emptyList());
            return op;
        }

        op.setTotalPlans(pilot.getTotalPlanCount());
        op.setPending(pilot.getPendingCount());
        op.setApproved(pilot.getApprovedCount());
        op.setAirspaceChecks(pilot.getAirspaceCheckCount());

        List<OperatorDashboard.RecentPlan> recentPlans = flightPlanMapper.findRecentByUserId(userId, 5);
        op.setRecentPlans(recentPlans != null ? recentPlans : Collections.emptyList());

        return op;
    }
}

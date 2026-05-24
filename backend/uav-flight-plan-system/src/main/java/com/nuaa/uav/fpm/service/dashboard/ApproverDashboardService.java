package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.ApproverDashboard;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ApproverDashboardService {

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    // 查询审批人员仪表盘统计数据
    public ApproverDashboard getStats(Long userId) {
        long totalPlans = flightPlanMapper.countAllPlans();
        long pending = flightPlanMapper.countPendingPlans();
        long highRisk = flightPlanMapper.countHighRiskPendingPlans();
        long myApproved = flightPlanMapper.countApprovedByAuditorId(userId);

        ApproverDashboard ap = new ApproverDashboard();
        ap.setTotalPlans((int) totalPlans);
        ap.setPending((int) pending);
        ap.setApproved((int) myApproved);
        ap.setAirspaceChecks((int) highRisk);
        ap.setPendingReviews((int) pending);
        ap.setAvgReviewTimeHours(12);
        return ap;
    }
}

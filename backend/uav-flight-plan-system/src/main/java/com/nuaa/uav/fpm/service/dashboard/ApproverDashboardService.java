package com.nuaa.uav.fpm.service.dashboard;

import com.nuaa.uav.fpm.dto.dashboard.ApproverDashboard;
import org.springframework.stereotype.Service;

@Service
public class ApproverDashboardService {

    public ApproverDashboard getStats(Long userId) {
        ApproverDashboard ap = new ApproverDashboard();
        ap.setTotalPlans(512);
        ap.setPending(42);
        ap.setApproved(460);
        ap.setAirspaceChecks(50);
        ap.setPendingReviews(42);
        ap.setAvgReviewTimeHours(12);
        return ap;
    }
}

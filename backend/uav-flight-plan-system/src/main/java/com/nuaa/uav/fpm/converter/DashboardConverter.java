package com.nuaa.uav.fpm.converter;

import com.nuaa.uav.fpm.dto.dashboard.AdminDashboard;
import com.nuaa.uav.fpm.dto.dashboard.ApproverDashboard;
import com.nuaa.uav.fpm.dto.dashboard.MonitorDashboard;
import com.nuaa.uav.fpm.dto.dashboard.OperatorDashboard;
import com.nuaa.uav.fpm.vo.dashboard.AdminDashboardVO;
import com.nuaa.uav.fpm.vo.dashboard.ApproverDashboardVO;
import com.nuaa.uav.fpm.vo.dashboard.MonitorDashboardVO;
import com.nuaa.uav.fpm.vo.dashboard.OperatorDashboardVO;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class DashboardConverter {

    private DashboardConverter() {}

    public static OperatorDashboardVO toOperatorVO(OperatorDashboard dto) {
        if (dto == null) return new OperatorDashboardVO();
        OperatorDashboardVO vo = new OperatorDashboardVO();
        vo.setTotalPlans(dto.getTotalPlans());
        vo.setPending(dto.getPending());
        vo.setApproved(dto.getApproved());
        vo.setAirspaceChecks(dto.getAirspaceChecks());
        List<OperatorDashboard.RecentPlan> recent = dto.getRecentPlans();
        if (recent == null || recent.isEmpty()) {
            vo.setRecentPlans(Collections.emptyList());
        } else {
            vo.setRecentPlans(recent.stream()
                    .map(r -> new OperatorDashboardVO.RecentPlanVO(r.getPlanNumber(), r.getTaskType(), r.getFlightArea(), r.getPlanTime(), r.getStatus()))
                    .collect(Collectors.toList()));
        }
        return vo;
    }

    public static ApproverDashboardVO toApproverVO(ApproverDashboard dto) {
        if (dto == null) return new ApproverDashboardVO();
        return new ApproverDashboardVO(dto.getTotalPlans(), dto.getPending(), dto.getApproved(), dto.getAirspaceChecks(), dto.getPendingReviews(), dto.getAvgReviewTimeHours());
    }

    public static AdminDashboardVO toAdminVO(AdminDashboard dto) {
        if (dto == null) return new AdminDashboardVO();
        return new AdminDashboardVO(
            dto.getTotalUsers(),
            dto.getTodayActive(),
            dto.getSystemAlerts(),
            dto.getTotalPlans(),
            dto.getOperationCount(),
            dto.getRoleCount(),
            dto.getSystemScore(),
            dto.getAdminDuration()
        );
    }

    public static MonitorDashboardVO toMonitorVO(MonitorDashboard dto) {
        if (dto == null) return new MonitorDashboardVO();
        return new MonitorDashboardVO(dto.getTotalPlans(), dto.getPending(), dto.getApproved(), dto.getAirspaceChecks(), dto.getInFlightCount(), dto.getIncidentsToday());
    }
}

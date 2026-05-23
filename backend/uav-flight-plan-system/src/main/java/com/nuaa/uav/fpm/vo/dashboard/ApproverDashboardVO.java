package com.nuaa.uav.fpm.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "审批人员仪表盘视图对象")
public class ApproverDashboardVO {
    private Integer totalPlans;
    private Integer pending;
    private Integer approved;
    private Integer airspaceChecks;
    private Integer pendingReviews;
    private Integer avgReviewTimeHours;
}

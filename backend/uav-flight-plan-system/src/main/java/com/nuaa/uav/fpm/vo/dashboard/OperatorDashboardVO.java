package com.nuaa.uav.fpm.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作人员仪表盘视图对象")
public class OperatorDashboardVO {
    private Integer totalPlans;
    private Integer pending;
    private Integer approved;
    private Integer airspaceChecks;
    private List<RecentPlanVO> recentPlans;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "最近提交的飞行计划（VO）")
    public static class RecentPlanVO {
        private String planNumber;
        private String taskType;
        private String flightArea;
        private String planTime;
        private String status;
    }
}

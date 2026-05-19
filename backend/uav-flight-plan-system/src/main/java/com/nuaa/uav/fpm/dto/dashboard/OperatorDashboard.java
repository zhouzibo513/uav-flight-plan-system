package com.nuaa.uav.fpm.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作人员仪表盘统计")
public class OperatorDashboard {
    private Integer totalPlans;
    private Integer pending;
    private Integer approved;
    private Integer airspaceChecks;
    private List<RecentPlan> recentPlans;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "最近提交的飞行计划")
    public static class RecentPlan {
        @Schema(description = "计划编号")
        private String planNumber;

        @Schema(description = "任务类型")
        private String taskType;

        @Schema(description = "飞行区域")
        private String flightArea;

        @Schema(description = "计划时间")
        private String planTime;

        @Schema(description = "状态")
        private String status;
    }
}

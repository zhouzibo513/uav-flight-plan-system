package com.nuaa.uav.fpm.controller.dashboard;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.dashboard.OperatorDashboard;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "仪表盘", description = "各角色的仪表盘接口（操作/审批/管理员/监控）")
@RestController
@RequestMapping("/api/operator/dashboard")
public class OperatorDashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "获取操作人员仪表盘统计")
    @GetMapping("/stats")
    public Result<OperatorDashboard> stats(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }
        String username = authentication.getName();
        if (username == null) return Result.error(401, "未认证");
        var user = userMapper.findByUsername(username);
        if (user == null) return Result.error(401, "未认证");

        // 验证角色
        String actualRole = userMapper.findRoleCodeByUserId(user.getUserId());
        if (actualRole == null || !actualRole.equalsIgnoreCase("operator")) {
            return Result.error(403, "角色不匹配");
        }

        Object obj = dashboardService.getStats(user.getUserId(), actualRole);
        return Result.ok((OperatorDashboard) obj);
    }
}

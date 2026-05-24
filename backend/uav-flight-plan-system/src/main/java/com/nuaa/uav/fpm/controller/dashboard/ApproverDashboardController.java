package com.nuaa.uav.fpm.controller.dashboard;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.dashboard.ApproverDashboard;
import com.nuaa.uav.fpm.vo.dashboard.ApproverDashboardVO;
import com.nuaa.uav.fpm.converter.DashboardConverter;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.security.AuthenticatedUser;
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
@RequestMapping("/api/approver/dashboard")
public class ApproverDashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "获取审批人员仪表盘统计")
    @GetMapping("/stats")
    public Result<ApproverDashboardVO> stats(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }
        Object principal = authentication.getPrincipal();
        Long userId = null;
        String role = null;
        if (principal instanceof AuthenticatedUser) {
            userId = ((AuthenticatedUser) principal).getUserId();
            role = ((AuthenticatedUser) principal).getRole();
        }
        if (userId == null) return Result.error(401, "未认证");
        if (role == null) {
            role = userMapper.findRoleCodeByUserId(userId);
        }
        if (role == null || !role.equalsIgnoreCase("approver")) {
            return Result.error(403, "角色不匹配");
        }
        Object obj = dashboardService.getStats(userId, role);
        if (obj instanceof ApproverDashboard) {
            ApproverDashboard dto = (ApproverDashboard) obj;
            return Result.ok(DashboardConverter.toApproverVO(dto));
        } else if (obj == null) {
            return Result.ok(new ApproverDashboardVO());
        } else {
            return Result.error(500, "服务器返回类型不匹配");
        }
    }
}

package com.nuaa.uav.fpm.controller.dashboard;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.dashboard.AdminDashboard;
import com.nuaa.uav.fpm.vo.dashboard.AdminDashboardVO;
import com.nuaa.uav.fpm.converter.DashboardConverter;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Tag(name = "仪表盘", description = "各角色的仪表盘接口（操作/审批/管理员/监控）")
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "获取管理员仪表盘统计")
    @GetMapping("/stats")
    public Result<AdminDashboardVO> stats(@AuthenticationPrincipal Object principal,
                                          Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = null;
        String username = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser authenticatedUser) {
            userId = authenticatedUser.getUserId();
            username = authenticatedUser.getUsername();
        } else if (principal instanceof String usernamePrincipal) {
            username = usernamePrincipal;
            var user = userMapper.findByUsername(usernamePrincipal);
            if (user != null) {
                userId = user.getUserId();
            }
        }

        if (userId == null && username != null) {
            var user = userMapper.findByUsername(username);
            if (user != null) {
                userId = user.getUserId();
            }
        }
        if (userId == null) {
            return Result.error(401, "未认证");
        }

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("admin")) {
            return Result.error(403, "角色不匹配");
        }

        Object obj = dashboardService.getStats(userId, actualRole);
        if (obj instanceof AdminDashboard) {
            AdminDashboard dto = (AdminDashboard) obj;
            return Result.ok(DashboardConverter.toAdminVO(dto));
        } else if (obj == null) {
            return Result.ok(new AdminDashboardVO());
        } else {
            return Result.error(500, "服务器返回类型不匹配");
        }
    }
}

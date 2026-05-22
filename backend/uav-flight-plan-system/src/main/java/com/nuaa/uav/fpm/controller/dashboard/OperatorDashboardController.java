package com.nuaa.uav.fpm.controller.dashboard;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.dashboard.OperatorDashboard;
import com.nuaa.uav.fpm.vo.dashboard.OperatorDashboardVO;
import com.nuaa.uav.fpm.converter.DashboardConverter;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;


import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "仪表盘", description = "各角色的仪表盘接口（操作/审批/管理员/监控）")
@RestController
@RequestMapping("/api/operator/dashboard")
public class OperatorDashboardController {

    private static final Logger logger = LoggerFactory.getLogger(OperatorDashboardController.class);

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "获取操作人员仪表盘统计")
    @GetMapping("/stats")
    public Result<OperatorDashboardVO> stats(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }
        String actualRole = null;
        Long userId = null;
        // 优先从 principal 读取用户信息（如果 JwtAuthenticationFilter 已将 AuthenticatedUser 放入）
        if (principal != null) {
            if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser) {
                var au = (com.nuaa.uav.fpm.security.AuthenticatedUser) principal;
                userId = au.getUserId();
                // 优先使用 token 中的 role
                actualRole = au.getRole();
            } else if (principal instanceof String) {
                var user = userMapper.findByUsername((String) principal);
                if (user != null) userId = user.getUserId();
            }
        }

        if (userId == null) return Result.error(401, "未认证");

        // 验证角色并返回统计（如果未从 principal 获取到 role，则回退到数据库查询）
        if (actualRole == null) {
            actualRole = userMapper.findRoleCodeByUserId(userId);
        }
        logger.info("actualRole: {}", actualRole);
        if (actualRole == null || !actualRole.equalsIgnoreCase("operator")) {
            return Result.error(403, "角色不匹配");
        }

        Object obj = dashboardService.getStats(userId, actualRole);
        if (obj instanceof OperatorDashboard) {
            OperatorDashboard dto = (OperatorDashboard) obj;
            return Result.ok(DashboardConverter.toOperatorVO(dto));
        } else if (obj == null) {
            return Result.ok(new OperatorDashboardVO());
        } else {
            logger.error("Unexpected dashboard type for operator: {}", obj.getClass().getName());
            return Result.error(500, "服务器返回类型不匹配");
        }
    }

}

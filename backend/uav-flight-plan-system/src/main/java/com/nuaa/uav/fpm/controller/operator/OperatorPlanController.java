package com.nuaa.uav.fpm.controller.operator;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.CreateFlightPlanRequest;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.operator.MyPlanItem;
import com.nuaa.uav.fpm.service.FlightPlanService;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.operator.OperatorPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "操作人员相关接口", description = "操作人员相关接口")
@RestController
@RequestMapping("/api/operator/plan")
public class OperatorPlanController {

    @Autowired
    private FlightPlanService flightPlanService;

    @Autowired
    private OperatorPlanService operatorPlanService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "新建并提交飞行计划", description = "status必须为0（草稿）或者1（待审批），飞行区域请返回wkt格式，例如：POLYGON ((0 0, 0 1, 1 1, 1 0, 0 0))")
    @PostMapping("/create")
    public Result<Long> create(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @RequestBody CreateFlightPlanRequest req) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = null;
        String actualRole = null;
        if (principal != null) {
            if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser) {
                var au = (com.nuaa.uav.fpm.security.AuthenticatedUser) principal;
                userId = au.getUserId();
                actualRole = au.getRole();
            } else if (principal instanceof String) {
                var user = userMapper.findByUsername((String) principal);
                if (user != null) userId = user.getUserId();
            }
        }
        if (userId == null) return Result.error(401, "未认证");

        if (actualRole == null) {
            actualRole = userMapper.findRoleCodeByUserId(userId);
        }
        if (actualRole == null || !actualRole.equalsIgnoreCase("OPERATOR")) {
            return Result.error(403, "角色不匹配");
        }

        Long planId = flightPlanService.createPlan(userId, req);
        return Result.ok(planId);
    }

    @Operation(summary = "分页获取我的计划", description = "pageNum 从 1 开始，pageSize 由前端指定，最大 100")
    @GetMapping("/my/page")
    public Result<PageResult<MyPlanItem>> myPlans(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                                  Authentication authentication,
                                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = null;
        String actualRole = null;
        if (principal != null) {
            if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser) {
                var au = (com.nuaa.uav.fpm.security.AuthenticatedUser) principal;
                userId = au.getUserId();
                actualRole = au.getRole();
            } else if (principal instanceof String) {
                var user = userMapper.findByUsername((String) principal);
                if (user != null) userId = user.getUserId();
            }
        }
        if (userId == null) return Result.error(401, "未认证");

        if (actualRole == null) {
            actualRole = userMapper.findRoleCodeByUserId(userId);
        }
        if (actualRole == null || !actualRole.equalsIgnoreCase("OPERATOR")) {
            return Result.error(403, "角色不匹配");
        }

        return Result.ok(operatorPlanService.pageMyPlans(userId, pageNum, pageSize));
    }
}
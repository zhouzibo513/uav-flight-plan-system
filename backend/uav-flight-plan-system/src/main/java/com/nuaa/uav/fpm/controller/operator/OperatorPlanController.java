package com.nuaa.uav.fpm.controller.operator;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.CreateFlightPlanRequest;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.operator.MyPlanItem;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.service.FlightPlanService;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.operator.OperatorPlanService;
import com.nuaa.uav.fpm.service.NotificationService;
import com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.nuaa.uav.fpm.annotation.OperationLogRecord;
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

    @Autowired
    private NotificationService notificationService;

    @Operation(summary = "新建并提交飞行计划", description = "status必须为0（草稿）或者1（待审批），飞行区域请返回wkt格式，例如：POLYGON ((0 0, 0 1, 1 1, 1 0, 0 0))")
    @OperationLogRecord(operation = "PLAN_CREATE", logArgs = true)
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
            sendUserNotification(userId, "飞行计划创建失败", "飞行计划创建失败，原因：角色不匹配", 0);
            return Result.error(403, "角色不匹配");
        }

        try {
            Long planId = flightPlanService.createPlan(userId, req);
            sendUserNotification(userId, "飞行计划创建成功", "飞行计划创建成功，计划ID：" + planId, 0);
            return Result.ok(planId);
        } catch (RuntimeException e) {
            sendUserNotification(userId, "飞行计划创建失败", "飞行计划创建失败，原因：" + e.getMessage(), 0);
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "分页获取我的计划", description = "pageNum 从 1 开始，pageSize 由前端指定，最大 100")
    @GetMapping("/my/page")
    public Result<PageResult<MyPlanItem>> myPlans(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                                  Authentication authentication,
                                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                                  @RequestParam(required = false) String planNo,
                                                  @RequestParam(required = false) String planName,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) Long uavId) {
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

        return Result.ok(operatorPlanService.pageMyPlans(userId, pageNum, pageSize, planNo, planName, status, uavId));
    }

    @Operation(summary = "分页获取草稿箱", description = "pageNum 从 1 开始，pageSize 由前端指定，最大 100，仅返回草稿状态计划，支持按编号/名称/状态/无人机筛选")
    @GetMapping("/draft/page")
    public Result<PageResult<MyPlanItem>> draftPlans(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                                     Authentication authentication,
                                                     @RequestParam(defaultValue = "1") Integer pageNum,
                                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                                     @RequestParam(required = false) String planNo,
                                                     @RequestParam(required = false) String planName,
                                                     @RequestParam(required = false) Integer status,
                                                     @RequestParam(required = false) Long uavId) {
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

        return Result.ok(operatorPlanService.pageMyDraftPlans(userId, pageNum, pageSize, planNo, planName, status, uavId));
    }

    @Operation(summary = "查看飞行计划详情", description = "仅可查看本人提交的飞行计划详情")
    @GetMapping("/{planId}")
    public Result<FlightPlanDetailVO> detail(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                             Authentication authentication,
                                             @PathVariable Long planId) {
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

        FlightPlanDetailVO detail = operatorPlanService.getMyPlanDetail(userId, planId);
        if (detail == null) {
            return Result.error(404, "计划不存在或无权限访问");
        }
        return Result.ok(detail);
    }

    @Operation(summary = "删除飞行计划", description = "仅可删除本人提交的草稿状态飞行计划")
    @OperationLogRecord(operation = "PLAN_DELETE", logArgs = true)
    @DeleteMapping("/{planId}")
    public Result<Void> delete(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @PathVariable Long planId) {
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

        try {
            operatorPlanService.deleteMyPlan(userId, planId);
            return Result.ok();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "将待审批计划还原为草稿", description = "仅可将本人提交且处于待审批的计划还原为草稿")
    @OperationLogRecord(operation = "PLAN_REVERT_TO_DRAFT", logArgs = true)
    @PostMapping("/{planId}/revert")
    public Result<Void> revertToDraft(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                      Authentication authentication,
                                      @PathVariable Long planId) {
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

        try {
            operatorPlanService.revertMyPlanToDraft(userId, planId);
            sendUserNotification(userId, "飞行计划撤销成功", "飞行计划撤销成功，计划ID：" + planId, 0);
            return Result.ok();
        } catch (RuntimeException e) {
            sendUserNotification(userId, "飞行计划撤销失败", "飞行计划撤销失败，计划ID：" + planId + "，原因：" + e.getMessage(), 0);
            return Result.error(e.getMessage());
        }
    }

    private void sendUserNotification(Long userId, String title, String content, Integer type) {
        if (userId == null) {
            return;
        }

        try {
            NotificationSendRequest request = new NotificationSendRequest();
            request.setUserId(userId);
            request.setTitle(title);
            request.setContent(content);
            request.setType(type == null ? 0 : type);
            notificationService.sendToUser(request);
        } catch (Exception ignored) {
        }
    }
}
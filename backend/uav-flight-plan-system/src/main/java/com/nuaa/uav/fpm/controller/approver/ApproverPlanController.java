package com.nuaa.uav.fpm.controller.approver;

import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.approver.ApprovalRequest;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.security.AuthenticatedUser;
import com.nuaa.uav.fpm.service.approver.ApproverPlanService;
import com.nuaa.uav.fpm.vo.approver.*;
import com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "审批人员相关接口", description = "飞行计划审批、风险研判、流程跟踪等")
@RestController
@RequestMapping("/api/approver")
public class ApproverPlanController {

    @Autowired
    private ApproverPlanService approverPlanService;

    @Autowired
    private UserMapper userMapper;

    // 分页查询待审批计划
    @Operation(summary = "分页查询待审批计划", description = "支持按计划编号、任务类型、风险等级筛选")
    @GetMapping("/plan/pending/page")
    public Result<PageResult<PendingPlanVO>> pendingPlans(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String planNo,
            @RequestParam(required = false) Integer taskType,
            @RequestParam(required = false) String riskLevel) {
        Result<Void> auth = checkApproverAuth(principal, authentication);
        if (auth != null) return Result.error(auth.getCode(), auth.getMessage());
        return Result.ok(approverPlanService.pagePendingPlans(pageNum, pageSize, planNo, taskType, riskLevel));
    }

    // 查询飞行计划详情（供审批人查看）
    @Operation(summary = "查看飞行计划详情", description = "供审批人查看任意飞行计划的详细信息")
    @GetMapping("/plan/{planId}")
    public Result<FlightPlanDetailVO> planDetail(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @PathVariable Long planId) {
        Result<Void> auth = checkApproverAuth(principal, authentication);
        if (auth != null) return Result.error(auth.getCode(), auth.getMessage());
        FlightPlanDetailVO detail = approverPlanService.getPlanDetail(planId);
        if (detail == null) return Result.error(404, "计划不存在");
        return Result.ok(detail);
    }

    // 审批通过飞行计划
    @Operation(summary = "审批通过飞行计划", description = "审批人通过飞行计划审批")
    @OperationLogRecord(operation = "PLAN_APPROVE", logArgs = true)
    @PostMapping("/plan/{planId}/approve")
    public Result<Void> approve(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @PathVariable Long planId,
            @Valid @RequestBody ApprovalRequest request) {
        Long userId = resolveApproverUserId(principal, authentication);
        if (userId == null) return Result.error(401, "未认证");
        try {
            approverPlanService.approvePlan(planId, userId, request.getOpinion());
            return Result.ok();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 驳回飞行计划
    @Operation(summary = "驳回飞行计划", description = "审批人驳回飞行计划")
    @OperationLogRecord(operation = "PLAN_REJECT", logArgs = true)
    @PostMapping("/plan/{planId}/reject")
    public Result<Void> reject(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @PathVariable Long planId,
            @Valid @RequestBody ApprovalRequest request) {
        Long userId = resolveApproverUserId(principal, authentication);
        if (userId == null) return Result.error(401, "未认证");
        try {
            approverPlanService.rejectPlan(planId, userId, request.getOpinion());
            return Result.ok();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 退回飞行计划
    @Operation(summary = "退回飞行计划", description = "审批人退回飞行计划，退回后操作员可补充后重新提交")
    @OperationLogRecord(operation = "PLAN_RETURN", logArgs = true)
    @PostMapping("/plan/{planId}/return")
    public Result<Void> returnPlan(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @PathVariable Long planId,
            @Valid @RequestBody ApprovalRequest request) {
        Long userId = resolveApproverUserId(principal, authentication);
        if (userId == null) return Result.error(401, "未认证");
        try {
            approverPlanService.returnPlan(planId, userId, request.getOpinion());
            return Result.ok();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 分页查询审批记录
    @Operation(summary = "分页查询审批记录", description = "支持按关键字和审批结果筛选")
    @GetMapping("/audit/page")
    public Result<PageResult<AuditRecordVO>> auditRecords(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String result) {
        Long userId = resolveApproverUserId(principal, authentication);
        if (userId == null) return Result.error(401, "未认证");
        return Result.ok(approverPlanService.pageAuditRecords(userId, pageNum, pageSize, search, result));
    }

    // 分页查询流程跟踪计划列表
    @Operation(summary = "分页查询流程跟踪计划列表", description = "支持按关键字和状态筛选")
    @GetMapping("/tracking/page")
    public Result<PageResult<TrackingPlanVO>> trackingPlans(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer status) {
        Result<Void> auth = checkApproverAuth(principal, authentication);
        if (auth != null) return Result.error(auth.getCode(), auth.getMessage());
        return Result.ok(approverPlanService.pageTrackingPlans(pageNum, pageSize, search, status));
    }

    // 查询某个计划的审批流程时间线
    @Operation(summary = "查询审批流程时间线", description = "根据计划ID获取该计划的审批流程事件列表")
    @GetMapping("/plan/{planId}/timeline")
    public Result<List<TimelineEventVO>> timeline(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication,
            @PathVariable Long planId) {
        Result<Void> auth = checkApproverAuth(principal, authentication);
        if (auth != null) return Result.error(auth.getCode(), auth.getMessage());
        return Result.ok(approverPlanService.getPlanTimeline(planId));
    }

    // 查询审批人个人统计
    @Operation(summary = "查询审批人个人统计", description = "返回待审批数、已处理数、通过率等统计数据")
    @GetMapping("/profile/stats")
    public Result<ApproverProfileVO> profileStats(
            @org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
            Authentication authentication) {
        Long userId = resolveApproverUserId(principal, authentication);
        if (userId == null) return Result.error(401, "未认证");
        return Result.ok(approverPlanService.getProfileStats(userId));
    }

    // 校验当前用户是否为审批人员，验证失败返回错误 Result，成功返回 null
    private Result<Void> checkApproverAuth(Object principal, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }
        Long userId = null;
        String actualRole = null;
        if (principal instanceof AuthenticatedUser) {
            userId = ((AuthenticatedUser) principal).getUserId();
            actualRole = ((AuthenticatedUser) principal).getRole();
        } else if (principal instanceof String) {
            var user = userMapper.findByUsername((String) principal);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");
        if (actualRole == null) {
            actualRole = userMapper.findRoleCodeByUserId(userId);
        }
        if (actualRole == null || !actualRole.equalsIgnoreCase("APPROVER")) {
            return Result.error(403, "角色不匹配");
        }
        return null;
    }

    // 解析出审批人 userId，验证失败返回 null
    private Long resolveApproverUserId(Object principal, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Long userId = null;
        String actualRole = null;
        if (principal instanceof AuthenticatedUser) {
            userId = ((AuthenticatedUser) principal).getUserId();
            actualRole = ((AuthenticatedUser) principal).getRole();
        } else if (principal instanceof String) {
            var user = userMapper.findByUsername((String) principal);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return null;
        if (actualRole == null) {
            actualRole = userMapper.findRoleCodeByUserId(userId);
        }
        if (actualRole == null || !actualRole.equalsIgnoreCase("APPROVER")) {
            return null;
        }
        return userId;
    }
}

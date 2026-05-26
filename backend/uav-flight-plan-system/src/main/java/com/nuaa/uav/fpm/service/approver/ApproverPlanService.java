package com.nuaa.uav.fpm.service.approver;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.entity.ApprovalFlowEvent;
import com.nuaa.uav.fpm.entity.PlanAuditRecord;
import com.nuaa.uav.fpm.mapper.ApprovalFlowEventMapper;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.mapper.PlanAuditRecordMapper;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.vo.approver.ApproverProfileVO;
import com.nuaa.uav.fpm.vo.approver.AuditRecordVO;
import com.nuaa.uav.fpm.vo.approver.PendingPlanVO;
import com.nuaa.uav.fpm.vo.approver.TimelineEventVO;
import com.nuaa.uav.fpm.vo.approver.TrackingPlanVO;
import com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO;

@Service
public class ApproverPlanService {

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    @Autowired
    private PlanAuditRecordMapper planAuditRecordMapper;

    @Autowired
    private ApprovalFlowEventMapper approvalFlowEventMapper;

    @Autowired
    private UserMapper userMapper;

    // 分页查询待审批计划
    public PageResult<PendingPlanVO> pagePendingPlans(Integer pageNum, Integer pageSize,
                                                      String planNo, Integer taskType, String riskLevel) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);

        Double minHeight = null;
        Double maxHeight = null;
        if (riskLevel != null) {
            switch (riskLevel) {
                case "高风险" -> minHeight = 150.0;
                case "中风险" -> { minHeight = 100.0; maxHeight = 150.0; }
                case "低风险" -> maxHeight = 100.0;
            }
        }

        long total = flightPlanMapper.countPendingPlansForApprover(planNo, taskType, minHeight, maxHeight);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<PendingPlanVO> records = total == 0
                ? Collections.emptyList()
                : flightPlanMapper.findPendingPlansForApprover(planNo, taskType, minHeight, maxHeight, offset, safePageSize);

        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    // 查询飞行计划详情（不限操作人）
    public FlightPlanDetailVO getPlanDetail(Long planId) {
        return flightPlanMapper.findPlanDetailByPlanIdOnly(planId);
    }

    // 审批通过计划
    @Transactional
    public void approvePlan(Long planId, Long auditorId, String opinion) {
        FlightPlanDetailVO plan = flightPlanMapper.findPlanDetailByPlanIdOnly(planId);
        if (plan == null) {
            throw new RuntimeException("计划不存在");
        }
        if (plan.getStatus() != 1) {
            throw new RuntimeException("该计划不在待审批状态");
        }

        // 写入审批记录
        PlanAuditRecord record = new PlanAuditRecord();
        record.setPlanId(planId);
        record.setAuditorId(auditorId);
        record.setAction(0);
        record.setOpinion(opinion);
        planAuditRecordMapper.insert(record);

        // 写入流程事件
        String auditorName = userMapper.findById(auditorId).getRealName();
        ApprovalFlowEvent event = new ApprovalFlowEvent();
        event.setPlanId(planId);
        event.setStepCode("APPROVE");
        event.setStepName("审批员审核");
        event.setAction("审核");
        event.setResult("通过");
        event.setActorId(auditorId);
        event.setActorName(auditorName);
        event.setRemark(opinion);
        event.setSortOrder(getNextSortOrder(planId));
        approvalFlowEventMapper.insert(event);

        // 更新计划状态为2（已通过）
        flightPlanMapper.updatePlanStatus(planId, 2);
    }

    // 驳回计划
    @Transactional
    public void rejectPlan(Long planId, Long auditorId, String opinion) {
        FlightPlanDetailVO plan = flightPlanMapper.findPlanDetailByPlanIdOnly(planId);
        if (plan == null) {
            throw new RuntimeException("计划不存在");
        }
        if (plan.getStatus() != 1) {
            throw new RuntimeException("该计划不在待审批状态");
        }

        PlanAuditRecord record = new PlanAuditRecord();
        record.setPlanId(planId);
        record.setAuditorId(auditorId);
        record.setAction(1);
        record.setOpinion(opinion);
        planAuditRecordMapper.insert(record);

        String auditorName = userMapper.findById(auditorId).getRealName();
        ApprovalFlowEvent event = new ApprovalFlowEvent();
        event.setPlanId(planId);
        event.setStepCode("REJECT");
        event.setStepName("审批员审核");
        event.setAction("驳回");
        event.setResult("驳回");
        event.setActorId(auditorId);
        event.setActorName(auditorName);
        event.setRemark(opinion);
        event.setSortOrder(getNextSortOrder(planId));
        approvalFlowEventMapper.insert(event);

        // 更新计划状态为3（已驳回）
        flightPlanMapper.updatePlanStatus(planId, 3);
    }

    // 退回计划
    @Transactional
    public void returnPlan(Long planId, Long auditorId, String opinion) {
        FlightPlanDetailVO plan = flightPlanMapper.findPlanDetailByPlanIdOnly(planId);
        if (plan == null) {
            throw new RuntimeException("计划不存在");
        }
        if (plan.getStatus() != 1) {
            throw new RuntimeException("该计划不在待审批状态");
        }

        PlanAuditRecord record = new PlanAuditRecord();
        record.setPlanId(planId);
        record.setAuditorId(auditorId);
        record.setAction(2);
        record.setOpinion(opinion);
        planAuditRecordMapper.insert(record);

        String auditorName = userMapper.findById(auditorId).getRealName();
        ApprovalFlowEvent event = new ApprovalFlowEvent();
        event.setPlanId(planId);
        event.setStepCode("RETURN");
        event.setStepName("审批员审核");
        event.setAction("退回");
        event.setResult("退回");
        event.setActorId(auditorId);
        event.setActorName(auditorName);
        event.setRemark(opinion);
        event.setSortOrder(getNextSortOrder(planId));
        approvalFlowEventMapper.insert(event);

        // 更新计划状态为4（退回补充），与驳回(3)区分，操作人可补充后重新提交
        flightPlanMapper.updatePlanStatus(planId, 4);
    }

    // 分页查询审批记录
    public PageResult<AuditRecordVO> pageAuditRecords(Long auditorId, Integer pageNum, Integer pageSize,
                                                       String search, String result) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);

        Integer action = null;
        if (result != null) {
            action = switch (result) {
                case "已通过" -> 0;
                case "已驳回" -> 1;
                case "已退回" -> 2;
                default -> null;
            };
        }

        long total = planAuditRecordMapper.countByAuditorIdWithFilters(auditorId, search, action);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<AuditRecordVO> records = total == 0
                ? Collections.emptyList()
                : planAuditRecordMapper.findByAuditorId(auditorId, search, action, offset, safePageSize);

        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    // 分页查询流程跟踪计划列表
    public PageResult<TrackingPlanVO> pageTrackingPlans(Integer pageNum, Integer pageSize,
                                                         String search, Integer status) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);

        long total = flightPlanMapper.countAllPlansForTracking(search, status);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<TrackingPlanVO> records = total == 0
                ? Collections.emptyList()
                : flightPlanMapper.findAllPlansForTracking(search, status, offset, safePageSize);

        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    // 查询某个计划的审批流程时间线
    public List<TimelineEventVO> getPlanTimeline(Long planId) {
        return approvalFlowEventMapper.findByPlanId(planId);
    }

    // 获取审批人个人统计
    public ApproverProfileVO getProfileStats(Long userId) {
        long pending = flightPlanMapper.countPendingPlans();
        long myAuditCount = flightPlanMapper.countAuditByAuditorId(userId);
        long myApproved = flightPlanMapper.countApprovedByAuditorId(userId);

        ApproverProfileVO vo = new ApproverProfileVO();
        vo.setPending((int) pending);
        vo.setCompleted((int) myAuditCount);
        if (myAuditCount > 0) {
            vo.setPassRate((int) (myApproved * 100 / myAuditCount));
        } else {
            vo.setPassRate(100);
        }
        vo.setOnlineStatus("正常");
        return vo;
    }

    // 获取下一个 sortOrder
    private int getNextSortOrder(Long planId) {
        List<TimelineEventVO> existing = approvalFlowEventMapper.findByPlanId(planId);
        return existing.size() + 1;
    }
}

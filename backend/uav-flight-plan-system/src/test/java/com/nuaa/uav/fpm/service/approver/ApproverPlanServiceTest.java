package com.nuaa.uav.fpm.service.approver;

import com.nuaa.uav.fpm.entity.PlanAuditRecord;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.ApprovalFlowEventMapper;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.mapper.PlanAuditRecordMapper;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.vo.approver.PendingPlanVO;
import com.nuaa.uav.fpm.vo.approver.TimelineEventVO;
import com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApproverPlanServiceTest {

    @Mock
    private FlightPlanMapper flightPlanMapper;

    @Mock
    private PlanAuditRecordMapper planAuditRecordMapper;

    @Mock
    private ApprovalFlowEventMapper approvalFlowEventMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ApproverPlanService approverPlanService;

    // 审批通过-计划处于待审批状态时，应更新状态并写入审批记录和流程事件
    @Test
    void approvePlan_shouldSucceedWhenPlanIsPending() {
        FlightPlanDetailVO detail = new FlightPlanDetailVO();
        detail.setPlanId(1L);
        detail.setStatus(1);
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(1L)).thenReturn(detail);
        when(flightPlanMapper.updatePlanStatus(1L, 2)).thenReturn(1);
        User user = new User();
        user.setRealName("审批人");
        when(userMapper.findById(100L)).thenReturn(user);
        when(approvalFlowEventMapper.findByPlanId(1L)).thenReturn(List.of());

        approverPlanService.approvePlan(1L, 100L, "同意执行");

        verify(flightPlanMapper).updatePlanStatus(1L, 2);
        ArgumentCaptor<PlanAuditRecord> auditCaptor = ArgumentCaptor.forClass(PlanAuditRecord.class);
        verify(planAuditRecordMapper).insert(auditCaptor.capture());
        assertEquals(0, auditCaptor.getValue().getAction());
        assertEquals("同意执行", auditCaptor.getValue().getOpinion());
        verify(approvalFlowEventMapper).insert(argThat(event ->
                "APPROVE".equals(event.getStepCode()) && "通过".equals(event.getResult())));
    }

    // 审批通过-计划不存在时，应抛出异常
    @Test
    void approvePlan_shouldThrowWhenPlanNotFound() {
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(999L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> approverPlanService.approvePlan(999L, 100L, "同意"));
        assertEquals("计划不存在", ex.getMessage());
        verify(flightPlanMapper, never()).updatePlanStatus(anyLong(), anyInt());
    }

    // 审批通过-计划非待审批状态时，应抛出异常
    @Test
    void approvePlan_shouldThrowWhenPlanNotPending() {
        FlightPlanDetailVO detail = new FlightPlanDetailVO();
        detail.setPlanId(1L);
        detail.setStatus(2);
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(1L)).thenReturn(detail);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> approverPlanService.approvePlan(1L, 100L, "同意"));
        assertEquals("该计划不在待审批状态", ex.getMessage());
        verify(flightPlanMapper, never()).updatePlanStatus(anyLong(), anyInt());
    }

    // 驳回计划-计划处于待审批状态时，应更新状态为已驳回
    @Test
    void rejectPlan_shouldSucceedWhenPlanIsPending() {
        FlightPlanDetailVO detail = new FlightPlanDetailVO();
        detail.setPlanId(1L);
        detail.setStatus(1);
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(1L)).thenReturn(detail);
        when(flightPlanMapper.updatePlanStatus(1L, 3)).thenReturn(1);
        User user = new User();
        user.setRealName("审批人");
        when(userMapper.findById(100L)).thenReturn(user);
        when(approvalFlowEventMapper.findByPlanId(1L)).thenReturn(List.of());

        approverPlanService.rejectPlan(1L, 100L, "高度超标");

        verify(flightPlanMapper).updatePlanStatus(1L, 3);
        ArgumentCaptor<PlanAuditRecord> auditCaptor = ArgumentCaptor.forClass(PlanAuditRecord.class);
        verify(planAuditRecordMapper).insert(auditCaptor.capture());
        assertEquals(1, auditCaptor.getValue().getAction());
        assertEquals("高度超标", auditCaptor.getValue().getOpinion());
        verify(approvalFlowEventMapper).insert(argThat(event ->
                "REJECT".equals(event.getStepCode()) && "驳回".equals(event.getResult())));
    }

    // 驳回计划-计划不存在时，应抛出异常
    @Test
    void rejectPlan_shouldThrowWhenPlanNotFound() {
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(999L)).thenReturn(null);

        assertThrows(RuntimeException.class,
                () -> approverPlanService.rejectPlan(999L, 100L, "驳回"));
    }

    // 退回计划-应写入 type=2 的审批记录并更新计划状态
    @Test
    void returnPlan_shouldSucceedWhenPlanIsPending() {
        FlightPlanDetailVO detail = new FlightPlanDetailVO();
        detail.setPlanId(1L);
        detail.setStatus(1);
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(1L)).thenReturn(detail);
        when(flightPlanMapper.updatePlanStatus(1L, 3)).thenReturn(1);
        User user = new User();
        user.setRealName("审批人");
        when(userMapper.findById(100L)).thenReturn(user);
        when(approvalFlowEventMapper.findByPlanId(1L)).thenReturn(List.of());

        approverPlanService.returnPlan(1L, 100L, "请补充材料");

        ArgumentCaptor<PlanAuditRecord> auditCaptor = ArgumentCaptor.forClass(PlanAuditRecord.class);
        verify(planAuditRecordMapper).insert(auditCaptor.capture());
        assertEquals(2, auditCaptor.getValue().getAction());
        assertEquals("请补充材料", auditCaptor.getValue().getOpinion());
    }

    // 分页查询待审批计划-空列表时，应返回空分页结果
    @Test
    void pagePendingPlans_shouldReturnEmptyWhenNoData() {
        when(flightPlanMapper.countPendingPlansForApprover(null, null, null, null)).thenReturn(0L);

        var result = approverPlanService.pagePendingPlans(1, 10, null, null, null);

        assertEquals(0L, result.getTotal());
        assertTrue(result.getRecords().isEmpty());
    }

    // 分页查询待审批计划-带风险等级筛选高风险(高度>150)
    @Test
    void pagePendingPlans_shouldFilterByHighRisk() {
        when(flightPlanMapper.countPendingPlansForApprover(null, null, 150.0, null)).thenReturn(2L);
        when(flightPlanMapper.findPendingPlansForApprover(null, null, 150.0, null, 0L, 10))
                .thenReturn(List.of(new PendingPlanVO(), new PendingPlanVO()));

        var result = approverPlanService.pagePendingPlans(1, 10, null, null, "高风险");

        assertEquals(2L, result.getTotal());
        assertEquals(2, result.getRecords().size());
    }

    // 查询计划详情-计划不存在时返回 null
    @Test
    void getPlanDetail_shouldReturnNullWhenNotFound() {
        when(flightPlanMapper.findPlanDetailByPlanIdOnly(999L)).thenReturn(null);

        FlightPlanDetailVO result = approverPlanService.getPlanDetail(999L);

        assertNull(result);
    }

    // 查询计划时间线-应按排序值返回事件列表
    @Test
    void getPlanTimeline_shouldReturnOrderedEvents() {
        TimelineEventVO event1 = new TimelineEventVO();
        event1.setTitle("提交计划");
        TimelineEventVO event2 = new TimelineEventVO();
        event2.setTitle("审批通过");
        when(approvalFlowEventMapper.findByPlanId(1L)).thenReturn(List.of(event1, event2));

        List<TimelineEventVO> result = approverPlanService.getPlanTimeline(1L);

        assertEquals(2, result.size());
        assertEquals("提交计划", result.get(0).getTitle());
        assertEquals("审批通过", result.get(1).getTitle());
    }

    // 个人统计-应计算通过率
    @Test
    void getProfileStats_shouldCalculatePassRate() {
        when(flightPlanMapper.countPendingPlans()).thenReturn(5L);
        when(flightPlanMapper.countAuditByAuditorId(100L)).thenReturn(10L);
        when(flightPlanMapper.countApprovedByAuditorId(100L)).thenReturn(8L);

        var stats = approverPlanService.getProfileStats(100L);

        assertEquals(5, stats.getPending());
        assertEquals(10, stats.getCompleted());
        assertEquals(80, stats.getPassRate());
    }

    // 个人统计-无审批记录时通过率应为100%
    @Test
    void getProfileStats_shouldReturn100WhenNoAudits() {
        when(flightPlanMapper.countPendingPlans()).thenReturn(0L);
        when(flightPlanMapper.countAuditByAuditorId(100L)).thenReturn(0L);
        when(flightPlanMapper.countApprovedByAuditorId(100L)).thenReturn(0L);

        var stats = approverPlanService.getProfileStats(100L);

        assertEquals(100, stats.getPassRate());
    }
}

package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.CreateFlightPlanRequest;
import com.nuaa.uav.fpm.dto.ValidateAirspaceResponse;
import com.nuaa.uav.fpm.entity.ApprovalFlowEvent;
import com.nuaa.uav.fpm.entity.FlightPlan;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.exception.PlanCreationException;
import com.nuaa.uav.fpm.mapper.ApprovalFlowEventMapper;
import com.nuaa.uav.fpm.mapper.FlightPlanInsertMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
public class FlightPlanService {

    @Autowired
    private FlightPlanInsertMapper flightPlanInsertMapper;

    @Autowired
    private PilotMapper pilotMapper;

    @Autowired
    private NoFlyZoneService noFlyZoneService;

    @Autowired
    private UavService uavService;

    @Autowired
    private ApprovalFlowEventMapper approvalFlowEventMapper;

    public Long createPlan(Long submitterId, CreateFlightPlanRequest req) {
        // 校验 status
        Integer status = req.getStatus();
        if (status == null) status = 1;
        if (!(status == 0 || status == 1)) {
            throw new RuntimeException("不支持的任务状态，只允许 0(草稿) 或 1(待审批)");
        }
        // 校验提交时间必须在飞行计划开始时间之前（仅正式提交时校验，草稿不校验）
        if (status == 1 && req.getStartTime() != null && LocalDateTime.now().isAfter(req.getStartTime())) {
            throw new RuntimeException("提交时间必须在飞行计划开始时间之前，请调整开始时间");
        }
        // 直接根据提交人信息查 pilot，前端不再传 pilotId
        Pilot p = pilotMapper.findByUserId(submitterId);
        if (p == null) {
            throw new RuntimeException("未找到驾驶员信息，请先创建 pilot 档案");
        }
        Long pilotId = p.getPilotId();

        String flightAreaWkt = req.getFlightArea();
        ValidateAirspaceResponse airspaceResponse = null;
        boolean validationPassed = false;
        String rejectReason = null;

        // 验证提交人是否已绑定该无人机（如果请求中指定了 uavId）
        if (req.getUavId() != null) {
            boolean bound = uavService.isUavBoundToUser(submitterId, req.getUavId());
            if (!bound) {
            throw new PlanCreationException(
                422,
                "当前用户未绑定指定无人机，无法为该无人机创建飞行计划",
                java.util.Map.of(
                    "reason", "UAV_NOT_BOUND",
                    "uavId", req.getUavId(),
                    "submitterId", submitterId
                )
            );
            }
        }

        if (flightAreaWkt == null || flightAreaWkt.isBlank()) {
            rejectReason = normalizeRejectReason("飞行区域不能为空");
        } else {
            try {
                airspaceResponse = noFlyZoneService.validateAirspace(flightAreaWkt, req.getFlightHeight());
                validationPassed = airspaceResponse != null && airspaceResponse.isAllowed();
                if (!validationPassed) {
                    rejectReason = normalizeRejectReason(buildAirspaceRejectReason(airspaceResponse));
                }
            } catch (RuntimeException ex) {
                rejectReason = normalizeRejectReason(ex.getMessage());
            }
        }

        Integer finalStatus = validationPassed ? status : 3;

        FlightPlan plan = new FlightPlan();
        String planNo = generatePlanNo();
        plan.setPlanNo(planNo);
        plan.setPlanName(req.getPlanName());
        plan.setTaskType(req.getTaskType());
        plan.setFlightHeight(req.getFlightHeight());
        plan.setStartTime(req.getStartTime());
        plan.setEndTime(req.getEndTime());
        plan.setUavId(req.getUavId());
        plan.setTaskRemark(req.getTaskRemark());
        plan.setPilotId(pilotId);
        plan.setStatus(finalStatus);
        plan.setAirspaceCheckResult(validationPassed ? 0 : 1);
        plan.setAirspaceRejectReason(rejectReason);
        plan.setCreateTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());
        plan.setVersion(0);

        int rows = flightPlanInsertMapper.insert(plan, validationPassed || (airspaceResponse != null) ? flightAreaWkt : null);
        if (rows <= 0) throw new RuntimeException("插入飞行计划失败");

        // 写入空域校验流程事件
        ApprovalFlowEvent airspaceEvent = new ApprovalFlowEvent();
        airspaceEvent.setPlanId(plan.getPlanId());
        airspaceEvent.setStepCode("AIRSPACE_CHECK");
        airspaceEvent.setStepName("空域校验");
        airspaceEvent.setAction("系统审核");
        airspaceEvent.setResult(validationPassed ? "通过" : "驳回");
        airspaceEvent.setActorName("系统");
        airspaceEvent.setRiskReason(rejectReason != null ? rejectReason : "空域校验通过");
        airspaceEvent.setRemark(validationPassed ? "空域校验通过，无冲突" : ("空域校验不通过：" + rejectReason));
        airspaceEvent.setSortOrder(1);
        approvalFlowEventMapper.insert(airspaceEvent);

        // 更新 pilot 统计：累计计划+1，空域校验+1；校验通过且待审批时，再加待审批数
        if (validationPassed) {
            if (status == 1) {
                pilotMapper.incrementCounts(pilotId, 1, 1, 0, 1);
            } else {
                pilotMapper.incrementCounts(pilotId, 1, 0, 0, 1);
            }
        } else {
            pilotMapper.incrementCounts(pilotId, 1, 0, 0, 1);
        }

        if (!validationPassed) {
            throw new RuntimeException("空域校验不通过，飞行计划已驳回：" + rejectReason);
        }

        return plan.getPlanId();
    }

    private String buildAirspaceRejectReason(ValidateAirspaceResponse response) {
        if (response == null || response.getConflicts() == null || response.getConflicts().isEmpty()) {
            return "空域校验不通过";
        }

        String conflictSummary = response.getConflicts().stream()
                .map(zone -> zone.getZoneName() == null || zone.getZoneName().isBlank() ? "未知禁飞区" : zone.getZoneName())
                .distinct()
                .limit(3)
                .collect(Collectors.joining("、"));
        return conflictSummary.isBlank() ? "空域校验不通过" : "与禁飞区冲突：" + conflictSummary;
    }

    private String normalizeRejectReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "空域校验不通过";
        }
        return reason.length() <= 128 ? reason : reason.substring(0, 128);
    }

    private String generatePlanNo() {
        String prefix = "FP-" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = String.valueOf(System.currentTimeMillis() % 100000);
        return prefix + "-" + suffix;
    }
}

package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.CreateFlightPlanRequest;
import com.nuaa.uav.fpm.entity.FlightPlan;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.mapper.FlightPlanInsertMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FlightPlanService {

    @Autowired
    private FlightPlanInsertMapper flightPlanInsertMapper;

    @Autowired
    private PilotMapper pilotMapper;

    public Long createPlan(Long submitterId, CreateFlightPlanRequest req) {
        // 校验 status
        Integer status = req.getStatus();
        if (status == null) status = 1;
        if (!(status == 0 || status == 1)) {
            throw new RuntimeException("不支持的任务状态，只允许 0(草稿) 或 1(待审批)");
        }
        // 直接根据提交人信息查 pilot，前端不再传 pilotId
        Pilot p = pilotMapper.findByUserId(submitterId);
        if (p == null) {
            throw new RuntimeException("未找到驾驶员信息，请先创建 pilot 档案");
        }
        Long pilotId = p.getPilotId();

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
        plan.setStatus(status);
        plan.setCreateTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());
        plan.setVersion(0);

        int rows = flightPlanInsertMapper.insert(plan, req.getFlightArea());
        if (rows <= 0) throw new RuntimeException("插入飞行计划失败");

        // 更新 pilot 统计：累计计划+1，待审批+1
        if(status == 1) {
            pilotMapper.incrementCounts(pilotId, 1, 1, 0, 0);
        } else {
            pilotMapper.incrementCounts(pilotId, 1, 0, 0, 0);
        }


        return plan.getPlanId();
    }

    private String generatePlanNo() {
        String prefix = "FP-" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = String.valueOf(System.currentTimeMillis() % 100000);
        return prefix + "-" + suffix;
    }
}

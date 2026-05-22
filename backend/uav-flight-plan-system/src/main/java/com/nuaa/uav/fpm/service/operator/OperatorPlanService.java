package com.nuaa.uav.fpm.service.operator;

import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.operator.MyPlanItem;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class OperatorPlanService {

    @Autowired
    private PilotMapper pilotMapper;

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    public PageResult<MyPlanItem> pageMyPlans(Long userId, Integer pageNum, Integer pageSize, String planNo, String planName, Integer status, Long uavId) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        log.info("分页查询我的计划 - userId: {}, pageNum: {}, pageSize: {}, planNo: {}, planName: {}, status: {}, uavId: {}", userId, safePageNum, safePageSize, planNo, planName, status, uavId);
        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            log.warn("没找到飞行员，pilot is null");
            return new PageResult<>(0L, safePageNum, safePageSize, Collections.emptyList());
        }
        log.info("找到飞行员了，pilotId: {}", pilot.getPilotId());
        String safePlanNo = planNo == null ? null : planNo.trim();
        String safePlanName = planName == null ? null : planName.trim();
        Long safeUavId = uavId;
        boolean noFilters = (safePlanNo == null || safePlanNo.isEmpty()) && (safePlanName == null || safePlanName.isEmpty()) && status == null && safeUavId == null;
        long total = noFilters
                ? flightPlanMapper.countMyPlansByPilotId(pilot.getPilotId())
                : flightPlanMapper.countMyPlansByPilotIdWithFilters(pilot.getPilotId(), safePlanNo, safePlanName, status, safeUavId);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<MyPlanItem> records = total == 0
                ? Collections.emptyList()
                : (noFilters
                    ? flightPlanMapper.findMyPlansByPilotId(pilot.getPilotId(), offset, safePageSize)
                    : flightPlanMapper.findMyPlansByPilotIdWithFilters(pilot.getPilotId(), safePlanNo, safePlanName, status, safeUavId, offset, safePageSize));
        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    public PageResult<MyPlanItem> pageMyDraftPlans(Long userId, Integer pageNum, Integer pageSize, String planNo, String planName, Integer status, Long uavId) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        log.info("分页查询草稿箱 - userId: {}, pageNum: {}, pageSize: {}, planNo: {}, planName: {}, status: {}, uavId: {}", userId, safePageNum, safePageSize, planNo, planName, status, uavId);
        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            log.warn("没找到飞行员，pilot is null");
            return new PageResult<>(0L, safePageNum, safePageSize, Collections.emptyList());
        }
        String safePlanNo = planNo == null ? null : planNo.trim();
        String safePlanName = planName == null ? null : planName.trim();
        Long safeUavId = uavId;
        boolean noFilters = (safePlanNo == null || safePlanNo.isEmpty()) && (safePlanName == null || safePlanName.isEmpty()) && status == null && safeUavId == null;
        long total = noFilters
                ? flightPlanMapper.countMyDraftPlansByPilotId(pilot.getPilotId())
                : flightPlanMapper.countMyDraftPlansByPilotIdWithFilters(pilot.getPilotId(), safePlanNo, safePlanName, status, safeUavId);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<MyPlanItem> records = total == 0
                ? Collections.emptyList()
                : (noFilters
                    ? flightPlanMapper.findMyDraftPlansByPilotId(pilot.getPilotId(), offset, safePageSize)
                    : flightPlanMapper.findMyDraftPlansByPilotIdWithFilters(pilot.getPilotId(), safePlanNo, safePlanName, status, safeUavId, offset, safePageSize));
        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    public FlightPlanDetailVO getMyPlanDetail(Long userId, Long planId) {
        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            return null;
        }
        return flightPlanMapper.findMyPlanDetailByPlanId(pilot.getPilotId(), planId);
    }

    @Transactional
    public void revertMyPlanToDraft(Long userId, Long planId) {
        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            throw new RuntimeException("未找到飞行员信息");
        }
        FlightPlanDetailVO planDetail = flightPlanMapper.findMyPlanDetailByPlanId(pilot.getPilotId(), planId);
        log.info("还原计划状态 - userId: {}, planId: {}, oldStatus: {}", pilot.getPilotId(), planId);
        if (planDetail == null) {
            throw new RuntimeException("计划不存在或无权限操作");
        }
        Integer oldStatus = planDetail.getStatus();
        int rows = flightPlanMapper.updateMyPlanStatusByPlanId(pilot.getPilotId(), planId);
        if (rows <= 0) {
            throw new RuntimeException("还原计划状态失败");
        }

        int pendingDelta = 0;
        int approvedDelta = 0;
        if (oldStatus != null) {
            if (oldStatus == 1) {
                pendingDelta = -1;
            } else if (oldStatus == 2) {
                approvedDelta = -1;
            }
        }
        if (pendingDelta != 0 || approvedDelta != 0) {
            pilotMapper.incrementCounts(pilot.getPilotId(), 0, pendingDelta, approvedDelta, 0);
        }
    }

    public void deleteMyPlan(Long userId, Long planId) {
        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            throw new RuntimeException("未找到飞行员信息");
        }
        FlightPlanDetailVO planDetail = flightPlanMapper.findMyPlanDetailByPlanId(pilot.getPilotId(), planId);
        if (planDetail == null) {
            throw new RuntimeException("计划不存在或无权限删除");
        }
        if (planDetail.getStatus() == null || planDetail.getStatus() != 0) {
            throw new RuntimeException("仅支持删除草稿状态的计划");
        }
        int rows = flightPlanMapper.deleteMyPlanByPlanId(pilot.getPilotId(), planId);
        if (rows <= 0) {
            throw new RuntimeException("删除计划失败");
        }
    }
}

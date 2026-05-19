package com.nuaa.uav.fpm.service.operator;

import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.operator.MyPlanItem;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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

    public PageResult<MyPlanItem> pageMyPlans(Long userId, Integer pageNum, Integer pageSize) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        log.info("分页查询我的计划 - userId: {}, pageNum: {}, pageSize: {}", userId, safePageNum, safePageSize);
        Pilot pilot = pilotMapper.findByUserId(userId);
        if (pilot == null) {
            log.warn("没找到飞行员，pilot is null");
            return new PageResult<>(0L, safePageNum, safePageSize, Collections.emptyList());
        }
        log.info("找到飞行员了，pilotId: {}", pilot.getPilotId());
        long total = flightPlanMapper.countMyPlansByPilotId(pilot.getPilotId());
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<MyPlanItem> records = total == 0
                ? Collections.emptyList()
                : flightPlanMapper.findMyPlansByPilotId(pilot.getPilotId(), offset, safePageSize);
        return new PageResult<>(total, safePageNum, safePageSize, records);
    }
}

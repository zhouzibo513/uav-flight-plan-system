package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.ApprovalFlowEvent;
import com.nuaa.uav.fpm.vo.approver.TimelineEventVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ApprovalFlowEventMapper {

    // 插入流程事件
    int insert(ApprovalFlowEvent event);

    // 查询某个计划的所有流程事件，按排序值升序
    List<TimelineEventVO> findByPlanId(@Param("planId") Long planId);
}

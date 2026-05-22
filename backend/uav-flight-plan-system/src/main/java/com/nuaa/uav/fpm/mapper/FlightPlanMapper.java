package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.dto.dashboard.OperatorDashboard;
import com.nuaa.uav.fpm.dto.operator.MyPlanItem;
import com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FlightPlanMapper {
    List<OperatorDashboard.RecentPlan> findRecentByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    long countMyPlansByPilotId(@Param("pilotId") Long pilotId);

    long countMyDraftPlansByPilotId(@Param("pilotId") Long pilotId);

    List<MyPlanItem> findMyPlansByPilotId(@Param("pilotId") Long pilotId,
                                          @Param("offset") long offset,
                                          @Param("pageSize") int pageSize);

    List<MyPlanItem> findMyDraftPlansByPilotId(@Param("pilotId") Long pilotId,
                                               @Param("offset") long offset,
                                               @Param("pageSize") int pageSize);

    FlightPlanDetailVO findMyPlanDetailByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);

    int deleteMyPlanByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);

    int updateMyPlanStatusByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);
}

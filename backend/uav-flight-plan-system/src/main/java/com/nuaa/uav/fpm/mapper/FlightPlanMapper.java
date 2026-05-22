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

    long countMyDraftPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                               @Param("planNo") String planNo,
                                               @Param("planName") String planName,
                                               @Param("status") Integer status,
                                               @Param("uavId") Long uavId);

    long countMyPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                          @Param("planNo") String planNo,
                                          @Param("planName") String planName,
                                          @Param("status") Integer status,
                                          @Param("uavId") Long uavId);

    List<MyPlanItem> findMyPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                                    @Param("planNo") String planNo,
                                                    @Param("planName") String planName,
                                                    @Param("status") Integer status,
                                                    @Param("uavId") Long uavId,
                                                    @Param("offset") long offset,
                                                    @Param("pageSize") int pageSize);

    List<MyPlanItem> findMyPlansByPilotId(@Param("pilotId") Long pilotId,
                                          @Param("offset") long offset,
                                          @Param("pageSize") int pageSize);

    List<MyPlanItem> findMyDraftPlansByPilotId(@Param("pilotId") Long pilotId,
                                               @Param("offset") long offset,
                                               @Param("pageSize") int pageSize);

    List<MyPlanItem> findMyDraftPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                                          @Param("planNo") String planNo,
                                                          @Param("planName") String planName,
                                                          @Param("status") Integer status,
                                                          @Param("uavId") Long uavId,
                                                          @Param("offset") long offset,
                                                          @Param("pageSize") int pageSize);

    FlightPlanDetailVO findMyPlanDetailByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);

    int deleteMyPlanByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);

    int updateMyPlanStatusByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);
}

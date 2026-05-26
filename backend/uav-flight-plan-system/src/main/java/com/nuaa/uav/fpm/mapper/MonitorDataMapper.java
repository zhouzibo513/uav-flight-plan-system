package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.dto.simulation.TrajectoryPointVO;
import com.nuaa.uav.fpm.entity.MonitorData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MonitorDataMapper {

    int insert(MonitorData data);

    MonitorData findLatestByPlanId(@Param("planId") Long planId);

    List<TrajectoryPointVO> findTrajectoryByPlanId(@Param("planId") Long planId);

    long countByPlanId(@Param("planId") Long planId);
}

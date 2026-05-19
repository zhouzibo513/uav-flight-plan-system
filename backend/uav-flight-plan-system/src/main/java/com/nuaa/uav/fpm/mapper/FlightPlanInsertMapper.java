package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.FlightPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FlightPlanInsertMapper {
    int insert(@Param("plan") FlightPlan plan, @Param("flightAreaWkt") String flightAreaWkt);
}

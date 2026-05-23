package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.UavPilot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UavPilotMapper {
    int insert(UavPilot uavPilot);

    int deleteById(@Param("id") Long id);

    int deleteByUavIdAndPilotId(@Param("uavId") Long uavId, @Param("pilotId") Long pilotId);

    UavPilot findById(@Param("id") Long id);

    List<UavPilot> findByUavId(@Param("uavId") Long uavId);

    List<UavPilot> findByPilotId(@Param("pilotId") Long pilotId);
}
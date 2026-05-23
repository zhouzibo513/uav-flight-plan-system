package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.Pilot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PilotMapper {
    int insert(Pilot pilot);

    Pilot findByUserId(@Param("userId") Long userId);
    
    int incrementCounts(@Param("pilotId") Long pilotId,
                        @Param("totalDelta") int totalDelta,
                        @Param("pendingDelta") int pendingDelta,
                        @Param("approvedDelta") int approvedDelta,
                        @Param("airspaceDelta") int airspaceDelta);
}
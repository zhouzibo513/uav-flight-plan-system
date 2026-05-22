package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.NoFlyZone;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoFlyZoneMapper {
    int insertNoFlyZone(NoFlyZone zone);

    int updateNoFlyZone(NoFlyZone zone);

    NoFlyZone findById(@Param("zoneId") Long zoneId);

    int deleteById(@Param("zoneId") Long zoneId);

    List<NoFlyZone> findAll();

    long countAll();

    long countAllWithFilters(@Param("zoneCode") String zoneCode,
                             @Param("zoneName") String zoneName);

    List<NoFlyZone> findPage(@Param("offset") long offset, @Param("pageSize") int pageSize);

    List<NoFlyZone> findPageWithFilters(@Param("zoneCode") String zoneCode,
                                        @Param("zoneName") String zoneName,
                                        @Param("offset") long offset,
                                        @Param("pageSize") int pageSize);

    List<NoFlyZone> findConflicts(@Param("areaWkt") String areaWkt, @Param("altitude") java.math.BigDecimal altitude);
}

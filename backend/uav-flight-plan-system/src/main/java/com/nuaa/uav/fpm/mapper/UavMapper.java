package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.Uav;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UavMapper {
    int insert(Uav uav);

    int deleteById(@Param("uavId") Long uavId);

    Uav findById(@Param("uavId") Long uavId);

    Uav findByCode(@Param("uavCode") String uavCode);

    List<Uav> findAll();

    int countAll();
}
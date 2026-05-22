package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper {
    int insert(OperationLog operationLog);
}

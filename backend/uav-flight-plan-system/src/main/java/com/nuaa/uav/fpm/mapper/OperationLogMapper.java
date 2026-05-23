package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.dto.OperationLogPageItem;
import com.nuaa.uav.fpm.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OperationLogMapper {
    int insert(OperationLog operationLog);

    long countPageLogs(@Param("operation") String operation, @Param("username") String username);

    List<OperationLogPageItem> findPageLogs(@Param("offset") int offset,
                                            @Param("pageSize") int pageSize,
                                            @Param("operation") String operation,
                                            @Param("username") String username);
}

package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.AlertRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AlertRecordMapper {

    int insert(AlertRecord record);

    int updateHandleStatus(@Param("alertId") Long alertId,
                           @Param("handleStatus") Integer handleStatus,
                           @Param("processor") String processor,
                           @Param("resolveRemark") String resolveRemark);

    AlertRecord findById(@Param("alertId") Long alertId);

    // 分页查询（支持筛选）
    List<AlertRecord> pageAlerts(@Param("offset") long offset,
                                  @Param("limit") int limit,
                                  @Param("alertType") Integer alertType,
                                  @Param("uavCode") String uavCode,
                                  @Param("handleStatus") Integer handleStatus,
                                  @Param("startTime") String startTime,
                                  @Param("endTime") String endTime);

    long countAlerts(@Param("alertType") Integer alertType,
                     @Param("uavCode") String uavCode,
                     @Param("handleStatus") Integer handleStatus,
                     @Param("startTime") String startTime,
                     @Param("endTime") String endTime);

    // 统计数据
    long countByHandleStatus(@Param("handleStatus") Integer handleStatus);

    // 检查某计划是否已有同类型未解决的告警（防止重复）
    int countUnresolvedByPlanAndType(@Param("planId") Long planId,
                                     @Param("alertType") Integer alertType);
}

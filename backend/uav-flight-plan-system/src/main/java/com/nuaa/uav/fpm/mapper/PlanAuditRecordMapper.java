package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.entity.PlanAuditRecord;
import com.nuaa.uav.fpm.vo.approver.AuditRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PlanAuditRecordMapper {

    // 插入审批记录
    int insert(PlanAuditRecord record);

    // 统计审批记录总数（当前审批人）
    long countByAuditorId(@Param("auditorId") Long auditorId);

    // 统计审批记录数（按结果筛选，当前审批人）
    long countByAuditorIdAndAction(@Param("auditorId") Long auditorId, @Param("action") Integer action);

    // 分页查询审批记录
    List<AuditRecordVO> findByAuditorId(@Param("auditorId") Long auditorId,
                                        @Param("search") String search,
                                        @Param("action") Integer action,
                                        @Param("offset") long offset,
                                        @Param("pageSize") int pageSize);

    // 统计审批记录总数（带筛选）
    long countByAuditorIdWithFilters(@Param("auditorId") Long auditorId,
                                     @Param("search") String search,
                                     @Param("action") Integer action);
}

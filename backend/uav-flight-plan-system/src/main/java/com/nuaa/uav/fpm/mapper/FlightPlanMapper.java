package com.nuaa.uav.fpm.mapper;

import com.nuaa.uav.fpm.dto.dashboard.OperatorDashboard;
import com.nuaa.uav.fpm.dto.operator.MyPlanItem;
import com.nuaa.uav.fpm.entity.FlightPlan;
import com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FlightPlanMapper {
    List<OperatorDashboard.RecentPlan> findRecentByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    long countMyPlansByPilotId(@Param("pilotId") Long pilotId);

    long countPendingPlans();

    long countPendingPlansWithFilters(@Param("planNo") String planNo,
                                      @Param("planName") String planName,
                                      @Param("uavId") Long uavId,
                                      @Param("taskType") Integer taskType);

    long countMyDraftPlansByPilotId(@Param("pilotId") Long pilotId);

    long countMyDraftPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                               @Param("planNo") String planNo,
                                               @Param("planName") String planName,
                                               @Param("status") Integer status,
                                               @Param("uavId") Long uavId);

    long countMyPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                          @Param("planNo") String planNo,
                                          @Param("planName") String planName,
                                          @Param("status") Integer status,
                                          @Param("uavId") Long uavId);

    List<MyPlanItem> findMyPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                                    @Param("planNo") String planNo,
                                                    @Param("planName") String planName,
                                                    @Param("status") Integer status,
                                                    @Param("uavId") Long uavId,
                                                    @Param("offset") long offset,
                                                    @Param("pageSize") int pageSize);

    List<MyPlanItem> findMyPlansByPilotId(@Param("pilotId") Long pilotId,
                                          @Param("offset") long offset,
                                          @Param("pageSize") int pageSize);

    List<MyPlanItem> findPendingPlans(@Param("offset") long offset,
                                      @Param("pageSize") int pageSize);

    List<MyPlanItem> findPendingPlansWithFilters(@Param("planNo") String planNo,
                                                 @Param("planName") String planName,
                                                 @Param("uavId") Long uavId,
                                                 @Param("taskType") Integer taskType,
                                                 @Param("offset") long offset,
                                                 @Param("pageSize") int pageSize);

    List<MyPlanItem> findMyDraftPlansByPilotId(@Param("pilotId") Long pilotId,
                                               @Param("offset") long offset,
                                               @Param("pageSize") int pageSize);

    List<MyPlanItem> findMyDraftPlansByPilotIdWithFilters(@Param("pilotId") Long pilotId,
                                                          @Param("planNo") String planNo,
                                                          @Param("planName") String planName,
                                                          @Param("status") Integer status,
                                                          @Param("uavId") Long uavId,
                                                          @Param("offset") long offset,
                                                          @Param("pageSize") int pageSize);

    FlightPlanDetailVO findMyPlanDetailByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);

    int deleteMyPlanByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);

    int updateMyPlanStatusByPlanId(@Param("pilotId") Long pilotId, @Param("planId") Long planId);

    // 统计所有待审批计划（按风险等级筛选）
    long countPendingPlansForApprover(@Param("planNo") String planNo,
                                      @Param("taskType") Integer taskType,
                                      @Param("minHeight") Double minHeight,
                                      @Param("maxHeight") Double maxHeight);

    // 分页查询待审批计划（带提交人、风险等级）
    List<com.nuaa.uav.fpm.vo.approver.PendingPlanVO> findPendingPlansForApprover(
            @Param("planNo") String planNo,
            @Param("taskType") Integer taskType,
            @Param("minHeight") Double minHeight,
            @Param("maxHeight") Double maxHeight,
            @Param("offset") long offset,
            @Param("pageSize") int pageSize);

    // 查询飞行计划详情（不限操作人，供审批人使用）
    com.nuaa.uav.fpm.vo.plan.FlightPlanDetailVO findPlanDetailByPlanIdOnly(@Param("planId") Long planId);

    // 统计所有计划数（供审批人流程跟踪使用）
    long countAllPlansForTracking(@Param("search") String search,
                                  @Param("status") Integer status);

    // 分页查询所有计划（供审批人流程跟踪使用）
    List<com.nuaa.uav.fpm.vo.approver.TrackingPlanVO> findAllPlansForTracking(
            @Param("search") String search,
            @Param("status") Integer status,
            @Param("offset") long offset,
            @Param("pageSize") int pageSize);

    // 统计所有计划总数
    long countAllPlans();

    // 统计风险较高（高度>150米）的待审批计划数
    long countHighRiskPendingPlans();

    // 统计当前审批人处理记录数
    long countAuditByAuditorId(@Param("auditorId") Long auditorId);

    // 统计当前审批人通过记录数
    long countApprovedByAuditorId(@Param("auditorId") Long auditorId);

    // 按计划ID更新状态（供审批人使用）
    int updatePlanStatus(@Param("planId") Long planId, @Param("status") Integer status);

    // 监控人员：查询已通过的计划（status=2）
    List<FlightPlan> findApprovedPlans();

    // 监控人员：查询监控中的计划（status=6）
    List<FlightPlan> findActivePlans();

    // 监控人员：按ID查询单个计划
    FlightPlan findById(@Param("planId") Long planId);

    // 监控人员：查询已完成的计划（status=7）
    List<FlightPlan> findCompletedPlans();

    // 监控人员：更新计划状态
    int updateStatus(@Param("planId") Long planId, @Param("status") int status);

    // 查询飞行区域 WKT（用于模拟飞行起点约束）
    String findFlightAreaWkt(@Param("planId") Long planId);
}

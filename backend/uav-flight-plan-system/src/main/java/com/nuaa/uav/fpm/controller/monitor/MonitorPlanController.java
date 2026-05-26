package com.nuaa.uav.fpm.controller.monitor;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.simulation.SimulationStatusVO;
import com.nuaa.uav.fpm.dto.simulation.TrajectoryPointVO;
import com.nuaa.uav.fpm.entity.FlightPlan;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.mapper.UavMapper;
import com.nuaa.uav.fpm.service.monitor.MonitorFlightSseService;
import com.nuaa.uav.fpm.service.simulation.FlightSimulationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 监控人员：飞行管理 + 实时监控 API
 */
@Tag(name = "监控飞行管理", description = "监控人员管理无人机起飞/降落、实时监控、轨迹回放")
@RestController
@RequestMapping("/api/monitor")
public class MonitorPlanController {

    @Autowired
    private FlightSimulationService flightSimulationService;

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    @Autowired
    private UavMapper uavMapper;

    @Autowired
    private MonitorFlightSseService sseService;

    // ==================== 飞行管理 ====================

    @Operation(summary = "获取已通过审批的飞行计划（可起飞）")
    @GetMapping("/approved-plans")
    public Result<List<Map<String, Object>>> getApprovedPlans() {
        List<FlightPlan> plans = flightPlanMapper.findApprovedPlans();
        List<Map<String, Object>> result = plans.stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("planId", p.getPlanId());
            m.put("planNo", p.getPlanNo());
            m.put("planName", p.getPlanName());
            m.put("taskType", p.getTaskType());
            m.put("taskTypeName", getTaskTypeName(p.getTaskType()));
            m.put("flightHeight", p.getFlightHeight());
            m.put("uavCode", resolveUavCode(p.getUavId()));
            m.put("startTime", p.getStartTime());
            m.put("endTime", p.getEndTime());
            m.put("createTime", p.getCreateTime());
            return m;
        }).collect(Collectors.toList());
        return Result.ok(result);
    }

    @Operation(summary = "获取正在进行中的飞行计划（监控中，可降落，含电量）")
    @GetMapping("/active-flights")
    public Result<List<Map<String, Object>>> getActiveFlights() {
        List<FlightPlan> plans = flightPlanMapper.findActivePlans();
        List<Map<String, Object>> result = plans.stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("planId", p.getPlanId());
            m.put("planNo", p.getPlanNo());
            m.put("planName", p.getPlanName());
            m.put("uavCode", resolveUavCode(p.getUavId()));
            m.put("flightHeight", p.getFlightHeight());
            m.put("status", p.getStatus());
            m.put("startTime", p.getStartTime());
            // 从模拟器获取当前电量
            try {
                SimulationStatusVO s = flightSimulationService.status(p.getPlanId());
                m.put("battery", s.getBattery());
            } catch (Exception ignored) {
                m.put("battery", null);
            }
            return m;
        }).collect(Collectors.toList());

        // 如果没有 DB 记录但有内存中的模拟器，也列出来
        if (result.isEmpty()) {
            List<Map<String, Object>> memActive = flightSimulationService.listActive();
            for (Map<String, Object> mem : memActive) {
                Long planId = (Long) mem.get("planId");
                FlightPlan fp = flightPlanMapper.findById(planId);
                if (fp != null) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("planId", fp.getPlanId());
                    m.put("planNo", fp.getPlanNo());
                    m.put("planName", fp.getPlanName());
                    m.put("uavCode", resolveUavCode(fp.getUavId()));
                    m.put("flightHeight", fp.getFlightHeight());
                    m.put("status", 6);
                    m.put("startTime", fp.getStartTime());
                    try {
                        SimulationStatusVO s = flightSimulationService.status(planId);
                        m.put("battery", s.getBattery());
                    } catch (Exception ignored) {
                        m.put("battery", null);
                    }
                    result.add(m);
                }
            }
        }

        return Result.ok(result);
    }

    @Operation(summary = "获取已完成的飞行记录（可回放）")
    @GetMapping("/completed-plans")
    public Result<List<Map<String, Object>>> getCompletedPlans() {
        List<FlightPlan> plans = flightPlanMapper.findCompletedPlans();
        List<Map<String, Object>> result = plans.stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("planId", p.getPlanId());
            m.put("planNo", p.getPlanNo());
            m.put("planName", p.getPlanName());
            m.put("taskType", p.getTaskType());
            m.put("taskTypeName", getTaskTypeName(p.getTaskType()));
            m.put("uavCode", resolveUavCode(p.getUavId()));
            m.put("flightHeight", p.getFlightHeight());
            m.put("updateTime", p.getUpdateTime());
            return m;
        }).collect(Collectors.toList());
        return Result.ok(result);
    }

    @Operation(summary = "起飞 - 开始模拟飞行")
    @PostMapping("/{planId}/takeoff")
    public Result<Void> takeoff(@PathVariable Long planId) {
        flightSimulationService.start(planId);
        return Result.ok();
    }

    @Operation(summary = "降落 - 停止模拟飞行")
    @PostMapping("/{planId}/land")
    public Result<Void> land(@PathVariable Long planId) {
        flightSimulationService.stop(planId);
        return Result.ok();
    }

    // ==================== 实时监控 ====================

    @Operation(summary = "获取所有活跃飞行的实时状态")
    @GetMapping("/realtime/all")
    public Result<List<SimulationStatusVO>> getAllRealtimeStatus() {
        return Result.ok(flightSimulationService.getAllActiveStatus());
    }

    @Operation(summary = "获取单个计划的实时状态")
    @GetMapping("/{planId}/realtime")
    public Result<SimulationStatusVO> getRealtimeStatus(@PathVariable Long planId) {
        return Result.ok(flightSimulationService.status(planId));
    }

    @Operation(summary = "获取飞行轨迹（全部历史点）")
    @GetMapping("/{planId}/trajectory")
    public Result<List<TrajectoryPointVO>> getTrajectory(@PathVariable Long planId) {
        return Result.ok(flightSimulationService.trajectory(planId));
    }

    // ==================== SSE 实时推送 ====================

    @Operation(summary = "获取无人机总数")
    @GetMapping("/uavs/count")
    public Result<Map<String, Object>> getUavCount() {
        int count = uavMapper.countAll();
        return Result.ok(Map.of("count", count));
    }

    @Operation(summary = "获取飞行计划总数")
    @GetMapping("/plans/count")
    public Result<Map<String, Object>> getPlanCount() {
        long count = flightPlanMapper.countAllPlans();
        return Result.ok(Map.of("count", count));
    }

    // ==================== SSE 实时推送 ====================

    @Operation(summary = "SSE 实时遥测推送（监控页面连接此接口）")
    @GetMapping(path = "/sse", produces = "text/event-stream")
    public SseEmitter subscribeSse() {
        return sseService.createEmitter();
    }

    // ==================== 工具方法 ====================

    private String resolveUavCode(Long uavId) {
        if (uavId == null) return "未知";
        var uav = uavMapper.findById(uavId);
        return uav != null && uav.getUavCode() != null ? uav.getUavCode() : "UAV-" + uavId;
    }

    private String getTaskTypeName(Integer taskType) {
        if (taskType == null) return "未知";
        return switch (taskType) {
            case 0 -> "测绘";
            case 1 -> "巡检";
            case 2 -> "物流";
            case 3 -> "其他";
            default -> "未知";
        };
    }
}

package com.nuaa.uav.fpm.controller.simulation;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.simulation.CreateTestPlanRequest;
import com.nuaa.uav.fpm.dto.simulation.SimulationStatusVO;
import com.nuaa.uav.fpm.dto.simulation.TrajectoryPointVO;
import com.nuaa.uav.fpm.service.simulation.FlightSimulationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 模拟飞行测试接口（测试版免登录，正式环境应加鉴权与角色校验）
 */
@Tag(name = "模拟飞行测试", description = "无人机轨迹模拟 - 测试接口")
@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    @Autowired
    private FlightSimulationService flightSimulationService;

    @Operation(summary = "创建测试计划", description = "跳过审批，直接创建 status=2 的计划")
    @PostMapping("/test/plan")
    public Result<Long> createTestPlan(@RequestBody(required = false) CreateTestPlanRequest req) {
        if (req == null) {
            req = new CreateTestPlanRequest();
        }
        return Result.ok(flightSimulationService.createTestPlan(req));
    }

    @Operation(summary = "开始模拟飞行", description = "操作员点击开始后调用，后台启动定时任务生成轨迹")
    @PostMapping("/{planId}/start")
    public Result<Void> start(@PathVariable Long planId) {
        flightSimulationService.start(planId);
        return Result.ok();
    }

    @Operation(summary = "停止模拟飞行", description = "操作员点击停止后调用")
    @PostMapping("/{planId}/stop")
    public Result<Void> stop(@PathVariable Long planId) {
        flightSimulationService.stop(planId);
        return Result.ok();
    }

    @Operation(summary = "查询实时状态", description = "监控页轮询此接口获取最新位置/电量等")
    @GetMapping("/{planId}/status")
    public Result<SimulationStatusVO> status(@PathVariable Long planId) {
        return Result.ok(flightSimulationService.status(planId));
    }

    @Operation(summary = "查询飞行轨迹", description = "返回已采集的全部轨迹点（内存或数据库）")
    @GetMapping("/{planId}/trajectory")
    public Result<List<TrajectoryPointVO>> trajectory(@PathVariable Long planId) {
        return Result.ok(flightSimulationService.trajectory(planId));
    }

    @Operation(summary = "列出正在飞行的计划")
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> active() {
        return Result.ok(flightSimulationService.listActive());
    }
}

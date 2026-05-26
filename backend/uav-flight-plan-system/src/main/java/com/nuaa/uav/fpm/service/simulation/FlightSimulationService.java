package com.nuaa.uav.fpm.service.simulation;

import com.nuaa.uav.fpm.dto.simulation.CreateTestPlanRequest;
import com.nuaa.uav.fpm.dto.simulation.SimulationStatusVO;
import com.nuaa.uav.fpm.dto.simulation.TrajectoryPointVO;
import com.nuaa.uav.fpm.entity.FlightPlan;
import com.nuaa.uav.fpm.entity.MonitorData;
import com.nuaa.uav.fpm.mapper.FlightPlanInsertMapper;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.mapper.MonitorDataMapper;
import com.nuaa.uav.fpm.mapper.UavMapper;
import com.nuaa.uav.fpm.service.AlertService;
import com.nuaa.uav.fpm.simulation.FlightSimulationManager;
import com.nuaa.uav.fpm.simulation.FlightTelemetry;
import com.nuaa.uav.fpm.simulation.SimulationConfig;
import com.nuaa.uav.fpm.simulation.SimulationConfig.TrajectoryType;
import com.nuaa.uav.fpm.simulation.UavSimulator;
import com.nuaa.uav.fpm.util.GeoUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class FlightSimulationService {

    private static final int STATUS_APPROVED = 2;
    private static final int STATUS_MONITORING = 6;
    private static final int STATUS_COMPLETED = 7;

    // 南航及周边预设位置（经度, 纬度）
    private static final double[][] PRESET_LOCATIONS = {
            {118.796877, 32.060255}, // 鼓楼
            {118.783920, 32.041740}, // 新街口
            {118.797000, 32.072000}, // 玄武湖
            {118.848000, 32.073000}, // 紫金山
            {118.720000, 32.030000}, // 河西CBD
            {118.840000, 31.930000}, // 江宁大学城
            {118.630000, 32.060000}, // 浦口
            {118.920000, 32.100000}, // 仙林
            {118.810000, 32.015000}, // 百家湖
            {118.790000, 32.090000}, // 幕府山
    };

    private static final TrajectoryType[] TRAJECTORY_TYPES = TrajectoryType.values();

    @Autowired
    private FlightSimulationManager simulationManager;

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    @Autowired
    private FlightPlanInsertMapper flightPlanInsertMapper;

    @Autowired
    private MonitorDataMapper monitorDataMapper;

    @Autowired
    private UavMapper uavMapper;

    @Autowired
    private AlertService alertService;

    public Long createTestPlan(CreateTestPlanRequest req) {
        FlightPlan plan = new FlightPlan();
        String planNo = "TEST-" + System.currentTimeMillis();
        plan.setPlanNo(planNo);
        plan.setPlanName(req.getPlanName() != null ? req.getPlanName() : "模拟测试计划");
        plan.setTaskType(1);
        plan.setFlightHeight(req.getFlightHeight() != null ? req.getFlightHeight() : new BigDecimal("120.0"));
        LocalDateTime now = LocalDateTime.now();
        plan.setStartTime(now);
        plan.setEndTime(now.plusHours(2));
        if (req.getUavId() != null) {
            plan.setUavId(req.getUavId());
        } else {
            plan.setUavId(1L);
        }
        if (req.getPilotId() != null) {
            plan.setPilotId(req.getPilotId());
        } else {
            plan.setPilotId(1L);
        }
        plan.setTaskRemark("系统自动创建的测试计划");
        plan.setStatus(STATUS_APPROVED);
        plan.setCreateTime(now);
        plan.setUpdateTime(now);
        plan.setVersion(0);

        int rows = flightPlanInsertMapper.insert(plan, null);
        if (rows <= 0) {
            throw new RuntimeException("创建测试计划失败");
        }
        return plan.getPlanId();
    }

    public void start(Long planId) {
        start(planId, null);
    }

    /**
     * 启动模拟飞行，可指定自定义配置
     */
    public void start(Long planId, SimulationConfig customConfig) {
        FlightPlan plan = requirePlan(planId);
        if (plan.getStatus() != null && plan.getStatus() == STATUS_MONITORING) {
            UavSimulator existing = simulationManager.get(planId).orElse(null);
            if (existing != null && existing.isRunning()) {
                return;
            }
        }
        if (plan.getStatus() != null && plan.getStatus() != STATUS_APPROVED && plan.getStatus() != STATUS_MONITORING) {
            throw new RuntimeException("计划状态不允许开始飞行，当前状态=" + planStatusText(plan.getStatus()));
        }

        String uavCode = resolveUavCode(plan.getUavId());
        // 获取飞行区域 WKT 用于约束轨迹起点
        String flightAreaWkt = flightPlanMapper.findFlightAreaWkt(planId);

        SimulationConfig config;
        if (customConfig != null) {
            config = SimulationConfig.builder()
                    .trajectoryType(customConfig.getTrajectoryType())
                    .centerLongitude(customConfig.getCenterLongitude())
                    .centerLatitude(customConfig.getCenterLatitude())
                    .orbitRadiusDeg(customConfig.getOrbitRadiusDeg())
                    .flightHeight(plan.getFlightHeight())
                    .tickIntervalMs(customConfig.getTickIntervalMs())
                    .batteryDrainPerTick(customConfig.getBatteryDrainPerTick())
                    .angularSpeedRad(customConfig.getAngularSpeedRad())
                    .endLongitude(customConfig.getEndLongitude())
                    .endLatitude(customConfig.getEndLatitude())
                    .waypoints(customConfig.getWaypoints())
                    .build();
        } else {
            config = randomConfig(plan.getFlightHeight(), flightAreaWkt);
        }

        UavSimulator simulator = simulationManager.createOrGet(planId, uavCode, config);
        simulator.setOnTick(t -> {
            persistTelemetry(t);
            alertService.checkAlerts(planId, uavCode, t);
            alertService.tickCooldown();
        });
        simulator.setOnAutoStop(() -> autoLand(planId));

        if (!simulator.isRunning()) {
            flightPlanMapper.updateStatus(planId, STATUS_MONITORING);
            simulator.start();
        }
    }

    /**
     * 生成随机飞行配置
     * @param flightHeight 飞行高度
     * @param flightAreaWkt 飞行区域 WKT（可为null），有则约束起点在此区域内
     */
    private SimulationConfig randomConfig(BigDecimal flightHeight, String flightAreaWkt) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        BigDecimal centerLng;
        BigDecimal centerLat;
        double orbitRadiusDeg;

        // 解析飞行区域多边形，尝试把起点放在区域内
        List<double[]> polygon = GeoUtil.parsePolygonWkt(flightAreaWkt);
        if (polygon != null) {
            double[] point = GeoUtil.randomPointInPolygon(polygon);
            centerLng = BigDecimal.valueOf(point[0]).setScale(6, RoundingMode.HALF_UP);
            centerLat = BigDecimal.valueOf(point[1]).setScale(6, RoundingMode.HALF_UP);
            // 轨道半径根据多边形大小自适应，约为短边的 20~40%
            double safeRadius = GeoUtil.estimatePolygonRadius(polygon);
            orbitRadiusDeg = Math.max(0.0008, Math.min(safeRadius * (0.5 + rng.nextDouble() * 0.5), 0.004));
        } else {
            // 无飞行区域，从预设位置中随机选
            double[] loc = PRESET_LOCATIONS[rng.nextInt(PRESET_LOCATIONS.length)];
            centerLng = BigDecimal.valueOf(loc[0] + (rng.nextDouble() - 0.5) * 0.004)
                    .setScale(6, RoundingMode.HALF_UP);
            centerLat = BigDecimal.valueOf(loc[1] + (rng.nextDouble() - 0.5) * 0.004)
                    .setScale(6, RoundingMode.HALF_UP);
            orbitRadiusDeg = 0.0015 + rng.nextDouble() * 0.0035;
        }

        // 随机选轨迹类型
        TrajectoryType type = TRAJECTORY_TYPES[rng.nextInt(TRAJECTORY_TYPES.length)];

        // 随机角速度 (0.05~0.12 rad/tick)
        double angularSpeed = 0.05 + rng.nextDouble() * 0.07;

        // 随机高度 (80~200m)
        BigDecimal height = flightHeight != null ? flightHeight :
                BigDecimal.valueOf(80 + rng.nextInt(121)).setScale(0, RoundingMode.HALF_UP);

        SimulationConfig.SimulationConfigBuilder builder = SimulationConfig.builder()
                .trajectoryType(type)
                .centerLongitude(centerLng)
                .centerLatitude(centerLat)
                .orbitRadiusDeg(orbitRadiusDeg)
                .flightHeight(height)
                .angularSpeedRad(angularSpeed);

        return builder.build();
    }

    public void stop(Long planId) {
        UavSimulator simulator = simulationManager.get(planId)
                .orElseThrow(() -> new RuntimeException("该计划没有运行中的模拟飞行"));
        simulator.stop();
        flightPlanMapper.updateStatus(planId, STATUS_COMPLETED);
        simulationManager.remove(planId);
    }

    // 自动降落（电量耗尽触发），模拟器已停止，只需更新 DB 和清理
    private void autoLand(Long planId) {
        flightPlanMapper.updateStatus(planId, STATUS_COMPLETED);
        simulationManager.remove(planId);
    }

    public SimulationStatusVO status(Long planId) {
        requirePlan(planId);
        SimulationStatusVO vo = new SimulationStatusVO();
        vo.setPlanId(planId);

        FlightPlan plan = flightPlanMapper.findById(planId);
        if (plan != null) {
            vo.setPlanStatus(plan.getStatus());
            vo.setPlanStatusText(planStatusText(plan.getStatus()));
        }

        UavSimulator sim = simulationManager.get(planId).orElse(null);
        FlightTelemetry mem = sim != null ? sim.current() : null;
        boolean running = sim != null && sim.isRunning();

        if (sim != null && mem != null) {
            fillFromTelemetry(vo, mem, running);
            vo.setTrajectoryPointCount(sim.trajectory().size());
        } else {
            MonitorData latest = monitorDataMapper.findLatestByPlanId(planId);
            if (latest != null) {
                vo.setUavCode(latest.getUavCode());
                vo.setLongitude(latest.getLongitude());
                vo.setLatitude(latest.getLatitude());
                vo.setHeight(latest.getHeight());
                vo.setSpeed(latest.getSpeed());
                vo.setHeading(latest.getHeading());
                vo.setBattery(latest.getBattery());
                vo.setSignalStrength(latest.getSignalStrength());
                vo.setTelemetryStatus(latest.getStatus());
                vo.setTelemetryStatusText(telemetryStatusText(latest.getStatus()));
                vo.setReceiveTime(latest.getReceiveTime());
            }
            vo.setRunning(false);
            vo.setTrajectoryPointCount((int) monitorDataMapper.countByPlanId(planId));
        }
        return vo;
    }

    public List<TrajectoryPointVO> trajectory(Long planId) {
        requirePlan(planId);
        UavSimulator sim = simulationManager.get(planId).orElse(null);
        if (sim != null && !sim.trajectory().isEmpty()) {
            return sim.trajectory().stream().map(this::toPoint).collect(Collectors.toList());
        }
        return monitorDataMapper.findTrajectoryByPlanId(planId);
    }

    public List<Map<String, Object>> listActive() {
        return simulationManager.all().entrySet().stream()
                .filter(e -> e.getValue().isRunning())
                .map(e -> {
                    FlightTelemetry t = e.getValue().current();
                    return Map.<String, Object>of(
                            "planId", e.getKey(),
                            "uavCode", t != null ? t.getUavCode() : "",
                            "running", true
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取所有活跃飞行计划的完整状态（含最新遥测）
     * 同时检查 DB 中 status=6 但内存中已丢失的模拟器，尝试重启
     */
    public List<SimulationStatusVO> getAllActiveStatus() {
        Map<Long, UavSimulator> simMap = simulationManager.all();
        List<FlightPlan> dbActive = flightPlanMapper.findActivePlans();
        Set<Long> activeInMemory = simMap.values().stream()
                .filter(UavSimulator::isRunning)
                .map(UavSimulator::getPlanId)
                .collect(Collectors.toSet());

        for (FlightPlan plan : dbActive) {
            if (!activeInMemory.contains(plan.getPlanId())) {
                String uavCode = resolveUavCode(plan.getUavId());
                // 恢复时也使用飞行区域约束
                String flightAreaWkt = flightPlanMapper.findFlightAreaWkt(plan.getPlanId());
                SimulationConfig config = randomConfig(plan.getFlightHeight(), flightAreaWkt);
                UavSimulator sim = simulationManager.createOrGet(plan.getPlanId(), uavCode, config);
                sim.setOnTick(t -> {
                    persistTelemetry(t);
                    alertService.checkAlerts(plan.getPlanId(), uavCode, t);
                    alertService.tickCooldown();
                });
                sim.setOnAutoStop(() -> autoLand(plan.getPlanId()));
                if (!sim.isRunning()) {
                    sim.start();
                }
                activeInMemory.add(plan.getPlanId());
            }
        }

        return activeInMemory.stream()
                .map(this::status)
                .collect(Collectors.toList());
    }

    /**
     * 获取飞行计划详情（含无人机编号）
     */
    public Map<String, Object> getPlanDetail(Long planId) {
        FlightPlan plan = requirePlan(planId);
        String uavCode = resolveUavCode(plan.getUavId());
        Map<String, Object> detail = new HashMap<>();
        detail.put("planId", plan.getPlanId());
        detail.put("planNo", plan.getPlanNo());
        detail.put("planName", plan.getPlanName());
        detail.put("uavCode", uavCode);
        detail.put("flightHeight", plan.getFlightHeight());
        detail.put("status", plan.getStatus());
        detail.put("taskType", plan.getTaskType());
        detail.put("createTime", plan.getCreateTime());
        return detail;
    }

    private void persistTelemetry(FlightTelemetry t) {
        MonitorData data = new MonitorData();
        data.setPlanId(t.getPlanId());
        data.setUavCode(t.getUavCode());
        data.setLongitude(t.getLongitude());
        data.setLatitude(t.getLatitude());
        data.setHeight(t.getHeight());
        data.setSpeed(t.getSpeed());
        data.setHeading(t.getHeading());
        data.setBattery(t.getBattery());
        data.setSignalStrength(t.getSignalStrength());
        data.setStatus(t.getStatus());
        data.setReceiveTime(t.getReceiveTime());
        data.setCreateTime(LocalDateTime.now());
        monitorDataMapper.insert(data);
    }

    private FlightPlan requirePlan(Long planId) {
        FlightPlan plan = flightPlanMapper.findById(planId);
        if (plan == null) {
            throw new RuntimeException("飞行计划不存在: " + planId);
        }
        return plan;
    }

    private String resolveUavCode(Long uavId) {
        if (uavId == null) {
            return "UAV-TEST-001";
        }
        var uav = uavMapper.findById(uavId);
        return uav != null && uav.getUavCode() != null ? uav.getUavCode() : "UAV-TEST-001";
    }

    private void fillFromTelemetry(SimulationStatusVO vo, FlightTelemetry t, boolean running) {
        vo.setUavCode(t.getUavCode());
        vo.setRunning(running);
        vo.setLongitude(t.getLongitude());
        vo.setLatitude(t.getLatitude());
        vo.setHeight(t.getHeight());
        vo.setSpeed(t.getSpeed());
        vo.setHeading(t.getHeading());
        vo.setBattery(t.getBattery());
        vo.setSignalStrength(t.getSignalStrength());
        vo.setTelemetryStatus(t.getStatus());
        vo.setTelemetryStatusText(telemetryStatusText(t.getStatus()));
        vo.setReceiveTime(t.getReceiveTime());
    }

    private TrajectoryPointVO toPoint(FlightTelemetry t) {
        TrajectoryPointVO p = new TrajectoryPointVO();
        p.setLongitude(t.getLongitude());
        p.setLatitude(t.getLatitude());
        p.setHeight(t.getHeight());
        p.setSpeed(t.getSpeed());
        p.setHeading(t.getHeading());
        p.setBattery(t.getBattery());
        p.setStatus(t.getStatus());
        p.setReceiveTime(t.getReceiveTime());
        return p;
    }

    private String planStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "草稿";
            case 1 -> "待审批";
            case 2 -> "已通过";
            case 3 -> "已驳回";
            case 6 -> "监控中";
            case 7 -> "已完成";
            default -> "状态" + status;
        };
    }

    private String telemetryStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "正常";
            case 1 -> "低电量";
            case 2 -> "信号弱";
            case 3 -> "超区域";
            case 4 -> "故障";
            default -> "状态" + status;
        };
    }
}

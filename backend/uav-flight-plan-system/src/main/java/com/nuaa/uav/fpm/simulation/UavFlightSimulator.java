package com.nuaa.uav.fpm.simulation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 支持多种轨迹类型的无人机模拟器：
 * CIRCULAR（圆形绕飞）、LINEAR（直线往返）、ZIGZAG（锯齿巡逻）、FIGURE8（8字）、RANDOM_WAYPOINT（随机航点）
 */
public class UavFlightSimulator implements UavSimulator {

    private static final Logger log = LoggerFactory.getLogger(UavFlightSimulator.class);

    private final Long planId;
    private final String uavCode;
    private final SimulationConfig config;
    private final ScheduledExecutorService scheduler;
    private final List<FlightTelemetry> trajectory = new CopyOnWriteArrayList<>();
    private final AtomicBoolean running = new AtomicBoolean(false);

    private volatile Consumer<FlightTelemetry> onTick;
    private volatile Runnable onAutoStop;
    private volatile FlightTelemetry latest;
    private volatile ScheduledFuture<?> scheduledFuture;

    // CIRCULAR / FIGURE8
    private double angleRad = 0;

    // LINEAR
    private double linearStartLng, linearStartLat;
    private double linearEndLng, linearEndLat;
    private double linearProgress = 0;        // 0→1 正向, 1→0 反向
    private boolean linearForward = true;
    private static final double LINEAR_STEP = 0.015; // 每 tick 前进比例

    // ZIGZAG / RANDOM_WAYPOINT
    private List<double[]> zigzagWaypoints = Collections.emptyList();
    private int zigzagTargetIdx = 0;
    private double zigzagCurrentLng, zigzagCurrentLat;
    private int zigzagDirection = 1; // 1 正向, -1 反向
    private static final double ZIGZAG_STEP = 0.00025; // 每 tick 移动度数

    public UavFlightSimulator(Long planId,
                              String uavCode,
                              SimulationConfig config,
                              ScheduledExecutorService scheduler) {
        this.planId = planId;
        this.uavCode = uavCode;
        this.config = config != null ? config : SimulationConfig.builder().build();
        this.scheduler = scheduler;
        initTrajectoryState();
    }

    // 初始化轨迹相关状态
    private void initTrajectoryState() {
        SimulationConfig.TrajectoryType type = config.getTrajectoryType();
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        switch (type) {
            case CIRCULAR -> {
                // 圆形轨迹无需特殊初始化，角度和半径由 config 提供
            }
            case LINEAR -> {
                linearStartLng = config.getCenterLongitude().doubleValue();
                linearStartLat = config.getCenterLatitude().doubleValue();
                // 终点 = 起点 + 随机偏移 (0.005~0.02 度 ≈ 500m~2km)
                if (config.getEndLongitude() != null && config.getEndLatitude() != null) {
                    linearEndLng = config.getEndLongitude().doubleValue();
                    linearEndLat = config.getEndLatitude().doubleValue();
                } else {
                    double offsetLng = (rng.nextDouble() * 0.015 + 0.005) * (rng.nextBoolean() ? 1 : -1);
                    double offsetLat = (rng.nextDouble() * 0.015 + 0.005) * (rng.nextBoolean() ? 1 : -1);
                    linearEndLng = linearStartLng + offsetLng;
                    linearEndLat = linearStartLat + offsetLat;
                }
            }
            case ZIGZAG -> {
                initZigzagWaypoints(rng);
            }
            case RANDOM_WAYPOINT -> {
                initRandomWaypoints(rng);
            }
            case FIGURE8 -> {
                // 8字初始角度偏移
                angleRad = rng.nextDouble() * 2 * Math.PI;
            }
        }
    }

    private void initZigzagWaypoints(ThreadLocalRandom rng) {
        if (config.getWaypoints() != null && !config.getWaypoints().isEmpty()) {
            zigzagWaypoints = new ArrayList<>(config.getWaypoints());
        } else {
            // 自动生成锯齿航点：沿一个方向生成交替偏移的点
            double baseLng = config.getCenterLongitude().doubleValue();
            double baseLat = config.getCenterLatitude().doubleValue();
            double spacing = 0.004; // 点间距 ≈ 400m
            int pointCount = 5 + rng.nextInt(4); // 5~8 个点
            zigzagWaypoints = new ArrayList<>();
            for (int i = 0; i < pointCount; i++) {
                double lng = baseLng + spacing * i;
                double lat = baseLat + (i % 2 == 0 ? spacing : -spacing);
                zigzagWaypoints.add(new double[]{lng, lat});
            }
        }
        double[] start = zigzagWaypoints.get(0);
        zigzagCurrentLng = start[0];
        zigzagCurrentLat = start[1];
        zigzagTargetIdx = 1;
    }

    private void initRandomWaypoints(ThreadLocalRandom rng) {
        if (config.getWaypoints() != null && !config.getWaypoints().isEmpty()) {
            zigzagWaypoints = new ArrayList<>(config.getWaypoints());
        } else {
            // 自动生成随机方形区域内的航点
            double centerLng = config.getCenterLongitude().doubleValue();
            double centerLat = config.getCenterLatitude().doubleValue();
            double halfRange = 0.01; // ±0.01 度 ≈ ±1km
            int pointCount = 4 + rng.nextInt(4); // 4~7 个点
            zigzagWaypoints = new ArrayList<>();
            for (int i = 0; i < pointCount; i++) {
                double lng = centerLng + (rng.nextDouble() * 2 - 1) * halfRange;
                double lat = centerLat + (rng.nextDouble() * 2 - 1) * halfRange;
                zigzagWaypoints.add(new double[]{lng, lat});
            }
        }
        double[] start = zigzagWaypoints.get(0);
        zigzagCurrentLng = start[0];
        zigzagCurrentLat = start[1];
        zigzagTargetIdx = 1;
    }

    @Override
    public Long getPlanId() { return planId; }

    @Override
    public boolean isRunning() { return running.get(); }

    @Override
    public void setOnTick(Consumer<FlightTelemetry> onTick) { this.onTick = onTick; }

    @Override
    public void setOnAutoStop(Runnable onAutoStop) { this.onAutoStop = onAutoStop; }

    @Override
    public void start() {
        if (!running.compareAndSet(false, true)) return;
        tickOnce();
        scheduledFuture = scheduler.scheduleAtFixedRate(
                this::tickOnce,
                config.getTickIntervalMs(),
                config.getTickIntervalMs(),
                java.util.concurrent.TimeUnit.MILLISECONDS
        );
    }

    @Override
    public void stop() {
        if (!running.compareAndSet(true, false)) return;
        if (scheduledFuture != null) {
            scheduledFuture.cancel(false);
            scheduledFuture = null;
        }
        if (latest != null) latest.setRunning(false);
    }

    @Override
    public FlightTelemetry current() { return latest; }

    @Override
    public List<FlightTelemetry> trajectory() {
        return Collections.unmodifiableList(new ArrayList<>(trajectory));
    }

    // 计算当前经纬度
    private double[] computePosition() {
        SimulationConfig.TrajectoryType type = config.getTrajectoryType();
        return switch (type) {
            case CIRCULAR -> computeCircular();
            case LINEAR -> computeLinear();
            case ZIGZAG -> computeZigzag();
            case FIGURE8 -> computeFigure8();
            case RANDOM_WAYPOINT -> computeZigzag(); // RANDOM_WAYPOINT 复用航点导航
        };
    }

    // 圆形：参数方程
    private double[] computeCircular() {
        double lng = config.getCenterLongitude().doubleValue()
                + config.getOrbitRadiusDeg() * Math.cos(angleRad);
        double lat = config.getCenterLatitude().doubleValue()
                + config.getOrbitRadiusDeg() * Math.sin(angleRad);
        return new double[]{lng, lat};
    }

    // 直线：A↔B 插值
    private double[] computeLinear() {
        double t = linearProgress;
        double lng = linearStartLng + (linearEndLng - linearStartLng) * t;
        double lat = linearStartLat + (linearEndLat - linearStartLat) * t;

        if (linearForward) {
            linearProgress += LINEAR_STEP;
            if (linearProgress >= 1.0) {
                linearProgress = 1.0;
                linearForward = false;
            }
        } else {
            linearProgress -= LINEAR_STEP;
            if (linearProgress <= 0.0) {
                linearProgress = 0.0;
                linearForward = true;
            }
        }
        return new double[]{lng, lat};
    }

    // 锯齿：在航点之间交替移动
    private double[] computeZigzag() {
        if (zigzagWaypoints.isEmpty() || zigzagWaypoints.size() < 2) {
            // 退化到圆形
            return computeCircular();
        }

        double[] target = zigzagWaypoints.get(zigzagTargetIdx);
        double dx = target[0] - zigzagCurrentLng;
        double dy = target[1] - zigzagCurrentLat;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist < 0.0002) {
            // 到达目标点，切换下一个
            zigzagCurrentLng = target[0];
            zigzagCurrentLat = target[1];

            if (config.getTrajectoryType() == SimulationConfig.TrajectoryType.RANDOM_WAYPOINT) {
                // 随机选择下一个不同的航点
                ThreadLocalRandom rng = ThreadLocalRandom.current();
                int next;
                do {
                    next = rng.nextInt(zigzagWaypoints.size());
                } while (next == zigzagTargetIdx && zigzagWaypoints.size() > 1);
                zigzagTargetIdx = next;
            } else {
                // ZIGZAG 模式：到达边界后反向
                zigzagTargetIdx += zigzagDirection;
                if (zigzagTargetIdx >= zigzagWaypoints.size()) {
                    zigzagTargetIdx = zigzagWaypoints.size() - 2;
                    if (zigzagTargetIdx < 0) zigzagTargetIdx = 0;
                    zigzagDirection = -1;
                } else if (zigzagTargetIdx < 0) {
                    zigzagTargetIdx = 1;
                    if (zigzagTargetIdx >= zigzagWaypoints.size()) zigzagTargetIdx = 0;
                    zigzagDirection = 1;
                }
            }
        } else {
            double ratio = ZIGZAG_STEP / dist;
            zigzagCurrentLng += dx * ratio;
            zigzagCurrentLat += dy * ratio;
        }

        return new double[]{zigzagCurrentLng, zigzagCurrentLat};
    }

    // 8字：利萨如曲线（x = A*sin(t), y = A*sin(2t)）
    private double[] computeFigure8() {
        double A = config.getOrbitRadiusDeg() * 0.7;
        double lng = config.getCenterLongitude().doubleValue() + A * Math.sin(angleRad);
        double lat = config.getCenterLatitude().doubleValue() + A * Math.sin(2 * angleRad);
        return new double[]{lng, lat};
    }

    // 计算当前航向（从上一个点到当前点）
    private short computeHeading(double[] pos) {
        if (config.getTrajectoryType() == SimulationConfig.TrajectoryType.CIRCULAR) {
            return (short) ((Math.toDegrees(angleRad) + 90 + 360) % 360);
        }
        if (trajectory.size() >= 2) {
            FlightTelemetry prev = trajectory.get(trajectory.size() - 1);
            double dx = pos[0] - prev.getLongitude().doubleValue();
            double dy = pos[1] - prev.getLatitude().doubleValue();
            double deg = Math.toDegrees(Math.atan2(dx, dy));
            return (short) ((deg + 360) % 360);
        }
        return 0;
    }

    private void tickOnce() {
        if (!running.get()) return;

        int battery = 100;
        try {
            double[] pos = computePosition();
            BigDecimal lng = BigDecimal.valueOf(pos[0]).setScale(6, RoundingMode.HALF_UP);
            BigDecimal lat = BigDecimal.valueOf(pos[1]).setScale(6, RoundingMode.HALF_UP);

            battery = latest == null ? 100 : Math.max(0, latest.getBattery() - config.getBatteryDrainPerTick());
            short heading = computeHeading(pos);

            double baseSpeed = switch (config.getTrajectoryType()) {
                case CIRCULAR -> 8.5;
                case LINEAR -> 10.0;
                case ZIGZAG, RANDOM_WAYPOINT -> 7.5;
                case FIGURE8 -> 9.0;
            };
            BigDecimal speed = BigDecimal.valueOf(baseSpeed + Math.random() * 2).setScale(1, RoundingMode.HALF_UP);
            BigDecimal signal = BigDecimal.valueOf(-55 - Math.random() * 15).setScale(1, RoundingMode.HALF_UP);

            int status = 0;
            if (battery <= 20) status = 1;
            else if (signal.doubleValue() < -68) status = 2;

            double heightBase = config.getFlightHeight().doubleValue();
            double heightVar = heightBase * 0.20 * (ThreadLocalRandom.current().nextDouble() * 2 - 1);
            BigDecimal height = BigDecimal.valueOf(heightBase + heightVar).setScale(1, RoundingMode.HALF_UP);

            FlightTelemetry t = FlightTelemetry.builder()
                    .planId(planId)
                    .uavCode(uavCode)
                    .longitude(lng)
                    .latitude(lat)
                    .height(height)
                    .speed(speed)
                    .heading(heading)
                    .battery(battery)
                    .signalStrength(signal)
                    .status(status)
                    .receiveTime(LocalDateTime.now())
                    .running(true)
                    .build();

            latest = t;
            trajectory.add(t);

            if (config.getTrajectoryType() == SimulationConfig.TrajectoryType.CIRCULAR
                    || config.getTrajectoryType() == SimulationConfig.TrajectoryType.FIGURE8) {
                angleRad += config.getAngularSpeedRad();
            }

            if (onTick != null) onTick.accept(t);
        } catch (Exception e) {
            log.error("模拟器 tick 异常 planId={}: {}", planId, e.getMessage(), e);
        }

        // 电量归零自动降落（必须在 try-catch 外，确保 stop() 一定执行）
        if (battery <= 0) {
            stop();
            if (onAutoStop != null) {
                try {
                    onAutoStop.run();
                } catch (Exception ex) {
                    log.error("自动降落回调异常 planId={}: {}", planId, ex.getMessage(), ex);
                }
            }
        }
    }
}

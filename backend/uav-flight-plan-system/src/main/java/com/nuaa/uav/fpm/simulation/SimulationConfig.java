package com.nuaa.uav.fpm.simulation;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * 模拟飞行配置（可按计划覆盖默认值）
 */
@Data
@Builder
public class SimulationConfig {

    // 轨迹类型
    public enum TrajectoryType {
        /** 圆形绕飞 */
        CIRCULAR,
        /** 直线往返（A→B→A） */
        LINEAR,
        /** 锯齿巡逻 */
        ZIGZAG,
        /** 8字飞行 */
        FIGURE8,
        /** 随机航点 */
        RANDOM_WAYPOINT
    }

    /** 轨迹类型（默认圆形） */
    @Builder.Default
    private TrajectoryType trajectoryType = TrajectoryType.CIRCULAR;

    /** 圆心经度（默认南京鼓楼附近，CIRCULAR/FIGURE8 使用） */
    @Builder.Default
    private BigDecimal centerLongitude = new BigDecimal("118.796877");

    /** 圆心纬度 */
    @Builder.Default
    private BigDecimal centerLatitude = new BigDecimal("32.060255");

    /** 轨道半径（度，约 0.003 ≈ 300m），CIRCULAR 使用 */
    @Builder.Default
    private double orbitRadiusDeg = 0.003;

    /** 飞行高度 */
    @Builder.Default
    private BigDecimal flightHeight = new BigDecimal("120.0");

    /** 每 tick 间隔毫秒 */
    @Builder.Default
    private long tickIntervalMs = 1000;

    /** 每 tick 电量消耗 */
    @Builder.Default
    private int batteryDrainPerTick = 1;

    /** 角速度（弧度/tick），CIRCULAR/FIGURE8 使用 */
    @Builder.Default
    private double angularSpeedRad = 0.08;

    /**
     * 直线往返端点B（经度），起点A为圆心点，LINEAR 使用
     * 不设置时自动生成一个随机偏移
     */
    @Builder.Default
    private BigDecimal endLongitude = null;

    /**
     * 直线往返端点B（纬度）
     */
    @Builder.Default
    private BigDecimal endLatitude = null;

    /**
     * ZIGZAG / RANDOM_WAYPOINT 模式的固定航点列表
     * 每个元素为 [lng, lat] 的 double 数组
     * 不设置时自动生成
     */
    @Builder.Default
    private List<double[]> waypoints = Collections.emptyList();
}

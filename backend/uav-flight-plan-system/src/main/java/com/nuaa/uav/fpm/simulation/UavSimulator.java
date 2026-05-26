package com.nuaa.uav.fpm.simulation;

import java.util.List;
import java.util.function.Consumer;

/**
 * 无人机模拟器接口（实现类对外封闭，仅通过 Manager/Service 调用）
 */
public interface UavSimulator {

    Long getPlanId();

    boolean isRunning();

    void start();

    void stop();

    FlightTelemetry current();

    List<FlightTelemetry> trajectory();

    /** 每次产生新遥测时回调（用于落库等） */
    void setOnTick(Consumer<FlightTelemetry> onTick);

    /** 模拟器自动结束时回调（如电量耗尽），不等同于手动 stop */
    void setOnAutoStop(Runnable onAutoStop);
}

package com.nuaa.uav.fpm.simulation;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;

/**
 * 管理各计划对应的模拟器实例（进程内单例，按 planId 隔离）
 */
@Component
public class FlightSimulationManager {

    private final ScheduledExecutorService simulationExecutor;
    private final Map<Long, UavSimulator> simulators = new ConcurrentHashMap<>();

    public FlightSimulationManager(ScheduledExecutorService simulationExecutor) {
        this.simulationExecutor = simulationExecutor;
    }

    public Optional<UavSimulator> get(Long planId) {
        return Optional.ofNullable(simulators.get(planId));
    }

    public UavSimulator createOrGet(Long planId, String uavCode, SimulationConfig config) {
        return simulators.computeIfAbsent(planId, id ->
                new UavFlightSimulator(id, uavCode, config, simulationExecutor));
    }

    public void remove(Long planId) {
        UavSimulator sim = simulators.remove(planId);
        if (sim != null) {
            sim.stop();
        }
    }

    public Map<Long, UavSimulator> all() {
        return Map.copyOf(simulators);
    }
}

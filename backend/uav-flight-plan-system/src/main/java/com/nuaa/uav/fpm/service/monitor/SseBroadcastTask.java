package com.nuaa.uav.fpm.service.monitor;

import com.nuaa.uav.fpm.dto.simulation.SimulationStatusVO;
import com.nuaa.uav.fpm.service.simulation.FlightSimulationService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 定时任务：每隔 1 秒将活跃飞行遥测推送给所有 SSE 客户端
 */
@Service
public class SseBroadcastTask {

    private static final Logger log = LoggerFactory.getLogger(SseBroadcastTask.class);

    private final FlightSimulationService flightSimulationService;
    private final MonitorFlightSseService sseService;

    public SseBroadcastTask(FlightSimulationService flightSimulationService,
                            MonitorFlightSseService sseService) {
        this.flightSimulationService = flightSimulationService;
        this.sseService = sseService;
    }

    @PostConstruct
    public void init() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "sse-broadcast");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(this::broadcast, 2, 1, TimeUnit.SECONDS);
        log.info("SSE 广播任务已启动，间隔 1 秒");
    }

    private void broadcast() {
        try {
            // 无论有无客户端，都先调用 getAllActiveStatus 触发恢复检查
            List<SimulationStatusVO> statusList = flightSimulationService.getAllActiveStatus();
            if (sseService.getClientCount() > 0) {
                sseService.broadcastStatus(statusList);
            }
        } catch (Exception e) {
            log.debug("SSE 广播异常: {}", e.getMessage());
        }
    }
}

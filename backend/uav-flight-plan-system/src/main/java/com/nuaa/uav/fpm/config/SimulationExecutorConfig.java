package com.nuaa.uav.fpm.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class SimulationExecutorConfig {

    private static final Logger log = LoggerFactory.getLogger(SimulationExecutorConfig.class);

    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService simulationExecutor() {
        return Executors.newScheduledThreadPool(4, r -> {
            Thread t = new Thread(r, "uav-simulation");
            t.setDaemon(true);
            t.setUncaughtExceptionHandler((th, ex) ->
                    log.error("仿真线程异常退出: {}", th.getName(), ex));
            return t;
        });
    }
}

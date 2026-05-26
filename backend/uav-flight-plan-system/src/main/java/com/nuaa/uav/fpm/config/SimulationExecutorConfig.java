package com.nuaa.uav.fpm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class SimulationExecutorConfig {

    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService simulationExecutor() {
        return Executors.newScheduledThreadPool(4, r -> {
            Thread t = new Thread(r, "uav-simulation");
            t.setDaemon(true);
            return t;
        });
    }
}

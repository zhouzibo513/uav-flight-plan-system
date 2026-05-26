package com.nuaa.uav.fpm.dto.simulation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "模拟飞行实时状态")
public class SimulationStatusVO {
    private Long planId;
    private String uavCode;
    private boolean running;
    private Integer planStatus;
    private String planStatusText;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal height;
    private BigDecimal speed;
    private Short heading;
    private Integer battery;
    private BigDecimal signalStrength;
    private Integer telemetryStatus;
    private String telemetryStatusText;
    private LocalDateTime receiveTime;
    private Integer trajectoryPointCount;
}

package com.nuaa.uav.fpm.simulation;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 单次遥测快照（模拟器输出，与 monitor_data 字段对应）
 */
@Data
@Builder
public class FlightTelemetry {
    private Long planId;
    private String uavCode;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal height;
    private BigDecimal speed;
    private Short heading;
    private Integer battery;
    private BigDecimal signalStrength;
    /** 0-正常 1-低电量 2-信号弱 3-超区域 4-故障 */
    private Integer status;
    private LocalDateTime receiveTime;
    private boolean running;
}

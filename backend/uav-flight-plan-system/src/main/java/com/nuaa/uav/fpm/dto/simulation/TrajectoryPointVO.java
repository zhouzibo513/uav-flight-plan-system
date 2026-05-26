package com.nuaa.uav.fpm.dto.simulation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "轨迹点")
public class TrajectoryPointVO {
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal height;
    private BigDecimal speed;
    private Short heading;
    private Integer battery;
    private Integer status;
    private LocalDateTime receiveTime;
}

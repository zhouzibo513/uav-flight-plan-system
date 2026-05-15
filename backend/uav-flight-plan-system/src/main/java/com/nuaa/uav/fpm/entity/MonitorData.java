package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 实时监控数据实体类
 */
@Data
@Schema(description = "实时监控数据")
public class MonitorData {
    @Schema(description = "记录ID", example = "1")
    private Long id;
    
    @Schema(description = "计划ID", example = "1")
    private Long planId;
    
    @Schema(description = "无人机编号", example = "UAV001")
    private String uavCode;
    
    @Schema(description = "经度", example = "118.796877")
    private BigDecimal longitude;
    
    @Schema(description = "纬度", example = "32.060255")
    private BigDecimal latitude;
    
    @Schema(description = "高度(米)", example = "120.0")
    private BigDecimal height;
    
    @Schema(description = "速度(m/s)", example = "10.5")
    private BigDecimal speed;
    
    @Schema(description = "航向(度)", example = "90")
    private Short heading;
    
    @Schema(description = "电量百分比", example = "85")
    private Integer battery;
    
    @Schema(description = "信号强度(dBm)", example = "-60.5")
    private BigDecimal signalStrength;
    
    @Schema(description = "状态：0-正常 1-低电量 2-信号弱 3-超区域 4-故障", example = "0")
    private Integer status;
    
    @Schema(description = "采集时间", example = "2024-01-01T10:30:00")
    private LocalDateTime receiveTime;
    
    @Schema(description = "入库时间", example = "2024-01-01T10:30:01")
    private LocalDateTime createTime;
}

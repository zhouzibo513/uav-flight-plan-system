package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 无人机信息实体类
 */
@Data
@Schema(description = "无人机信息")
public class Uav {
    @Schema(description = "无人机内部ID", example = "1")
    private Long uavId;
    
    @Schema(description = "无人机编号", example = "UAV001")
    private String uavCode;
    
    @Schema(description = "型号", example = "DJI Mavic 3")
    private String model;
    
    @Schema(description = "状态：1-可用 0-停用", example = "1")
    private Integer status;
    
    @Schema(description = "最近年检日期", example = "2024-01-01")
    private LocalDate lastInspectDate;
    
    @Schema(description = "创建时间", example = "2024-01-01T00:00:00")
    private LocalDateTime createTime;
}

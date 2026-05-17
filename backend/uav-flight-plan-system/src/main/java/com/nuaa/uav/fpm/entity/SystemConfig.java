package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 系统配置实体类
 */
@Data
@Schema(description = "系统配置信息")
public class SystemConfig {
    @Schema(description = "配置ID", example = "1")
    private Integer configId;
    
    @Schema(description = "配置键", example = "max_flight_height")
    private String configKey;
    
    @Schema(description = "配置值", example = "120")
    private String configValue;
    
    @Schema(description = "配置说明", example = "最大飞行高度限制(米)")
    private String description;
}

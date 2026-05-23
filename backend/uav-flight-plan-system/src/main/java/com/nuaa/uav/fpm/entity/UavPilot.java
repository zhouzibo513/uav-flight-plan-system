package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 无人机与驾驶员关联实体类
 */
@Data
@Schema(description = "无人机与驾驶员关联信息")
public class UavPilot {
    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "无人机ID", example = "1001")
    private Long uavId;

    @Schema(description = "驾驶员ID", example = "2001")
    private Long pilotId;

    @Schema(description = "创建时间", example = "2026-05-22T10:00:00")
    private LocalDateTime createTime;
}
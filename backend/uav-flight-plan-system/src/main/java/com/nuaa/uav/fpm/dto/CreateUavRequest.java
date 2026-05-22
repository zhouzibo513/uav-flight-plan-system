package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

/**
 * 新增无人机请求DTO
 */
@Data
@Schema(description = "新增无人机请求对象")
public class CreateUavRequest {
    @NotBlank(message = "无人机编号不能为空")
    @Schema(description = "无人机编号", example = "UAV001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String uavCode;

    @NotBlank(message = "型号不能为空")
    @Schema(description = "型号", example = "DJI Mavic 3", requiredMode = Schema.RequiredMode.REQUIRED)
    private String model;

    @Schema(description = "状态：1-可用 0-停用", example = "1")
    private Integer status;

    @Schema(description = "最近年检日期", example = "2026-05-22")
    private LocalDate lastInspectDate;
}
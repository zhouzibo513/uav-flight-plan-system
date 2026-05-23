package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "空域校验请求")
public class ValidateAirspaceRequest {
    @Schema(description = "要校验的几何，多为 POLYGON(...) 或 POINT(...) 的 WKT")
    private String areaWkt;

    @Schema(description = "飞行高度（米），可为空表示不指定高度）")
    private BigDecimal altitude;
}

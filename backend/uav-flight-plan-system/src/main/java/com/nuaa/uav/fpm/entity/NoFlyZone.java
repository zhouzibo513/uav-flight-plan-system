package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@Schema(description = "禁飞区实体")
public class NoFlyZone {
    @Schema(description = "禁飞区ID")
    private Long zoneId;

    @Schema(description = "禁飞区编号")
    private String zoneCode;

    @Schema(description = "禁飞区名称")
    private String zoneName;

    @Schema(description = "禁飞区类型 0-永久 1-临时 2-事件触发")
    private Integer zoneType;

    @Schema(description = "禁飞区域 WKB/WKT 存储为 Polygon")
    private String area;

    @Schema(description = "最低限制高度")
    private BigDecimal minAltitude;

    @Schema(description = "最高限制高度")
    private BigDecimal maxAltitude;

    @Schema(description = "状态 1-启用 0-停用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "最后修改人")
    private Long updateBy;

    @Schema(description = "最后修改时间")
    private LocalDateTime updateTime;

    @Schema(description = "乐观锁")
    private Integer version;
}

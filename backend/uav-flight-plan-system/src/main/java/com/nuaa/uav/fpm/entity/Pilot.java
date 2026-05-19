package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 驾驶员实体类
 */
@Data
@Schema(description = "驾驶员信息")
public class Pilot {
    @Schema(description = "驾驶员ID", example = "1")
    private Long pilotId;
    
    @Schema(description = "姓名", example = "李四")
    private String pilotName;
    
    @Schema(description = "执照编号", example = "PLT20240001")
    private String licenseNo;
    
    @Schema(description = "电话", example = "13900139000")
    private String phone;

    @Schema(description = "关联的系统用户ID", example = "1")
    private Long userId;

    @Schema(description = "累计计划数", example = "0")
    private Integer totalPlanCount = 0;

    @Schema(description = "待审批数", example = "0")
    private Integer pendingCount = 0;

    @Schema(description = "已通过数", example = "0")
    private Integer approvedCount = 0;

    @Schema(description = "空域校验数", example = "0")
    private Integer airspaceCheckCount = 0;
}

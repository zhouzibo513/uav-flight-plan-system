package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "空域校验结果")
public class ValidateAirspaceResponse {
    private boolean allowed;
    private List<ConflictZone> conflicts;

    @Data
    public static class ConflictZone {
        private Long zoneId;
        private String zoneName;
        private String remark;
    }
}

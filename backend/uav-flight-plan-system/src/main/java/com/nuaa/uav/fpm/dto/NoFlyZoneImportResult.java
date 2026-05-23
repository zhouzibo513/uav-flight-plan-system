package com.nuaa.uav.fpm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "禁飞区KML导入结果")
public class NoFlyZoneImportResult {
    @Schema(description = "总解析面数量")
    private int totalCount;

    @Schema(description = "导入成功数量")
    private int successCount;

    @Schema(description = "导入失败数量")
    private int failCount;

    @Schema(description = "失败原因列表")
    private List<String> errors = new ArrayList<>();

    public void addSuccess() {
        this.totalCount++;
        this.successCount++;
    }

    public void addFailure(String error) {
        this.totalCount++;
        this.failCount++;
        if (error != null && !error.isBlank()) {
            this.errors.add(error);
        }
    }
}

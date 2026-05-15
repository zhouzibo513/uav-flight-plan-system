package com.nuaa.uav.fpm.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 备份记录实体类
 */
@Data
@Schema(description = "备份记录信息")
public class BackupRecord {
    @Schema(description = "备份ID", example = "1")
    private Long backupId;
    
    @Schema(description = "备份类型：0-全量 1-增量", example = "0")
    private Integer backupType;
    
    @Schema(description = "备份时间", example = "2024-01-01T02:00:00")
    private LocalDateTime backupTime;
    
    @Schema(description = "文件路径", example = "/backup/full_20240101.sql")
    private String filePath;
    
    @Schema(description = "文件大小(字节)", example = "1048576")
    private Long fileSize;
    
    @Schema(description = "状态：0-成功 1-失败", example = "0")
    private Integer status;
}

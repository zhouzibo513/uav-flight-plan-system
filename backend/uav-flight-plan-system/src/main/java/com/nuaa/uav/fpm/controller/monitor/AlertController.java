package com.nuaa.uav.fpm.controller.monitor;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.entity.AlertRecord;
import com.nuaa.uav.fpm.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 告警记录 API
 */
@Tag(name = "告警记录管理", description = "告警查询、确认、解决")
@RestController
@RequestMapping("/api/monitor")
public class AlertController {

    @Autowired
    private AlertService alertService;

    @Operation(summary = "分页查询告警记录")
    @GetMapping("/alerts")
    public Result<PageResult<AlertRecord>> pageAlerts(
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Integer alertType,
            @RequestParam(required = false) String uavCode,
            @RequestParam(required = false) Integer handleStatus,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        return Result.ok(alertService.pageAlerts(pageNum, pageSize, alertType, uavCode, handleStatus, startTime, endTime));
    }

    @Operation(summary = "获取告警统计")
    @GetMapping("/alerts/stats")
    public Result<Map<String, Long>> getStats() {
        return Result.ok(alertService.getStats());
    }

    @Operation(summary = "获取告警详情")
    @GetMapping("/alerts/{alertId}")
    public Result<AlertRecord> getDetail(@PathVariable Long alertId) {
        return Result.ok(alertService.getDetail(alertId));
    }

    @Operation(summary = "确认告警")
    @PostMapping("/alerts/{alertId}/confirm")
    public Result<Void> confirmAlert(@PathVariable Long alertId,
                                      @RequestBody(required = false) Map<String, String> body) {
        String processor = body != null ? body.getOrDefault("processor", "监控员") : "监控员";
        String remark = body != null ? body.getOrDefault("remark", "") : "";
        alertService.confirmAlert(alertId, processor, remark);
        return Result.ok();
    }

    @Operation(summary = "解决告警")
    @PostMapping("/alerts/{alertId}/resolve")
    public Result<Void> resolveAlert(@PathVariable Long alertId,
                                      @RequestBody(required = false) Map<String, String> body) {
        String processor = body != null ? body.getOrDefault("processor", "监控员") : "监控员";
        String remark = body != null ? body.getOrDefault("remark", "") : "";
        alertService.resolveAlert(alertId, processor, remark);
        return Result.ok();
    }
}

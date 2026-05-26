package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.entity.AlertRecord;
import com.nuaa.uav.fpm.mapper.AlertRecordMapper;
import com.nuaa.uav.fpm.mapper.FlightPlanMapper;
import com.nuaa.uav.fpm.simulation.FlightTelemetry;
import com.nuaa.uav.fpm.util.GeoUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 告警服务：生成告警、查询告警、处理告警
 */
@Slf4j
@Service
public class AlertService {

    // 告警类型常量
    private static final int ALERT_AREA_OUT = 1;      // 超区域
    private static final int ALERT_LOW_BATTERY = 3;   // 低电量
    private static final int ALERT_SIGNAL_LOSS = 4;   // 信号丢失
    private static final int ALERT_FAULT = 5;         // 故障

    // 触发阈值
    private static final int LOW_BATTERY_THRESHOLD = 10;   // 电量低于 10% 告警
    private static final double SIGNAL_LOSS_PROB = 0.003;  // 信号丢失概率 ~0.3%/tick
    private static final double FAULT_PROB = 0.001;        // 故障概率 ~0.1%/tick

    // 每架无人机每种告警类型的冷却 tick 数（防止刷屏）
    private static final int COOLDOWN_TICKS = 30;
    private final Map<String, Integer> lastAlertTick = new HashMap<>();

    @Autowired
    private AlertRecordMapper alertRecordMapper;

    @Autowired
    private FlightPlanMapper flightPlanMapper;

    /**
     * 每 tick 调用一次，检查并生成告警
     * @param planId 计划ID
     * @param uavCode 无人机编号
     * @param telemetry 当前遥测数据
     */
    public void checkAlerts(Long planId, String uavCode, FlightTelemetry telemetry) {
        // 超区域告警
        checkAreaOut(planId, uavCode, telemetry);

        // 低电量告警
        if (telemetry.getBattery() <= LOW_BATTERY_THRESHOLD) {
            tryCreateAlert(planId, uavCode, ALERT_LOW_BATTERY,
                    "无人机电量低于10%（当前：" + telemetry.getBattery() + "%），请通知操作员及时返航");
        }

        // 信号丢失告警（概率触发）
        if (ThreadLocalRandom.current().nextDouble() < SIGNAL_LOSS_PROB) {
            tryCreateAlert(planId, uavCode, ALERT_SIGNAL_LOSS,
                    "无人机信号异常丢失，已持续数秒，请确认是否受到干扰");
        }

        // 故障告警（概率触发）
        if (ThreadLocalRandom.current().nextDouble() < FAULT_PROB) {
            tryCreateAlert(planId, uavCode, ALERT_FAULT,
                    "无人机姿态异常，疑似发生故障，请立即排查");
        }
    }

    // 检查无人机轨迹点是否超出飞行区域
    private void checkAreaOut(Long planId, String uavCode, FlightTelemetry telemetry) {
        if (telemetry.getLongitude() == null || telemetry.getLatitude() == null) {
            return;
        }
        String wkt = flightPlanMapper.findFlightAreaWkt(planId);
        if (wkt == null || wkt.isBlank()) {
            return; // 计划未定义飞行区域，跳过检查
        }
        List<double[]> polygon = GeoUtil.parsePolygonWkt(wkt);
        if (polygon == null || polygon.size() < 3) {
            return;
        }
        double lng = telemetry.getLongitude().doubleValue();
        double lat = telemetry.getLatitude().doubleValue();
        if (!GeoUtil.pointInPolygon(lng, lat, polygon)) {
            tryCreateAlert(planId, uavCode, ALERT_AREA_OUT,
                    "无人机超出飞行区域！当前位置: (" + lng + ", " + lat + ")");
        }
    }

    private void tryCreateAlert(Long planId, String uavCode, int alertType, String detail) {
        String key = planId + ":" + alertType;
        int currentTick = lastAlertTick.getOrDefault(key, -COOLDOWN_TICKS);
        if (Math.abs(currentTick) < COOLDOWN_TICKS) {
            // 冷却中，跳过
            return;
        }

        // 检查是否已有同类型未处理告警
        int existing = alertRecordMapper.countUnresolvedByPlanAndType(planId, alertType);
        if (existing > 0) {
            return; // 已存在未处理告警，不重复生成
        }

        AlertRecord record = new AlertRecord();
        record.setPlanId(planId);
        record.setUavCode(uavCode);
        record.setAlertType(alertType);
        record.setAlertDetail(detail);
        record.setHandleStatus(0); // 未处理
        record.setTriggerTime(LocalDateTime.now());

        alertRecordMapper.insert(record);
        lastAlertTick.put(key, 0);
        log.info("生成告警: planId={}, uavCode={}, type={}, detail={}", planId, uavCode, alertType, detail);
    }

    /**
     * 累加冷却计数（由外部每 tick 调用）
     */
    public void tickCooldown() {
        lastAlertTick.replaceAll((k, v) -> v + 1);
    }

    // ==================== 查询 ====================

    public PageResult<AlertRecord> pageAlerts(Integer pageNum, Integer pageSize,
                                               Integer alertType, String uavCode,
                                               Integer handleStatus,
                                               String startTime, String endTime) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 20 : Math.min(pageSize, 100);
        long offset = (long) (safePageNum - 1) * safePageSize;

        long total = alertRecordMapper.countAlerts(alertType, uavCode, handleStatus, startTime, endTime);
        List<AlertRecord> records = total == 0
                ? Collections.emptyList()
                : alertRecordMapper.pageAlerts(offset, safePageSize, alertType, uavCode, handleStatus, startTime, endTime);

        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    public Map<String, Long> getStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("total", alertRecordMapper.countAlerts(null, null, null, null, null));
        stats.put("pending", alertRecordMapper.countByHandleStatus(0));
        stats.put("confirmed", alertRecordMapper.countByHandleStatus(1));
        stats.put("resolved", alertRecordMapper.countByHandleStatus(2));
        return stats;
    }

    public AlertRecord getDetail(Long alertId) {
        return alertRecordMapper.findById(alertId);
    }

    // ==================== 处理 ====================

    public void confirmAlert(Long alertId, String processor, String remark) {
        AlertRecord record = alertRecordMapper.findById(alertId);
        if (record == null) {
            throw new RuntimeException("告警记录不存在: " + alertId);
        }
        if (record.getHandleStatus() != null && record.getHandleStatus() != 0) {
            throw new RuntimeException("该告警已处理，无法重复确认");
        }
        alertRecordMapper.updateHandleStatus(alertId, 1, processor, remark);
    }

    public void resolveAlert(Long alertId, String processor, String remark) {
        AlertRecord record = alertRecordMapper.findById(alertId);
        if (record == null) {
            throw new RuntimeException("告警记录不存在: " + alertId);
        }
        if (record.getHandleStatus() != null && record.getHandleStatus() == 2) {
            throw new RuntimeException("该告警已解决，无需重复操作");
        }
        alertRecordMapper.updateHandleStatus(alertId, 2, processor, remark);
    }
}

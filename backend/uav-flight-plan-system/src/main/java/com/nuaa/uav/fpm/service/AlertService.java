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
    private static final int ALERT_AREA_OUT = 1;        // 超区域
    private static final int ALERT_HEIGHT_EXCEED = 2;   // 超高度
    private static final int ALERT_LOW_BATTERY = 3;     // 低电量
    private static final int ALERT_SIGNAL_LOSS = 4;     // 信号丢失
    private static final int ALERT_FAULT = 5;           // 故障

    // 触发阈值
    private static final int LOW_BATTERY_THRESHOLD = 10;      // 电量低于 10% 告警
    private static final double HEIGHT_EXCEED_RATIO = 1.25;   // 实际高度超过计划高度 25% 告警
    private static final double SIGNAL_LOSS_PROB = 0.003;     // 信号丢失概率 ~0.3%/tick
    private static final double FAULT_PROB = 0.001;           // 故障概率 ~0.1%/tick

    // 冷却时间（毫秒），防止同一告警刷屏
    private static final long COOLDOWN_MS = 10_000;
    private final Map<String, Long> lastAlertTime = new HashMap<>();

    // 计划飞行高度缓存
    private final Map<Long, java.math.BigDecimal> planHeightCache = new HashMap<>();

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

        // 超高度告警
        checkHeightExceed(planId, uavCode, telemetry);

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

    // 检查飞行高度是否超过计划批准高度
    private void checkHeightExceed(Long planId, String uavCode, FlightTelemetry telemetry) {
        if (telemetry.getHeight() == null) {
            return;
        }
        java.math.BigDecimal planHeight = planHeightCache.computeIfAbsent(planId, id -> {
            var plan = flightPlanMapper.findById(id);
            return plan != null ? plan.getFlightHeight() : java.math.BigDecimal.ZERO;
        });
        if (planHeight.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return;
        }
        double threshold = planHeight.doubleValue() * HEIGHT_EXCEED_RATIO;
        if (telemetry.getHeight().doubleValue() > threshold) {
            tryCreateAlert(planId, uavCode, ALERT_HEIGHT_EXCEED,
                    "无人机飞行高度超标！当前高度: " + telemetry.getHeight()
                    + "m，计划批准高度: " + planHeight + "m");
        }
    }

    private void tryCreateAlert(Long planId, String uavCode, int alertType, String detail) {
        String key = planId + ":" + alertType;
        long now = System.currentTimeMillis();
        Long last = lastAlertTime.get(key);
        if (last != null && (now - last) < COOLDOWN_MS) {
            return; // 冷却中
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
        lastAlertTime.put(key, now);
        log.info("生成告警: planId={}, uavCode={}, type={}, detail={}", planId, uavCode, alertType, detail);
    }

    /**
     * 冷却计数（已改为时间戳方式，此方法保留以兼容调用方）
     */
    public void tickCooldown() {
        // cooldown is now timestamp-based, no per-tick increment needed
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

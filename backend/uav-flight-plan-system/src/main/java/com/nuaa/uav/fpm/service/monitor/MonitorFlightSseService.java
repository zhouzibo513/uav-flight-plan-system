package com.nuaa.uav.fpm.service.monitor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nuaa.uav.fpm.dto.simulation.SimulationStatusVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 监控页面 SSE 推送服务
 * 将所有活跃飞行遥测数据推送给所有连接的监控客户端
 */
@Service
public class MonitorFlightSseService {

    private static final Logger log = LoggerFactory.getLogger(MonitorFlightSseService.class);
    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final ObjectMapper objectMapper;

    public MonitorFlightSseService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /** 创建一个 SSE 连接 */
    public SseEmitter createEmitter() {
        SseEmitter emitter = new SseEmitter(0L); // 无超时

        // 发送初始连接事件
        try {
            emitter.send(SseEmitter.event().name("connected").data("{\"message\":\"connected\"}"));
        } catch (IOException e) {
            // ignore
        }

        emitters.add(emitter);
        log.info("监控SSE客户端接入, 当前连接数: {}", emitters.size());

        emitter.onCompletion(() -> {
            emitters.remove(emitter);
            log.info("监控SSE客户端断开, 剩余连接: {}", emitters.size());
        });
        emitter.onTimeout(() -> {
            emitters.remove(emitter);
            log.info("监控SSE客户端超时, 剩余连接: {}", emitters.size());
        });
        emitter.onError(e -> {
            emitters.remove(emitter);
            log.debug("监控SSE客户端异常, 剩余连接: {}", emitters.size());
        });

        return emitter;
    }

    /** 向所有连接的客户端推送一批遥测状态 */
    public void broadcastStatus(List<SimulationStatusVO> statusList) {
        if (emitters.isEmpty()) return;
        try {
            String json = objectMapper.writeValueAsString(statusList);
            if (json == null) return;
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().name("telemetry").data(json));
                } catch (IOException e) {
                    emitters.remove(emitter);
                }
            }
        } catch (IOException e) {
            log.error("广播遥测数据失败", e);
        }
    }

    /** 获取当前连接数 */
    public int getClientCount() {
        return emitters.size();
    }
}

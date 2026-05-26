package com.nuaa.uav.fpm.messaging;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * SSE 连接管理 —— 按用户分组
 *
 * 每个用户可以有多个 SSE 连接（多标签页），发消息时只推送给指定用户
 */
@Service
public class NotificationSseService {

    private static final Logger log = LoggerFactory.getLogger(NotificationSseService.class);
    private final ConcurrentHashMap<Long, CopyOnWriteArrayList<SseEmitter>> userEmitters = new ConcurrentHashMap<>();

    @PostConstruct
    public void startHeartbeat() {
        ScheduledExecutorService heartbeat = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "sse-heartbeat");
            t.setDaemon(true);
            return t;
        });
        heartbeat.scheduleAtFixedRate(this::sendHeartbeat, 15, 15, TimeUnit.SECONDS);
    }

    private void sendHeartbeat() {
        for (var entry : userEmitters.entrySet()) {
            List<SseEmitter> emitters = entry.getValue();
            if (emitters == null) continue;
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().name("heartbeat").data(""));
                } catch (IOException e) {
                    remove(entry.getKey(), emitter);
                }
            }
        }
    }

    /** 为用户创建一个 SSE 连接 */
    public SseEmitter createEmitter(Long userId) {
        SseEmitter emitter = new SseEmitter(0L);
        userEmitters.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        log.info("用户 {} 上线, 当前连接数: {}", userId, userEmitters.get(userId).size());

        emitter.onCompletion(() -> remove(userId, emitter));
        emitter.onTimeout(() -> remove(userId, emitter));
        emitter.onError(e -> remove(userId, emitter));

        return emitter;
    }

    /** 向指定用户推送消息 */
    public void sendToUser(Long userId, String message) {
        String safeMessage = message == null ? "" : message;
        List<SseEmitter> emitters = userEmitters.get(userId);
        if (emitters == null || emitters.isEmpty()) {
            log.debug("用户 {} 不在线，消息丢弃: {}", userId, safeMessage);
            return;
        }
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("notification").data(safeMessage));
            } catch (IOException e) {
                remove(userId, emitter);
            }
        }
    }

    /** 获取在线连接数 */
    public int getClientCount(Long userId) {
        List<SseEmitter> list = userEmitters.get(userId);
        return list == null ? 0 : list.size();
    }

    public int getTotalClientCount() {
        return userEmitters.values().stream().mapToInt(List::size).sum();
    }

    private void remove(Long userId, SseEmitter emitter) {
        List<SseEmitter> emitters = userEmitters.get(userId);
        if (emitters != null) {
            emitters.remove(emitter);
            log.debug("用户 {} 离线, 剩余连接: {}", userId, emitters.size());
        }
    }
}

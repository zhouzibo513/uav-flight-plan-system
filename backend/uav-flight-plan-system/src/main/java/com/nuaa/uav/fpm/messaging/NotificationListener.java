package com.nuaa.uav.fpm.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 消息消费者 —— 从队列取消息，推送给指定用户的 SSE
 *
 * 消息格式（JSON）：{"userId": 5, "content": "消息内容"}
 * 解析后调用 sseService.sendToUser(userId, content) 推送到前端
 */
@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
    private final NotificationSseService sseService;
    private final ObjectMapper objectMapper;

    public NotificationListener(NotificationSseService sseService, ObjectMapper objectMapper) {
        this.sseService = sseService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_NOTIFICATION)
    public void onMessage(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            Long userId = json.get("userId").asLong();
            String content = objectMapper.writeValueAsString(json);

            log.info("收到通知 -> 用户{}: {}", userId, content);
            sseService.sendToUser(userId, content);

        } catch (Exception e) {
            log.error("消息处理失败: {}", message, e);
        }
    }
}

package com.nuaa.uav.fpm.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 消息发布器
 *
 * 用法：
 *   publisher.sendToUser(5L, "你好");   // 发给指定用户
 *   publisher.send("notification.info", "你好");  // 按路由键发
 */
@Service
public class MessagePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public MessagePublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    /** 通过交换机 + 路由键发送 */
    public void send(String routingKey, Object message) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, routingKey, message);
    }

    /**
     * 发送消息给指定用户
     * 消息体包含 userId，消费者会根据 userId 推送到对应用户的 SSE
     */
    public void sendToUser(Long userId, Object content) {
        try {
            String json = objectMapper.writeValueAsString(Map.of(
                    "userId", userId,
                    "content", content
            ));
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "notification.info", json);
        } catch (Exception e) {
            throw new RuntimeException("发送消息失败", e);
        }
    }
}

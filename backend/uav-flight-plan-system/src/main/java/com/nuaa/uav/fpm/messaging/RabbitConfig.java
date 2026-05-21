package com.nuaa.uav.fpm.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 交换机和队列定义
 *
 * 所有通知共用同一个队列，消息体里带 userId
 * 消费者根据 userId 推送到对应用户的 SSE，实现按用户推送
 *
 * ─── 一个队列就够了，不需要每个用户一个队列 ───
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "boot.exchange";

    public static final String QUEUE_NOTIFICATION = "queue.notification";
    public static final String RK_NOTIFICATION    = "notification.*";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE_NOTIFICATION, true);
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue()).to(exchange()).with(RK_NOTIFICATION);
    }
}

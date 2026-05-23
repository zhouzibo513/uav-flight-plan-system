package com.nuaa.uav.fpm.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 定时演示 —— 每秒向用户 5 发一条消息
 *
 * 前端用 userId=5 登录后就能实时收到
 */
@Component
@ConditionalOnProperty(prefix = "app.scheduler", name = "enabled", havingValue = "true", matchIfMissing = false)
public class ScheduledPublisher {

    private static final Logger log = LoggerFactory.getLogger(ScheduledPublisher.class);
    private final MessagePublisher publisher;
    private final AtomicLong seq = new AtomicLong(0);

    public ScheduledPublisher(MessagePublisher publisher) {
        this.publisher = publisher;
    }

    @Scheduled(fixedRate = 1000)
    public void publishEverySecond() {
        long n = seq.incrementAndGet();
        String time = LocalTime.now().toString();
        publisher.sendToUser(5L, String.format("定时消息 #%d (%s)", n, time));
        log.info("→ 已发送给用户5: #{}", n);
    }
}

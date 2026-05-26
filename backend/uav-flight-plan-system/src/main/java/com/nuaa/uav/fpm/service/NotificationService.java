package com.nuaa.uav.fpm.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.entity.Notification;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.NotificationMapper;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.messaging.MessagePublisher;
import com.nuaa.uav.fpm.messaging.NotificationSseService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationMapper notificationMapper;
    private final UserMapper userMapper;
    private final MessagePublisher messagePublisher;
    private final NotificationSseService sseService;
    private final ObjectMapper objectMapper;

    @Transactional
    public Notification sendToUser(NotificationSendRequest request) {
        if (request == null) {
            throw new RuntimeException("请求不能为空");
        }
        if (request.getUserId() == null) {
            throw new RuntimeException("接收人不能为空");
        }

        User user = userMapper.findById(request.getUserId());
        if (user == null) {
            throw new RuntimeException("接收用户不存在");
        }

        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setTitle(request.getTitle().trim());
        notification.setContent(request.getContent().trim());
        notification.setType(request.getType() == null ? 0 : request.getType());
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());

        int rows = notificationMapper.insert(notification);
        if (rows <= 0 || notification.getNotifId() == null) {
            throw new RuntimeException("保存通知失败");
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("notifId", notification.getNotifId());
        payload.put("userId", notification.getUserId());
        payload.put("title", notification.getTitle());
        payload.put("content", notification.getContent());
        payload.put("type", notification.getType());
        payload.put("createTime", notification.getCreateTime());
        messagePublisher.sendToUser(notification.getUserId(), payload);
        deferPushSse(notification.getUserId(), payload);
        return notification;
    }

    public PageResult<Notification> pageMyNotifications(Long userId, Integer pageNum, Integer pageSize) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        long total = notificationMapper.countByUserId(userId);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<Notification> records = total == 0
                ? java.util.Collections.emptyList()
                : notificationMapper.findPageByUserId(userId, offset, safePageSize);
        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    public long unreadCount(Long userId) {
        return notificationMapper.countUnreadByUserId(userId);
    }

    @Transactional
    public void markAsRead(Long userId, Long notifId) {
        if (notifId == null) {
            throw new RuntimeException("notifId 不能为空");
        }
        int rows = notificationMapper.markAsRead(notifId, userId);
        if (rows <= 0) {
            throw new RuntimeException("标记已读失败或记录不存在");
        }
    }

    /**
     * 向全体活跃用户发送通知
     */
    @Transactional
    public int sendToAllUsers(String title, String content, Integer type) {
        if (title == null || title.isBlank()) throw new RuntimeException("标题不能为空");
        if (content == null || content.isBlank()) throw new RuntimeException("内容不能为空");

        List<Map<String, Object>> users = userMapper.findAllSimpleUsers();
        if (users.isEmpty()) {
            throw new RuntimeException("没有可接收的用户");
        }

        int count = 0;
        for (Map<String, Object> user : users) {
            Long userId = ((Number) user.get("userId")).longValue();
            Notification notification = new Notification();
            notification.setUserId(userId);
            notification.setTitle(title.trim());
            notification.setContent(content.trim());
            notification.setType(type == null ? 0 : type);
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());

            int rows = notificationMapper.insert(notification);
            if (rows > 0 && notification.getNotifId() != null) {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("notifId", notification.getNotifId());
                payload.put("userId", notification.getUserId());
                payload.put("title", notification.getTitle());
                payload.put("content", notification.getContent());
                payload.put("type", notification.getType());
                payload.put("createTime", notification.getCreateTime());
                messagePublisher.sendToUser(userId, payload);
                deferPushSse(userId, payload);
                count++;
            }
        }
        return count;
    }

    public List<Map<String, Object>> getAllSimpleUsers() {
        return userMapper.findAllSimpleUsers();
    }

    /**
     * 将 SSE 推送延迟到当前事务提交后执行，避免前端立即查询时读不到未提交的数据。
     * 如果当前没有事务，则直接推送。
     */
    private void deferPushSse(Long userId, Map<String, Object> payload) {
        Runnable task = () -> {
            try {
                String json = objectMapper.writeValueAsString(Map.of("userId", userId, "content", payload));
                sseService.sendToUser(userId, json);
            } catch (Exception e) {
                log.warn("SSE 直推失败 userId={}: {}", userId, e.getMessage());
            }
        };

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run();
        }
    }
}
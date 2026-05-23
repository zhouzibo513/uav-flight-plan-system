package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.entity.Notification;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.NotificationMapper;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.messaging.MessagePublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationMapper notificationMapper;
    private final UserMapper userMapper;
    private final MessagePublisher messagePublisher;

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
}
package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.entity.Notification;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.NotificationMapper;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.messaging.MessagePublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MessagePublisher messagePublisher;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void sendToUserShouldPersistAndPublish() {
        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(7L);
        request.setTitle("  标题  ");
        request.setContent("  内容  ");
        request.setType(0);

        User user = new User();
        user.setUserId(7L);
        when(userMapper.findById(7L)).thenReturn(user);
        when(notificationMapper.insert(any(Notification.class))).thenAnswer(invocation -> {
            Notification notification = invocation.getArgument(0);
            notification.setNotifId(99L);
            return 1;
        });

        Notification notification = notificationService.sendToUser(request);

        assertNotNull(notification);
        assertEquals(99L, notification.getNotifId());
        assertEquals(7L, notification.getUserId());
        assertEquals("标题", notification.getTitle());
        assertEquals("内容", notification.getContent());
        verify(messagePublisher).sendToUser(eq(7L), any());

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).insert(captor.capture());
        assertEquals(7L, captor.getValue().getUserId());
        assertEquals("标题", captor.getValue().getTitle());
        assertEquals("内容", captor.getValue().getContent());
        assertEquals(0, captor.getValue().getIsRead());
    }

    @Test
    void sendToUserShouldRejectMissingTargetUser() {
        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(7L);
        request.setTitle("标题");
        request.setContent("内容");

        when(userMapper.findById(7L)).thenReturn(null);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> notificationService.sendToUser(request));
        assertEquals("接收用户不存在", exception.getMessage());
        verify(notificationMapper, never()).insert(any());
        verify(messagePublisher, never()).sendToUser(anyLong(), any());
    }

    @Test
    void pageMyNotificationsShouldReturnPagedResult() {
        when(notificationMapper.countByUserId(8L)).thenReturn(2L);
        Notification first = new Notification();
        first.setNotifId(2L);
        Notification second = new Notification();
        second.setNotifId(1L);
        when(notificationMapper.findPageByUserId(8L, 0L, 10)).thenReturn(List.of(first, second));

        PageResult<Notification> result = notificationService.pageMyNotifications(8L, 1, 10);

        assertEquals(2L, result.getTotal());
        assertEquals(1, result.getPageNum());
        assertEquals(10, result.getPageSize());
        assertEquals(2, result.getRecords().size());
        verify(notificationMapper).findPageByUserId(8L, 0L, 10);
    }

    @Test
    void markAsReadShouldFailWhenNoRowAffected() {
        when(notificationMapper.markAsRead(11L, 8L)).thenReturn(0);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> notificationService.markAsRead(8L, 11L));
        assertEquals("标记已读失败或记录不存在", exception.getMessage());
    }
}
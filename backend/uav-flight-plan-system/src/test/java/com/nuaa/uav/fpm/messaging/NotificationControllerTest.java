package com.nuaa.uav.fpm.messaging;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.entity.Notification;
import com.nuaa.uav.fpm.security.AuthenticatedUser;
import com.nuaa.uav.fpm.service.NotificationService;
import com.nuaa.uav.fpm.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private UserService userService;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    void sendToUserShouldAllowAdmin() {
        AuthenticatedUser principal = new AuthenticatedUser(1L, "admin", "ADMIN");
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(9L);
        request.setTitle("标题");
        request.setContent("内容");

        Notification notification = new Notification();
        notification.setNotifId(100L);
        when(notificationService.sendToUser(any(NotificationSendRequest.class))).thenReturn(notification);

        Result<Notification> result = notificationController.sendToUser(principal, authentication, request);

        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(100L, result.getData().getNotifId());
    }

    @Test
    void sendToUserShouldRejectNonAdmin() {
        AuthenticatedUser principal = new AuthenticatedUser(2L, "operator", "OPERATOR");
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(9L);
        request.setTitle("标题");
        request.setContent("内容");

        Result<Notification> result = notificationController.sendToUser(principal, authentication, request);

        assertEquals(403, result.getCode());
        assertEquals("角色不匹配", result.getMessage());
    }

    @Test
    void myNotificationsShouldReturnPageResult() {
        AuthenticatedUser principal = new AuthenticatedUser(3L, "operator", "OPERATOR");
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);

        PageResult<Notification> pageResult = new PageResult<>(1L, 1, 10, java.util.List.of());
        when(notificationService.pageMyNotifications(3L, 1, 10)).thenReturn(pageResult);

        Result<PageResult<Notification>> result = notificationController.myNotifications(principal, authentication, 1, 10);

        assertEquals(200, result.getCode());
        assertEquals(1L, result.getData().getTotal());
    }

    @Test
    void unreadCountShouldReturnCountMap() {
        AuthenticatedUser principal = new AuthenticatedUser(3L, "operator", "OPERATOR");
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(notificationService.unreadCount(3L)).thenReturn(5L);

        Result<Map<String, Long>> result = notificationController.unreadCount(principal, authentication);

        assertEquals(200, result.getCode());
        assertEquals(5L, result.getData().get("unreadCount"));
    }

    @Test
    void markAsReadShouldReturnOk() {
        AuthenticatedUser principal = new AuthenticatedUser(3L, "operator", "OPERATOR");
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);

        Result<Void> result = notificationController.markAsRead(principal, authentication, 11L);

        assertEquals(200, result.getCode());
    }
}
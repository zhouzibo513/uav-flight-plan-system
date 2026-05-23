package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.UpdateProfileRequest;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.UserPageItem;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.mapper.RoleMapper;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.mapper.UserRoleMapper;
import com.nuaa.uav.fpm.util.JwtUtil;
import com.nuaa.uav.fpm.util.RedissonLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private TokenService tokenService;

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private UserRoleMapper userRoleMapper;

    @Mock
    private PilotMapper pilotMapper;

    @Mock
    private RedissonLock redissonLock;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private UserService userService;

    @Test
    void updateProfile_shouldSendNotificationAfterSuccess() {
        User user = new User();
        user.setUserId(1L);
        user.setRealName("旧姓名");
        user.setPhone("13800000000");
        user.setEmail("old@example.com");
        when(userMapper.findById(1L)).thenReturn(user);
        when(userMapper.updateProfile(eq(1L), eq("新姓名"), eq("13900000000"), eq("new@example.com"))).thenReturn(1);

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setRealName("新姓名");
        request.setPhone("13900000000");
        request.setEmail("new@example.com");

        userService.updateProfile(1L, request);

        ArgumentCaptor<NotificationSendRequest> captor = ArgumentCaptor.forClass(NotificationSendRequest.class);
        verify(notificationService).sendToUser(captor.capture());
        NotificationSendRequest notification = captor.getValue();
        assertEquals(1L, notification.getUserId());
        assertEquals("个人资料更新成功", notification.getTitle());
        assertEquals("您已修改个人资料：真实姓名、手机号、邮箱。", notification.getContent());
        assertEquals(Integer.valueOf(0), notification.getType());
    }

    @Test
    void updateProfile_shouldIgnoreNotificationFailure() {
        User user = new User();
        user.setUserId(2L);
        user.setRealName("旧姓名");
        user.setPhone("13800000000");
        user.setEmail("old@example.com");
        when(userMapper.findById(2L)).thenReturn(user);
        when(userMapper.updateProfile(eq(2L), eq("新姓名"), isNull(), isNull())).thenReturn(1);
        doThrow(new RuntimeException("通知失败")).when(notificationService).sendToUser(any(NotificationSendRequest.class));

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setRealName("新姓名");

        assertDoesNotThrow(() -> userService.updateProfile(2L, request));
    }

    @Test
    void pageUsers_shouldReturnPagedUserRows() {
        UserPageItem item = new UserPageItem();
        item.setUserId(10L);
        item.setUsername("admin");
        item.setRealName("系统管理员");
        item.setPhone("13800000000");
        item.setEmail("admin@example.com");
        item.setRoleCode("ADMIN");
        item.setRoleName("系统管理员");
        item.setStatus(1);
        item.setCreateTime(LocalDateTime.of(2024, 1, 1, 0, 0));

        when(userMapper.countPageUsers("adm", "ADMIN", 1)).thenReturn(1L);
        when(userMapper.findPageUsers("adm", "ADMIN", 1, 0L, 10)).thenReturn(List.of(item));

        PageResult<UserPageItem> result = userService.pageUsers(1, 10, " adm ", " ADMIN ", 1);

        assertNotNull(result);
        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getPageNum());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getRecords().size());
        assertEquals("admin", result.getRecords().get(0).getUsername());
        verify(userMapper).countPageUsers("adm", "ADMIN", 1);
        verify(userMapper).findPageUsers("adm", "ADMIN", 1, 0L, 10);
    }

    @Test
    void freezeUser_shouldDisableNonAdminUserAndRevokeToken() {
        User user = new User();
        user.setUserId(30L);
        user.setRoleCode("OPERATOR");
        when(userMapper.findById(30L)).thenReturn(user);
        when(userMapper.updateStatus(30L, 0)).thenReturn(1);

        userService.freezeUser(30L);

        verify(userMapper).updateStatus(30L, 0);
        verify(tokenService).deleteToken(30L);
    }

    @Test
    void freezeUser_shouldAllowAdminAccount() {
        User user = new User();
        user.setUserId(31L);
        user.setRoleCode("ADMIN");
        when(userMapper.findById(31L)).thenReturn(user);
        when(userMapper.updateStatus(31L, 0)).thenReturn(1);

        userService.freezeUser(31L);

        verify(userMapper).updateStatus(31L, 0);
        verify(tokenService).deleteToken(31L);
    }

    @Test
    void freezeUser_shouldRejectUserIdOne() {
        RuntimeException ex = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
                () -> userService.freezeUser(1L));

        assertEquals("系统管理员账号不能被冻结", ex.getMessage());
    }
}

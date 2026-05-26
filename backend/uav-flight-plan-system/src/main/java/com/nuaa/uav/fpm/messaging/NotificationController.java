package com.nuaa.uav.fpm.messaging;

import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.entity.Notification;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.security.AuthenticatedUser;
import com.nuaa.uav.fpm.service.NotificationService;
import com.nuaa.uav.fpm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 消息通知接口
 *
 * 发送通知时先落库，再通过 RabbitMQ 推送到对应用户的 SSE 连接。
 */
@Tag(name = "消息通知", description = "消息通知相关接口")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @Operation(summary = "发送消息通知给指定用户", description = "先落库再通过RabbitMQ推送给对应用户")
    @OperationLogRecord(operation = "NOTIFICATION_SEND", logArgs = true)
    @PostMapping("/sendToUser")
    public Result<Notification> sendToUser(@AuthenticationPrincipal Object principal,
                                           Authentication authentication,
                                           @Valid @RequestBody NotificationSendRequest request) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long currentUserId = resolveCurrentUserId(principal, authentication);
        if (currentUserId == null) {
            return Result.error(401, "未认证");
        }

        String role = resolveRole(principal, authentication);
        if (role == null) {
            User user = userService.getUserById(currentUserId);
            role = user == null ? null : user.getRoleCode();
        }
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            return Result.error(403, "角色不匹配");
        }

        try {
            return Result.ok(notificationService.sendToUser(request));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取当前用户的通知列表")
    @GetMapping("/my")
    public Result<PageResult<Notification>> myNotifications(@AuthenticationPrincipal Object principal,
                                                            Authentication authentication,
                                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = resolveCurrentUserId(principal, authentication);
        if (userId == null) {
            return Result.error(401, "未认证");
        }

        return Result.ok(notificationService.pageMyNotifications(userId, pageNum, pageSize));
    }

    @Operation(summary = "获取当前用户未读通知数量")
    @GetMapping("/my/unread-count")
    public Result<Map<String, Long>> unreadCount(@AuthenticationPrincipal Object principal,
                                                 Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = resolveCurrentUserId(principal, authentication);
        if (userId == null) {
            return Result.error(401, "未认证");
        }

        return Result.ok(Map.of("unreadCount", notificationService.unreadCount(userId)));
    }

    @Operation(summary = "向全体用户发送广播通知（管理员）")
    @OperationLogRecord(operation = "NOTIFICATION_BROADCAST", logArgs = true)
    @PostMapping("/broadcast")
    public Result<Map<String, Object>> broadcast(@AuthenticationPrincipal Object principal,
                                                  Authentication authentication,
                                                  @RequestBody Map<String, String> body) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }
        Long currentUserId = resolveCurrentUserId(principal, authentication);
        if (currentUserId == null) return Result.error(401, "未认证");

        String role = resolveRole(principal, authentication);
        if (role == null) {
            User user = userService.getUserById(currentUserId);
            role = user == null ? null : user.getRoleCode();
        }
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            return Result.error(403, "仅管理员可发送广播通知");
        }

        try {
            String title = body.get("title");
            String content = body.get("content");
            Integer type = body.containsKey("type") ? Integer.parseInt(body.get("type")) : 0;
            int count = notificationService.sendToAllUsers(title, content, type);
            return Result.ok(Map.of("sent", count));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "获取所有活跃用户列表（管理员选择接收人用）")
    @GetMapping("/users")
    public Result<java.util.List<java.util.Map<String, Object>>> listUsers(@AuthenticationPrincipal Object principal,
                                                                            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }
        Long currentUserId = resolveCurrentUserId(principal, authentication);
        if (currentUserId == null) return Result.error(401, "未认证");

        String role = resolveRole(principal, authentication);
        if (role == null) {
            User user = userService.getUserById(currentUserId);
            role = user == null ? null : user.getRoleCode();
        }
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            return Result.error(403, "仅管理员可查看用户列表");
        }

        return Result.ok(notificationService.getAllSimpleUsers());
    }

    @Operation(summary = "标记通知已读")
    @OperationLogRecord(operation = "NOTIFICATION_READ", logArgs = true)
    @PutMapping("/{notifId}/read")
    public Result<Void> markAsRead(@AuthenticationPrincipal Object principal,
                                   Authentication authentication,
                                   @PathVariable Long notifId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = resolveCurrentUserId(principal, authentication);
        if (userId == null) {
            return Result.error(401, "未认证");
        }

        try {
            notificationService.markAsRead(userId, notifId);
            return Result.ok();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    private Long resolveCurrentUserId(Object principal, Authentication authentication) {
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getUserId();
        }
        if (authentication == null) {
            return null;
        }
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        return user == null ? null : user.getUserId();
    }

    private String resolveRole(Object principal, Authentication authentication) {
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getRole();
        }
        if (authentication == null) {
            return null;
        }
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        return user == null ? null : user.getRoleCode();
    }
}

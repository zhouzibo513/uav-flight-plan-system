package com.nuaa.uav.fpm.messaging;

import com.nuaa.uav.fpm.security.AuthenticatedUser;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
/**
 * SSE 连接端点
 *
 * 前端连接时从 JWT 拿到 userId，创建该用户的专属 SSE 连接
 */
@Tag(name = "消息通知")
@RestController
@RequestMapping("/api/notifications")
public class NotificationStreamController {

    private final NotificationSseService sseService;

    public NotificationStreamController(NotificationSseService sseService) {
        this.sseService = sseService;
    }
    @Operation(summary = "创建 SSE 连接", description = "创建该用户的专属 SSE 连接")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@AuthenticationPrincipal AuthenticatedUser user) {
        return sseService.createEmitter(user.getUserId());
    }
}

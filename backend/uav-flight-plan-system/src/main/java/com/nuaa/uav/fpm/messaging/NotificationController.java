package com.nuaa.uav.fpm.messaging;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * HTTP 测试接口
 *
 * POST /api/notifications/sendToUser  → {"userId":5, "message":"你好"}
 * POST /api/notifications/test        → {"message":"你好"} 默认发给用户5
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final MessagePublisher publisher;

    public NotificationController(MessagePublisher publisher) {
        this.publisher = publisher;
    }

    @PostMapping("/sendToUser")
    public ResponseEntity<?> sendToUser(@RequestBody Map<String, Object> body) {
        Long userId = body.get("userId") != null
                ? Long.valueOf(body.get("userId").toString())
                : 5L;
        String message = String.valueOf(body.getOrDefault("message", "test"));
        publisher.sendToUser(userId, message);
        return ResponseEntity.ok(Map.of("status", "sent", "userId", userId, "message", message));
    }

    @PostMapping("/test")
    public ResponseEntity<?> sendTest(@RequestBody(required = false) Map<String, Object> body) {
        String message = "test";
        if (body != null && body.get("message") != null) {
            message = String.valueOf(body.get("message"));
        }
        publisher.sendToUser(5L, message);
        return ResponseEntity.ok(Map.of("status", "sent", "userId", 5, "message", message));
    }
}

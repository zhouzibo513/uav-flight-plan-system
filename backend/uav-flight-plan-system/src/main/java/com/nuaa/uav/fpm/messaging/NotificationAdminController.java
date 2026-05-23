package com.nuaa.uav.fpm.messaging;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.Map;
// 管理员接口：查询当前在线的 SSE 客户端数量（总数或指定用户）
@Tag(name = "消息通知")
@RestController
@RequestMapping("/api/notifications")
public class NotificationAdminController {

    private final NotificationSseService sseService;

    public NotificationAdminController(NotificationSseService sseService) {
        this.sseService = sseService;
    }

    @GetMapping("/clients")
    @Operation(summary = "查询在线客户端数量", description = "查询当前在线的 SSE 客户端数量（总数或指定用户）")
    public ResponseEntity<?> clients(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return ResponseEntity.ok(Map.of("userId", userId, "clients", sseService.getClientCount(userId)));
        }
        return ResponseEntity.ok(Map.of("totalClients", sseService.getTotalClientCount()));
    }
}

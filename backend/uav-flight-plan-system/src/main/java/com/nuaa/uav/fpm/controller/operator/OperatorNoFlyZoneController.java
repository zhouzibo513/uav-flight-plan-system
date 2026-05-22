package com.nuaa.uav.fpm.controller.operator;

import com.esotericsoftware.minlog.Log;
import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.ValidateAirspaceRequest;
import com.nuaa.uav.fpm.dto.ValidateAirspaceResponse;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.NoFlyZoneService;
import com.nuaa.uav.fpm.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "禁飞区校验（操作员）", description = "操作员使用的空域校验接口")
@RestController
@RequestMapping("/api/operator/no-fly-zone")

public class OperatorNoFlyZoneController {

    @Autowired
    private NoFlyZoneService noFlyZoneService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Operation(summary = "空域校验：检测给定几何（WKT）与高度是否与现有禁飞区冲突")
    @OperationLogRecord(operation = "NOFLYZONE_VALIDATE", logArgs = true)
    @PostMapping("/validate")
    public Result<ValidateAirspaceResponse> validate(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                                      Authentication authentication,
                                                      @RequestBody ValidateAirspaceRequest req) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");
        Long userId = null;
        String role = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
            role = au.getRole();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) {
                userId = user.getUserId();
                role = userMapper.findRoleCodeByUserId(userId);
            }
        }
        if (userId == null) return Result.error(401, "未认证");

        if (role == null) role = userMapper.findRoleCodeByUserId(userId);
        if (role == null) return Result.error(403, "角色未知");
        // 仅允许操作员或管理员调用
        if (!(role.equalsIgnoreCase("OPERATOR") || role.equalsIgnoreCase("ADMIN"))) {
            sendUserNotification(userId, "空域校验失败", "空域校验失败，原因：仅操作员或管理员可调用", 0);
            return Result.error(403, "仅操作员或管理员可调用");
        }

        try {
            Log.info("开始做空域校验。。。。。。。。。。。。。。。。。");
            ValidateAirspaceResponse resp = noFlyZoneService.validateAirspace(req.getAreaWkt(), req.getAltitude());
            
            if (resp.isAllowed()) {
                sendUserNotification(userId, "空域校验成功", "空域校验成功，结果：通过", 0);
            } else {
                sendUserNotification(userId, "空域校验失败", "空域校验失败，存在冲突空域", 0);
            }

            Log.info("空域校验完成。。。。。。。。。。。。。。。。。");
            return Result.ok(resp);
        } catch (RuntimeException ex) {
            Log.error("空域校验出错。。。。。。。。。。。。。。。。。", ex);
            sendUserNotification(userId, "空域校验失败", "空域校验失败，原因：" + ex.getMessage(), 0);
            return Result.error(ex.getMessage());
        }
    }

    private void sendUserNotification(Long userId, String title, String content, Integer type) {
        if (userId == null) {
            return;
        }

        try {
            NotificationSendRequest request = new NotificationSendRequest();
            request.setUserId(userId);
            request.setTitle(title);
            request.setContent(content);
            request.setType(type == null ? 0 : type);
            notificationService.sendToUser(request);
        } catch (Exception ignored) {
        }
    }

}

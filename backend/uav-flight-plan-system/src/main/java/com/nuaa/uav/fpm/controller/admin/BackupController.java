package com.nuaa.uav.fpm.controller.admin;

import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.entity.BackupRecord;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.BackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "数据备份", description = "管理员数据备份与恢复接口")
@RestController
@RequestMapping("/api/admin/backup")
public class BackupController {

    @Autowired
    private BackupService backupService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "数据备份")
    @OperationLogRecord(operation = "DATA_BACKUP", logArgs = false)
    @PostMapping("/data")
    public Result<BackupRecord> backup(@AuthenticationPrincipal Object principal,
                                       Authentication authentication) {
        if (!isAdmin(principal, authentication)) {
            return Result.error(401, "未认证");
        }
        return Result.ok(backupService.backupData());
    }

    @Operation(summary = "数据恢复")
    @OperationLogRecord(operation = "DATA_RESTORE", logArgs = true)
    @PostMapping("/{backupId}/restore")
    public Result<BackupRecord> restore(@AuthenticationPrincipal Object principal,
                                        Authentication authentication,
                                        @PathVariable Long backupId) {
        if (!isAdmin(principal, authentication)) {
            return Result.error(401, "未认证");
        }
        try {
            return Result.ok(backupService.restoreData(backupId));
        } catch (IllegalArgumentException ex) {
            return Result.error(404, ex.getMessage());
        } catch (RuntimeException ex) {
            return Result.error(500, ex.getMessage());
        }
    }

    private boolean isAdmin(Object principal, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser authenticatedUser) {
            userId = authenticatedUser.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) {
                userId = user.getUserId();
            }
        }

        if (userId == null) {
            return false;
        }

        String role = userMapper.findRoleCodeByUserId(userId);
        return role != null && role.equalsIgnoreCase("ADMIN");
    }
}
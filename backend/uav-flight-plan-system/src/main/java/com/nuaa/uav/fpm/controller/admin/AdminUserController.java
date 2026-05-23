package com.nuaa.uav.fpm.controller.admin;

import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.UserPageItem;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户管理", description = "管理员用户分页查询接口")
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "分页查询用户信息")
    @GetMapping("/list")
    public Result<PageResult<UserPageItem>> list(@AuthenticationPrincipal Object principal,
                                                 Authentication authentication,
                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 @RequestParam(required = false) String username,
                                                 @RequestParam(required = false) String role,
                                                 @RequestParam(required = false) Integer status) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser authenticatedUser) {
            userId = authenticatedUser.getUserId();
        } else if (principal instanceof String usernamePrincipal) {
            User user = userMapper.findByUsername(usernamePrincipal);
            if (user != null) {
                userId = user.getUserId();
            }
        }
        if (userId == null) {
            return Result.error(401, "未认证");
        }

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) {
            return Result.error(403, "角色不匹配");
        }

        return Result.ok(userService.pageUsers(pageNum, pageSize, username, role, status));
    }

    @Operation(summary = "冻结用户账号", description = "仅管理员可操作，userId为1的账号不能被冻结")
    @OperationLogRecord(operation = "USER_FREEZE", logArgs = true)
    @PostMapping("/{userId}/freeze")
    public Result<Void> freeze(@AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @PathVariable Long userId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long currentUserId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser authenticatedUser) {
            currentUserId = authenticatedUser.getUserId();
        } else if (principal instanceof String usernamePrincipal) {
            User user = userMapper.findByUsername(usernamePrincipal);
            if (user != null) {
                currentUserId = user.getUserId();
            }
        }
        if (currentUserId == null) {
            return Result.error(401, "未认证");
        }

        String actualRole = userMapper.findRoleCodeByUserId(currentUserId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) {
            return Result.error(403, "角色不匹配");
        }

        try {
            userService.freezeUser(userId);
            return Result.ok();
        } catch (RuntimeException ex) {
            return Result.error(ex.getMessage());
        }
    }
}
package com.nuaa.uav.fpm.controller.admin;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.OperationLogPageItem;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "操作日志", description = "操作日志分页查询（管理员）")
@RestController
@RequestMapping("/api/admin/operation-logs")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "分页查询操作日志", description = "支持按操作类型和操作用户（用户名模糊）可选过滤")
    @GetMapping("/list")
    public Result<PageResult<OperationLogPageItem>> list(@AuthenticationPrincipal Object principal,
                                                         Authentication authentication,
                                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                                         @RequestParam(required = false) String operation,
                                                         @RequestParam(required = false) String username) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser authenticatedUser) {
            userId = authenticatedUser.getUserId();
        } else if (principal instanceof String usernamePrincipal) {
            var user = userMapper.findByUsername(usernamePrincipal);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) {
            return Result.error(403, "角色不匹配");
        }

        PageResult<OperationLogPageItem> res = operationLogService.pageLogs(pageNum, pageSize, operation, username);
        return Result.ok(res);
    }

    @Operation(summary = "统计操作日志数量", description = "支持按操作类型和操作用户（用户名模糊）可选过滤，仅管理员可查看")
    @GetMapping("/count")
    public Result<Long> count(@AuthenticationPrincipal Object principal,
                              Authentication authentication,
                              @RequestParam(required = false) String operation,
                              @RequestParam(required = false) String username) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.error(401, "未认证");
        }

        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser authenticatedUser) {
            userId = authenticatedUser.getUserId();
        } else if (principal instanceof String usernamePrincipal) {
            var user = userMapper.findByUsername(usernamePrincipal);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) {
            return Result.error(403, "角色不匹配");
        }

        return Result.ok(operationLogService.countLogs(operation, username));
    }
}

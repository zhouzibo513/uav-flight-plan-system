package com.nuaa.uav.fpm.controller.admin;

import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.NoFlyZoneImportResult;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.entity.NoFlyZone;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.service.NoFlyZoneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

@Tag(name = "禁飞区管理", description = "禁飞区的增删改查接口（管理员）")
@RestController
@RequestMapping("/api/admin/no-fly-zone")
public class NoFlyZoneController {

    @Autowired
    private NoFlyZoneService noFlyZoneService;

    @Autowired
    private UserMapper userMapper;

    @Operation(summary = "创建禁飞区")
    @OperationLogRecord(operation = "NOFLYZONE_CREATE", logArgs = true)
    @PostMapping("/create")
    public Result<Long> create(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @RequestBody NoFlyZone zone) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");
        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) return Result.error(403, "角色不匹配");

        zone.setCreateBy(userId);
        Long id = noFlyZoneService.create(zone);
        return Result.ok(id);
    }

    @Operation(summary = "更新禁飞区")
    @OperationLogRecord(operation = "NOFLYZONE_UPDATE", logArgs = true)
    @PostMapping("/update")
    public Result<Void> update(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @RequestBody NoFlyZone zone) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");
        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) return Result.error(403, "角色不匹配");

        zone.setUpdateBy(userId);
        noFlyZoneService.update(zone);
        return Result.ok();
    }

    @Operation(summary = "获取禁飞区详情")
    @GetMapping("/{zoneId}")
    public Result<NoFlyZone> get(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                  Authentication authentication,
                                  @PathVariable Long zoneId) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");
        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) return Result.error(403, "角色不匹配");

        NoFlyZone zone = noFlyZoneService.getById(zoneId);
        if (zone == null) return Result.error(404, "禁飞区不存在");
        return Result.ok(zone);
    }

    @Operation(summary = "分页列出禁飞区", description = "支持按禁飞区编号和名称筛选，名称为模糊查询")
    @GetMapping("/list")
    public Result<PageResult<NoFlyZone>> list(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                          Authentication authentication,
                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) String zoneCode,
                                          @RequestParam(required = false) String zoneName) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");
        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) return Result.error(403, "角色不匹配");

        return Result.ok(noFlyZoneService.pageList(pageNum, pageSize, zoneCode, zoneName));
    }

    @Operation(summary = "删除禁飞区")
    @OperationLogRecord(operation = "NOFLYZONE_DELETE", logArgs = true)
    @DeleteMapping("/{zoneId}")
    public Result<Void> delete(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                               Authentication authentication,
                               @PathVariable Long zoneId) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");
        Long userId = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        String actualRole = userMapper.findRoleCodeByUserId(userId);
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) return Result.error(403, "角色不匹配");

        noFlyZoneService.deleteById(zoneId);
        return Result.ok();
    }

    @Operation(summary = "导入KML禁飞区", description = "分别上传管控区和限飞区KML文件，自动解析 Placemark 并入库")
    @OperationLogRecord(operation = "NOFLYZONE_IMPORT", logArgs = true)
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<NoFlyZoneImportResult> importKml(@org.springframework.security.core.annotation.AuthenticationPrincipal Object principal,
                                                   Authentication authentication,
                                                   @RequestParam("controlZoneFile") MultipartFile controlZoneFile,
                                                   @RequestParam("limitedZoneFile") MultipartFile limitedZoneFile) {
        if (authentication == null || !authentication.isAuthenticated()) return Result.error(401, "未认证");

        Long userId = null;
        String actualRole = null;
        if (principal instanceof com.nuaa.uav.fpm.security.AuthenticatedUser au) {
            userId = au.getUserId();
            actualRole = au.getRole();
        } else if (principal instanceof String username) {
            var user = userMapper.findByUsername(username);
            if (user != null) userId = user.getUserId();
        }
        if (userId == null) return Result.error(401, "未认证");

        if (actualRole == null) {
            actualRole = userMapper.findRoleCodeByUserId(userId);
        }
        if (actualRole == null || !actualRole.equalsIgnoreCase("ADMIN")) return Result.error(403, "角色不匹配");

        try {
            NoFlyZoneImportResult result = noFlyZoneService.importFromKmlFiles(controlZoneFile, limitedZoneFile, userId);
            return Result.ok(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    
}

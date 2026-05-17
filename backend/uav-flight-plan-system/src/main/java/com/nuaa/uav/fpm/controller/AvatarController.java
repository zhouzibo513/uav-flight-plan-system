package com.nuaa.uav.fpm.controller;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.service.AvatarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户头像控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/avatar")
@Tag(name = "用户头像管理", description = "头像上传、查看、删除等操作")
public class AvatarController {

    @Autowired
    private AvatarService avatarService;

    /**
     * 上传头像
     *
     * @param userId 用户ID
     * @param file 头像文件
     * @return 头像URL
     */
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    @Operation(
        summary = "上传头像", 
        description = "上传用户头像到阿里云OSS",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(mediaType = "multipart/form-data")
        )
    )
    public Result<Map<String, String>> uploadAvatar(
            @Parameter(description = "用户ID", required = true)
            @RequestParam("userId") Long userId,
            @Parameter(description = "头像文件（支持jpg、png等格式，最大5MB）", required = true)
            @RequestPart("file") MultipartFile file) {
        try {
            String avatarUrl = avatarService.uploadAvatar(userId, file);
            
            Map<String, String> result = new HashMap<>();
            result.put("avatarUrl", avatarUrl);
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }

    /**
     * 获取头像URL
     *
     * @param userId 用户ID
     * @return 头像URL
     */
    @GetMapping("/get")
    @Operation(summary = "获取头像", description = "获取用户头像URL")
    public Result<Map<String, String>> getAvatar(@RequestParam("userId") Long userId) {
        try {
            String avatarUrl = avatarService.getAvatarUrl(userId);
            
            Map<String, String> result = new HashMap<>();
            result.put("avatarUrl", avatarUrl != null ? avatarUrl : "");
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取头像失败", e);
            return Result.error("获取头像失败: " + e.getMessage());
        }
    }

    /**
     * 删除头像
     *
     * @param userId 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除头像", description = "删除用户头像")
    public Result<Void> deleteAvatar(@RequestParam("userId") Long userId) {
        try {
            avatarService.deleteAvatar(userId);
            return Result.success();
            
        } catch (Exception e) {
            log.error("删除头像失败", e);
            return Result.error("删除头像失败: " + e.getMessage());
        }
    }
}

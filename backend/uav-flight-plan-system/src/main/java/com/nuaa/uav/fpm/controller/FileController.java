package com.nuaa.uav.fpm.controller;

import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.util.OssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/file")
@Tag(name = "文件管理", description = "文件上传、删除等操作")
public class FileController {

    @Autowired
    private OssUtil ossUtil;

    /**
     * 上传文件
     *
     * @param file 上传的文件
     * @return 文件访问URL
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "上传文件到阿里云OSS")
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = ossUtil.uploadFile(file);
            
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("fileName", file.getOriginalFilename());
            result.put("fileSize", String.valueOf(file.getSize()));
            
            log.info("文件上传成功: {}", fileUrl);
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 批量上传文件
     *
     * @param files 上传的文件数组
     * @return 文件访问URL列表
     */
    @PostMapping("/upload/batch")
    @Operation(summary = "批量上传文件", description = "批量上传文件到阿里云OSS")
    public Result<Map<String, Object>> uploadFiles(@RequestParam("files") MultipartFile[] files) {
        try {
            if (files == null || files.length == 0) {
                return Result.error("请选择要上传的文件");
            }

            Map<String, Object> result = new HashMap<>();
            java.util.List<Map<String, String>> fileInfos = new java.util.ArrayList<>();
            
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String fileUrl = ossUtil.uploadFile(file);
                    Map<String, String> fileInfo = new HashMap<>();
                    fileInfo.put("url", fileUrl);
                    fileInfo.put("fileName", file.getOriginalFilename());
                    fileInfo.put("fileSize", String.valueOf(file.getSize()));
                    fileInfos.add(fileInfo);
                }
            }
            
            result.put("count", fileInfos.size());
            result.put("files", fileInfos);
            
            log.info("批量上传成功，共{}个文件", fileInfos.size());
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("批量上传失败", e);
            return Result.error("批量上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除文件", description = "从阿里云OSS删除文件")
    public Result<Void> deleteFile(@RequestParam("fileUrl") String fileUrl) {
        try {
            if (fileUrl == null || fileUrl.isEmpty()) {
                return Result.error("文件URL不能为空");
            }
            
            ossUtil.deleteFile(fileUrl);
            log.info("文件删除成功: {}", fileUrl);
            return Result.success();
            
        } catch (Exception e) {
            log.error("文件删除失败", e);
            return Result.error("文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取文件的临时访问URL
     *
     * @param fileUrl 文件URL
     * @param expireSeconds 过期时间（秒），默认3600秒
     * @return 临时访问URL
     */
    @GetMapping("/presigned-url")
    @Operation(summary = "获取临时访问URL", description = "生成带签名的临时访问URL")
    public Result<Map<String, String>> getPresignedUrl(
            @RequestParam("fileUrl") String fileUrl,
            @RequestParam(value = "expireSeconds", defaultValue = "3600") int expireSeconds) {
        try {
            if (fileUrl == null || fileUrl.isEmpty()) {
                return Result.error("文件URL不能为空");
            }
            
            String presignedUrl = ossUtil.generatePresignedUrl(fileUrl, expireSeconds);
            
            Map<String, String> result = new HashMap<>();
            result.put("url", presignedUrl);
            result.put("expireSeconds", String.valueOf(expireSeconds));
            
            return Result.success(result);
            
        } catch (Exception e) {
            log.error("获取临时URL失败", e);
            return Result.error("获取临时URL失败: " + e.getMessage());
        }
    }
}

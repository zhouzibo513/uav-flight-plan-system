package com.nuaa.uav.fpm.util;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectResult;
import com.nuaa.uav.fpm.config.OssConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
//import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.UUID;

/**
 * 阿里云OSS工具类
 */
@Slf4j
@Component
public class OssUtil {

    @Autowired
    private OssConfig ossConfig;

    /**
     * 获取OSS客户端
     */
    private OSS getOssClient() {
        ClientBuilderConfiguration conf = new ClientBuilderConfiguration();
        conf.setMaxConnections(100);
        conf.setSocketTimeout(30000);
        conf.setConnectionTimeout(5000);
        
        return new OSSClientBuilder().build(
            ossConfig.getEndpoint(),
            ossConfig.getAccessKeyId(),
            ossConfig.getAccessKeySecret(),
            conf
        );
    }

    /**
     * 上传文件到OSS
     *
     * @param file 上传的文件
     * @return 文件访问URL
     */
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        OSS ossClient = null;
        try {
            ossClient = getOssClient();
            
            // 生成唯一的文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
            
            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());
            
            // 上传文件
            PutObjectResult result = ossClient.putObject(
                ossConfig.getBucketName(),
                fileName,
                file.getInputStream(),
                metadata
            );
            
            log.info("文件上传成功，ETag: {}", result.getETag());
            
            // 返回文件访问URL
            return ossConfig.getUrlPrefix() + fileName;
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 上传字节数组到OSS
     *
     * @param bytes 字节数组
     * @param fileName 文件名
     * @param contentType 内容类型
     * @return 文件访问URL
     */
    public String uploadBytes(byte[] bytes, String fileName, String contentType) {
        OSS ossClient = null;
        try {
            ossClient = getOssClient();
            
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(bytes.length);
            metadata.setContentType(contentType);
            
            ossClient.putObject(
                ossConfig.getBucketName(),
                fileName,
                new ByteArrayInputStream(bytes),
                metadata
            );
            
            return ossConfig.getUrlPrefix() + fileName;
            
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 删除OSS上的文件
     *
     * @param fileUrl 文件URL
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        OSS ossClient = null;
        try {
            ossClient = getOssClient();
            
            // 从URL中提取文件名
            String fileName = extractFileNameFromUrl(fileUrl);
            
            ossClient.deleteObject(ossConfig.getBucketName(), fileName);
            log.info("文件删除成功: {}", fileName);
            
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 获取文件的临时访问URL（带签名）
     *
     * @param fileUrl 文件URL
     * @param expireSeconds 过期时间（秒）
     * @return 临时访问URL
     */
    public String generatePresignedUrl(String fileUrl, int expireSeconds) {
        OSS ossClient = null;
        try {
            ossClient = getOssClient();
            
            String fileName = extractFileNameFromUrl(fileUrl);
            Date expiration = new Date(System.currentTimeMillis() + expireSeconds * 1000L);
            
            URL url = ossClient.generatePresignedUrl(
                ossConfig.getBucketName(),
                fileName,
                expiration
            );
            
            return url.toString();
            
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 从完整URL中提取文件名
     *
     * @param fileUrl 文件URL
     * @return 文件名
     */
    private String extractFileNameFromUrl(String fileUrl) {
        if (fileUrl.startsWith(ossConfig.getUrlPrefix())) {
            return fileUrl.substring(ossConfig.getUrlPrefix().length());
        }
        return fileUrl;
    }
}

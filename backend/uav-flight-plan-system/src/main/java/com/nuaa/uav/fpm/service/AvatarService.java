package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.util.OssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户头像服务
 */
@Slf4j
@Service
public class AvatarService {

    @Autowired
    private OssUtil ossUtil;

    @Autowired
    private UserMapper userMapper;

    /**
     * 上传用户头像
     *
     * @param userId 用户ID
     * @param file 头像文件
     * @return 头像URL
     */
    @Transactional
    public String uploadAvatar(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("头像文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("只能上传图片文件");
        }

        // 验证文件大小（限制为5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("头像文件大小不能超过5MB");
        }

        // 查询用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        // 如果用户已有头像，先删除旧头像
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            try {
                ossUtil.deleteFile(user.getAvatar());
                log.info("已删除旧头像: {}", user.getAvatar());
            } catch (Exception e) {
                log.warn("删除旧头像失败: {}", e.getMessage());
            }
        }

        // 生成头像文件名：avatar_{userId}_{timestamp}.{ext}
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = "avatar/avatar_" + userId + "_" + System.currentTimeMillis() + extension;

        // 上传到OSS
        String avatarUrl = ossUtil.uploadBytes(getFileBytes(file), fileName, file.getContentType());

        // 更新用户头像URL
        user.setAvatar(avatarUrl);
        userMapper.updateAvatar(userId, avatarUrl);

        log.info("用户 {} 头像上传成功: {}", userId, avatarUrl);
        return avatarUrl;
    }

    /**
     * 获取用户头像URL
     *
     * @param userId 用户ID
     * @return 头像URL
     */
    public String getAvatarUrl(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user.getAvatar();
    }

    /**
     * 删除用户头像
     *
     * @param userId 用户ID
     */
    @Transactional
    public void deleteAvatar(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            // 删除OSS上的文件
            ossUtil.deleteFile(user.getAvatar());
            
            // 清空数据库中的头像URL
            userMapper.updateAvatar(userId, null);
            
            log.info("用户 {} 头像已删除", userId);
        }
    }

    /**
     * 将MultipartFile转换为字节数组
     */
    private byte[] getFileBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception e) {
            throw new RuntimeException("读取文件失败: " + e.getMessage());
        }
    }
}

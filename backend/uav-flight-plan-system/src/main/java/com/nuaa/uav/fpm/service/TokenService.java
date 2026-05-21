package com.nuaa.uav.fpm.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Token管理服务 - 使用Redis存储Token
 */
@Service
public class TokenService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final @NonNull String TOKEN_PREFIX = "token:";
    private static final long TOKEN_EXPIRE_TIME = 1; // 默认过期时间数值
    private static final @NonNull TimeUnit TOKEN_EXPIRE_UNIT = TimeUnit.DAYS; // 默认过期时间单位（1天）

    /**
     * 保存Token到Redis（默认1天过期）
     */
    public void saveToken(Long userId, String token) {
        String key = TOKEN_PREFIX + userId;
        Objects.requireNonNull(token, "token must not be null");
        redisTemplate.opsForValue().set(key, (Object) token, TOKEN_EXPIRE_TIME, TOKEN_EXPIRE_UNIT);
    }

    /**
     * 从Redis获取Token
     */
    public String getToken(Long userId) {
        String key = TOKEN_PREFIX + userId;
        return (String) redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除Token（登出）
     */
    public void deleteToken(Long userId) {
        String key = TOKEN_PREFIX + userId;
        redisTemplate.delete(key);
    }

    /**
     * 验证Token是否有效（检查Redis中是否存在）
     */
    public boolean isTokenValid(Long userId, String token) {
        String storedToken = getToken(userId);
        return storedToken != null && storedToken.equals(token);
    }
}

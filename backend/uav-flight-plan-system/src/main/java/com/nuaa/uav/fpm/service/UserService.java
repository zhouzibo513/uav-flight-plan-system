package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.LoginRequest;
import com.nuaa.uav.fpm.dto.LoginResponse;
import com.nuaa.uav.fpm.dto.RegisterRequest;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务类
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenService tokenService;

    /**
     * 用户注册
     */
    @Transactional
    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1); // 默认启用
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 插入数据库
        userMapper.insert(user);
    }

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 获取用户角色
        String role = getUserRole(user.getUserId());

        // 生成Token
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername());
        
        // 将Token保存到Redis
        tokenService.saveToken(user.getUserId(), token);

        return new LoginResponse(token, user.getUsername(), user.getUserId(), role);
    }

    /**
     * 根据ID获取用户信息
     */
    public User getUserById(Long userId) {
        return userMapper.findById(userId);
    }

    /**
     * 根据用户名获取用户信息
     */
    public User getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    /**
     * 用户登出
     */
    public void logout(Long userId) {
        tokenService.deleteToken(userId);
    }
    
    /**
     * 获取用户角色
     */
    private String getUserRole(Long userId) {
        String role = userMapper.findRoleCodeByUserId(userId);
        return role != null ? role : "OPERATOR"; // 默认角色
    }
}

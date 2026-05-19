package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.LoginRequest;
import com.nuaa.uav.fpm.dto.LoginResponse;
import com.nuaa.uav.fpm.dto.RegisterRequest;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.mapper.RoleMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.mapper.UserRoleMapper;
import com.nuaa.uav.fpm.entity.Role;
import com.nuaa.uav.fpm.util.RedissonLock;
import com.nuaa.uav.fpm.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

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

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PilotMapper pilotMapper;

    @Autowired
    private RedissonLock redissonLock;

    /**
     * 用户注册
     */
    @Transactional
    public void register(RegisterRequest request) {
        String rawUsername = request.getUsername();
        Objects.requireNonNull(rawUsername, "username cannot be null");
        String username = rawUsername.trim();

        // 使用分布式锁防止并发注册相同用户名
        final String lockKey = "lock:register:username:" + username.toLowerCase();
        boolean locked = false;
        try {
            locked = redissonLock.tryLock(lockKey, 2000, 10000);
            if (!locked) {
                throw new RuntimeException("系统繁忙，请稍后重试");
            }

            // 检查用户名是否已存在（在锁内检查）
            User existingUser = userMapper.findByUsername(username);
            if (existingUser != null) {
                throw new RuntimeException("用户名已存在");
            }

            // 创建新用户
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            String roleCode = request.getRole();
            if (roleCode == null || roleCode.trim().isEmpty()) {
                roleCode = "OPERATOR";
            } else {
                roleCode = roleCode.trim().toUpperCase();
            }
            user.setRoleCode(roleCode);
            user.setRealName(request.getRealName());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setStatus(1); // 默认启用
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());

            // 插入数据库（角色直接写入 user 表）
            userMapper.insert(user);

            // 同步写入 user_role 表，确保角色映射存在
            Role savedRole = roleMapper.findByRoleCode(roleCode);
            if (savedRole != null) {
                userRoleMapper.insertIfNotExists(user.getUserId(), savedRole.getRoleId());
            }

            // 操作人员注册后自动创建 pilot 记录，统计字段默认 0
            if ("OPERATOR".equalsIgnoreCase(roleCode)) {
                Pilot pilot = new Pilot();
                pilot.setPilotName(user.getRealName());
                pilot.setLicenseNo("PLT" + user.getUserId());
                pilot.setPhone(user.getPhone());
                pilot.setUserId(user.getUserId());
                pilot.setTotalPlanCount(0);
                pilot.setPendingCount(0);
                pilot.setApprovedCount(0);
                pilot.setAirspaceCheckCount(0);
                pilotMapper.insert(pilot);
            }
        } finally {
            if (locked) {
                try {
                    redissonLock.unlock(lockKey);
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名错误");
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
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), role);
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
        return role != null && !role.isBlank() ? role : "OPERATOR"; // 默认角色
    }
}

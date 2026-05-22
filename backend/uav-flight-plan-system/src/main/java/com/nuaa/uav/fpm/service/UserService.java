package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.dto.LoginRequest;
import com.nuaa.uav.fpm.dto.LoginResponse;
import com.nuaa.uav.fpm.dto.PageResult;
import com.nuaa.uav.fpm.dto.ChangePasswordRequest;
import com.nuaa.uav.fpm.dto.UpdateProfileRequest;
import com.nuaa.uav.fpm.dto.RegisterRequest;
import com.nuaa.uav.fpm.dto.UserPageItem;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.mapper.RoleMapper;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.mapper.UserRoleMapper;
import com.nuaa.uav.fpm.entity.Role;
import com.nuaa.uav.fpm.dto.notification.NotificationSendRequest;
import com.nuaa.uav.fpm.util.RedissonLock;
import com.nuaa.uav.fpm.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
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

    @Autowired
    private NotificationService notificationService;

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
     * 分页查询用户列表
     */
    public PageResult<UserPageItem> pageUsers(Integer pageNum, Integer pageSize, String username, String role, Integer status) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        String safeUsername = normalizeText(username);
        String safeRole = normalizeText(role);
        if (safeRole != null) {
            safeRole = safeRole.toUpperCase(Locale.ROOT);
        }
        long total = userMapper.countPageUsers(safeUsername, safeRole, status);
        long offset = (long) (safePageNum - 1) * safePageSize;
        List<UserPageItem> records = total == 0
                ? Collections.emptyList()
                : userMapper.findPageUsers(safeUsername, safeRole, status, offset, safePageSize);
        return new PageResult<>(total, safePageNum, safePageSize, records);
    }

    /**
     * 用户登出
     */
    public void logout(Long userId) {
        tokenService.deleteToken(userId);
    }

    /**
     * 冻结用户账号
     */
    @Transactional
    public void freezeUser(Long targetUserId) {
        if (targetUserId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (targetUserId == 1L) {
            throw new RuntimeException("系统管理员账号不能被冻结");
        }

        User targetUser = userMapper.findById(targetUserId);
        if (targetUser == null) {
            throw new RuntimeException("用户不存在");
        }

        int rows = userMapper.updateStatus(targetUserId, 0);
        if (rows <= 0) {
            throw new RuntimeException("冻结账号失败");
        }

        tokenService.deleteToken(targetUserId);
    }

    /**
     * 修改当前登录用户密码
     */
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        if (request == null) {
            throw new RuntimeException("请求不能为空");
        }
        if (request.getOldPassword() == null || request.getNewPassword() == null || request.getConfirmPassword() == null) {
            throw new RuntimeException("密码不能为空");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("两次输入的新密码不一致");
        }
        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new RuntimeException("新密码不能与旧密码相同");
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }

        String encodedNewPassword = passwordEncoder.encode(request.getNewPassword());
        int rows = userMapper.updatePassword(userId, encodedNewPassword);
        if (rows <= 0) {
            throw new RuntimeException("修改密码失败");
        }

        // 修改密码后使旧 token 失效，要求重新登录
        tokenService.deleteToken(userId);
    }

    /**
     * 修改个人资料（不包含账号、密码、角色和头像）
     */
    @Transactional
    public void updateProfile(Long userId, UpdateProfileRequest request) {
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        if (request == null) {
            throw new RuntimeException("请求不能为空");
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        String realName = normalizeText(request.getRealName());
        String phone = normalizeText(request.getPhone());
        String email = normalizeText(request.getEmail());

        if (realName == null && phone == null && email == null) {
            throw new RuntimeException("请至少提供一个要修改的资料字段");
        }

        int rows = userMapper.updateProfile(userId, realName, phone, email);
        if (rows <= 0) {
            throw new RuntimeException("修改个人资料失败");
        }

        try {
            notificationService.sendToUser(buildProfileUpdateNotification(userId, user, realName, phone, email));
        } catch (Exception ignored) {
            // 个人资料修改成功即可，通知失败不影响主流程
        }
    }
    
    /**
     * 获取用户角色
     */
    private String getUserRole(Long userId) {
        String role = userMapper.findRoleCodeByUserId(userId);
        return role != null && !role.isBlank() ? role : "OPERATOR"; // 默认角色
    }

    private String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private NotificationSendRequest buildProfileUpdateNotification(Long userId, User before, String realName, String phone, String email) {
        StringBuilder changedFields = new StringBuilder();
        appendChangedField(changedFields, "真实姓名", before.getRealName(), realName);
        appendChangedField(changedFields, "手机号", before.getPhone(), phone);
        appendChangedField(changedFields, "邮箱", before.getEmail(), email);

        NotificationSendRequest request = new NotificationSendRequest();
        request.setUserId(userId);
        request.setTitle("个人资料更新成功");
        if (changedFields.length() == 0) {
            request.setContent("您的个人资料已更新。");
        } else {
            request.setContent("您已修改个人资料：" + changedFields + "。");
        }
        request.setType(0);
        return request;
    }

    private void appendChangedField(StringBuilder builder, String label, String oldValue, String newValue) {
        if (Objects.equals(normalizeText(oldValue), normalizeText(newValue))) {
            return;
        }
        if (builder.length() > 0) {
            builder.append('、');
        }
        builder.append(label);
    }
}

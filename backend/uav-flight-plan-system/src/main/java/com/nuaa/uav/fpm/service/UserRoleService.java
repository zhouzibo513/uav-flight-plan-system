package com.nuaa.uav.fpm.service;

import com.nuaa.uav.fpm.entity.Pilot;
import com.nuaa.uav.fpm.entity.Role;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.PilotMapper;
import com.nuaa.uav.fpm.mapper.RoleMapper;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.nuaa.uav.fpm.util.RedissonLock;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserRoleService {
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserMapper userMapper;
    private final PilotMapper pilotMapper;
    private final RedissonLock redissonLock;

    @Transactional
    public void assignRoleToUser(Long userId, String roleCode) {
        if (userId == null) throw new IllegalArgumentException("userId 不能为空");
        if (roleCode == null || roleCode.isBlank()) throw new IllegalArgumentException("roleCode 不能为空");

        String rc = roleCode.trim().toUpperCase();
        Role role = roleMapper.findByRoleCode(rc);
        if (role == null) {
            throw new RuntimeException("未找到角色: " + rc);
        }

        // 使用写锁保护对用户角色映射与 user 表 role_code 的写操作
        String lockKey = "lock:role:" + userId;
        long waitMillis = 5000L;
        long leaseMillis = 10000L;
        boolean locked = redissonLock.tryWriteLock(lockKey, waitMillis, leaseMillis);
        if (!locked) {
            throw new RuntimeException("获取角色写锁失败: " + lockKey);
        }
        try {
            // 优先尝试更新现有映射，若没有受影响行则插入新映射（避免删除历史并更高效）
            int updated = userRoleMapper.updateRoleByUserId(userId, role.getRoleId());
            if (updated == 0) {
                userRoleMapper.insert(userId, role.getRoleId());
            }
            // 同步更新 user 表的 role_code 字段
            userMapper.updateRoleCode(userId, rc);

            // 如果角色变更为操作人员，则自动创建 pilot 记录
            if ("OPERATOR".equalsIgnoreCase(rc)) {
                Pilot existingPilot = pilotMapper.findByUserId(userId);
                if (existingPilot == null) {
                    User user = userMapper.findById(userId);
                    if (user == null) {
                        throw new RuntimeException("未找到用户: " + userId);
                    }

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
            }
        } finally {
            redissonLock.unlockWrite(lockKey);
        }
    }
}

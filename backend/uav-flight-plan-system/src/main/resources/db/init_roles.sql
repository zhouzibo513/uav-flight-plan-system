-- =============================================
-- 无人机飞行计划管理系统 - 角色权限初始化脚本
-- 创建四种角色并分配相应权限
-- =============================================

USE fpm_uav_system;

-- =============================================
-- 1. 插入角色数据（如果不存在）
-- =============================================
INSERT INTO `role` (`role_name`, `role_code`, `description`) 
SELECT '操作人员', 'OPERATOR', '负责创建飞行计划、空域校验、计划提交' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `role` WHERE `role_code` = 'OPERATOR');

INSERT INTO `role` (`role_name`, `role_code`, `description`) 
SELECT '审批人员', 'APPROVER', '负责审批飞行计划、查看计划详情' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `role` WHERE `role_code` = 'APPROVER');

INSERT INTO `role` (`role_name`, `role_code`, `description`) 
SELECT '监控人员', 'MONITOR', '负责实时监控飞行状态、查看告警信息' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `role` WHERE `role_code` = 'MONITOR');

INSERT INTO `role` (`role_name`, `role_code`, `description`) 
SELECT '系统管理员', 'ADMIN', '系统管理、用户管理、配置管理' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `role` WHERE `role_code` = 'ADMIN');

-- =============================================
-- 2. 插入权限数据（如果不存在）
-- =============================================

-- 一级权限（菜单级）
INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '飞行计划管理', 'plan:manage', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:manage');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '空域管理', 'airspace:manage', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'airspace:manage');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '飞行监控', 'monitor:view', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'monitor:view');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '审批管理', 'audit:manage', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'audit:manage');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '系统管理', 'system:manage', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'system:manage');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '用户管理', 'user:manage', 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'user:manage');

-- 二级权限（操作级）
INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '查看计划列表', 'plan:list', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:list');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '创建飞行计划', 'plan:create', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:create');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '编辑飞行计划', 'plan:edit', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:edit');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '删除飞行计划', 'plan:delete', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:delete');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '提交审批', 'plan:submit', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:submit');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '撤回计划', 'plan:withdraw', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:withdraw');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '保存草稿', 'plan:draft', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'plan:draft');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '空域校验', 'airspace:check', 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'airspace:check');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '空域查询', 'airspace:query', 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'airspace:query');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '查看实时位置', 'monitor:realtime', 3 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'monitor:realtime');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '查看飞行轨迹', 'monitor:track', 3 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'monitor:track');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '查看告警记录', 'monitor:alert', 3 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'monitor:alert');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '发送告警', 'monitor:alert_send', 3 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'monitor:alert_send');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '查看待审批', 'audit:pending', 4 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'audit:pending');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '审批通过', 'audit:approve', 4 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'audit:approve');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '审批驳回', 'audit:reject', 4 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'audit:reject');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '查看审批记录', 'audit:history', 4 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'audit:history');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '系统配置', 'system:config', 5 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'system:config');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '操作日志', 'system:log', 5 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'system:log');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '数据备份', 'system:backup', 5 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'system:backup');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '查看用户列表', 'user:list', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'user:list');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '创建用户', 'user:create', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'user:create');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '编辑用户', 'user:edit', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'user:edit');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '删除用户', 'user:delete', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'user:delete');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '重置密码', 'user:reset_pwd', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'user:reset_pwd');

INSERT INTO `permission` (`perm_name`, `perm_code`, `parent_id`) 
SELECT '分配角色', 'user:assign_role', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `permission` WHERE `perm_code` = 'user:assign_role');

-- =============================================
-- 3. 分配角色权限（如果不存在）
-- =============================================

-- 操作人员权限 (role_id = 1)
INSERT INTO `role_permission` (`role_id`, `perm_id`)
SELECT 1, perm_id FROM `permission` WHERE `perm_code` IN (
    'plan:manage', 'plan:list', 'plan:create', 'plan:edit', 
    'plan:submit', 'plan:withdraw', 'plan:draft',
    'airspace:manage', 'airspace:check', 'airspace:query'
)
AND NOT EXISTS (
    SELECT 1 FROM `role_permission` rp 
    WHERE rp.role_id = 1 AND rp.perm_id = permission.perm_id
);

-- 审批人员权限 (role_id = 2)
INSERT INTO `role_permission` (`role_id`, `perm_id`)
SELECT 2, perm_id FROM `permission` WHERE `perm_code` IN (
    'audit:manage', 'plan:manage', 'plan:list',
    'audit:pending', 'audit:approve', 'audit:reject', 'audit:history'
)
AND NOT EXISTS (
    SELECT 1 FROM `role_permission` rp 
    WHERE rp.role_id = 2 AND rp.perm_id = permission.perm_id
);

-- 监控人员权限 (role_id = 3)
INSERT INTO `role_permission` (`role_id`, `perm_id`)
SELECT 3, perm_id FROM `permission` WHERE `perm_code` IN (
    'monitor:view', 'plan:manage', 'plan:list',
    'monitor:realtime', 'monitor:track', 'monitor:alert', 'monitor:alert_send'
)
AND NOT EXISTS (
    SELECT 1 FROM `role_permission` rp 
    WHERE rp.role_id = 3 AND rp.perm_id = permission.perm_id
);

-- 系统管理员权限 (role_id = 4) - 拥有所有权限
INSERT INTO `role_permission` (`role_id`, `perm_id`)
SELECT 4, perm_id FROM `permission`
WHERE NOT EXISTS (
    SELECT 1 FROM `role_permission` rp 
    WHERE rp.role_id = 4 AND rp.perm_id = permission.perm_id
);

-- =============================================
-- 4. 创建测试用户并分配角色（如果不存在）
-- =============================================

-- 插入测试用户 (密码统一为: 123456, 使用BCrypt加密)
-- BCrypt加密后的密码: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH
INSERT INTO `user` (`username`, `password`, `role_code`, `real_name`, `phone`, `email`, `status`, `create_time`, `update_time`)
SELECT 'operator', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'OPERATOR', '操作人员', '13800000001', 'operator@uav.com', 1, NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `username` = 'operator');

INSERT INTO `user` (`username`, `password`, `role_code`, `real_name`, `phone`, `email`, `status`, `create_time`, `update_time`)
SELECT 'approver', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'APPROVER', '审批人员', '13800000002', 'approver@uav.com', 1, NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `username` = 'approver');

INSERT INTO `user` (`username`, `password`, `role_code`, `real_name`, `phone`, `email`, `status`, `create_time`, `update_time`)
SELECT 'monitor', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'MONITOR', '监控人员', '13800000003', 'monitor@uav.com', 1, NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `username` = 'monitor');

INSERT INTO `user` (`username`, `password`, `role_code`, `real_name`, `phone`, `email`, `status`, `create_time`, `update_time`)
SELECT 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'ADMIN', '系统管理员', '13800000004', 'admin@uav.com', 1, NOW(), NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `username` = 'admin');

-- 分配用户角色
INSERT INTO `user_role` (`user_id`, `role_id`)
SELECT u.user_id, 1 FROM `user` u WHERE u.username = 'operator'
AND NOT EXISTS (SELECT 1 FROM `user_role` ur WHERE ur.user_id = u.user_id AND ur.role_id = 1);

INSERT INTO `user_role` (`user_id`, `role_id`)
SELECT u.user_id, 2 FROM `user` u WHERE u.username = 'approver'
AND NOT EXISTS (SELECT 1 FROM `user_role` ur WHERE ur.user_id = u.user_id AND ur.role_id = 2);

INSERT INTO `user_role` (`user_id`, `role_id`)
SELECT u.user_id, 3 FROM `user` u WHERE u.username = 'monitor'
AND NOT EXISTS (SELECT 1 FROM `user_role` ur WHERE ur.user_id = u.user_id AND ur.role_id = 3);

INSERT INTO `user_role` (`user_id`, `role_id`)
SELECT u.user_id, 4 FROM `user` u WHERE u.username = 'admin'
AND NOT EXISTS (SELECT 1 FROM `user_role` ur WHERE ur.user_id = u.user_id AND ur.role_id = 4);

-- =============================================
-- 5. 插入系统配置数据（如果不存在）
-- =============================================
INSERT INTO `system_config` (`config_key`, `config_value`, `description`)
SELECT 'max_flight_height', '120', '最大飞行高度限制(米)' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_config` WHERE `config_key` = 'max_flight_height');

INSERT INTO `system_config` (`config_key`, `config_value`, `description`)
SELECT 'max_flight_distance', '10000', '最大飞行距离限制(米)' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_config` WHERE `config_key` = 'max_flight_distance');

INSERT INTO `system_config` (`config_key`, `config_value`, `description`)
SELECT 'token_expiration', '86400000', 'Token过期时间(毫秒)' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_config` WHERE `config_key` = 'token_expiration');

INSERT INTO `system_config` (`config_key`, `config_value`, `description`)
SELECT 'system_name', '无人机飞行计划管理系统', '系统名称' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_config` WHERE `config_key` = 'system_name');

INSERT INTO `system_config` (`config_key`, `config_value`, `description`)
SELECT 'alert_email_enabled', 'true', '是否启用邮件告警' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_config` WHERE `config_key` = 'alert_email_enabled');

INSERT INTO `system_config` (`config_key`, `config_value`, `description`)
SELECT 'alert_sms_enabled', 'false', '是否启用短信告警' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_config` WHERE `config_key` = 'alert_sms_enabled');

-- 模拟飞行测试用种子数据（在 init.sql 执行后运行）
USE fpm_uav_system;

INSERT INTO `uav` (`uav_code`, `model`, `status`, `create_time`)
SELECT 'UAV-TEST-001', '测试机型-M300', 1, NOW() FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `uav` WHERE `uav_code` = 'UAV-TEST-001');

INSERT INTO `pilot` (`pilot_name`, `license_no`, `phone`, `user_id`)
SELECT '测试驾驶员', 'PILOT-TEST-001', '13800000099', NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `pilot` WHERE `license_no` = 'PILOT-TEST-001');

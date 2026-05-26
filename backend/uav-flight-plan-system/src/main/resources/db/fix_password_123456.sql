-- 修复测试账号密码为 123456（init_roles.sql 曾写入错误 BCrypt 哈希）
USE fpm_uav_system;

UPDATE `user`
SET `password` = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi'
WHERE `username` IN ('operator', 'approver', 'monitor', 'admin');

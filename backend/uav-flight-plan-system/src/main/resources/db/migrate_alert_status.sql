-- 告警记录表增加处理状态字段（用于已有数据库迁移）
-- 执行方式：在 fpm_uav_system 库中执行此脚本

ALTER TABLE `alert_record`
    ADD COLUMN IF NOT EXISTS `handle_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '处理状态：0-未处理 1-已确认 2-已解决' AFTER `alert_detail`,
    ADD COLUMN IF NOT EXISTS `processor` varchar(32) DEFAULT NULL COMMENT '处理人' AFTER `resolve_time`,
    ADD COLUMN IF NOT EXISTS `resolve_remark` varchar(256) DEFAULT NULL COMMENT '处理备注' AFTER `processor`;

-- 如果 MySQL 版本不支持 ADD COLUMN IF NOT EXISTS，请分别执行：
-- ALTER TABLE `alert_record` ADD COLUMN `handle_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '处理状态：0-未处理 1-已确认 2-已解决' AFTER `alert_detail`;
-- ALTER TABLE `alert_record` ADD COLUMN `processor` varchar(32) DEFAULT NULL COMMENT '处理人' AFTER `resolve_time`;
-- ALTER TABLE `alert_record` ADD COLUMN `resolve_remark` varchar(256) DEFAULT NULL COMMENT '处理备注' AFTER `processor`;

ALTER TABLE `alert_record` ADD INDEX IF NOT EXISTS `idx_handle_status` (`handle_status`);

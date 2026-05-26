-- 无人机飞行计划管理系统 - 登录注册相关表
-- 基于 fpm_uav_system.sql 简化版
-- =============================================
-- 无人机飞行计划管理系统 数据库建库脚本
-- 对应：15－软件概要设计说明V1.0
-- 版本：V1.0
-- 日期：2026-04-25

CREATE DATABASE IF NOT EXISTS fpm_uav_system CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE fpm_uav_system;

-- =============================================
-- 1. 用户表 user
-- =============================================
CREATE TABLE `user` (
                        `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` varchar(32) NOT NULL COMMENT '登录账号',
                        `password` varchar(64) NOT NULL COMMENT 'BCrypt',
                        `role_code` varchar(32) NOT NULL DEFAULT 'OPERATOR' COMMENT '角色编码',
                        `real_name` varchar(32) NOT NULL COMMENT '姓名',
                        `phone` varchar(16) DEFAULT NULL COMMENT '手机号',
                        `email` varchar(64) DEFAULT NULL COMMENT '邮箱',
                        `avatar` varchar(256) DEFAULT NULL COMMENT '头像URL',
                        `status` tinyint(1) DEFAULT '1' COMMENT '1-正常 0-冻结',
                        `create_time` datetime NOT NULL COMMENT '创建时间',
                        `update_time` datetime DEFAULT NULL COMMENT '最后修改时间',
                        PRIMARY KEY (`user_id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- =============================================
-- 2. 角色表 role
-- =============================================
CREATE TABLE `role` (
                        `role_id` int NOT NULL AUTO_INCREMENT COMMENT '角色ID',
                        `role_name` varchar(32) NOT NULL COMMENT '角色名称',
                        `role_code` varchar(32) NOT NULL COMMENT '角色编码',
                        `description` varchar(128) DEFAULT NULL COMMENT '描述',
                        PRIMARY KEY (`role_id`),
                        UNIQUE KEY `uk_role_name` (`role_name`),
                        UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =============================================
-- 3. 权限表 permission
-- =============================================
CREATE TABLE `permission` (
                              `perm_id` int NOT NULL AUTO_INCREMENT COMMENT '权限ID',
                              `perm_name` varchar(64) NOT NULL COMMENT '权限名称',
                              `perm_code` varchar(64) NOT NULL COMMENT '权限标识符',
                              `parent_id` int DEFAULT '0' COMMENT '父权限ID',
                              PRIMARY KEY (`perm_id`),
                              UNIQUE KEY `uk_perm_code` (`perm_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- =============================================
-- 4. 用户角色关联表 user_role
-- =============================================
CREATE TABLE `user_role` (
                             `id` bigint NOT NULL AUTO_INCREMENT,
                             `user_id` bigint NOT NULL COMMENT '用户ID',
                             `role_id` int NOT NULL COMMENT '角色ID',
                             PRIMARY KEY (`id`),
                             KEY `fk_user_id` (`user_id`),
                             KEY `fk_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- =============================================
-- 5. 角色权限关联表 role_permission
-- =============================================
CREATE TABLE `role_permission` (
                                   `id` bigint NOT NULL AUTO_INCREMENT,
                                   `role_id` int NOT NULL COMMENT '角色ID',
                                   `perm_id` int NOT NULL COMMENT '权限ID',
                                   PRIMARY KEY (`id`),
                                   KEY `fk_rp_role` (`role_id`),
                                   KEY `fk_rp_perm` (`perm_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- =============================================
-- 6. 无人机信息表 uav
-- =============================================
CREATE TABLE `uav` (
                       `uav_id` bigint NOT NULL AUTO_INCREMENT COMMENT '无人机内部ID',
                       `uav_code` varchar(32) NOT NULL COMMENT '无人机编号',
                       `model` varchar(64) NOT NULL COMMENT '型号',
                       `status` tinyint(1) DEFAULT '1' COMMENT '1-可用 0-停用',
                       `last_inspect_date` date DEFAULT NULL COMMENT '最近年检日期',
                       `create_time` datetime NOT NULL COMMENT '创建时间',
                       PRIMARY KEY (`uav_id`),
                       UNIQUE KEY `uk_uav_code` (`uav_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='无人机信息表';

-- =============================================
-- 7. 驾驶员表 pilot
-- =============================================
CREATE TABLE `pilot` (
                         `pilot_id` bigint NOT NULL AUTO_INCREMENT COMMENT '驾驶员ID',
                         `pilot_name` varchar(32) NOT NULL COMMENT '姓名',
                         `license_no` varchar(32) NOT NULL COMMENT '执照编号',
                         `phone` varchar(16) DEFAULT NULL COMMENT '电话',
                         `total_plan_count` int NOT NULL DEFAULT 0 COMMENT '累计计划数',
                         `pending_count` int NOT NULL DEFAULT 0 COMMENT '待审批数',
                         `approved_count` int NOT NULL DEFAULT 0 COMMENT '已通过数',
                         `airspace_check_count` int NOT NULL DEFAULT 0 COMMENT '空域校验数',
                         PRIMARY KEY (`pilot_id`),
                         UNIQUE KEY `uk_license_no` (`license_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='驾驶员表';
ALTER TABLE pilot
ADD COLUMN user_id BIGINT NULL COMMENT '关联系统用户ID' AFTER phone;

-- =============================================
-- 8. 无人机-驾驶员关联表 uavpilot
-- =============================================
CREATE TABLE `uavpilot` (
                           `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                           `uav_id` bigint NOT NULL COMMENT '无人机ID',
                           `pilot_id` bigint NOT NULL COMMENT '驾驶员ID',
                           `create_time` datetime NOT NULL COMMENT '创建时间',
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_uav_pilot` (`uav_id`, `pilot_id`),
                           KEY `idx_uav_id` (`uav_id`),
                           KEY `idx_pilot_id` (`pilot_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='无人机与驾驶员关联表';

-- =============================================
-- 9. 飞行计划主表 flight_plan
-- =============================================
CREATE TABLE `flight_plan` (
                               `plan_id` bigint NOT NULL AUTO_INCREMENT COMMENT '计划内部ID',
                               `plan_no` varchar(32) NOT NULL COMMENT '计划编号',
                               `plan_name` varchar(64) NOT NULL COMMENT '计划名称',
                               `task_type` tinyint(1) NOT NULL COMMENT '0-测绘 1-巡检 2-物流 3-其他',
                               `flight_area` polygon DEFAULT NULL COMMENT '飞行区域',
                               `flight_height` decimal(8,1) NOT NULL COMMENT '飞行高度',
                               `start_time` datetime NOT NULL COMMENT '开始时间',
                               `end_time` datetime NOT NULL COMMENT '结束时间',
                               `uav_id` bigint NOT NULL COMMENT '无人机ID',
                               `task_remark` varchar(1024) DEFAULT NULL COMMENT '任务备注',
                               `pilot_id` bigint NOT NULL COMMENT '驾驶员ID',
                               `status` tinyint(1) DEFAULT '0' COMMENT '0-草稿 1-待审批 2-通过 3-驳回 4-飞行中 5-结束',
                               `airspace_check_result` tinyint(1) DEFAULT NULL COMMENT '0-通过 1-驳回 2-待审核',
                               `airspace_reject_reason` varchar(128) DEFAULT NULL COMMENT '驳回原因',
                               `create_time` datetime NOT NULL COMMENT '提交时间',
                               `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                               `version` int DEFAULT '0' COMMENT '乐观锁',
                               PRIMARY KEY (`plan_id`),
                               UNIQUE KEY `uk_plan_no` (`plan_no`),
                               KEY `idx_pilot_create` (`pilot_id`,`create_time`,`plan_id`),
                               KEY `idx_time_range` (`start_time`,`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞行计划主表';

-- =============================================
-- 10. 审批记录表 plan_audit_record
-- =============================================
CREATE TABLE `plan_audit_record` (
                                     `record_id` bigint NOT NULL AUTO_INCREMENT,
                                     `plan_id` bigint NOT NULL COMMENT '计划ID',
                                     `auditor_id` bigint NOT NULL COMMENT '审批人ID',
                                     `action` tinyint(1) NOT NULL COMMENT '0-通过 1-驳回 2-退回',
                                     `opinion` varchar(256) DEFAULT NULL COMMENT '审批意见',
                                     `create_time` datetime NOT NULL COMMENT '审批时间',
                                     PRIMARY KEY (`record_id`),
                                     KEY `fk_audit_plan` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- =============================================
-- 11. 实时监控数据表 monitor_data（按天分表）
-- =============================================
CREATE TABLE `monitor_data` (
                                `id` bigint NOT NULL AUTO_INCREMENT,
                                `plan_id` bigint NOT NULL COMMENT '计划ID',
                                `uav_code` varchar(32) NOT NULL COMMENT '无人机编号',
                                `longitude` decimal(10,6) NOT NULL COMMENT '经度',
                                `latitude` decimal(10,6) NOT NULL COMMENT '纬度',
                                `height` decimal(7,1) NOT NULL COMMENT '高度',
                                `speed` decimal(6,1) DEFAULT NULL COMMENT '速度',
                                `heading` smallint DEFAULT NULL COMMENT '航向',
                                `battery` tinyint NOT NULL COMMENT '电量',
                                `signal_strength` decimal(5,1) DEFAULT NULL COMMENT '信号强度',
                                `status` tinyint(1) NOT NULL COMMENT '0-正常 1-低电量 2-信号弱 3-超区域 4-故障',
                                `receive_time` datetime NOT NULL COMMENT '采集时间',
                                `create_time` datetime NOT NULL COMMENT '入库时间',
                                PRIMARY KEY (`id`),
                                KEY `idx_plan_receive` (`plan_id`,`receive_time`),
                                KEY `idx_uav_receive` (`uav_code`,`receive_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实时监控数据表';

-- =============================================
-- 12. 告警记录表 alert_record
-- =============================================
CREATE TABLE `alert_record` (
                                `alert_id` bigint NOT NULL AUTO_INCREMENT,
                                `plan_id` bigint NOT NULL COMMENT '计划ID',
                                `uav_code` varchar(32) NOT NULL COMMENT '无人机编号',
                                `alert_type` tinyint(1) NOT NULL COMMENT '1-超区域 2-超高度 3-低电量 4-信号丢失 5-故障',
                                `alert_detail` varchar(256) DEFAULT NULL COMMENT '详情',
                                `handle_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '处理状态：0-未处理 1-已确认 2-已解决',
                                `trigger_time` datetime NOT NULL COMMENT '触发时间',
                                `resolve_time` datetime DEFAULT NULL COMMENT '解除/处理时间',
                                `processor` varchar(32) DEFAULT NULL COMMENT '处理人',
                                `resolve_remark` varchar(256) DEFAULT NULL COMMENT '处理备注',
                                PRIMARY KEY (`alert_id`),
                                KEY `idx_plan_trigger` (`plan_id`,`trigger_time`),
                                KEY `idx_handle_status` (`handle_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录表';

-- =============================================
-- 13. 系统配置表 system_config
-- =============================================
CREATE TABLE `system_config` (
                                 `config_id` int NOT NULL AUTO_INCREMENT,
                                 `config_key` varchar(64) NOT NULL COMMENT '配置键',
                                 `config_value` varchar(256) DEFAULT NULL COMMENT '配置值',
                                 `description` varchar(128) DEFAULT NULL COMMENT '说明',
                                 PRIMARY KEY (`config_id`),
                                 UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- =============================================
-- 14. 操作日志表 operation_log
-- =============================================
CREATE TABLE `operation_log` (
                                 `log_id` bigint NOT NULL AUTO_INCREMENT,
                                 `user_id` bigint DEFAULT NULL COMMENT '操作用户',
                                 `operation` varchar(64) NOT NULL COMMENT '操作类型',
                                 `method` varchar(128) DEFAULT NULL COMMENT '方法路径',
                                 `params` text DEFAULT NULL COMMENT '参数',
                                 `ip` varchar(48) DEFAULT NULL COMMENT 'IP',
                                 `result` varchar(16) DEFAULT NULL COMMENT '结果',
                                 `duration_ms` int DEFAULT NULL COMMENT '耗时ms',
                                 `create_time` datetime NOT NULL COMMENT '操作时间',
                                 PRIMARY KEY (`log_id`),
                                 KEY `idx_user_time` (`user_id`,`create_time`),
                                 KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- =============================================
-- 15. 备份记录表 backup_record
-- =============================================
CREATE TABLE `backup_record` (
                                 `backup_id` bigint NOT NULL AUTO_INCREMENT,
                                 `backup_type` tinyint(1) NOT NULL COMMENT '0-全量 1-增量',
                                 `backup_time` datetime NOT NULL COMMENT '备份时间',
                                 `file_path` varchar(256) NOT NULL COMMENT '文件路径',
                                 `file_size` bigint DEFAULT NULL COMMENT '文件大小',
                                 `status` tinyint(1) NOT NULL COMMENT '0-成功 1-失败',
                                 PRIMARY KEY (`backup_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备份记录表';

-- =============================================
-- 16. 消息通知表 notification
-- =============================================
CREATE TABLE `notification` (
                                `notif_id` bigint NOT NULL AUTO_INCREMENT,
                                `user_id` bigint NOT NULL COMMENT '接收人ID',
                                `title` varchar(128) NOT NULL COMMENT '标题',
                                `content` varchar(512) NOT NULL COMMENT '内容',
                                `type` tinyint(1) NOT NULL COMMENT '0-站内 1-短信 2-邮件',
                                `is_read` tinyint(1) DEFAULT '0' COMMENT '0-未读 1-已读',
                                `create_time` datetime NOT NULL COMMENT '发送时间',
                                PRIMARY KEY (`notif_id`),
                                KEY `idx_user_read` (`user_id`,`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- =============================================
-- 17. 禁飞区表 no_fly_zone
-- =============================================

CREATE TABLE `no_fly_zone` (
                                `zone_id` bigint NOT NULL AUTO_INCREMENT COMMENT '禁飞区ID',
                                `zone_code` varchar(32) NOT NULL COMMENT '禁飞区编号',
                                `zone_name` varchar(64) NOT NULL COMMENT '禁飞区名称',
                                `zone_type` tinyint(1) NOT NULL DEFAULT '0' COMMENT '0-永久 1-临时 2-事件触发',
                                `area` polygon NOT NULL COMMENT '禁飞区域',
                                `min_altitude` decimal(8,1) DEFAULT NULL COMMENT '最低限制高度',
                                `max_altitude` decimal(8,1) DEFAULT NULL COMMENT '最高限制高度',
                                `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '1-启用 0-停用',
                                `remark` varchar(256) DEFAULT NULL COMMENT '备注',
                                `create_by` bigint DEFAULT NULL COMMENT '创建人',
                                `create_time` datetime NOT NULL COMMENT '创建时间',
                                `update_by` bigint DEFAULT NULL COMMENT '最后修改人',
                                `update_time` datetime DEFAULT NULL COMMENT '最后修改时间',
                                `version` int NOT NULL DEFAULT '0' COMMENT '乐观锁',
                                PRIMARY KEY (`zone_id`),
                                UNIQUE KEY `uk_zone_code` (`zone_code`),
                                KEY `idx_zone_status` (`status`),
                                SPATIAL KEY `spatial_area` (`area`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='禁飞区表';

-- =============================================
-- 18.审批流程事件表 approval_flow_event
-- =============================================
CREATE TABLE `approval_flow_event` (
  `event_id` bigint NOT NULL AUTO_INCREMENT COMMENT '流程事件ID',
  `plan_id` bigint NOT NULL COMMENT '飞行计划ID',
  `step_code` varchar(32) NOT NULL COMMENT '步骤编码：SUBMIT-提交, SYSTEM_CHECK-系统初审, RISK_ASSESS-风险研判, APPROVE-审批通过, REJECT-审批驳回, RETURN-退回补充',
  `step_name` varchar(64) NOT NULL COMMENT '步骤名称',
  `action` varchar(32) NOT NULL COMMENT '动作：提交、审核、驳回、退回、补充、完成',
  `result` varchar(32) NOT NULL COMMENT '结果：通过、驳回、待处理、已完成',
  `actor_id` bigint DEFAULT NULL COMMENT '执行人ID，系统动作可为空',
  `actor_name` varchar(64) DEFAULT NULL COMMENT '执行人姓名或系统标识',
  `risk_level` varchar(16) DEFAULT NULL COMMENT '风险等级：低风险、中风险、高风险',
  `risk_reason` varchar(512) DEFAULT NULL COMMENT '风险原因或说明',
  `remark` varchar(512) DEFAULT NULL COMMENT '补充说明',
  `created_time` datetime NOT NULL COMMENT '事件发生时间',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '同一计划内的事件排序值',
  PRIMARY KEY (`event_id`),
  KEY `idx_plan_time` (`plan_id`, `created_time`),
  KEY `idx_plan_sort` (`plan_id`, `sort_order`),
  CONSTRAINT `fk_approval_flow_event_plan`
    FOREIGN KEY (`plan_id`) REFERENCES `flight_plan` (`plan_id`)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程事件表';
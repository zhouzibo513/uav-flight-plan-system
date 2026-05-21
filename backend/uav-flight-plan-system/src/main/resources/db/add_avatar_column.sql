-- 为用户表添加头像字段
-- 执行时间：2026-05-18

USE fpm_uav_system;

-- 检查avatar字段是否已存在，如果不存在则添加
SET @dbname = DATABASE();
SET @tablename = 'user';
SET @columnname = 'avatar';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN `', @columnname, '` varchar(256) DEFAULT NULL COMMENT ''头像URL'' AFTER `email`')
));

PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

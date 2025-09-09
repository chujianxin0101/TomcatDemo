-- =============================================
-- TomcatDemo 留言板数据库初始化脚本
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `tomcat_demo` 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE `tomcat_demo`;

-- =============================================
-- 创建留言表
-- =============================================
CREATE TABLE IF NOT EXISTS `messages` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `author` varchar(100) NOT NULL COMMENT '留言作者',
  `content` text NOT NULL COMMENT '留言内容',
  `message_type` varchar(20) NOT NULL DEFAULT 'permanent' COMMENT '留言类型：session=会话留言，permanent=永久留言',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1=正常，0=删除',
  PRIMARY KEY (`id`),
  KEY `idx_author` (`author`),
  KEY `idx_message_type` (`message_type`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='留言表';

-- =============================================
-- 插入测试数据
-- =============================================
INSERT INTO `messages` (`author`, `content`, `message_type`, `create_time`) VALUES
('admin', '欢迎使用留言板系统！这是第一条永久留言。', 'permanent', NOW()),
('admin', '永久留言会保存到数据库中，服务器重启后依然存在。', 'permanent', DATE_SUB(NOW(), INTERVAL 1 MINUTE)),
('admin', '会话留言只在当前会话中有效，服务器重启后会消失。', 'permanent', DATE_SUB(NOW(), INTERVAL 2 MINUTE));

-- =============================================
-- 创建用户表（可选，用于扩展用户管理功能）
-- =============================================
CREATE TABLE IF NOT EXISTS `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码（SHA-256加密存储）',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `nickname` varchar(100) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `last_login_time` timestamp NULL DEFAULT NULL COMMENT '最后登录时间',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：1=正常，0=禁用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入默认管理员用户（密码：123456，已使用SHA-256加密）
INSERT INTO `users` (`username`, `password`, `nickname`, `create_time`) VALUES
('admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '管理员', NOW());

-- =============================================
-- 创建留言统计视图（可选）
-- =============================================
CREATE OR REPLACE VIEW `message_stats` AS
SELECT 
    `message_type`,
    COUNT(*) as `total_count`,
    COUNT(CASE WHEN DATE(create_time) = CURDATE() THEN 1 END) as `today_count`,
    MAX(`create_time`) as `latest_time`
FROM `messages` 
WHERE `status` = 1 
GROUP BY `message_type`;

-- =============================================
-- 创建存储过程：清理过期会话留言（可选）
-- =============================================
DELIMITER //
CREATE PROCEDURE `CleanExpiredSessionMessages`()
BEGIN
    -- 这个存储过程在实际应用中可能不需要，因为会话留言存储在内存中
    -- 这里只是作为示例，展示如何清理数据
    DELETE FROM `messages` 
    WHERE `message_type` = 'session' 
    AND `create_time` < DATE_SUB(NOW(), INTERVAL 1 DAY);
    
    SELECT ROW_COUNT() as affected_rows;
END //
DELIMITER ;

-- =============================================
-- 创建索引优化查询性能
-- =============================================
-- 复合索引：按类型和时间查询
CREATE INDEX `idx_type_time` ON `messages` (`message_type`, `create_time` DESC);

-- 复合索引：按作者和时间查询
CREATE INDEX `idx_author_time` ON `messages` (`author`, `create_time` DESC);

-- =============================================
-- 数据库配置建议
-- =============================================
-- 1. 确保 MySQL 服务器时区设置正确
-- SET GLOBAL time_zone = '+8:00';

-- 2. 确保字符集设置正确
-- ALTER DATABASE tomcat_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 3. 建议的 my.cnf 配置片段：
-- [mysqld]
-- character-set-server=utf8mb4
-- collation-server=utf8mb4_unicode_ci
-- default-time-zone='+8:00'

-- =============================================
-- 查询示例
-- =============================================
-- 查看所有留言
-- SELECT * FROM messages ORDER BY create_time DESC;

-- 查看留言统计
-- SELECT * FROM message_stats;

-- 查看今天的留言
-- SELECT * FROM messages WHERE DATE(create_time) = CURDATE() ORDER BY create_time DESC;

-- 按作者查询留言
-- SELECT * FROM messages WHERE author = 'admin' ORDER BY create_time DESC;

-- =============================================
-- 权限设置建议
-- =============================================
-- 创建专用数据库用户（生产环境建议）
-- CREATE USER 'tomcat_user'@'localhost' IDENTIFIED BY 'your_secure_password';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON tomcat_demo.* TO 'tomcat_user'@'localhost';
-- FLUSH PRIVILEGES;

-- =============================================
-- 脚本执行完成
-- =============================================
SELECT 'TomcatDemo 数据库初始化完成！' as message;
SELECT COUNT(*) as total_messages FROM messages;
SELECT COUNT(*) as total_users FROM users;

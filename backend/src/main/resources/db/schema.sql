-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `community_groupon` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `community_groupon`;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `role` int(11) NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入初始数据
INSERT INTO `user` (`id`, `username`, `password`, `name`, `phone`, `address`, `role`, `create_time`, `update_time`) VALUES
(1, 'admin', '123456', '管理员', '13800138000', '北京市朝阳区', 1, NOW(), NOW()),
(2, 'user1', '123456', '张三', '13800138001', '上海市浦东新区', 0, NOW(), NOW()),
(3, 'user2', '123456', '李四', '13800138002', '广州市天河区', 0, NOW(), NOW());

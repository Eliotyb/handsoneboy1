USE `community_groupon`;

-- 检查并插入管理员账号（如果不存在）
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `name`, `phone`, `address`, `role`, `create_time`, `update_time`) VALUES
(1, 'admin', '123456', '管理员', '13800138000', '北京市朝阳区', 1, NOW(), NOW()),
(2, 'user1', '123456', '张三', '13800138001', '上海市浦东新区', 0, NOW(), NOW()),
(3, 'user2', '123456', '李四', '13800138002', '广州市天河区', 0, NOW(), NOW());

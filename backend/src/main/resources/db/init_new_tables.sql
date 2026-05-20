-- ============================================================
-- 脉动商城 - 数据库增量初始化脚本
-- 功能：创建新增的业务表并插入示例数据
-- 执行方式：mysql -u root -p123456 community_groupon < init_new_tables.sql
-- 日期：2026-05-19
-- ============================================================

USE `community_groupon`;

-- ============================================================
-- 1. 收藏夹表 (favorite)
-- ============================================================
CREATE TABLE IF NOT EXISTS `favorite` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) DEFAULT NULL COMMENT '商品名称',
  `product_image` varchar(500) DEFAULT NULL COMMENT '商品图片URL',
  `price` decimal(10,2) DEFAULT NULL COMMENT '收藏时价格',
  `category` varchar(50) DEFAULT NULL COMMENT '商品分类',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='收藏夹表';

-- 插入示例收藏数据（user_id=2 是测试用户）
INSERT IGNORE INTO `favorite` (`user_id`, `product_id`, `product_name`, `product_image`, `price`, `category`, `create_time`) VALUES
(2, 1, 'Apple AirPods Pro 2', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20AirPods%20Pro%20wireless%20earbuds%2C%20white%2C%20premium%20product%20photo&image_size=square', 1899.00, '数码产品', NOW()),
(2, 4, 'SK-II神仙水护肤套装', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=SK-II%20facial%20treatment%20essence%2C%20skincare%20products%2C%20luxury%20beauty&image_size=square', 1540.00, '美妆护肤', NOW() - INTERVAL 1 DAY),
(2, 7, '《人类简史》精装版', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sapiens%20book%20hardcover%2C%20Yuval%20Noah%20Harari%2C%20history%20book&image_size=square', 68.00, '图书文具', NOW() - INTERVAL 2 DAY);

-- ============================================================
-- 2. 优惠券表 (coupon)
-- ============================================================
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `title` varchar(100) NOT NULL COMMENT '优惠券标题',
  `amount` int(11) NOT NULL COMMENT '优惠金额（元）',
  `condition` varchar(100) DEFAULT NULL COMMENT '使用条件（如：满99可用）',
  `status` varchar(20) NOT NULL DEFAULT 'available' COMMENT '状态：available-可用，used-已使用，expired-已过期',
  `source` varchar(20) DEFAULT 'system' COMMENT '来源：system-系统发放，exchange-兑换，activity-活动领取',
  `receive_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='优惠券表';

-- 插入示例优惠券数据（覆盖三种状态）
INSERT IGNORE INTO `coupon` (`user_id`, `title`, `amount`, `condition`, `status`, `source`, `receive_time`, `expire_time`) VALUES
(2, '新人专享券', 20, '满99可用', 'available', 'system', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)),
(2, '满减大促券', 50, '满299可用', 'available', 'activity', NOW() - INTERVAL 5 DAY, DATE_ADD(NOW(), INTERVAL 25 DAY)),
(2, '会员专享券', 30, '满199可用', 'used', 'system', NOW() - INTERVAL 10 DAY, DATE_ADD(NOW(), INTERVAL 20 DAY)),
(2, '限时特惠券', 15, '满89可用', 'expired', 'activity', NOW() - INTERVAL 40 DAY, NOW() - INTERVAL 10 DAY);

-- ============================================================
-- 3. 钱包表 (wallet)
-- ============================================================
CREATE TABLE IF NOT EXISTS `wallet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '钱包ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `balance` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '余额（元）',
  `points` int(11) NOT NULL DEFAULT 0 COMMENT '积分',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='钱包表';

-- 插入示例钱包数据
INSERT IGNORE INTO `wallet` (`user_id`, `balance`, `points`, `create_time`, `update_time`) VALUES
(1, 9999.99, 99999, NOW(), NOW()),
(2, 1280.00, 5680, NOW(), NOW()),
(3, 566.50, 2340, NOW(), NOW());

-- ============================================================
-- 4. 确保购物车有测试数据
-- ============================================================
INSERT IGNORE INTO `cart` (`user_id`, `product_id`, `quantity`, `create_time`) VALUES
(2, 1, 2, NOW()),
(2, 4, 1, NOW()),
(2, 7, 3, NOW());

-- ============================================================
-- 验证脚本执行结果
-- ============================================================
SELECT '✅ 数据库初始化完成！' AS status;

SELECT 
  (SELECT COUNT(*) FROM favorite) AS '收藏记录数',
  (SELECT COUNT(*) FROM coupon WHERE status='available') AS '可用优惠券数',
  (SELECT COUNT(*) FROM coupon WHERE status='used') AS '已使用优惠券数',
  (SELECT COUNT(*) FROM coupon WHERE status='expired') AS '已过期优惠券数',
  (SELECT COUNT(*) FROM wallet) AS '钱包账户数',
  (SELECT COUNT(*) FROM cart) AS '购物车商品数'
AS '数据统计';

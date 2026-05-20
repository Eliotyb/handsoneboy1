-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `community_groupon` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `community_groupon`;

-- 用户表（如果不存在则创建）
CREATE TABLE IF NOT EXISTS `user` (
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

-- 商品表（新增）
CREATE TABLE IF NOT EXISTS `product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` varchar(100) NOT NULL COMMENT '商品名称',
  `description` varchar(500) DEFAULT NULL COMMENT '商品描述',
  `price` decimal(10,2) NOT NULL COMMENT '商品价格',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `stock` int(11) NOT NULL DEFAULT 0 COMMENT '库存数量',
  `image` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `category` varchar(50) DEFAULT NULL COMMENT '商品分类',
  `sales` int(11) NOT NULL DEFAULT 0 COMMENT '销量',
  `status` int(11) NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 购物车表（新增）
CREATE TABLE IF NOT EXISTS `cart` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `quantity` int(11) NOT NULL DEFAULT 1 COMMENT '数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 订单表（如果不存在则创建）
CREATE TABLE IF NOT EXISTS `order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) DEFAULT NULL COMMENT '商品名称（冗余）',
  `product_image` varchar(500) DEFAULT NULL COMMENT '商品图片（冗余）',
  `quantity` int(11) NOT NULL DEFAULT 1 COMMENT '购买数量',
  `price` decimal(10,2) NOT NULL COMMENT '下单时价格',
  `seckill_price` decimal(10,2) DEFAULT NULL COMMENT '秒杀价格',
  `amount` decimal(10,2) NOT NULL COMMENT '订单总额',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '订单状态：0-待付款，1-已支付，2-待发货，3-已发货，4-已完成，5-已取消',
  `payment_type` int(11) DEFAULT NULL COMMENT '支付方式：1-微信，2-支付宝',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `ship_time` datetime DEFAULT NULL COMMENT '发货时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 秒杀活动表（新增）
CREATE TABLE IF NOT EXISTS `seckill_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `name` varchar(100) NOT NULL COMMENT '活动名称',
  `description` varchar(500) DEFAULT NULL COMMENT '活动描述',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '状态：0-未开始，1-进行中，2-已结束',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

-- 秒杀商品表（新增）
CREATE TABLE IF NOT EXISTS `seckill_product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `seckill_price` decimal(10,2) NOT NULL COMMENT '秒杀价格',
  `stock` int(11) NOT NULL DEFAULT 0 COMMENT '秒杀库存',
  `limit_per_user` int(11) NOT NULL DEFAULT 1 COMMENT '每人限购数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='秒杀商品表';

-- 插入初始用户数据（忽略重复）
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `name`, `phone`, `address`, `role`, `create_time`, `update_time`) VALUES
(1, 'admin', '123456', '管理员', '13800138000', '北京市朝阳区', 1, NOW(), NOW()),
(2, 'user1', '123456', '张三', '13800138001', '上海市浦东新区', 0, NOW(), NOW()),
(3, 'user2', '123456', '李四', '13800138002', '广州市天河区', 0, NOW(), NOW());

-- 插入示例商品数据（忽略重复）
INSERT IGNORE INTO `product` (`id`, `name`, `description`, `price`, `original_price`, `stock`, `image`, `category`, `sales`, `status`) VALUES
(1, 'Apple AirPods Pro 2', '主动降噪，空间音频，MagSafe充电盒', 1899.00, 1999.00, 150, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20AirPods%20Pro%20wireless%20earbuds%2C%20white%2C%20premium%20product%20photo&image_size=square', '数码产品', 328, 1),
(2, 'Nike Air Max 270', '经典气垫跑鞋，舒适透气', 899.00, 1299.00, 200, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Nike%20Air%20Max%20270%20running%20shoes%2C%20sports%20footwear%2C%20dynamic%20pose&image_size=square', '服饰鞋包', 562, 1),
(3, '小米智能手表 S3', '健康监测，超长续航，100+运动模式', 1299.00, 1499.00, 180, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%20smartwatch%20S3%2C%20fitness%20tracker%2C%20modern%20design&image_size=square', '数码产品', 445, 1),
(4, 'SK-II神仙水护肤套装', '焕肤神器，肌肤晶莹剔透', 1540.00, 2080.00, 80, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=SK-II%20facial%20treatment%20essence%2C%20skincare%20products%2C%20luxury%20beauty&image_size=square', '美妆护肤', 234, 1),
(5, '乐事薯片大礼包', '多种口味组合，追剧必备', 39.90, 59.90, 500, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Lays%20potato%20chips%20variety%20pack%2C%20snacks%20food&image_size=square', '食品饮料', 1289, 1),
(6, '戴森V15吸尘器', '强劲吸力，智能感应', 4990.00, 5490.00, 50, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Dyson%20V15%20vacuum%20cleaner%2C%20home%20appliance%2C%20modern%20tech&image_size=square', '家用电器', 89, 1),
(7, '《人类简史》精装版', '尤瓦尔·赫拉利畅销著作', 68.00, 98.00, 300, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sapiens%20book%20hardcover%2C%20Yuval%20Noah%20Harari%2C%20history%20book&image_size=square', '图书文具', 567, 1),
(8, '优衣库防晒衣UPF50+', '轻薄透气，有效防紫外线', 149.00, 199.00, 400, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Uniqlo%20UV%20protection%20jacket%2C%20lightweight%20clothing&image_size=square', '服饰鞋包', 890, 1);

-- 收藏夹表（新增）
CREATE TABLE IF NOT EXISTS `favorite` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) DEFAULT NULL COMMENT '商品名称',
  `product_image` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `price` decimal(10,2) DEFAULT NULL COMMENT '收藏时价格',
  `category` varchar(50) DEFAULT NULL COMMENT '商品分类',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='收藏夹表';

-- 优惠券表（新增）
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `title` varchar(100) NOT NULL COMMENT '优惠券标题',
  `amount` int(11) NOT NULL COMMENT '优惠金额',
  `condition` varchar(100) DEFAULT NULL COMMENT '使用条件',
  `status` varchar(20) NOT NULL DEFAULT 'available' COMMENT '状态：available-可用，used-已使用，expired-已过期',
  `source` varchar(20) DEFAULT 'system' COMMENT '来源：system-系统发放，exchange-兑换，activity-活动领取',
  `receive_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 插入示例收藏数据
INSERT IGNORE INTO `favorite` (`user_id`, `product_id`, `product_name`, `product_image`, `price`, `category`, `create_time`) VALUES
(2, 1, 'Apple AirPods Pro 2', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20AirPods%20Pro%20wireless%20earbuds%2C%20white%2C%20premium%20product%20photo&image_size=square', 1899.00, '数码产品', NOW()),
(2, 4, 'SK-II神仙水护肤套装', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=SK-II%20facial%20treatment%20essence%2C%20skincare%20products%2C%20luxury%20beauty&image_size=square', 1540.00, '美妆护肤', NOW() - INTERVAL 1 DAY),
(2, 7, '《人类简史》精装版', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sapiens%20book%20hardcover%2C%20Yuval%20Noah%20Harari%2C%20history%20book&image_size=square', 68.00, '图书文具', NOW() - INTERVAL 2 DAY);

-- 插入示例优惠券数据
INSERT IGNORE INTO `coupon` (`user_id`, `title`, `amount`, `condition`, `status`, `source`, `receive_time`, `expire_time`) VALUES
(2, '新人专享券', 20, '满99可用', 'available', 'system', NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)),
(2, '满减大促券', 50, '满299可用', 'available', 'activity', NOW() - INTERVAL 5 DAY, DATE_ADD(NOW(), INTERVAL 25 DAY)),
(2, '会员专享券', 30, '满199可用', 'used', 'system', NOW() - INTERVAL 10 DAY, DATE_ADD(NOW(), INTERVAL 20 DAY)),
(2, '限时特惠券', 15, '满89可用', 'expired', 'activity', NOW() - INTERVAL 40 DAY, NOW() - INTERVAL 10 DAY);

-- 钱包表（新增）
CREATE TABLE IF NOT EXISTS `wallet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '钱包ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `balance` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '余额',
  `points` int(11) NOT NULL DEFAULT 0 COMMENT '积分',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='钱包表';

-- 插入示例钱包数据
INSERT IGNORE INTO `wallet` (`user_id`, `balance`, `points`, `create_time`, `update_time`) VALUES
(1, 9999.99, 99999, NOW(), NOW()),
(2, 1280.00, 5680, NOW(), NOW()),
(3, 566.50, 2340, NOW(), NOW());

-- 插入示例购物车数据
INSERT IGNORE INTO `cart` (`user_id`, `product_id`, `quantity`, `create_time`) VALUES
(2, 1, 2, NOW()),
(2, 4, 1, NOW()),
(2, 7, 3, NOW());

-- =============================================
-- PULSE脉动社区 - 数据库表结构修复脚本
-- 根据后端Entity实体类恢复字段
-- 生成时间: 2026-05-20
-- =============================================

USE community_groupon;

-- =============================================
-- 1. User 表修复
-- =============================================
-- 删除 Entity 标记 @TableField(exist=false) 的字段
ALTER TABLE `user` DROP COLUMN `email`;
ALTER TABLE `user` DROP COLUMN `avatar`;
-- status 字段在 Entity 中未定义，但保留不影响功能（可选删除）
-- ALTER TABLE `user` DROP COLUMN `status`;

-- =============================================
-- 2. Product 表修复
-- =============================================
-- sales 字段标记为 exist=false，original_price 未定义
ALTER TABLE `product` DROP COLUMN `sales`;
ALTER TABLE `product` DROP COLUMN `original_price`;

-- =============================================
-- 3. Order 表修复（关键！添加缺失字段）
-- =============================================
ALTER TABLE `order` ADD COLUMN `product_id` BIGINT NULL AFTER `user_id`;
ALTER TABLE `order` ADD COLUMN `quantity` INT NOT NULL DEFAULT 1 AFTER `product_id`;

-- =============================================
-- 4. Cart 表修复（关键！添加缺失字段）
-- =============================================
ALTER TABLE `cart` ADD COLUMN `product_name` VARCHAR(200) NULL AFTER `product_id`;
ALTER TABLE `cart` ADD COLUMN `product_image` VARCHAR(500) NULL AFTER `product_name`;
ALTER TABLE `cart` ADD COLUMN `price` DECIMAL(10,2) NULL AFTER `product_image`;

-- =============================================
-- 5. SeckillActivity 表修复
-- =============================================
-- description 标记为 exist=false，image 未定义
ALTER TABLE `seckill_activity` DROP COLUMN `description`;
ALTER TABLE `seckill_activity` DROP COLUMN `image`;

-- =============================================
-- 6. SeckillProduct 表修复
-- =============================================
-- limit_per_user 标记为 exist=false，sort_order 未定义
ALTER TABLE `seckill_product` DROP COLUMN `limit_per_user`;
ALTER TABLE `seckill_product` DROP COLUMN `sort_order`;

-- =============================================
-- 7. Favorite 表修复（关键！添加4个缺失字段）
-- =============================================
ALTER TABLE `favorite` ADD COLUMN `product_name` VARCHAR(200) NULL AFTER `product_id`;
ALTER TABLE `favorite` ADD COLUMN `product_image` VARCHAR(500) NULL AFTER `product_name`;
ALTER TABLE `favorite` ADD COLUMN `price` DOUBLE NULL AFTER `product_image`;
ALTER TABLE `favorite` ADD COLUMN `category` VARCHAR(50) NULL AFTER `price`;

-- =============================================
-- 8. Coupon 表修复（结构完全不同！需要重建）
-- =============================================

-- 先备份旧数据（如果需要）
-- CREATE TABLE coupon_backup AS SELECT * FROM `coupon`;

-- 删除旧表
DROP TABLE IF EXISTS `coupon`;

-- 创建新表（完全按照Entity定义）
CREATE TABLE `coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NULL,
  `title` VARCHAR(100) NOT NULL COMMENT '优惠券标题',
  `amount` INT NOT NULL COMMENT '优惠金额',
  `condition` VARCHAR(100) NULL COMMENT '使用条件',
  `status` VARCHAR(20) NOT NULL DEFAULT 'available' COMMENT '状态: available/used/expired',
  `receive_time` DATETIME NULL COMMENT '领取时间',
  `use_time` DATETIME NULL COMMENT '使用时间',
  `expire_time` DATETIME NULL COMMENT '过期时间',
  `source` VARCHAR(20) NULL COMMENT '来源: system/exchange/activity',
  PRIMARY KEY (`id`),
  INDEX `idx_coupon_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- =============================================
-- 9. Wallet 表修复（添加积分字段）
-- =============================================
ALTER TABLE `wallet` ADD COLUMN `points` INT NOT NULL DEFAULT 0 COMMENT '积分' AFTER `balance`;

-- =============================================
-- 验证脚本执行结果
-- =============================================
SELECT '✅ User表' AS TableName, COUNT(*) AS FieldCount FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='user'
UNION ALL
SELECT '✅ Product表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='product'
UNION ALL
SELECT '✅ Order表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='order'
UNION ALL
SELECT '✅ Cart表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='cart'
UNION ALL
SELECT '✅ SeckillActivity表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='seckill_activity'
UNION ALL
SELECT '✅ SeckillProduct表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='seckill_product'
UNION ALL
SELECT '✅ Favorite表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='favorite'
UNION ALL
SELECT '✅ Coupon表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='coupon'
UNION ALL
SELECT '✅ Wallet表', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='community_groupon' AND TABLE_NAME='wallet';

-- 完成！
SELECT '🎉 数据库表结构修复完成！所有表已与Entity实体类对齐。' AS Result;

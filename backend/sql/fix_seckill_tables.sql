-- 修复秒杀活动表结构
USE `community_groupon`;

-- 1. 添加 description 列到 seckill_activity 表（如果不存在）
SET @dbname = DATABASE();
SET @tablename = 'seckill_activity';
SET @columnname = 'description';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  'ALTER TABLE `seckill_activity` ADD COLUMN `description` varchar(500) DEFAULT NULL COMMENT ''活动描述'' AFTER `name`'
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 2. 添加 sold_count 列到 seckill_product 表（如果不存在）
SET @tablename2 = 'seckill_product';
SET @columnname2 = 'sold_count';
SET @preparedStatement2 = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename2 AND COLUMN_NAME = @columnname2) > 0,
  'SELECT 1',
  'ALTER TABLE `seckill_product` ADD COLUMN `sold_count` int(11) NOT NULL DEFAULT 0 COMMENT ''已售数量'' AFTER `limit_per_user`'
));
PREPARE alterIfNotExists2 FROM @preparedStatement2;
EXECUTE alterIfNotExists2;
DEALLOCATE PREPARE alterIfNotExists2;

-- 3. 显示表结构确认修复成功
DESCRIBE `seckill_activity`;
DESCRIBE `seckill_product`;

SELECT '✅ 秒杀表结构修复完成！' AS result;

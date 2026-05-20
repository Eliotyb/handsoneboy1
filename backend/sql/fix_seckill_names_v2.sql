-- ============================================
-- 强制更新所有乱码记录（按ID直接匹配）
-- ============================================

-- 直接按ID更新（不依赖name字段匹配）
UPDATE seckill_activity SET name = '运动装备大促' WHERE id = 20;
UPDATE seckill_activity SET name = '家居生活好物节' WHERE id = 21;
UPDATE seckill_activity SET name = '食品饮料狂欢购' WHERE id = 22;
UPDATE seckill_activity SET name = '图书文具开学季' WHERE id = 23;
UPDATE seckill_activity SET name = '母婴童装特惠场' WHERE id = 24;
UPDATE seckill_activity SET name = '时尚服饰新品秀' WHERE id = 25;
UPDATE seckill_activity SET name = '智能数码抢购夜' WHERE id = 26;
UPDATE seckill_activity SET name = '户外探险装备季' WHERE id = 27;
UPDATE seckill_activity SET name = '健康保健养生节' WHERE id = 28;

-- 同时优化已有的中文名称（更吸引人）
UPDATE seckill_activity SET name = '618巅峰秒杀狂欢' WHERE id = 1;
UPDATE seckill_activity SET name = '双11全民购物节' WHERE id = 2;
UPDATE seckill_activity SET name = '周年庆典感恩回馈' WHERE id = 3;
UPDATE seckill_activity SET name = '818数码发烧友盛宴' WHERE id = 4;
UPDATE seckill_activity SET name = '午夜低音音乐派对' WHERE id = 5;
UPDATE seckill_activity SET name = '电子音乐节电音之夜' WHERE id = 6;
UPDATE seckill_activity SET name = '校园青春演唱会' WHERE id = 7;

-- 处理其他可能的乱码ID
UPDATE seckill_activity SET name = CONCAT('限时特惠活动_', id) 
WHERE (name LIKE '%?%' OR name LIKE '%??%' OR name IS NULL OR name = '' OR name LIKE '%????%')
AND id NOT IN (1,2,3,4,5,6,7,8,9,10);

-- 验证结果
SELECT id, name, DATE_FORMAT(start_time, '%m-%d %H:%i') as start, status FROM seckill_activity ORDER BY id LIMIT 30;

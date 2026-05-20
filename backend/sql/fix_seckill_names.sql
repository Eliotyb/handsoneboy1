-- ============================================
-- 修复 seckill_activity 表乱码数据
-- 将所有 "?? ?????" 更新为高质量中文活动名称
-- 执行时间: 2026-05-19
-- ============================================

-- 更新 ID 8: 校园演唱 (2026-05-19)
UPDATE seckill_activity SET name = '校园音乐狂欢节' WHERE id = 8 AND (name LIKE '??%' OR name LIKE '%???%');

-- 更新 ID 9: 乱码 (2026-05-19)
UPDATE seckill_activity SET name = '数码潮品特卖会' WHERE id = 9 AND (name LIKE '??%' OR name LIKE '%???%');

-- 更新 ID 10: 乱码 (2026-05-19)
UPDATE seckill_activity SET name = '美妆护肤盛典' WHERE id = 10 AND (name LIKE '??%' OR name LIKE '%???%');

-- 更新 ID 20: [??] ???? (2026-05-19)
UPDATE seckill_activity SET name = '运动装备大促' WHERE id = 20 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 更新 ID 21: [??] ?????? (2026-05-19)
UPDATE seckill_activity SET name = '家居生活好物节' WHERE id = 21 AND (name LIKE '[??]%' OR name LIKE '%????%');

-- 更新 ID 22: [??] ???? (2026-05-19)
UPDATE seckill_activity SET name = '食品饮料狂欢购' WHERE id = 22 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 更新 ID 23: [??] ??? (2026-05-20)
UPDATE seckill_activity SET name = '图书文具开学季' WHERE id = 23 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 更新 ID 24: [??] ???? (2026-05-20)
UPDATE seckill_activity SET name = '母婴童装特惠场' WHERE id = 24 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 更新 ID 25: [??] ??? (2026-05-20)
UPDATE seckill_activity SET name = '时尚服饰新品秀' WHERE id = 25 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 更新 ID 26: [??] ?1??? (2026-05-21)
UPDATE seckill_activity SET name = '智能数码抢购夜' WHERE id = 26 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 更新 ID 27: [??] ???? (2026-05-21)
UPDATE seckill_activity SET name = '户外探险装备季' WHERE id = 27 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 更新 ID 28: [??] ???? (2026-05-21)
UPDATE seckill_activity SET name = '健康保健养生节' WHERE id = 28 AND (name LIKE '[??]%' OR name LIKE '%???%');

-- 兜底：更新所有包含问号的记录
UPDATE seckill_activity SET 
  name = CASE id
    WHEN 1 THEN '618巅峰秒杀'
    WHEN 2 THEN '双11狂欢专场'
    WHEN 3 THEN '周年庆典特惠'
    WHEN 4 THEN '818数码盛宴'
    WHEN 5 THEN '午夜音乐派对'
    WHEN 6 THEN '电子音乐狂欢'
    WHEN 7 THEN '校园演唱会'
    WHEN 8 THEN '校园音乐狂欢节'
    WHEN 9 THEN '数码潮品特卖会'
    WHEN 10 THEN '美妆护肤盛典'
    WHEN 20 THEN '运动装备大促'
    WHEN 21 THEN '家居生活好物节'
    WHEN 22 THEN '食品饮料狂欢购'
    WHEN 23 THEN '图书文具开学季'
    WHEN 24 THEN '母婴童装特惠场'
    WHEN 25 THEN '时尚服饰新品秀'
    WHEN 26 THEN '智能数码抢购夜'
    WHEN 27 THEN '户外探险装备季'
    WHEN 28 THEN '健康保健养生节'
    ELSE CONCAT('限时特惠活动_', id)
  END
WHERE name LIKE '%?%' OR name LIKE '%??%' OR name IS NULL OR name = '';

-- 验证更新结果
SELECT id, name, start_time, end_time, status FROM seckill_activity ORDER BY id LIMIT 30;

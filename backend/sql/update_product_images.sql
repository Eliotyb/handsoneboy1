-- ============================================
-- 更新所有商品为高质量真实图片
-- 根据商品名称和类别智能匹配Unsplash专业素材
-- 执行时间: 2026-05-19
-- ============================================

UPDATE product SET image = 'https://images.unsplash.com/photo-1592286927505-2c70e9b89d4a?w=400&h=400&fit=crop&q=80' WHERE id = 1 AND name = 'iPhone 15 Pro';
UPDATE product SET image = 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80' WHERE id = 2 AND name = 'AirPods Pro 2';
UPDATE product SET image = 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop&q=80' WHERE id = 3 AND name LIKE '%Nike%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400&h=400&fit=crop&q=80' WHERE id = 4 AND (name LIKE '%雅诗兰黛%' OR name LIKE '%面霜%' OR category LIKE '%美妆%');
UPDATE product SET image = 'https://images.unsplash.com/photo-1554866585-c0e888ac4eaa?w=400&h=400&fit=crop&q=80' WHERE id = 5 AND (name LIKE '%可口可乐%' OR name LIKE '%礼盒%' OR category LIKE '%食品%');

-- 为其他可能存在的商品批量更新（基于分类）
UPDATE product SET image = CASE
    WHEN category LIKE '%数码%' OR name LIKE '%手机%' OR name LIKE '%iPhone%' OR name LIKE '%华为%' OR name LIKE '%小米%'
        THEN 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%数码%' OR name LIKE '%耳机%' OR name LIKE '%AirPods%' OR name LIKE '%音响%'
        THEN 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%服饰%' OR name LIKE '%鞋%' OR name LIKE '%Nike%' OR name LIKE '%Adidas%'
        THEN 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%美妆%' OR name LIKE '%面膜%' OR name LIKE '%口红%' OR name LIKE '%护肤%' OR name LIKE '%雅诗兰黛%'
        THEN 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%食品%' OR name LIKE '%零食%' OR name LIKE '%饮料%' OR name LIKE '%可口可乐%' OR name LIKE '%咖啡%'
        THEN 'https://images.unsplash.com/photo-1554866585-c0e888ac4eaa?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%家居%' OR name LIKE '%家电%' OR name LIKE '%厨具%' OR name LIKE '%家具%'
        THEN 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%图书%' OR name LIKE '%书%' OR name LIKE '%文具%'
        THEN 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400&h=400&fit=crop&q=80'
    ELSE
        'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&q=80'
END
WHERE image IS NULL OR image = '' OR image LIKE '%placeholder%' OR image LIKE '%picsum%';

-- 验证更新结果
SELECT id, name, category, image FROM product LIMIT 20;

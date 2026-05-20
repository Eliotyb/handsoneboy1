-- ============================================
-- 更新所有商品为Unsplash真实高质量图片
-- 执行时间: 2026-05-19
-- ============================================

UPDATE product SET image = 'https://images.unsplash.com/photo-1592286927505-2c70e9b89d4a?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%手表%' OR name LIKE '%watch%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%音箱%' OR name LIKE '%音响%' OR name LIKE '%speaker%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1590658268037-6bf21f9d7def?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%耳机%' OR name LIKE '%earphone%' OR name LIKE '%earbud%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%平板%' OR name LIKE '%tablet%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%笔记本%' OR name LIKE '%laptop%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%手机%' OR name LIKE '%phone%' OR name LIKE '%iPhone%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%口红%' OR name LIKE '%lipstick%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%精华%' OR name LIKE '%serum%' OR name LIKE '%护肤%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%防晒%' OR name LIKE '%sunscreen%';
UPDATE product SET image = 'https://images.unsplash.com/photo-159364263255667b9141c2b08e4a3f3?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%香水%' OR name LIKE '%perfume%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%眼影%' OR name LIKE '%eyeshadow%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1617897903246-719242758045?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%洁面%' OR name LIKE '%cleanser%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%鞋%' OR name LIKE '%shoe%' OR name LIKE '%Nike%' OR name LIKE '%sneaker%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%包%' OR name LIKE '%bag%' OR name LIKE '%backpack%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1441986300917-646600bd8021?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%外套%' OR name LIKE '%jacket%' OR name LIKE '%牛仔%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1434389677669-e08b4cda3100?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%毛衣%' OR name LIKE '%sweater%';
UPDATE product SET image = 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&h=400&fit=crop&q=80' WHERE (name LIKE '%坚果%' OR name LIKE '%零食%' OR name LIKE '%礼盒%' OR category LIKE '%食品%') AND id <= 25;
UPDATE product SET image = 'https://images.unsplash.com/photo-1510812431401-41d2bd2722d3?w=400&h=400&fit=crop&q=80' WHERE name LIKE '%红酒%' OR name LIKE '%wine%' OR name LIKE '%酒%';

-- 批量兜底：将所有剩余的text_to_image链接替换为Unsplash
UPDATE product SET image = CASE
    WHEN category LIKE '%数码%' THEN 'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%美妆%' OR category LIKE '%时尚%' THEN 'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%服饰%' OR category LIKE '%鞋包%' THEN 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%食品%' OR category LIKE '%生鲜%' THEN 'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=400&h=400&fit=crop&q=80'
    WHEN category LIKE '%家居%' THEN 'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=400&h=400&fit=crop&q=80'
    ELSE 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&q=80'
END
WHERE image LIKE '%text_to_image%' OR image IS NULL OR image = '';

SELECT COUNT(*) as total_updated FROM product WHERE image NOT LIKE '%text_to_image%' AND image IS NOT NULL AND image != '';

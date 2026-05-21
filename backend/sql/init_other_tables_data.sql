-- =============================================
-- 第二部分：其他表的示例数据
-- =============================================

SET NAMES utf8mb4;

-- =============================================
-- 1. User表（确保有测试用户）
-- =============================================
UPDATE user SET 
  username = 'admin',
  password = '$2a$10$N.zmdr9k7uOCQb376NoUuO.E/VPgrTHdIkJC0KvHhaZq3jRdHqJIbO',
  phone = '13800138000',
  email = 'admin@pulse.com',
  avatar = 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop&q=80',
  role = 'admin',
  status = 1
WHERE id = 1;

UPDATE user SET 
  username = 'user1',
  password = '$2a$10$N.zmdr9k7uOCQb376NoUuO.E/VPgrTHdIkJC0KvHhaZq3jRdHqJIbO',
  phone = '13900139000',
  email = 'user1@pulse.com',
  role = 'user',
  status = 1
WHERE id = 2;

-- =============================================
-- 2. SeckillActivity表（秒杀活动数据）
-- =============================================
DELETE FROM seckill_activity;
INSERT INTO seckill_activity (id, name, description, start_time, end_time, image, status) VALUES
(1, '周末特惠场', '周末限时秒杀，全场低至1折，手慢无！', 
 NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY), 
 'https://images.unsplash.com/photo-1607061352525-16f664b26e5e?w=600&h=400&fit=crop&q=80', 1),

(2, '新品首发专场', '最新上架商品首次秒杀，抢先体验黑科技产品', 
 NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 
 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=600&h=400&fit=crop&q=80', 1),

(3, '时尚服饰新品秀', '春夏新款服饰超值抢购，时尚达人必备单品', 
 DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY), 
 'https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600&h=400&fit=crop&q=80', 0);

-- =============================================
-- 3. SeckillProduct表（秒杀商品）
-- =============================================
DELETE FROM seckill_product;
INSERT INTO seckill_product (id, activity_id, product_id, seckill_price, stock, sold_count, limit_per_user, sort_order) VALUES
(1, 1, 1, 99.00, 20, 15, 1, 1),
(2, 1, 2, 199.00, 30, 22, 1, 2),
(3, 1, 13, 99.00, 50, 45, 1, 3),
(4, 1, 19, 68.00, 40, 30, 2, 4),
(5, 2, 6, 2999.00, 10, 8, 1, 1),
(6, 2, 3, 199.00, 25, 18, 1, 2),
(7, 2, 31, 79.00, 60, 50, 2, 3),
(8, 2, 24, 88.00, 35, 28, 1, 4),
(9, 3, 14, 129.00, 40, 35, 1, 1),
(10, 3, 17, 89.00, 55, 48, 2, 2),
(11, 3, 16, 99.00, 45, 40, 1, 3);

-- =============================================
-- 4. UserAddress表（收货地址）
-- =============================================
DELETE FROM user_address;
INSERT INTO user_address (id, user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default) VALUES
(1, 1, '张三', '13800138001', '北京市', '北京市', '朝阳区', '建国路88号SOHO现代城A座1201室', 1),
(2, 1, '李四', '13900139002', '上海市', '上海市', '浦东新区', '陆家嘴环路1000号恒生银行大厦2801', 0),
(3, 2, '王五', '13700137003', '广东省', '深圳市', '南山区', '科技园南区深南大道9988号腾讯大厦', 1);

-- =============================================
-- 5. Cart表（购物车）
-- =============================================
DELETE FROM cart;
INSERT INTO cart (id, user_id, product_id, quantity, selected) VALUES
(1, 1, 1, 1, 1),
(2, 1, 2, 2, 1),
(3, 1, 19, 1, 0),
(4, 2, 3, 1, 1),
(5, 2, 13, 1, 1);

-- =============================================
-- 6. Coupon表（优惠券）
-- =============================================
DELETE FROM coupon;
INSERT INTO coupon (id, name, type, value, min_amount, stock, total_count, used_count, start_time, end_time, status) VALUES
(1, '新人专享券', 1, 20.00, 99.00, 100, 100, 35, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1),
(2, '满减神券', 1, 50.00, 299.00, 200, 200, 78, NOW(), DATE_ADD(NOW(), INTERVAL 60 DAY), 1),
(3, '会员折扣券', 2, 85.00, 0, 500, 500, 156, NOW(), DATE_ADD(NOW(), INTERVAL 90 DAY), 1);

-- =============================================
-- 7. Wallet表（钱包）
-- =============================================
DELETE FROM wallet;
INSERT INTO wallet (id, user_id, balance, frozen) VALUES
(1, 1, 9999.00, 500.00),
(2, 2, 500.00, 0.00);

-- =============================================
-- 8. Favorite表（收藏）
-- =============================================
DELETE FROM favorite;
INSERT INTO favorite (id, user_id, product_id) VALUES
(1, 1, 1), (2, 1, 3), (3, 1, 7), (4, 1, 13), (5, 1, 19),
(6, 2, 2), (7, 2, 4), (8, 2, 8), (9, 2, 14), (10, 2, 21);

-- =============================================
-- 9. Order表（订单示例）
-- =============================================
DELETE FROM `order`;
INSERT INTO `order` (id, order_no, user_id, total_amount, pay_amount, status, address_info, create_time) VALUES
(1, 'ORD202605200001', 1, 1400.00, 1300.00, 4, '北京市朝阳区建国路88号 张三 13800138001', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(2, 'ORD202605200002', 1, 600.00, 600.00, 2, '北京市朝阳区建国路88号 张三 13800138001', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 'ORD202605200003', 2, 399.00, NULL, 0, '深圳市南山区科技园 王五 13700137003', NOW());

-- =============================================
-- 10. OrderItem表（订单项）
-- =============================================
DELETE FROM order_item;
INSERT INTO order_item (id, order_id, product_id, product_name, product_image, price, quantity, subtotal) VALUES
(1, 1, 1, '智能手表', 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&q=80', 1300.00, 1, 1300.00),
(2, 2, 2, '便携蓝牙音箱', 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop&q=80', 300.00, 2, 600.00),
(3, 3, 3, '主动降噪无线耳机', 'https://images.unsplash.com/photo-1484704849700-f032a568e944?w=400&h=400&fit=crop&q=80', 399.00, 1, 399.00);

-- =============================================
-- 验证所有表数据
-- =============================================
SELECT '✅ 数据初始化完成' as result;
SELECT 
  (SELECT COUNT(*) FROM user) as users,
  (SELECT COUNT(*) FROM product) as products,
  (SELECT COUNT(*) FROM seckill_activity) as activities,
  (SELECT COUNT(*) FROM seckill_product) as seckill_products,
  (SELECT COUNT(*) FROM cart) as cart_items,
  (SELECT COUNT(*) FROM `order`) as orders,
  (SELECT COUNT(*) FROM favorite) as favorites;

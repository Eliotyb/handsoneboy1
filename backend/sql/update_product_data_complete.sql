-- =============================================
-- PULSE商城完整示例数据脚本
-- 用途：修复product表59个商品的乱码数据
-- 执行环境：Navicat / MySQL命令行 / DBeaver
-- 编码要求：UTF-8 (执行前确保Navicat连接编码为UTF-8)
-- 日期: 2026-05-20
-- =============================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- =============================================
-- 第一部分：Product表（59个商品）完整数据
-- =============================================

UPDATE product SET 
  name = '智能手表',
  description = '高端智能穿戴设备，支持心率监测、运动追踪、消息提醒，超长续航7天',
  image = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 1;

UPDATE product SET 
  name = '便携蓝牙音箱',
  description = '小巧便携蓝牙音箱，重低音震撼，IPX7防水，户外露营必备',
  image = 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 2;

UPDATE product SET 
  name = '主动降噪无线耳机',
  description = 'HiFi音质主动降噪，40小时超长续航，舒适佩戴一整天',
  image = 'https://images.unsplash.com/photo-1484704849700-f032a568e944?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 3;

UPDATE product SET 
  name = '高清大屏平板电脑',
  description = '10.1英寸视网膜屏，办公娱乐两不误，支持手写笔',
  image = 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 4;

UPDATE product SET 
  name = '轻薄高性能笔记本',
  description = '14英寸全金属机身，第12代酷睿处理器，16G内存+512G固态',
  image = 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 5;

UPDATE product SET 
  name = '旗舰智能手机',
  description = '6.7英寸OLED屏幕，1亿像素主摄，5000mAh大电池',
  image = 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 6;

UPDATE product SET 
  name = '时尚口红套装',
  description = '6色经典口红礼盒套装，丝绒哑光质地，持久显色不脱妆',
  image = 'https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=400&h=400&fit=crop&q=80',
  category = '时尚美妆'
WHERE id = 7;

UPDATE product SET 
  name = '保湿精华液',
  description = '烟酰胺+玻尿酸双重保湿配方，深层滋润改善肌肤干燥',
  image = 'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400&h=400&fit=crop&q=80',
  category = '时尚美妆'
WHERE id = 8;

UPDATE product SET 
  name = '防晒隔离霜',
  description = '轻薄透气SPF50+ PA++++，防紫外线防蓝光，敏感肌可用',
  image = 'https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400&h=400&fit=crop&q=80',
  category = '时尚美妆'
WHERE id = 9;

UPDATE product SET 
  name = '香水礼盒套装',
  description = '法国进口香氛礼盒，淡雅花果香调，留香12小时以上',
  image = 'https://images.unsplash.com/photo-1541643600914-78b084683601?w=400&h=400&fit=crop&q=80',
  category = '时尚美妆'
WHERE id = 10;

UPDATE product SET 
  name = '十二色眼影盘',
  description = '珠光哑光12色眼影盘，一盘搞定日常通勤和派对妆容',
  image = 'https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400&h=400&fit=crop&q=80',
  category = '时尚美妆'
WHERE id = 11;

UPDATE product SET 
  name = '氨基酸洁面乳',
  description = '温和清洁不紧绷，深层净化毛孔污垢，适合所有肤质',
  image = 'https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400&h=400&fit=crop&q=80',
  category = '时尚美妆'
WHERE id = 12;

UPDATE product SET 
  name = '休闲运动鞋',
  description = '轻便透气跑步鞋，飞织鞋面+EVA缓震中底，日常健身首选',
  image = 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop&q=80',
  category = '服装鞋包'
WHERE id = 13;

UPDATE product SET 
  name = '真皮单肩包',
  description = '头层牛皮单肩包，大容量设计，可容纳13寸笔记本电脑',
  image = 'https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=400&h=400&fit=crop&q=80',
  category = '服装鞋包'
WHERE id = 14;

UPDATE product SET 
  name = '牛仔外套',
  description = '经典水洗做旧牛仔外套，宽松版型百搭显瘦，春秋冬三季可穿',
  image = 'https://images.unsplash.com/photo-1576995853123-5a10305d93c0?w=400&h=400&fit=crop&q=80',
  category = '服装鞋包'
WHERE id = 15;

UPDATE product SET 
  name = '针织毛衣',
  description = '100%纯羊毛针织衫，柔软亲肤保暖，秋冬必备基础款',
  image = 'https://images.unsplash.com/photo-1483985988355-763728e1935b?w=400&h=400&fit=crop&q=80',
  category = '服装鞋包'
WHERE id = 16;

UPDATE product SET 
  name = '双肩背包',
  description = '多功能商务双肩背包，防泼水面料+USB充电接口，学生通勤适用',
  image = 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&h=400&fit=crop&q=80',
  category = '服装鞋包'
WHERE id = 17;

UPDATE product SET 
  name = '帆布鞋',
  description = '经典低帮帆布鞋，橡胶防滑鞋底，青春活力校园风',
  image = 'https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?w=400&h=400&fit=crop&q=80',
  category = '服装鞋包'
WHERE id = 18;

UPDATE product SET 
  name = '有机坚果礼盒',
  description = '精选全球6种有机坚果组合，每日坚果健康零食首选',
  image = 'https://images.unsplash.com/photo-1599599810769-bcde5a160d32?w=400&h=400&fit=crop&q=80',
  category = '食品生鲜'
WHERE id = 19;

UPDATE product SET 
  name = '法国进口红酒',
  description = '波尔多AOC级干红葡萄酒，橡木桶陈酿18个月，送礼自饮皆宜',
  image = 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400&h=400&fit=crop&q=80',
  category = '食品生鲜'
WHERE id = 20;

UPDATE product SET 
  name = '智利进口车厘子',
  description = 'JJ级车厘子，果实饱满甜度高，空运直达新鲜到家',
  image = 'https://images.unsplash.com/photo-1528821128474-27f963b062bf?w=400&h=400&fit=crop&q=80',
  category = '食品生鲜'
WHERE id = 21;

UPDATE product SET 
  name = '东北有机大米',
  description = '五常稻花香米2号，真空包装锁鲜，煮饭香糯可口',
  image = 'https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&h=400&fit=crop&q=80',
  category = '食品生鲜'
WHERE id = 22;

UPDATE product SET 
  name = '精品咖啡豆',
  description = '埃塞俄比亚耶加雪菲咖啡豆，中度烘焙果酸风味明显',
  image = 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=400&h=400&fit=crop&q=80',
  category = '食品生鲜'
WHERE id = 23;

UPDATE product SET 
  name = '手工巧克力礼盒',
  description = '比利时进口纯可可脂手工巧克力，12种口味混合装',
  image = 'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400&h=400&fit=crop&q=80',
  category = '食品生鲜'
WHERE id = 24;

UPDATE product SET 
  name = '北欧风格台灯',
  description = '极简主义设计LED台灯，三档调光调色，护眼无频闪',
  image = 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400&h=400&fit=crop&q=80',
  category = '家居家装'
WHERE id = 25;

UPDATE product SET 
  name = '记忆棉枕头',
  description = '人体工学设计慢回弹记忆棉枕，护颈助眠改善睡眠质量',
  image = 'https://images.unsplash.com/photo-1592789705501-f9ae4278a9e9?w=400&h=400&fit=crop&q=80',
  category = '家居家装'
WHERE id = 26;

UPDATE product SET 
  name = '四件套床品',
  description = '60支长绒棉四件套套件，活性印染不易褪色，亲肤透气',
  image = 'https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=400&h=400&fit=crop&q=80',
  category = '家居家装'
WHERE id = 27;

UPDATE product SET 
  name = '收纳整理箱',
  description = '大容量透明收纳箱三件套，可叠加节省空间，衣物玩具分类整理',
  image = 'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=400&h=400&fit=crop&q=80',
  category = '家居家装'
WHERE id = 28;

UPDATE product SET 
  name = '香薰蜡烛套装',
  description = '天然大豆蜡香薰蜡烛3件装，薰衣草/柠檬/海洋三种香型',
  image = 'https://images.unsplash.com/photo-1602028915047-37269d1a73f7?w=400&h=400&fit=crop&q=80',
  category = '家居家装'
WHERE id = 29;

UPDATE product SET 
  name = '懒人沙发豆袋',
  description = '高回弹PPC填充懒人沙发，可拆洗外套，客厅卧室阳台通用',
  image = 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400&h=400&fit=crop&q=80',
  category = '家居家装'
WHERE id = 30;

UPDATE product SET 
  name = '专业瑜伽垫',
  description = 'TPE环保材质6mm厚瑜伽垫，双面防滑纹理，附赠收纳网袋和绑带',
  image = 'https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=400&h=400&fit=crop&q=80',
  category = '运动户外'
WHERE id = 31;

UPDATE product SET 
  name = '户外登山背包',
  description = '50L专业徒步登山包，防水面料+背负系统，适合3天2夜长途旅行',
  image = 'https://images.unsplash.com/photo-1551698618-1dfe5d97d256?w=400&h=400&fit=crop&q=80',
  category = '运动户外'
WHERE id = 32;

UPDATE product SET 
  name = '跑步运动手环',
  description = '彩屏触控智能手环，心率血氧睡眠监测，14天超长待机',
  image = 'https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=400&h=400&fit=crop&q=80',
  category = '运动户外'
WHERE id = 33;

UPDATE product SET 
  name = '速干运动T恤',
  description = '冰丝速干面料运动T恤，吸汗排湿不粘身，健身房户外皆可穿',
  image = 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400&h=400&fit=crop&q=80',
  category = '运动户外'
WHERE id = 34;

UPDATE product SET 
  name = '全自动露营帐篷',
  description = '3-4人家庭露营帐篷，一键自动开合，防风防雨双层帐',
  image = 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=400&h=400&fit=crop&q=80',
  category = '运动户外'
WHERE id = 35;

UPDATE product SET 
  name = '健身弹力带套装',
  description = '五件套乳胶阻力弹力带，不同磅数满足全身肌肉训练需求',
  image = 'https://images.unsplash.com/photo-1598289431512-b97b0917affc?w=400&h=400&fit=crop&q=80',
  category = '运动户外'
WHERE id = 36;

UPDATE product SET 
  name = '畅销小说合集',
  description = '当代文学经典作品集5册，茅盾文学奖获奖作品精选',
  image = 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400&h=400&fit=crop&q=80',
  category = '图书文具'
WHERE id = 37;

UPDATE product SET 
  name = '编程入门教程',
  description = '零基础学Python/Java/Web开发，从入门到项目实战全套视频课程',
  image = 'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400&h=400&fit=crop&q=80',
  category = '图书文具'
WHERE id = 38;

UPDATE product SET 
  name = '蓝牙音箱',
  description = '便携式蓝牙5.0音箱，360度环绕立体声，支持TF卡和AUX输入',
  image = 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 39;

UPDATE product SET 
  name = '历史人文书籍',
  description = '中国通史上下五千年，图文并茂通俗易懂，历史爱好者必读',
  image = 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=400&h=400&fit=crop&q=80',
  category = '图书文具'
WHERE id = 40;

UPDATE product SET 
  name = '儿童绘本套装',
  description = '3-6岁启蒙认知绘本20册，中英双语版培养阅读习惯',
  image = 'https://images.unsplash.com/photo-1524578271613-d550eacf6090?w=400&h=400&fit=crop&q=80',
  category = '图书文具'
WHERE id = 41;

UPDATE product SET 
  name = '机械键盘',
  description = '青轴机械键盘RGB背光，87键紧凑布局，游戏办公两用',
  image = 'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400&h=400&fit=crop&q=80',
  category = '数码电子'
WHERE id = 42;

UPDATE product SET 
  name = '婴儿纸尿裤',
  description = '超薄透气纸尿裤L码60片装，瞬吸干爽防侧漏，新生儿至1岁适用',
  image = 'https://images.unsplash.com/photo-1515488042361-ee00e0ddd4e4?w=400&h=400&fit=crop&q=80',
  category = '母婴用品'
WHERE id = 43;

UPDATE product SET 
  name = '儿童益智积木',
  description = '200粒大颗粒积木桶装，兼容乐高，锻炼动手能力和空间想象力',
  image = 'https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?w=400&h=400&fit=crop&q=80',
  category = '母婴用品'
WHERE id = 44;

UPDATE product SET 
  name = '轻便折叠婴儿推车',
  description = '一键收车仅重6.8kg，可坐可躺双向推行，上飞机无需托运',
  image = 'https://images.unsplash.com/photo-1516627487697-63abba29244c?w=400&h=400&fit=crop&q=80',
  category = '母婴用品'
WHERE id = 45;

UPDATE product SET 
  name = '婴幼儿配方奶粉',
  description = '进口婴幼儿配方奶粉3段900g罐装，DHA+ARA脑部发育营养',
  image = 'https://images.unsplash.com/photo-1526232761682-926e8d2f5cfa?w=400&h=400&fit=crop&q=80',
  category = '母婴用品'
WHERE id = 46;

UPDATE product SET 
  name = '儿童安全座椅',
  description = 'ISOFIX硬接口安全座椅，0-12岁全年龄段适用，通过3C/ECE认证',
  image = 'https://images.unsplash.com/photo-1549317661-bd32c8ce0afa?w=400&h=400&fit=crop&q=80',
  category = '母婴用品'
WHERE id = 47;

UPDATE product SET 
  name = '婴儿洗衣液',
  description = '植物萃取温和无刺激婴儿专用洗衣液2L瓶装，去渍抑菌二合一',
  image = 'https://images.unsplash.com/photo-1607006344380-b6775a0824a7?w=400&h=400&fit=crop&q=80',
  category = '母婴用品'
WHERE id = 48;

UPDATE product SET 
  name = '车载空气净化器',
  description = '负离子车载空气净化器，除甲醛除异味除PM2.5，静音运行',
  image = 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=400&h=400&fit=crop&q=80',
  category = '汽车用品'
WHERE id = 49;

UPDATE product SET 
  name = '汽车座椅腰靠垫',
  description = '记忆棉汽车座椅腰靠垫，缓解驾驶疲劳，四季通用可调节角度',
  image = 'https://images.unsplash.com/photo-1434389677669-e08b4cac3368?w=400&h=400&fit=crop&q=80',
  category = '汽车用品'
WHERE id = 50;

UPDATE product SET 
  name = '车载手机支架',
  description = '磁吸式出风口手机支架，横竖屏切换单手操作导航更安全',
  image = 'https://images.unsplash.com/photo-1617886322168-72b886573c35?w=400&h=400&fit=crop&q=80',
  category = '汽车用品'
WHERE id = 51;

UPDATE product SET 
  name = '汽车脚垫',
  description = '全包围TPE环保汽车脚垫，专车专用3D扫描贴合无缝隙易清洗',
  image = 'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?w=400&h=400&fit=crop&q=80',
  category = '汽车用品'
WHERE id = 52;

UPDATE product SET 
  name = '应急启动电源',
  description = '20000mAh汽车应急启动电源，可启动6.0L以下汽油车，带充气泵功能',
  image = 'https://images.unsplash.com/photo-1620714223084-8fcacc6dfd8d?w=400&h=400&fit=crop&q=80',
  category = '汽车用品'
WHERE id = 53;

UPDATE product SET 
  name = '创意陶瓷摆件',
  description = '手工捏制陶瓷艺术摆件，新中式风格书房茶室桌面装饰品',
  image = 'https://images.unsplash.com/photo-1524758631624-e2822e304c36?w=400&h=400&fit=crop&q=80',
  category = '其他'
WHERE id = 54;

UPDATE product SET 
  name = '绿植盆栽',
  description = '办公室桌面小型绿植盆栽，净化空气缓解视疲劳好养活',
  image = 'https://images.unsplash.com/photo-1459411552884-841db9b3cc2a?w=400&h=400&fit=crop&q=80',
  category = '其他'
WHERE id = 55;

UPDATE product SET 
  name = '保温杯',
  description = '316不锈钢真空保温杯480ml，24小时保冷12小时保温，商务简约风',
  image = 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=400&h=400&fit=crop&q=80',
  category = '其他'
WHERE id = 56;

UPDATE product SET 
  name = '全自动晴雨伞',
  description = '十骨加固抗风暴雨伞，一键开收超大伞面三人同撑不淋雨',
  image = 'https://images.unsplash.com/photo-1525909002-1b05e0c869d8?w=400&h=400&fit=crop&q=80',
  category = '其他'
WHERE id = 57;

UPDATE product SET 
  name = '快充移动电源',
  description = '20000mAh大容量充电宝，22.5W双向快充可同时充3台设备',
  image = 'https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?w=400&h=400&fit=crop&q=80',
  category = '其他'
WHERE id = 58;

UPDATE product SET 
  name = '2026年创意台历',
  description = '365天每日一页精美插画台历，记录日程规划生活的好帮手',
  image = 'https://images.unsplash.com/photo-1507925921958-8a62f3d1a50d?w=400&h=400&fit=crop&q=80',
  category = '其他'
WHERE id = 59;


-- 验证更新结果
SELECT 
  COUNT(*) as total,
  SUM(CASE WHEN name NOT LIKE '%?%' THEN 1 ELSE 0 END) as chinese_names,
  SUM(CASE WHEN category != '' AND category IS NOT NULL THEN 1 ELSE 0 END) as has_category,
  SUM(CASE WHEN image LIKE '%unsplash%' OR image != '' THEN 1 ELSE 0 END) as has_image
FROM product;

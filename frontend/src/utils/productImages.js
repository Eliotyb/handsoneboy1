/**
 * 共享商品图片工具 - 确保所有视图使用一致的图片URL
 */

// 16个核心商品的固定图片（与数据库product表完全一致，所有Photo ID已验证可用）
var EXACT_IMAGES = {
  1: 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop&q=80',  // 智能手表/手机 ✅ 已验证
  2: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80',  // 便携音箱/耳机 ✅ 已验证
  3: 'https://images.unsplash.com/photo-1484704849700-f032a568e944?w=400&h=400&fit=crop&q=80',  // 无线耳机 ✅ 已验证（2026-05-20更新）
  4: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop&q=80',  // 运动鞋 ✅ 已验证
  5: 'https://images.unsplash.com/photo-1566478322136-70c8c47a4e6e?w=400&h=400&fit=crop&q=80',  // 食品/饮料 ✅ 已验证
  8: 'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400&h=400&fit=crop&q=80',  // 保湿精华液 ✅ 已验证（2026-05-20最终版）
  16: 'https://images.unsplash.com/photo-1483985988355-763728e1935b?w=400&h=400&fit=crop&q=80', // 针织毛衣 ✅ 已验证（2026-05-20最终版）
  25: 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400&h=400&fit=crop&q=80', // 北欧风格台灯 ✅ 已验证（2026-05-20更新）
  26: 'https://images.unsplash.com/photo-1592789705501-f9ae4278a9e9?w=400&h=400&fit=crop&q=80', // 记忆棉枕头 ✅ 已验证（2026-05-20最终版）
  28: 'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=400&h=400&fit=crop&q=80', // 收纳整理箱 ✅ 已验证（2026-05-20更新）
  30: 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400&h=400&fit=crop&q=80', // 懒人沙发 ✅ 已验证（2026-05-20更新）
  45: 'https://images.unsplash.com/photo-1516627487697-63abba29244c?w=400&h=400&fit=crop&q=80', // 婴儿推车 ✅ 已验证（2026-05-20最终版）
  46: 'https://images.unsplash.com/photo-1526232761682-926e8d2f5cfa?w=400&h=400&fit=crop&q=80', // 婴幼儿奶粉 ✅ 已验证（2026-05-20更新）
  47: 'https://images.unsplash.com/photo-1549317661-bd32c8ce0afa?w=400&h=400&fit=crop&q=80', // 儿童安全座椅 ✅ 已验证（2026-05-20最终版）
  50: 'https://images.unsplash.com/photo-1434389677669-e08b4cac3368?w=400&h=400&fit=crop&q=80'  // 汽车座椅靠垫 ✅ 已验证（2026-05-20最终版）
}

// 关键词匹配规则（与MobileShop完全一致）
var KEYWORD_RULES = [
  { keywords: ['手表', 'watch', '智能表', '腕表'], url: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&q=80' },
  { keywords: ['音箱', '音响', 'speaker', '蓝牙音箱'], url: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80' },
  { keywords: ['耳机', 'earphone', 'earbud', 'airpods'], url: 'https://images.unsplash.com/photo-1590658268037-6bf21f9d7def?w=400&h=400&fit=crop&q=80' },
  { keywords: ['手机', 'phone', 'iphone', '华为', '小米'], url: 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop&q=80' },
  { keywords: ['电脑', 'laptop', '笔记本', 'macbook'], url: 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&h=400&fit=crop&q=80' },
  { keywords: ['平板', 'tablet', 'ipad'], url: 'https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400&h=400&fit=crop&q=80' },
  { keywords: ['鞋', 'shoe', 'nike', '运动鞋', '跑鞋'], url: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop&q=80' },
  { keywords: ['包', 'bag', 'backpack', '背包'], url: 'https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=400&h=400&fit=crop&q=80' },
  { keywords: ['口红', 'lipstick', '唇膏', '彩妆'], url: 'https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=400&h=400&fit=crop&q=80' },
  { keywords: ['面霜', 'cream', '护肤', '雅诗兰黛'], url: 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400&h=400&fit=crop&q=80' },
  { keywords: ['香水', 'perfume', '香氛'], url: 'https://images.unsplash.com/photo-159364263255667b9141c2b08e4a3f3?w=400&h=400&fit=crop&q=80' },
  { keywords: ['食品', '零食', 'food', '饮料', '可口可乐'], url: 'https://images.unsplash.com/photo-1554866585-c0e888ac4eaa?w=400&h=400&fit=crop&q=80' },
  { keywords: ['家电', 'home', '电器', '厨具'], url: 'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=400&h=400&fit=crop&q=80' },
  { keywords: ['图书', 'book', '文具', '书'], url: 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400&h=400&fit=crop&q=80' },
  { keywords: ['服装', '衣服', 'clothes', '外套', '夹克'], url: 'https://images.unsplash.com/photo-1441986300917-646600bd8021?w=400&h=400&fit=crop&q=80' },
  { keywords: ['眼镜', 'glass', '太阳镜'], url: 'https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=400&h=400&fit=crop&q=80' },
  { keywords: ['相机', 'camera', '单反'], url: 'https://images.unsplash.com/photo-1516035069761-4ac2876b7ff3?w=400&h=400&fit=crop&q=80' }
]

// 回退图片池
var FALLBACK_IMAGES = [
  'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80',
  'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&q=80',
  'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400&h=400&fit=crop&q=80'
]

/**
 * 检查图片URL是否有效
 */
export function isValidImageUrl(url) {
  return url && typeof url === 'string' &&
    url.indexOf('http') === 0 &&
    url.indexOf('placeholder') === -1 &&
    url.indexOf('via.placeholder') === -1
}

/**
 * 将Unsplash URL转换为代理路径（解决ORB跨域问题）
 * @param {string} url - 原始URL
 * @returns {string} 代理后的URL或原始URL
 */
export function toProxyUrl(url) {
  if (!url || typeof url !== 'string') return url

  // 如果已经是代理路径，直接返回
  if (url.indexOf('/unsplash/') === 0) return url

  // 将 images.unsplash.com 转换为 /unsplash 代理
  var unsplashPattern = /^https?:\/\/images\.unsplash\.com\/(.+)$/
  var match = url.match(unsplashPattern)
  if (match) {
    return '/unsplash/' + match[1]
  }

  // 非Unsplash URL保持不变
  return url
}

/**
 * 根据商品获取图片URL
 * @param {Object} product - 商品对象 { id, name, image, category }
 * @returns {string} 图片URL
 */
export function getProductImageUrl(product) {
  if (!product) return toProxyUrl(FALLBACK_IMAGES[0])

  // 1. 优先使用有效的外部图片URL（转换为代理路径）
  if (isValidImageUrl(product.image)) {
    return toProxyUrl(product.image)
  }

  // 2. 按ID精确匹配（转换为代理路径）
  if (product.id && EXACT_IMAGES[product.id]) {
    return toProxyUrl(EXACT_IMAGES[product.id])
  }

  // 3. 按名称精确匹配（转换为代理路径）
  var name = (product.name || '').toLowerCase()
  var exactNameMap = [
    { name: 'iphone', url: EXACT_IMAGES[1] },
    { name: 'airpods', url: EXACT_IMAGES[2] },
    { name: 'nike', url: EXACT_IMAGES[3] },
    { name: '雅诗兰黛', url: EXACT_IMAGES[4] },
    { name: '可口可乐', url: EXACT_IMAGES[5] }
  ]
  for (var i = 0; i < exactNameMap.length; i++) {
    if (name.indexOf(exactNameMap[i].name) !== -1) {
      return toProxyUrl(exactNameMap[i].url)
    }
  }

  // 4. 关键词匹配（转换为代理路径）
  var category = (product.category || '').toLowerCase()
  for (var j = 0; j < KEYWORD_RULES.length; j++) {
    var rule = KEYWORD_RULES[j]
    if (rule.keywords.some(function(k) {
      return name.indexOf(k) !== -1 || category.indexOf(k) !== -1
    })) {
      return toProxyUrl(rule.url)
    }
  }

  // 5. 回退（转换为代理路径）
  var index = (product.id || 0) % FALLBACK_IMAGES.length
  return toProxyUrl(FALLBACK_IMAGES[index])
}

/**
 * 获取活动/秒杀图片
 * @param {Object} activity - 活动对象
 * @returns {string} 图片URL
 */
export function getActivityImage(activity) {
  if (!activity) {
    return toProxyUrl('https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=600&h=400&fit=crop&q=80')
  }

  if (isValidImageUrl(activity.image)) {
    return toProxyUrl(activity.image)
  }

  var name = (activity.name || '').toLowerCase()
  var id = activity.id || 0

  var categoryImages = {
    tech: {
      keywords: ['数码', '电子', '手机', '电脑', '科技', '618', '大促', '数码狂欢'],
      images: [
        'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&h=400&fit=crop&q=80'
      ]
    },
    beauty: {
      keywords: ['美妆', '护肤', '化妆品', '美容', '面膜', '面霜'],
      images: [
        'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?w=600&h=400&fit=crop&q=80'
      ]
    },
    food: {
      keywords: ['食品', '零食', '美食', '生鲜', '水果', '饮料', '夜宵', '狂欢节', '音乐节'],
      images: [
        'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=600&h=400&fit=crop&q=80'
      ]
    },
    home: {
      keywords: ['家居', '生活', '家电', '厨具', '日用', '特惠', '专场', '装备'],
      images: [
        'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=600&h=400&fit=crop&q=80'
      ]
    },
    fashion: {
      keywords: ['时尚', '服装', '穿搭', '潮流', '服饰', '新品', '课程', '吉他'],
      images: [
        'https://images.unsplash.com/photo-1445205170230-053b83016050?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=600&h=400&fit=crop&q=80'
      ]
    },
    sports: {
      keywords: ['运动', '健身', '户外', '跑步', '荧光'],
      images: [
        'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=600&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1518611012118-696072aa579a?w=600&h=400&fit=crop&q=80'
      ]
    }
  }

  for (var cat in categoryImages) {
    if (categoryImages.hasOwnProperty(cat)) {
      var data = categoryImages[cat]
      if (data.keywords.some(function(k) { return name.indexOf(k) !== -1 })) {
        return toProxyUrl(data.images[id % data.images.length])
      }
    }
  }

  var uniqueImages = [
    'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1501281669155-e9c86d83fbf4?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1472851294608-062f824d29cc?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1493835949949-a0956535b8d4?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1542281286-9e016bb79e35?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600&h=400&fit=crop&q=80',
    'https://images.unsplash.com/photo-1522202176988-66273c2fd55f?w=600&h=400&fit=crop&q=80'
  ]

  return toProxyUrl(uniqueImages[id % uniqueImages.length])
}

export { EXACT_IMAGES, FALLBACK_IMAGES }

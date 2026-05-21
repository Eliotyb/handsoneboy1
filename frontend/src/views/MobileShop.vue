<template>
  <div class="mobile-shop">
    <div class="shop-header">
      <div class="header-left">
        <el-icon class="shop-icon"><Shop /></el-icon>
        <h1 class="header-title">脉动商城</h1>
      </div>
      <div class="header-right">
        <div class="search-box" @click="showSearch = true">
          <el-icon><Search /></el-icon>
          <span>搜索商品</span>
        </div>
        <div class="user-avatar-small" @click="$router.push('/mobile/profile')">
          <img :src="avatarUrl" alt="用户" />
        </div>
      </div>
    </div>

    <div class="shop-content">
      <div class="banner-carousel">
        <div class="banner-slide active">
          <img src="https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&h=350&fit=crop&q=80" alt="促销活动" class="banner-image" />
          <div class="banner-overlay">
            <h2 class="banner-title">🔥 新品首发</h2>
            <p class="banner-subtitle">⚡ 限时特惠 低至5折</p>
          </div>
        </div>
      </div>

      <div class="category-grid">
        <div
          v-for="cat in categories"
          :key="cat.id"
          class="category-item"
          :class="{ active: activeCategory === cat.id }"
          @click="selectCategory(cat.id)"
        >
          <div class="category-icon">{{ cat.icon }}</div>
          <span class="category-name">{{ cat.name }}</span>
        </div>
      </div>

      <div class="section-header">
        <h2 class="section-title">热门推荐</h2>
        <div class="sort-options">
          <span
            v-for="sort in sortOptions"
            :key="sort.value"
            class="sort-tag"
            :class="{ active: sortBy === sort.value }"
            @click="sortBy = sort.value"
          >{{ sort.label }}</span>
        </div>
      </div>

      <div class="product-grid">
        <div
          v-for="product in filteredProducts"
          :key="product.id"
          class="product-card"
          @click="viewProduct(product)"
        >
          <div class="product-image-wrapper">
            <img :src="getProductImage(product)" :alt="product.name" class="product-image" @error="handleImageError($event, product)" />
            <div v-if="product.originalPrice && product.originalPrice > product.price" class="discount-badge">
              {{ Math.round((1 - product.price / product.originalPrice) * 10) }}折
            </div>
            <div class="cart-add-btn" @click.stop="addToCart(product)">
              <el-icon><ShoppingCart /></el-icon>
            </div>
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-desc">{{ product.description }}</p>
            <div class="product-meta">
              <span class="sales-count">已售{{ product.sales }}件</span>
              <span class="stock-info" :class="{ low: product.stock < 50 }">
                库存{{ product.stock }}
              </span>
            </div>
            <div class="price-row">
              <div class="price-info">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ product.price.toFixed(2) }}</span>
                <span v-if="product.originalPrice" class="original-price">¥{{ product.originalPrice.toFixed(2) }}</span>
              </div>
              <button class="buy-btn" @click.stop="buyNow(product)">立即购买</button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="filteredProducts.length === 0" class="empty-state">
        <el-icon class="empty-icon"><Box /></el-icon>
        <p>暂无商品</p>
      </div>
    </div>

    <div class="bottom-nav">
      <div class="nav-item" @click="$router.push('/mobile/home')">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="nav-item" @click="$router.push('/mobile/seckill')">
        <el-icon><Lightning /></el-icon>
        <span>秒杀</span>
      </div>
      <div class="nav-item" @click="$router.push('/mobile/cart')">
        <el-icon><ShoppingCart /></el-icon>
        <span>购物车</span>
        <span v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</span>
      </div>
      <div class="nav-item" @click="$router.push('/mobile/profile')">
        <el-icon><UserFilled /></el-icon>
        <span>我的</span>
      </div>
    </div>

    <AiFloatButton />
  </div>
</template>

<script>
import axios from 'axios'
import {
  Shop, Search, HomeFilled, Lightning,
  ShoppingCart, UserFilled, Box
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileShop',
  components: {
    Shop, Search, HomeFilled, Lightning,
    ShoppingCart, UserFilled, Box,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop',
      showSearch: false,
      activeCategory: 'all',
      sortBy: 'default',
      cartCount: 0,
      categories: [
        { id: 'all', name: '全部', icon: '🏠' },
        { id: '数码产品', name: '数码', icon: '📱' },
        { id: '服饰鞋包', name: '服饰', icon: '👕' },
        { id: '美妆护肤', name: '美妆', icon: '💄' },
        { id: '食品饮料', name: '食品', icon: '🍿' },
        { id: '家用电器', name: '家电', icon: '🏠' },
        { id: '图书文具', name: '图书', icon: '📚' }
      ],
      sortOptions: [
        { value: 'default', label: '综合' },
        { value: 'sales', label: '销量' },
        { value: 'price_asc', label: '价格↑' },
        { value: 'price_desc', label: '价格↓' }
      ],
      products: []
    }
  },
  computed: {
    filteredProducts() {
      let result = this.products

      if (this.activeCategory !== 'all') {
        result = result.filter(p => p.category === this.activeCategory)
      }

      if (this.sortBy === 'sales') {
        result = [...result].sort((a, b) => b.sales - a.sales)
      } else if (this.sortBy === 'price_asc') {
        result = [...result].sort((a, b) => a.price - b.price)
      } else if (this.sortBy === 'price_desc') {
        result = [...result].sort((a, b) => b.price - a.price)
      }

      return result
    }
  },
  mounted() {
    this.loadProducts()
    this.loadCartCount()
  },
  methods: {
    getProductImage: function(product) {
      var name = (product.name || '').toLowerCase()
      var category = (product.category || '').toLowerCase()

      // 优先使用数据库中的有效图片URL
      if (product.image && product.image.indexOf('http') === 0 &&
          product.image.indexOf('placeholder') === -1 &&
          product.image.indexOf('via.placeholder') === -1) {
        return product.image
      }

      // 数据库5个真实商品的精确匹配（基于截图数据）
      var exactMatchMap = [
        // ID=1: iPhone 15 Pro - 数码产品
        { id: 1, name: 'iphone', url: 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400&h=400&fit=crop&q=80' },
        // ID=2: AirPods Pro 2 - 数码产品
        { id: 2, name: 'airpods', url: 'https://images.unsplash.com/photo-1590658268037-6bf21f9d7def?w=400&h=400&fit=crop&q=80' },
        // ID=3: Nike运动鞋 - 服饰鞋包
        { id: 3, name: 'nike', url: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop&q=80' },
        // ID=4: 雅诗兰黛面霜 - 美妆护肤
        { id: 4, name: '雅诗兰黛', url: 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400&h=400&fit=crop&q=80' },
        // ID=5: 可口可乐礼盒 - 食品饮料
        { id: 5, name: '可口可乐', url: 'https://images.unsplash.com/photo-1554866585-c0e888ac4eaa?w=400&h=400&fit=crop&q=80' }
      ]

      for (var i = 0; i < exactMatchMap.length; i++) {
        if (product.id === exactMatchMap[i].id || name.indexOf(exactMatchMap[i].name) !== -1) {
          return exactMatchMap[i].url
        }
      }

      // 关键词匹配系统（17个品类）
      var imageMap = [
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

      for (var i = 0; i < imageMap.length; i++) {
        var item = imageMap[i]
        if (item.keywords.some(function(k) { return name.indexOf(k) !== -1 || category.indexOf(k) !== -1 })) {
          return item.url
        }
      }

      var fallbackImages = [
        'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&q=80',
        'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?w=400&h=400&fit=crop&q=80'
      ]
      
      return fallbackImages[product.id % fallbackImages.length]
    },

    handleImageError: function(event, product) {
      console.warn('[Shop] 商品图片加载失败:', product.name, '- 使用备用图')
      event.target.src = this.getProductImage(product)
    },

    async loadProducts() {
      try {
        console.log('[Shop] 尝试从数据库加载...')

        const res = await axios.get('/api/products', {
          params: { page: 1, pageSize: 50 }
        })
        console.log('[Shop] API响应:', res.data)

        if (res.data && res.data.data) {
          var apiProducts = null

          if (Array.isArray(res.data.data)) {
            apiProducts = res.data.data
          } else if (res.data.data.records && Array.isArray(res.data.data.records)) {
            apiProducts = res.data.data.records
          }

          if (apiProducts && apiProducts.length > 0) {
            console.log('[Shop] ✅ 从数据库加载了', apiProducts.length, '件商品')

            this.products = apiProducts.map(function(item) {
              return {
                id: item.id,
                name: item.name || '未命名商品',
                description: item.description || '',
                price: parseFloat(item.price) || 0,
                originalPrice: item.originalPrice ? parseFloat(item.originalPrice) : null,
                stock: item.stock || 0,
                image: item.image || '',
                category: item.category || '其他',
                sales: item.sales || 0,
                status: item.status !== undefined ? item.status : 1
              }
            })

            console.log('[Shop] 商品列表:', this.products.map(function(p) { return p.name + ' ¥' + p.price }))
            return
          }
        }

        console.warn('[Shop] ⚠️ 数据库无商品数据，使用标准商品')
        this.products = this.getStandardProducts()

      } catch (e) {
        console.error('[Shop] 加载异常:', e.message, '- 使用标准商品')
        this.products = this.getStandardProducts()
      }
    },

    getStandardProducts() {
      // 数据库product表的5个真实商品（基于截图数据）
      return [
        { id: 1, name: 'iPhone 15 Pro', description: '苹果最新旗舰手机，A17 Pro芯片，钛金属设计', price: 7999.00, originalPrice: 8999.00, stock: 100, image: '', category: '数码产品', sales: 3256, status: 1 },
        { id: 2, name: 'AirPods Pro 2', description: '主动降噪，自适应音频，MagSafe充电盒', price: 1899.00, originalPrice: 2199.00, stock: 200, image: '', category: '数码产品', sales: 1847, status: 1 },
        { id: 3, name: 'Nike运动鞋', description: '轻便透气跑步鞋，Air Zoom气垫缓震', price: 899.00, originalPrice: 1299.00, stock: 500, image: '', category: '服饰鞋包', sales: 5621, status: 1 },
        { id: 4, name: '雅诗兰黛面霜', description: '深层滋润修护，焕发肌肤光彩，抗老紧致', price: 599.00, originalPrice: 899.00, stock: 300, image: '', category: '美妆护肤', sales: 2847, status: 0 },
        { id: 5, name: '可口可乐礼盒', description: '经典可口可乐限量礼盒装，节日送礼首选', price: 68.00, originalPrice: 98.00, stock: 1000, image: '', category: '食品饮料', sales: 8934, status: 1 }
      ]
    },

    selectCategory(categoryId) {
      this.activeCategory = categoryId
    },

    viewProduct(product) {
      console.log('查看商品:', product)
      this.$message.info(`查看商品：${product.name}`)
    },

    async addToCart(product) {
      try {
        const userId = localStorage.getItem('userId')
        if (!userId) {
          this.$message.warning('请先登录')
          this.$router.push('/mobile/login')
          return
        }

        console.log('[Shop] 添加到购物车:', { userId, productId: product.id, name: product.name })

        const res = await axios.post('/api/cart', {
          userId: parseInt(userId),
          productId: product.id,
          quantity: 1,
          productName: product.name,
          productImage: product.image,
          price: product.price
        })

        console.log('[Shop] 购物车响应:', res.data)

        if (res.data && (res.data.code === 200 || res.data.success || res.data.data)) {
          this.$message.success(`✅ 已添加 ${product.name} 到购物车`)
          this.cartCount = (this.cartCount || 0) + 1
        } else {
          throw new Error(res.data?.message || '添加失败')
        }
      } catch (e) {
        console.error('[Shop] 添加购物车失败:', e.message)

        let cart = JSON.parse(localStorage.getItem('cart') || '[]')
        const existingItem = cart.find(item => item.productId === product.id)

        if (existingItem) {
          existingItem.quantity += 1
        } else {
          cart.push({
            productId: product.id,
            name: product.name,
            price: product.price,
            image: product.image,
            quantity: 1
          })
        }

        localStorage.setItem('cart', JSON.stringify(cart))
        this.$message.success(`🛒 已添加 ${product.name} 到购物车 (本地缓存)`)
        this.cartCount = (this.cartCount || 0) + 1
      }
    },

    buyNow(product) {
      console.log('[Shop] 立即购买:', product.name, 'productId:', product.id)

      // 方式1: 先保存到本地购物车（立即生效，不等待API）
      this.saveToCartImmediate(product)

      // 方式2: 通过URL参数传递商品信息（确保跳转后能显示）
      const productInfo = encodeURIComponent(JSON.stringify({
        productId: product.id,
        name: product.name,
        price: product.price,
        image: product.image,
        quantity: 1
      }))

      // 显示提示并立即跳转
      this.$message.success(`🛒 已添加 ${product.name} 到购物车`)

      // 立即跳转到购物车页面（带商品信息参数）
      this.$router.push({
        path: '/mobile/cart',
        query: { addProduct: productInfo }
      })
    },

    saveToCartImmediate(product) {
      try {
        // 立即保存到localStorage（不等待后端响应）
        let cart = JSON.parse(localStorage.getItem('cart') || '[]')

        const existingItem = cart.find(item => item.productId === product.id)

        if (existingItem) {
          existingItem.quantity += 1
        } else {
          cart.push({
            productId: product.id,
            name: product.name,
            price: product.price,
            image: product.image || '',
            quantity: 1,
            addedAt: new Date().toISOString()
          })
        }

        localStorage.setItem('cart', JSON.stringify(cart))
        this.cartCount = cart.reduce((sum, item) => sum + item.quantity, 0)

        console.log('[Shop] ✅ 已立即保存到本地购物车:', product.name)
      } catch (e) {
        console.error('[Shop] ❌ 保存到本地失败:', e.message)
      }

      // 异步同步到后端（不阻塞跳转）
      this.syncToBackend(product)
    },

    async syncToBackend(product) {
      const userId = localStorage.getItem('userId')
      if (!userId) return

      try {
        await axios.post('/api/cart', {
          userId: parseInt(userId),
          productId: product.id,
          quantity: 1,
          productName: product.name,
          productImage: product.image,
          price: product.price
        })
        console.log('[Shop] ✅ 后端同步成功')
      } catch (e) {
        console.warn('[Shop] ⚠️ 后端同步失败（已使用本地缓存）:', e.message)
      }
    },

    loadCartCount() {
      try {
        axios.get('/api/cart').then(res => {
          if (res.data && res.data.data) {
            this.cartCount = res.data.data.reduce((sum, item) => sum + item.quantity, 0)
          }
        }).catch(() => {
          const cart = JSON.parse(localStorage.getItem('cart') || '[]')
          this.cartCount = cart.reduce((sum, item) => sum + item.quantity, 0)
        })
      } catch (e) {
        const cart = JSON.parse(localStorage.getItem('cart') || '[]')
        this.cartCount = cart.reduce((sum, item) => sum + item.quantity, 0)
      }
    }
  }
}
</script>

<style scoped>
.mobile-shop {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 80px;
}

.shop-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.shop-icon {
  font-size: 24px;
  color: white;
}

.header-title {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(255, 255, 255, 0.2);
  padding: 6px 14px;
  border-radius: 18px;
  color: white;
  cursor: pointer;
  font-size: 13px;
}

.user-avatar-small {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid white;
  cursor: pointer;
}

.user-avatar-small img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.shop-content {
  padding: 12px 16px;
}

.banner-carousel {
  margin-bottom: 16px;
  border-radius: 16px;
  overflow: hidden;
}

.banner-slide {
  position: relative;
  width: 100%;
  height: 160px;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  animation: bannerZoom 8s ease-in-out infinite alternate;
}

@keyframes bannerZoom {
  0% { transform: scale(1); }
  100% { transform: scale(1.05); }
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24px 20px 18px;
  background: linear-gradient(to top, rgba(220, 38, 38, 0.85) 0%, rgba(234, 88, 12, 0.6) 50%, transparent 100%);
  color: white;
}

.banner-title {
  font-size: 24px;
  font-weight: 900;
  margin: 0 0 6px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  animation: titlePulse 2s ease-in-out infinite;
}

@keyframes titlePulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.02); }
}

.banner-subtitle {
  font-size: 14px;
  font-weight: 600;
  margin: 0;
  opacity: 1;
  letter-spacing: 1px;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.2);
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 20px;
  background: white;
  padding: 16px 8px;
  border-radius: 16px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: transform 0.2s;
}

.category-item:active {
  transform: scale(0.95);
}

.category-icon {
  font-size: 28px;
}

.category-name {
  font-size: 11px;
  color: #64748b;
  font-weight: 500;
}

.category-item.active .category-name {
  color: #ea580c;
  font-weight: 600;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.sort-options {
  display: flex;
  gap: 8px;
}

.sort-tag {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  color: #64748b;
  background: white;
  cursor: pointer;
  font-weight: 500;
}

.sort-tag.active {
  background: #ea580c;
  color: white;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.2s;
}

.product-card:active {
  transform: scale(0.98);
}

.product-image-wrapper {
  position: relative;
  width: 100%;
  height: 160px;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.discount-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  color: white;
  padding: 4px 8px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 700;
}

.cart-add-btn {
  position: absolute;
  bottom: 8px;
  right: 8px;
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
  box-shadow: 0 2px 8px rgba(234, 88, 12, 0.4);
}

.product-info {
  padding: 12px;
}

.product-name {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 11px;
  color: #94a3b8;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 11px;
  color: #94a3b8;
}

.stock-info.low {
  color: #ef4444;
  font-weight: 600;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-info {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-symbol {
  font-size: 12px;
  color: #dc2626;
  font-weight: 700;
}

.price-value {
  font-size: 18px;
  color: #dc2626;
  font-weight: 800;
}

.original-price {
  font-size: 11px;
  color: #94a3b8;
  text-decoration: line-through;
  margin-left: 4px;
}

.buy-btn {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 14px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #94a3b8;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  display: flex;
  justify-content: space-around;
  padding: 10px 0 16px;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.06);
  z-index: 100;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 3px;
  color: #64748b;
  cursor: pointer;
  font-size: 10px;
  font-weight: 600;
  position: relative;
  transition: all 0.2s;
}

.nav-item:hover,
.nav-item:active {
  color: #ea580c;
}

.cart-badge {
  position: absolute;
  top: -4px;
  right: -8px;
  background: #ef4444;
  color: white;
  font-size: 9px;
  min-width: 16px;
  height: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  font-weight: 700;
}
</style>

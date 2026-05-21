<template>
  <div class="mobile-home">
    <div class="home-header">
      <div class="header-left">
        <el-icon class="home-icon"><HomeFilled /></el-icon>
        <h1 class="header-title">PULSE 商城</h1>
      </div>
      <div class="user-info-small">
        <span class="username-display">{{ userInfo.username || '用户' }}</span>
        <div class="user-avatar-small" @click="$router.push('/mobile/profile')">
          <img :src="avatarUrl" alt="用户" />
        </div>
      </div>
    </div>

    <div class="home-content">
      <div class="banner-section">
        <div class="seckill-banner">
          <div class="banner-tag">全场1折超值疯抢</div>
          <div class="countdown-row">
            <span class="discount-text">全场1折<br>超值疯抢</span>
            <div class="countdown-box">
              <div class="time-unit">{{ countdown.hours }}</div>
              <span class="separator">:</span>
              <div class="time-unit">{{ countdown.minutes }}</div>
              <span class="separator">:</span>
              <div class="time-unit">{{ countdown.seconds }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="category-tabs">
        <div 
          v-for="cat in categories" 
          :key="cat.id"
          class="category-tab"
          :class="{ active: activeCategory === cat.id }"
          @click="selectCategory(cat.id)"
        >
          <span class="cat-icon">{{ cat.icon }}</span>
          <span class="cat-name">{{ cat.name }}</span>
        </div>
      </div>

      <div class="hot-section">
        <div class="section-header">
          <h2 class="section-title">今日热门</h2>
          <span class="view-more">查看更多</span>
        </div>

        <div class="product-list">
          <div 
            v-for="product in filteredProducts" 
            :key="product.id"
            class="product-card"
            @click="viewProduct(product)"
          >
            <div class="product-image-wrapper">
              <img :src="getProductImage(product)" :alt="product.name" class="product-image" />
              <div class="seller-badge">
                <el-icon><User /></el-icon>
                {{ product.category }}
              </div>
            </div>
            <div class="product-info">
              <div class="product-category">{{ product.category }}</div>
              <h3 class="product-name">{{ product.name }}</h3>
              <div class="product-meta">
                <span class="stock-info">库存{{ product.stock }}件</span>
              </div>
              <div class="price-row">
                <div class="price-info">
                  <span class="price-label">¥</span>
                  <span class="price-value">{{ product.price }}</span>
                </div>
                <button class="buy-btn" @click.stop="buyNow(product)">
                  立即抢购
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="bottom-nav">
      <div class="nav-item active">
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
import {
  Lightning, User, HomeFilled, ShoppingCart, UserFilled
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'
import axios from 'axios'
import { getProductImageUrl } from '../utils/productImages'

export default {
  name: 'MobileHome',
  components: {
    Lightning, User, HomeFilled, ShoppingCart, UserFilled,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop',
      userInfo: {},
      countdown: { hours: '02', minutes: '45', seconds: '12' },
      activeCategory: 'all',
      categories: [
        { id: 'all', name: '全部', icon: '🏠' },
        { id: '数码电子', name: '数码电子', icon: '📱' },
        { id: '时尚美妆', name: '时尚美妆', icon: '💄' },
        { id: '服装鞋包', name: '服装鞋包', icon: '👗' },
        { id: '食品生鲜', name: '食品生鲜', icon: '🍎' },
        { id: '家居家装', name: '家居家装', icon: '🛋️' },
        { id: '运动户外', name: '运动户外', icon: '⚽' }
      ],
      products: [],
      loading: false
    }
  },
  computed: {
    filteredProducts() {
      if (this.activeCategory === 'all') {
        return this.products
      }
      return this.products.filter(p => this.normalizeCategory(p.category) === this.activeCategory)
    }
  },
  mounted() {
    this.startCountdown()
    this.loadUserInfo()
    this.loadProducts()
  },
  methods: {
    loadUserInfo() {
      try {
        const userInfoStr = localStorage.getItem('userInfo')
        if (userInfoStr) {
          this.userInfo = JSON.parse(userInfoStr)
        }
      } catch (e) {
        console.warn('读取用户信息失败:', e)
      }
    },
    
    normalizeCategory(rawCategory) {
      if (!rawCategory) return '其他'
      
      var categoryMap = [
        { keywords: ['数码', '电子', '蓝牙', '键盘', '笔记本', '智能', '手机', '耳机', '平板'], standard: '数码电子' },
        { keywords: ['美妆', '化妆', '口红', '护肤', '洁面', '面膜', '防晒', '香水'], standard: '时尚美妆' },
        { keywords: ['服装', '鞋', '包', '男装', '女装', '运动鞋', 'T恤', '连衣裙', '外套'], standard: '服装鞋包' },
        { keywords: ['食品', '生鲜', '水果', '零食', '饮料', '牛奶', '咖啡', '茶叶', '坚果'], standard: '食品生鲜' },
        { keywords: ['家居', '家装', '家具', '床品', '厨具', '灯具', '收纳', '装饰'], standard: '家居家装' },
        { keywords: ['运动', '户外', '健身', '瑜伽', '球类', '骑行', '登山', '游泳'], standard: '运动户外' },
        { keywords: ['图书', '文具', '办公', '教材', '本子', '笔', '书包'], standard: '图书文具' },
        { keywords: ['母婴', '婴儿', '儿童', '玩具', '奶粉', '纸尿裤'], standard: '母婴用品' },
        { keywords: ['汽车', '车载', '用品', '配件', '保养', '装饰'], standard: '汽车用品' }
      ]
      
      for (var i = 0; i < categoryMap.length; i++) {
        var cat = categoryMap[i]
        for (var j = 0; j < cat.keywords.length; j++) {
          if (rawCategory.indexOf(cat.keywords[j]) !== -1) {
            return cat.standard
          }
        }
      }
      
      if (rawCategory === '????' || rawCategory.indexOf('?') !== -1) {
        return '其他'
      }
      
      return rawCategory
    },

    async selectCategory(categoryId) {
      this.activeCategory = categoryId
    },

    async loadProducts() {
      this.loading = true
      try {
        const res = await axios.get('/api/products')
        if (res.data && res.data.code === 200 && res.data.data) {
          this.products = (res.data.data.records || res.data.data).map(item => ({
            ...item,
            category: this.normalizeCategory(item.category)
          }))
          
          console.log('✅ 加载商品数量:', this.products.length)
          console.log('📊 分类统计:', this.getCategoryStats())
        }
      } catch (e) {
        console.error('加载商品失败:', e)
      } finally {
        this.loading = false
      }
    },

    getCategoryStats() {
      var stats = {}
      this.products.forEach(function(p) {
        stats[p.category] = (stats[p.category] || 0) + 1
      })
      return stats
    },

    getProductImage(product) {
      if (product.image) {
        return product.image.startsWith('/') ? product.image : product.image
      }
      return getProductImageUrl(product.name, product.category)
    },

    startCountdown() {
      setInterval(() => {
        let totalSeconds = parseInt(this.countdown.hours) * 3600 +
                          parseInt(this.countdown.minutes) * 60 +
                          parseInt(this.countdown.seconds) - 1

        if (totalSeconds < 0) totalSeconds = 0

        this.countdown.hours = String(Math.floor(totalSeconds / 3600)).padStart(2, '0')
        this.countdown.minutes = String(Math.floor((totalSeconds % 3600) / 60)).padStart(2, '0')
        this.countdown.seconds = String(totalSeconds % 60).padStart(2, '0')
      }, 1000)
    },
    
    viewProduct(product) {
      console.log('查看商品:', product)
      this.$message.info(`查看商品：${product.name}`)
    },
    
    async buyNow(product) {
      this.$confirm(`确认以 ¥${product.price} 购买「${product.name}」？`, '购买确认', {
        confirmButtonText: '立即购买',
        cancelButtonText: '再想想',
        type: 'warning'
      }).then(() => {
        this.$message.success('正在跳转到结算页面...')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.mobile-home {
  min-height: 100vh;
  background: #faf8f5;
  padding-bottom: 80px;
}

.home-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.home-icon {
  font-size: 24px;
  color: #ea580c;
}

.header-title {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.user-info-small {
  display: flex;
  align-items: center;
  gap: 10px;
}

.username-display {
  font-size: 14px;
  font-weight: 600;
  color: #64748b;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-avatar-small {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid #ea580c;
}

.user-avatar-small img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.home-content {
  padding: 16px;
}

.banner-section {
  margin-bottom: 16px;
}

.seckill-banner {
  background: linear-gradient(135deg, #ff6b35 0%, #ff5722 100%);
  border-radius: 20px;
  padding: 24px 20px;
  box-shadow: 0 8px 24px rgba(255, 107, 53, 0.3);
}

.banner-tag {
  background: rgba(255, 255, 255, 0.25);
  display: inline-block;
  padding: 6px 14px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  color: white;
  margin-bottom: 16px;
}

.countdown-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.discount-text {
  font-size: 22px;
  font-weight: 800;
  color: white;
  line-height: 1.3;
}

.countdown-box {
  display: flex;
  align-items: center;
  gap: 4px;
}

.time-unit {
  background: white;
  color: #ea580c;
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 800;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.separator {
  color: white;
  font-size: 20px;
  font-weight: 700;
}

.category-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  overflow-x: auto;
  padding-bottom: 4px;
  -webkit-overflow-scrolling: touch;
}

.category-tab {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 16px;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
  color: #64748b;
  background: white;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  min-width: 70px;
}

.cat-icon {
  font-size: 22px;
}

.cat-name {
  font-size: 11px;
  font-weight: 600;
}

.category-tab.active {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
}

.hot-section {
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.view-more {
  font-size: 13px;
  color: #ea580c;
  font-weight: 600;
  cursor: pointer;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.product-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.2s;
}

.product-card:hover {
  transform: translateY(-2px);
}

.product-image-wrapper {
  position: relative;
  height: 160px;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.seller-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: rgba(234, 88, 12, 0.9);
  backdrop-filter: blur(10px);
  color: white;
  padding: 4px 10px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
}

.product-info {
  padding: 12px;
}

.product-category {
  font-size: 10px;
  color: #2563eb;
  font-weight: 600;
  margin-bottom: 4px;
}

.product-name {
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px;
  line-height: 1.3;
  height: 38px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.stock-info {
  font-size: 11px;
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

.price-label {
  font-size: 14px;
  color: #dc2626;
  font-weight: 700;
}

.price-value {
  font-size: 20px;
  color: #dc2626;
  font-weight: 800;
}

.buy-btn {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
  transition: all 0.2s;
}

.buy-btn:hover {
  transform: scale(1.05);
}

.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  display: flex;
  justify-content: space-around;
  padding: 12px 0 20px;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.06);
  z-index: 100;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  color: #64748b;
  cursor: pointer;
  font-size: 11px;
  font-weight: 600;
  transition: all 0.2s;
}

.nav-item.active {
  color: #ea580c;
}
</style>

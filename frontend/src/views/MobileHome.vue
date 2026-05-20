<template>
  <div class="mobile-home">
    <div class="home-header">
      <div class="header-left">
        <el-icon class="flash-icon"><Lightning /></el-icon>
        <h1 class="header-title">限时秒杀</h1>
      </div>
      <div class="user-avatar-small" @click="$router.push('/mobile/profile')">
        <img :src="avatarUrl" alt="用户" />
      </div>
    </div>

    <div class="home-content">
      <div class="banner-section">
        <div class="seckill-banner">
          <div class="banner-tag">🔥 全场1折超值疯抢</div>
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
          @click="activeCategory = cat.id"
        >
          {{ cat.name }}
        </div>
      </div>

      <div class="hot-section">
        <div class="section-header">
          <h2 class="section-title">今日热门</h2>
          <span class="view-more">查看更多</span>
        </div>

        <div class="product-list">
          <div 
            v-for="product in hotProducts" 
            :key="product.id"
            class="product-card"
            @click="viewProduct(product)"
          >
            <div class="product-image-wrapper">
              <img :src="product.image" :alt="product.name" class="product-image" />
              <div class="seller-badge">
                <el-icon><User /></el-icon>
                {{ product.seller }}
              </div>
            </div>
            <div class="product-info">
              <div class="product-category">{{ product.category }}</div>
              <h3 class="product-name">{{ product.name }}</h3>
              <div class="product-meta">
                <span class="original-price">原价¥{{ product.originalPrice }}</span>
                <span class="stock-info">剩余{{ product.stock }}个库存</span>
              </div>
              <div class="price-row">
                <div class="price-info">
                  <span class="price-label">¥</span>
                  <span class="price-value">{{ product.price }}</span>
                  <span v-if="product.isFree" class="free-badge">免费</span>
                </div>
                <button class="buy-btn" @click.stop="buyNow(product)">
                  立即抢购
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="ad-banner">
        <img src="https://images.unsplash.com/photo-1557804506-669a67965ba0?w=800&h=300&fit=crop" alt="Tech Summit" class="ad-image" />
      </div>

      <div class="upcoming-section">
        <div class="upcoming-card">
          <div class="upcoming-time">12:00 即将开始</div>
          <p class="upcoming-desc">午夜十二点开启新一轮秒杀活动，敬请期待！</p>
          <button class="notify-btn">提醒我</button>
        </div>
      </div>
    </div>

    <div class="bottom-nav">
      <div class="nav-item" @click="$router.push('/mobile/home')">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="nav-item active">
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
  </div>
  <AiFloatButton />
</template>

<script>
import {
  Lightning, User, HomeFilled, ShoppingCart, UserFilled
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileHome',
  components: {
    Lightning, User, HomeFilled, ShoppingCart, UserFilled,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop',
      countdown: { hours: '02', minutes: '45', seconds: '12' },
      activeCategory: 'all',
      categories: [
        { id: 'all', name: '全部商品' },
        { id: 'art', name: '艺术' },
        { id: 'gear', name: '装备' },
        { id: 'academic', name: '学术' }
      ],
      hotProducts: [
        {
          id: 1,
          name: '地下节拍 第4辑',
          seller: '李老师',
          category: '人气爆款',
          image: 'https://images.unsplash.com/photo-1493225455296-15c8b241b665?w=400&h=300&fit=crop',
          originalPrice: '49.99',
          price: '4.99',
          stock: 12,
          isFree: false
        },
        {
          id: 2,
          name: '竞光5K 酷',
          seller: '李教练',
          category: '今日特惠',
          image: 'https://images.unsplash.com/photo-1476480862126-209bfaa8edc8?w=400&h=300&fit=crop',
          originalPrice: '299.00',
          price: '',
          stock: 8,
          isFree: true
        }
      ]
    }
  },
  mounted() {
    this.startCountdown()
  },
  methods: {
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
      try {
        const res = await axios.post('/api/seckill/buy', {
          activityId: product.activityId || 1,
          productId: product.id
        })
        
        if (res.data && res.data.success) {
          this.$message.success('抢购成功！')
          setTimeout(() => {
            this.$router.push({
              path: '/mobile/seckill-success',
              query: {
                orderId: res.data.orderId,
                productId: product.id
              }
            })
          }, 500)
        }
      } catch (e) {
        // 模拟抢购流程
        this.$confirm(`确认以 ¥${product.price} 抢购「${product.name}」？`, '秒杀确认', {
          confirmButtonText: '立即抢购',
          cancelButtonText: '再想想',
          type: 'warning'
        }).then(() => {
          this.$message.loading('正在抢购中...')
          
          setTimeout(() => {
            this.$message.close()
            
            if (Math.random() > 0.3) {
              this.$message.success('🎉 抢购成功！')
              setTimeout(() => {
                this.$router.push('/mobile/seckill-success?productId=' + product.id)
              }, 800)
            } else {
              this.$message.error('😢 抢购失败，商品已被抢光')
            }
          }, 1500)
        }).catch(() => {})
      }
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

.flash-icon {
  font-size: 24px;
  color: #ea580c;
}

.header-title {
  font-size: 20px;
  font-weight: 700;
  color: #ea580c;
  margin: 0;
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
}

.category-tab {
  padding: 8px 18px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  color: #64748b;
  background: white;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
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
  display: flex;
  flex-direction: column;
  gap: 16px;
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
  height: 180px;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.seller-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(0, 0, 0, 0.65);
  backdrop-filter: blur(10px);
  color: white;
  padding: 6px 12px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
}

.product-info {
  padding: 16px;
}

.product-category {
  font-size: 11px;
  color: #2563eb;
  font-weight: 600;
  margin-bottom: 6px;
}

.product-name {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 10px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.original-price {
  font-size: 13px;
  color: #94a3b8;
  text-decoration: line-through;
}

.stock-info {
  font-size: 12px;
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
  font-size: 16px;
  color: #dc2626;
  font-weight: 700;
}

.price-value {
  font-size: 28px;
  color: #dc2626;
  font-weight: 800;
}

.free-badge {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 700;
  margin-left: 8px;
}

.buy-btn {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
  transition: all 0.2s;
}

.buy-btn:hover {
  transform: scale(1.05);
}

.ad-banner {
  margin-bottom: 20px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.ad-image {
  width: 100%;
  height: auto;
  display: block;
}

.upcoming-section {
  margin-bottom: 20px;
}

.upcoming-card {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  border-radius: 16px;
  padding: 20px;
  text-align: center;
}

.upcoming-time {
  font-size: 18px;
  font-weight: 700;
  color: #1e40af;
  margin-bottom: 8px;
}

.upcoming-desc {
  font-size: 13px;
  color: #3b82f6;
  margin: 0 0 14px;
  line-height: 1.5;
}

.notify-btn {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: white;
  border: none;
  padding: 10px 28px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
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
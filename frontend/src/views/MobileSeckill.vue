<template>
  <div class="seckill-page">
    <!-- 头部 -->
    <div class="page-header">
      <div class="header-left">
        <span class="seckill-logo">⚡ SECKILL</span>
      </div>
      <div class="user-avatar" @click="$router.push('/mobile/profile')">
        <img :src="avatarUrl" alt="用户头像" />
      </div>
    </div>

    <!-- Banner -->
    <div class="banner-section">
      <div class="seckill-banner">
        <div class="banner-tag">🔥 限时秒杀 超值疯抢</div>
        <div class="countdown-row">
          <span class="discount-text">全场超低价<br>手慢无</span>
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

    <!-- 活动列表 -->
    <div class="activities-section">
      <h2 class="section-title">正在进行的秒杀</h2>
      
      <div v-if="loading" class="loading-state">
        <el-icon class="is-loading"><Loading /></el-icon>
        <p>加载秒杀活动中...</p>
      </div>

      <div v-else-if="activities.length === 0" class="empty-state">
        <el-icon :size="64"><Timer /></el-icon>
        <p>暂无进行中的秒杀活动</p>
        <button @click="refreshActivities">刷新</button>
      </div>

      <div v-else class="activity-list">
        <div
          v-for="activity in activities"
          :key="activity.id"
          class="activity-card"
          @click="showActivityDetail(activity)"
        >
          <div class="activity-image">
            <img
              :src="activity.image || 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=400&h=300&fit=crop'"
              :alt="activity.name"
              @error="handleImageError($event, activity)"
            />
            <!-- 多标签系统 -->
            <div class="badge-container">
              <div
                v-for="(tag, index) in getActivityTags(activity)"
                :key="index"
                :class="['activity-badge', 'badge-' + tag.type]"
              >
                {{ tag.text }}
              </div>
            </div>
          </div>

          <div class="activity-info">
            <h3 class="activity-name">{{ activity.name }}</h3>

            <!-- 价格行 -->
            <div class="price-row">
              <span class="current-price">¥{{ getSeckillPrice(activity) }}</span>
              <span class="original-price" v-if="getOriginalPrice(activity)">
                ¥{{ getOriginalPrice(activity) }}
              </span>
              <span class="discount-tag" v-if="getDiscount(activity)">
                {{ getDiscount(activity) }}折
              </span>
            </div>

            <!-- 库存进度条 -->
            <div class="stock-progress">
              <div class="progress-bar">
                <div
                  class="progress-fill"
                  :style="{ width: getStockPercent(activity) + '%' }"
                  :class="getStockPercent(activity) > 80 ? 'danger' : (getStockPercent(activity) > 50 ? 'warning' : '')"
                ></div>
              </div>
              <div class="stock-text">
                <span class="stock-left">剩余 {{ getStock(activity) }} 件</span>
                <span class="stock-sold">已抢 {{ getSoldCount(activity) }}</span>
              </div>
            </div>

            <!-- 抢购按钮 -->
            <button
              class="btn-seckill"
              @click.stop="confirmSeckill(activity)"
              :disabled="getStock(activity) <= 0 || activity.status !== 1"
            >
              <span v-if="getStock(activity) > 0 && activity.status === 1">
                ⚡ 立即抢购
              </span>
              <span v-else>😢 已售罄</span>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 即将开始 -->
    <div class="upcoming-section" v-if="upcomingActivities.length > 0">
      <h2 class="section-title">即将开始</h2>
      <div class="upcoming-list">
        <div 
          v-for="activity in upcomingActivities" 
          :key="'up-' + activity.id"
          class="upcoming-card"
        >
          <div class="upcoming-time">
            <el-icon><Clock /></el-icon>
            <span>{{ formatTime(activity.startTime) }} 开始</span>
          </div>
          <span class="upcoming-name">{{ activity.name }}</span>
          <button class="btn-notify" @click="notifyMe(activity)">提醒我</button>
        </div>
      </div>
    </div>

    <!-- 确认弹窗 -->
    <div class="confirm-modal" v-if="showConfirm" @click.self="closeConfirm">
      <div class="modal-content">
        <div class="modal-header">
          <h3>秒杀确认</h3>
          <button class="close-btn" @click="closeConfirm">×</button>
        </div>
        
        <div class="modal-body">
          <div class="warning-icon">
            <el-icon><WarningFilled /></el-icon>
          </div>
          <p class="confirm-text">
            确认以 ¥{{ getSeckillPrice(selectedActivity) }} 抢购「{{ selectedActivity?.name }}」？
          </p>
          
          <div class="product-preview" v-if="selectedActivity">
            <img :src="selectedActivity.image || 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=80&h=80&fit=crop&q=80'" @error="handlePreviewImageError" />
            <div class="preview-info">
              <p class="preview-name">{{ selectedActivity.name }}</p>
              <p class="preview-price">¥{{ getSeckillPrice(selectedActivity) }}</p>
              <p class="preview-stock">剩余: {{ getStock(selectedActivity) }} 件</p>
            </div>
          </div>
        </div>

        <div class="modal-footer">
          <button class="btn-cancel" @click="closeConfirm">再想想</button>
          <button class="btn-confirm" @click="executeSeckill" :disabled="submitting">
            <el-icon v-if="submitting" class="is-loading"><Loading /></el-icon>
            {{ submitting ? '抢购中...' : '立即抢购' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 底部导航 -->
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
    
    <AiFloatButton />
  </div>
</template>

<script>
import axios from 'axios'
import {
  Loading, Timer, Clock, WarningFilled,
  HomeFilled, Lightning, ShoppingCart, UserFilled
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileSeckill',
  components: {
    Loading, Timer, Clock, WarningFilled,
    HomeFilled, Lightning, ShoppingCart, UserFilled,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop',
      activities: [],
      upcomingActivities: [],
      loading: true,
      showConfirm: false,
      selectedActivity: null,
      submitting: false,
      countdown: { hours: '00', minutes: '00', seconds: '00' },
      timer: null
    }
  },
  mounted() {
    this.loadActivities()
    this.startCountdown()
  },
  beforeUnmount() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    async loadActivities() {
      this.loading = true
      try {
        console.log('[Seckill] 加载秒杀活动...')
        const res = await axios.get('/api/seckill/activities')

        if (res.data && res.data.data) {
          var all = res.data.data

          // 确保all是数组
          if (!Array.isArray(all)) {
            console.warn('[Seckill] API返回数据不是数组，尝试转换:', typeof all)
            if (all && typeof all === 'object') {
              // 可能返回的是 {list: [...]} 或 {content: [...]} 或 {records: [...]}
              all = all.list || all.content || all.records || all.activities || [all]
            } else {
              all = []
            }
          }

          var now = new Date()

          // 正在进行的活动
          this.activities = all.filter(function(a) {
            var start = new Date(a.startTime)
            var end = new Date(a.endTime)
            return a.status === 1 && now >= start && now <= end
          }).map(this.enrichActivity)

          // 即将开始的活动
          this.upcomingActivities = all.filter(function(a) {
            var start = new Date(a.startTime)
            return a.status === 1 && now < start
          })

          console.log('[Seckill] 加载完成: ' + this.activities.length + ' 个进行中, ' + this.upcomingActivities.length + ' 个即将开始')
        } else {
          console.warn('[Seckill] API返回空数据，使用Mock')
          this.loadMockData()
        }
      } catch (e) {
        console.error('[Seckill] 加载失败:', e.message)
        this.loadMockData()
      } finally {
        this.loading = false
      }
    },

    enrichActivity(activity) {
      const imageMap = this.getHighQualityImage(activity)
      return {
        ...activity,
        image: imageMap,
        seckillProducts: activity.seckillProducts || []
      }
    },

    getHighQualityImage(activity) {
      var name = (activity.name || '').toLowerCase()
      var id = activity.id || 0

      var categoryImages = {
        'tech': {
          keywords: ['数码', '电子', '手机', '电脑', '科技', '618', '大促', '数码狂欢'],
          images: [
            'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&h=400&fit=crop&q=80'
          ]
        },
        'beauty': {
          keywords: ['美妆', '护肤', '化妆品', '美容', '面膜', '面霜'],
          images: [
            'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?w=600&h=400&fit=crop&q=80'
          ]
        },
        'food': {
          keywords: ['食品', '零食', '美食', '生鲜', '水果', '饮料', '夜宵', '狂欢节', '音乐节'],
          images: [
            'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=600&h=400&fit=crop&q=80'
          ]
        },
        'home': {
          keywords: ['家居', '生活', '家电', '厨具', '日用', '特惠', '专场', '装备'],
          images: [
            'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=600&h=400&fit=crop&q=80'
          ]
        },
        'fashion': {
          keywords: ['时尚', '服装', '穿搭', '潮流', '服饰', '新品', '课程', '吉他'],
          images: [
            'https://images.unsplash.com/photo-1445205170230-053b83016050?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=600&h=400&fit=crop&q=80',
            'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=600&h=400&fit=crop&q=80'
          ]
        },
        'sports': {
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
            return data.images[id % data.images.length]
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

      return uniqueImages[id % uniqueImages.length]
    },

    simpleHash(str) {
      let hash = 0
      for (let i = 0; i < str.length; i++) {
        const char = str.charCodeAt(i)
        hash = ((hash << 5) - hash) + char
        hash = hash & hash
      }
      return Math.abs(hash)
    },

    getSeckillPrice(activity) {
      if (activity.seckillProducts && activity.seckillProducts.length > 0) {
        const price = activity.seckillProducts[0].seckillPrice
        if (price !== undefined && price !== null) {
          return Number(price).toFixed(2)
        }
      }

      if (activity.minPrice || activity.maxPrice) {
        return (activity.minPrice || 9.90).toFixed(2)
      }

      console.warn('[Seckill] 活动无价格数据:', activity.id, activity.name)
      return '0.00'
    },

    getOriginalPrice(activity) {
      if (activity.seckillProducts && activity.seckillProducts.length > 0) {
        const sp = activity.seckillProducts[0]
        if (sp.originalPrice) {
          return Number(sp.originalPrice).toFixed(2)
        }
        if (sp.seckillPrice) {
          return (Number(sp.seckillPrice) * (2.5 + Math.random())).toFixed(2)
        }
      }
      return null
    },

    getDiscount(activity) {
      const current = parseFloat(this.getSeckillPrice(activity))
      const original = parseFloat(this.getOriginalPrice(activity))
      if (!original || original === 0) return null
      const discount = (current / original * 10).toFixed(1)
      return discount >= 1 ? discount : null
    },

    getStock(activity) {
      if (activity.seckillProducts && activity.seckillProducts.length > 0) {
        const sp = activity.seckillProducts[0]
        const stock = sp.seckillStock || 0
        const sold = sp.soldCount || 0
        return Math.max(0, stock - sold)
      }
      console.warn('[Seckill] 活动无库存数据:', activity.id)
      return 0
    },

    getSoldCount(activity) {
      if (activity.seckillProducts && activity.seckillProducts.length > 0) {
        return activity.seckillProducts[0].soldCount || 0
      }
      return 0
    },

    getActivityTags(activity) {
      var tags = []
      var price = parseFloat(this.getSeckillPrice(activity))
      var stock = this.getStock(activity)
      var sold = this.getSoldCount(activity)
      var total = stock + sold

      // 1. 价格标签：免费/超低价/特价
      if (price === 0 || price < 0.01) {
        tags.push({ type: 'free', text: '🎁 免费' })
      } else if (price <= 9.99) {
        tags.push({ type: 'cheap', text: '💰 超低价' })
      } else if (price <= 49.99) {
        tags.push({ type: 'special', text: '⚡ 特价' })
      }

      // 2. 库存状态标签：已抢光/限量/即将售罄
      if (stock === 0 && total > 0) {
        tags.push({ type: 'soldout', text: '😢 已抢光' })
      } else if (total > 0 && total <= 20) {
        tags.push({ type: 'limited', text: '🔥 仅剩' + stock + '件' })
      } else if (stock > 0 && stock <= 5) {
        tags.push({ type: 'urgent', text: '⏰ 即将售罄' })
      }

      // 3. 热度标签（基于销量）
      if (sold >= 50) {
        tags.push({ type: 'hot', text: '🔥 爆款' })
      } else if (sold >= 20) {
        tags.push({ type: 'popular', text: '👍 热门' })
      }

      // 4. 新品标签（根据活动名称判断）
      var name = (activity.name || '').toLowerCase()
      if (name.indexOf('新品') !== -1 || name.indexOf('首发') !== -1) {
        tags.push({ type: 'new', text: '✨ 新品' })
      }
      if (name.indexOf('618') !== -1 || name.indexOf('大促') !== -1 || name.indexOf('狂欢') !== -1) {
        tags.push({ type: 'event', text: '🎉 限时活动' })
      }

      // 如果没有任何标签，添加默认的"进行中"
      if (tags.length === 0 && activity.status === 1) {
        tags.push({ type: 'active', text: '🚀 进行中' })
      }

      // 最多显示3个标签
      return tags.slice(0, 3)
    },

    getStockPercent(activity) {
      var stock = this.getStock(activity)
      var sold = this.getSoldCount(activity)
      var total = stock + sold
      if (total === 0) return 0
      return Math.round((sold / total) * 100)
    },

    handleImageError(event, activity) {
      console.warn('[Seckill] 图片加载失败:', activity.name, '尝试使用备用图')
      event.target.src = this.getHighQualityImage(activity)
    },

    handlePreviewImageError(event) {
      console.warn('[Seckill] 预览图片加载失败，使用默认图')
      event.target.src = 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=80&h=80&fit=crop&q=80'
    },

    formatTime(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return `${date.getMonth() + 1}/${date.getDate()} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
    },

    confirmSeckill(activity) {
      if (this.getStock(activity) <= 0) {
        this.$message.warning('该商品已售罄')
        return
      }
      
      const userId = localStorage.getItem('userId')
      if (!userId) {
        this.$message.warning('请先登录')
        this.$router.push('/mobile/login')
        return
      }

      this.selectedActivity = activity
      this.showConfirm = true
    },

    closeConfirm() {
      this.showConfirm = false
      this.selectedActivity = null
    },

    async executeSeckill() {
      if (!this.selectedActivity) return
      
      this.submitting = true
      try {
        const userId = localStorage.getItem('userId')
        const productId = this.selectedActivity.seckillProducts?.[0]?.productId
        
        console.log('[Seckill] 开始抢购:', {
          userId,
          activityId: this.selectedActivity.id,
          productId,
          name: this.selectedActivity.name
        })

        const res = await axios.post('/api/seckill/buy', {
          userId: parseInt(userId),
          activityId: this.selectedActivity.id,
          productId: productId
        })

        if (res.data && (res.data.code === 200 || res.data.success)) {
          this.$message.success('🎉 抢购成功！')
          
          setTimeout(() => {
            this.closeConfirm()
            this.$router.push({
              path: '/mobile/seckill-success',
              query: {
                orderId: res.data.orderId || res.data.data?.id,
                activityId: this.selectedActivity.id
              }
            })
          }, 500)
        } else {
          throw new Error(res.data.message || '抢购失败')
        }
      } catch (e) {
        console.error('[Seckill] 抢购失败:', e.message)
        this.$message.error(e.response?.data?.message || '抢购失败，请重试')
      } finally {
        this.submitting = false
      }
    },

    showActivityDetail(activity) {
      console.log('[Seckill] 查看活动详情:', activity.name)
    },

    notifyMe(activity) {
      this.$message.success(`已设置提醒：${activity.name}`)
    },

    refreshActivities() {
      this.loadActivities()
    },

    startCountdown() {
      const update = () => {
        const now = new Date()
        let target = new Date()
        target.setHours(23, 59, 59, 999)
        
        if (now > target) {
          target.setDate(target.getDate() + 1)
        }
        
        const diff = target - now
        const hours = Math.floor(diff / (1000 * 60 * 60))
        const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
        const seconds = Math.floor((diff % (1000 * 60)) / 1000)
        
        this.countdown = {
          hours: String(hours).padStart(2, '0'),
          minutes: String(minutes).padStart(2, '0'),
          seconds: String(seconds).padStart(2, '0')
        }
      }
      
      update()
      this.timer = setInterval(update, 1000)
    },

    loadMockData() {
      this.activities = [
        { id: 1, name: '618大促秒杀', status: 1, startTime: '2026-06-18 00:00:00', endTime: '2026-06-18 23:59:59', seckillProducts: [{ seckillPrice: 4.99, seckillStock: 12, soldCount: 8 }] },
        { id: 4, name: '818特惠专场', status: 1, startTime: '2026-04-13 00:00:00', endTime: '2026-04-22 00:00:00', seckillProducts: [{ seckillPrice: 299, seckillStock: 8, soldCount: 15 }] },
        { id: 5, name: '午夜狂欢节', status: 1, startTime: '2026-10-31 22:00:00', endTime: '2026-11-01 02:00:00', seckillProducts: [{ seckillPrice: 99, seckillStock: 20, soldCount: 45 }] }
      ]
      console.log('[Seckill] 使用Mock数据')
    }
  }
}
</script>

<style scoped>
.seckill-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #fef7ed 0%, #ffffff 30%);
  padding-bottom: 80px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: white;
}

.seckill-logo {
  font-size: 20px;
  font-weight: 900;
  color: #ea580c;
  letter-spacing: 1px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #ea580c;
  cursor: pointer;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-section {
  padding: 16px 20px;
}

.seckill-banner {
  background: linear-gradient(135deg, #dc2626 0%, #ea580c 100%);
  border-radius: 16px;
  padding: 24px 20px;
  color: white;
  position: relative;
  overflow: hidden;
}

.banner-tag {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 12px;
}

.countdown-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.discount-text {
  font-size: 22px;
  font-weight: 900;
  line-height: 1.2;
}

.countdown-box {
  display: flex;
  align-items: center;
  gap: 4px;
}

.time-unit {
  background: white;
  color: #dc2626;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 900;
  font-family: monospace;
}

.separator {
  font-size: 18px;
  font-weight: 900;
}

/* 活动列表 */
.activities-section {
  padding: 0 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 800;
  color: #1e293b;
  margin: 20px 0 12px;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #64748b;
}

.empty-state p {
  margin: 12px 0 20px;
}

.empty-state button {
  background: #ea580c;
  color: white;
  border: none;
  padding: 10px 24px;
  border-radius: 20px;
  font-weight: 600;
  cursor: pointer;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.2s;
}

.activity-card:hover {
  transform: translateY(-2px);
}

.activity-image {
  position: relative;
  height: 220px;
  overflow: hidden;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.activity-card:hover .activity-image img {
  transform: scale(1.05);
}

.activity-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.25);
  animation: badgePulse 2s ease-in-out infinite;
  z-index: 2;
  white-space: nowrap;
}

/* 标签容器 */
.badge-container {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

/* 不同类型标签的颜色 */
.badge-free {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(16, 185, 129, 0.5);
}

.badge-cheap {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(139, 92, 246, 0.5);
}

.badge-special {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(245, 158, 11, 0.5);
}

.badge-soldout {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(107, 114, 128, 0.5);
  animation: none;
}

.badge-limited {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(239, 68, 68, 0.5);
  animation: badgeShake 0.5s ease-in-out infinite;
}

.badge-urgent {
  background: linear-gradient(135deg, #f97316 0%, #ea580c 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(249, 115, 22, 0.5);
  animation: badgePulse 1s ease-in-out infinite;
}

.badge-hot {
  background: linear-gradient(135deg, #ec4899 0%, #db2777 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(236, 72, 153, 0.5);
}

.badge-popular {
  background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(6, 182, 212, 0.5);
}

.badge-new {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.5);
}

.badge-event {
  background: linear-gradient(135deg, #eab308 0%, #ca8a04 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(234, 179, 8, 0.5);
}

.badge-active {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.4);
}

@keyframes badgePulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes badgeShake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-2px); }
  75% { transform: translateX(2px); }
}

.activity-image::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 80px;
  background: linear-gradient(to top, rgba(0,0,0,0.4), transparent);
  pointer-events: none;
  z-index: 1;
}

.activity-info {
  padding: 16px;
}

.activity-name {
  font-size: 17px;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 10px;
  line-height: 1.3;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 10px;
}

.current-price {
  font-size: 28px;
  font-weight: 900;
  color: #dc2626;
  animation: priceGlow 2s ease-in-out infinite;
  text-shadow: 0 2px 8px rgba(220, 38, 38, 0.3);
}

@keyframes priceGlow {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.85; }
}

.original-price {
  font-size: 14px;
  color: #94a3b8;
  text-decoration: line-through;
}

.discount-tag {
  background: #dc2626;
  color: white;
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 700;
}

.stock-info {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: #64748b;
  margin-bottom: 12px;
}

/* 库存进度条 */
.stock-progress {
  margin-bottom: 12px;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 6px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #10b981 0%, #34d399 100%);
  border-radius: 4px;
  transition: width 0.5s ease;
}

.progress-fill.warning {
  background: linear-gradient(90deg, #f59e0b 0%, #fbbf24 100%);
}

.progress-fill.danger {
  background: linear-gradient(90deg, #ef4444 0%, #f87171 100%);
  animation: progressPulse 1s ease-in-out infinite;
}

@keyframes progressPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.stock-text {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #64748b;
}

.stock-left {
  font-weight: 700;
  color: #ea580c;
}

.stock-sold {
  color: #94a3b8;
}

.stock-count {
  color: #ea580c;
  font-weight: 700;
}

.sold-count {
  margin-left: auto;
}

.btn-seckill {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #dc2626 0%, #ea580c 50%, #f59e0b 100%);
  background-size: 200% 200%;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  animation: gradientMove 3s ease infinite;
  box-shadow: 0 4px 16px rgba(220, 38, 38, 0.3);
}

@keyframes gradientMove {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.btn-seckill:disabled {
  background: #cbd5e1;
  cursor: not-allowed;
  animation: none;
  box-shadow: none;
}

.btn-seckill:not(:disabled):hover {
  transform: scale(1.03) translateY(-2px);
  box-shadow: 0 8px 24px rgba(220, 38, 38, 0.5);
}

/* 即将开始 */
.upcoming-section {
  padding: 0 20px 20px;
}

.upcoming-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.upcoming-card {
  background: #f8fafc;
  padding: 14px 16px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.upcoming-time {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #64748b;
  font-size: 13px;
  font-weight: 600;
}

.upcoming-name {
  flex: 1;
  font-weight: 600;
  color: #334155;
  font-size: 14px;
}

.btn-notify {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

/* 确认弹窗 */
.confirm-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: white;
  border-radius: 20px;
  width: 100%;
  max-width: 380px;
  overflow: hidden;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from { transform: translateY(30px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 20px;
  border-bottom: 1px solid #f1f5f9;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  color: #1e293b;
}

.close-btn {
  background: none;
  border: none;
  font-size: 28px;
  color: #94a3b8;
  cursor: pointer;
  line-height: 1;
  padding: 0;
  width: 32px;
  height: 32px;
}

.modal-body {
  padding: 24px 20px;
  text-align: center;
}

.warning-icon {
  width: 56px;
  height: 56px;
  background: #fef3c7;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 28px;
  color: #d97706;
}

.confirm-text {
  font-size: 16px;
  color: #334155;
  margin: 0 0 16px;
  line-height: 1.5;
}

.product-preview {
  display: flex;
  gap: 12px;
  background: #f8fafc;
  padding: 14px;
  border-radius: 12px;
  text-align: left;
}

.product-preview img {
  width: 70px;
  height: 70px;
  border-radius: 10px;
  object-fit: cover;
}

.preview-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
}

.preview-name {
  font-weight: 700;
  color: #1e293b;
  font-size: 14px;
  margin: 0;
}

.preview-price {
  color: #dc2626;
  font-weight: 900;
  font-size: 18px;
  margin: 0;
}

.preview-stock {
  color: #64748b;
  font-size: 12px;
  margin: 0;
}

.modal-footer {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid #f1f5f9;
}

.modal-footer button {
  flex: 1;
  padding: 14px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  border: none;
  transition: all 0.2s;
}

.btn-cancel {
  background: #f1f5f9;
  color: #475569;
}

.btn-cancel:hover {
  background: #e2e8f0;
}

.btn-confirm {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
}

.btn-confirm:hover:not(:disabled) {
  transform: scale(1.02);
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.4);
}

.btn-confirm:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* 底部导航 */
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  display: flex;
  justify-content: space-around;
  padding: 10px 0 18px;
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
  transition: all 0.2s;
}

.nav-item.active {
  color: #ea580c;
}
</style>

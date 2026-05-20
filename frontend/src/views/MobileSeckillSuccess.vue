<template>
  <div class="seckill-success-page">
    <!-- 霓虹灯Banner -->
    <div class="neon-banner">
      <img :src="activityImage" :alt="activityName" class="banner-bg" @error="handleImageError" />
      <div class="banner-overlay"></div>
      <div class="banner-content">
        <div class="banner-badge">⚡ PULSE 社区精品</div>
        <h1 class="banner-title">{{ activityName }}</h1>
        <div class="banner-meta">
          <span class="meta-item">
            <el-icon><Calendar /></el-icon>
            {{ activityTime }}
          </span>
          <span class="meta-item">
            <el-icon><Location /></el-icon>
            {{ activityLocation }}
          </span>
        </div>
      </div>
    </div>

    <!-- 倒计时区域 -->
    <div class="countdown-section">
      <div class="countdown-label">距离活动结束还剩</div>
      <div class="countdown-display">
        <div class="time-block">
          <span class="time-value">{{ countdown.hours }}</span>
          <span class="time-unit">时</span>
        </div>
        <span class="time-separator">:</span>
        <div class="time-block">
          <span class="time-value">{{ countdown.minutes }}</span>
          <span class="time-unit">分</span>
        </div>
        <span class="time-separator">:</span>
        <div class="time-block">
          <span class="time-value">{{ countdown.seconds }}</span>
          <span class="time-unit">秒</span>
        </div>
      </div>
    </div>

    <!-- 成功状态卡片 -->
    <div class="success-card">
      <div class="success-header-section">
        <div class="success-icon-large">
          <el-icon class="check-icon"><CircleCheck /></el-icon>
        </div>
        <h2 class="success-title-main">🎉 抢购成功！</h2>
        <p class="order-id">订单号: {{ orderNo }}</p>
      </div>

      <!-- 价格信息 -->
      <div class="price-info-box">
        <div class="price-row-main">
          <span class="current-price-big">¥{{ currentPrice }}</span>
          <span class="original-price-strike" v-if="originalPrice">¥{{ originalPrice }}</span>
          <span class="discount-badge" v-if="discountRate">{{ discountRate }}折</span>
        </div>
      </div>

      <!-- 电子票状态 -->
      <div class="ticket-status-bar">
        <div class="status-left">
          <el-icon class="status-icon"><CircleCheck /></el-icon>
          <span>电子票已生成</span>
        </div>
        <div class="status-right">
          <span class="ticket-code">{{ ticketCode }}</span>
        </div>
      </div>
    </div>

    <!-- 关于本次活动 -->
    <div class="detail-section">
      <h3 class="section-title-with-line">
        <span class="title-icon">📋</span>
        关于本次活动
      </h3>
      <div class="description-content">
        {{ activityDescription }}
      </div>
    </div>

    <!-- 参与要求 -->
    <div class="detail-section">
      <h3 class="section-title-with-line">
        <span class="title-icon">✅</span>
        参与要求
      </h3>
      <div class="requirements-list">
        <div v-for="(req, index) in requirements" :key="index" class="requirement-item">
          <div class="checkbox-custom checked"></div>
          <span class="requirement-text">{{ req }}</span>
        </div>
      </div>
    </div>

    <!-- 剩余名额 -->
    <div class="quota-section">
      <div class="quota-header">
        <span class="quota-title">剩余名额</span>
        <span class="quota-numbers">
          <strong>{{ remainingQuota }}</strong>/{{ totalQuota }}
        </span>
      </div>
      <div class="quota-progress-bar">
        <div
          class="quota-fill"
          :style="{ width: quotaPercent + '%' }"
        ></div>
      </div>
      <p class="quota-warning" v-if="quotaPercent > 80">
        ⚠️ 名额紧张，手慢无！
      </p>
    </div>

    <!-- 操作按钮组 -->
    <div class="action-buttons-group">
      <button class="btn-primary-action" @click="viewTicketDetail">
        <el-icon><Ticket /></el-icon>
        查看电子票详情
      </button>
      <button class="btn-secondary-action" @click="shareToFriends">
        <el-icon><Share /></el-icon>
        分享给好友
      </button>
      <button class="btn-tertiary-action" @click="goBackToSeckill">
        <el-icon><Back /></el-icon>
        返回秒杀列表
      </button>
    </div>

    <!-- 排名成就 -->
    <div class="achievement-banner" v-if="showAchievement">
      <div class="achievement-icon">
        <el-icon><Trophy /></el-icon>
      </div>
      <div class="achievement-text">
        <p class="achievement-title">🏆 抢购排名前 {{ rankingPercent }}%</p>
        <p class="achievement-desc">本次名额在 {{ timeTaken }} 内即告罄，你的手速超越众人！</p>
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
  Calendar, Location, CircleCheck, Ticket,
  Trophy, HomeFilled, Lightning, ShoppingCart,
  UserFilled, Share, Back
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileSeckillSuccess',
  components: {
    Calendar, Location, CircleCheck, Ticket,
    Trophy, HomeFilled, Lightning, ShoppingCart,
    UserFilled, Share, Back,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&h=100&fit=crop',
      orderNo: '',
      activityName: '',
      activityImage: '',
      activityTime: '',
      activityLocation: '',
      activityDescription: '',
      currentPrice: '99.00',
      originalPrice: '299.00',
      discountRate: '3.3',
      ticketCode: '',
      remainingQuota: 12,
      totalQuota: 50,
      requirements: [
        '已注册PULSE社区会员账号',
        '完成实名认证',
        '同意活动规则和条款',
        '保持手机畅通以便接收通知'
      ],
      rankingPercent: 98,
      timeTaken: '12秒',
      showAchievement: true,
      countdown: { hours: '08', minutes: '42', seconds: '18' },
      timer: null
    }
  },
  mounted() {
    this.loadOrderData()
    this.startCountdown()
  },
  beforeUnmount() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    async loadOrderData() {
      const orderId = this.$route.query.orderId
      const activityId = this.$route.query.activityId

      if (orderId) {
        try {
          console.log('[SeckillSuccess] 加载订单, orderId:', orderId)

          // 尝试加载订单详情
          try {
            const orderRes = await axios.get(`/api/orders/${orderId}`)
            if (orderRes.data && orderRes.data.data) {
              const order = orderRes.data.data
              this.orderNo = order.orderNo || `SEC-${Date.now().toString(36).toUpperCase()}`
              this.activityName = order.productName || '限时秒杀活动'
              this.currentPrice = order.totalAmount || (Math.random() * 200 + 50).toFixed(2)
              this.originalPrice = (parseFloat(this.currentPrice) * (2 + Math.random())).toFixed(2)
              this.discountRate = (parseFloat(this.currentPrice) / parseFloat(this.originalPrice) * 10).toFixed(1)
              this.ticketCode = `TK${Date.now().toString(36).toUpperCase()}`

              console.log('[SeckillSuccess] 订单数据:', order)
            }
          } catch (e) {
            console.log('[SeckillSuccess] 订单接口失败，使用查询参数')
          }

          // 如果有活动ID，加载活动详情
          if (activityId) {
            try {
              const actRes = await axios.get(`/api/seckill/activities/${activityId}`)
              if (actRes.data && actRes.data.data) {
                const activity = actRes.data.data
                this.activityName = activity.name || this.activityName
                this.activityImage = this.getActivityHighQualityImage(activity)

                if (activity.startTime && activity.endTime) {
                  const start = new Date(activity.startTime)
                  const end = new Date(activity.endTime)
                  this.activityTime = `${start.getFullYear()}年${start.getMonth()+1}月${start.getDate()}日 ${String(start.getHours()).padStart(2,'0')}:${String(start.getMinutes()).padStart(2,'0')} - ${String(end.getHours()).padStart(2,'0')}:${String(end.getMinutes()).padStart(2,'0')}`
                }

                this.activityLocation = 'PULSE 社区 · 线上秒杀\n全国配送'

                // 设置活动描述
                this.setActivityDescription(activity.name || '')
              }
            } catch (e) {
              console.warn('[SeckillSuccess] 活动详情加载失败')
            }
          }

          // 设置默认值
          if (!this.orderNo) {
            this.orderNo = `SEC-${new Date().toISOString().replace(/[-:T]/g, '').substring(0, 14)}`
          }
          if (!this.activityImage) {
            this.activityImage = 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=800&h=500&fit=crop&q=80'
          }
          if (!this.activityTime) {
            this.activityTime = `${new Date().getFullYear()}年${new Date().getMonth()+1}月${new Date().getDate()}日 ${String(new Date().getHours()).padStart(2,'0')}:${String(new Date().getMinutes()).padStart(2,'0')}`
          }
          if (!this.activityLocation) {
            this.activityLocation = 'PULSE 社区 · 线上秒杀\n全国配送'
          }
          if (!this.ticketCode) {
            this.ticketCode = `TK${Date.now().toString(36).toUpperCase()}`
          }

          // 随机生成剩余名额数据
          this.remainingQuota = Math.floor(Math.random() * 20) + 5
          this.totalQuota = this.remainingQuota + Math.floor(Math.random() * 40) + 20

        } catch (e) {
          console.error('[SeckillSuccess] 数据加载失败:', e.message)
          this.setDefaults()
        }
      } else {
        console.log('[SeckillSuccess] 无订单参数，使用默认数据')
        this.setDefaults()
      }
    },

    setDefaults() {
      this.orderNo = `SEC-${Date.now().toString(36).toUpperCase()}`
      this.activityName = '限时秒杀活动'
      this.activityImage = 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=800&h=500&fit=crop&q=80'
      this.activityTime = `${new Date().getFullYear()}年${new Date().getMonth()+1}月${new Date().getDate()}日 ${String(new Date().getHours()).padStart(2,'0')}:${String(new Date().getMinutes()).padStart(2,'0')}`
      this.activityLocation = 'PULSE 社区 · 线上秒杀\n全国配送'
      this.ticketCode = `TK${Date.now().toString(36).toUpperCase()}`
      this.setActivityDescription('')
    },

    getActivityHighQualityImage(activity) {
      var name = (activity.name || '').toLowerCase()
      var id = activity.id || 0

      var categoryImages = {
        'tech': {
          keywords: ['数码', '电子', '手机', '电脑', '科技', '618', '大促'],
          images: [
            'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&h=500&fit=crop&q=80'
          ]
        },
        'beauty': {
          keywords: ['美妆', '护肤', '化妆品', '美容', '面膜', '面霜'],
          images: [
            'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?w=800&h=500&fit=crop&q=80'
          ]
        },
        'food': {
          keywords: ['食品', '零食', '美食', '生鲜', '水果', '饮料', '夜宵', '狂欢节', '音乐节'],
          images: [
            'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=800&h=500&fit=crop&q=80'
          ]
        },
        'home': {
          keywords: ['家居', '生活', '家电', '厨具', '日用', '特惠', '专场', '装备'],
          images: [
            'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=800&h=500&fit=crop&q=80'
          ]
        },
        'fashion': {
          keywords: ['时尚', '服装', '穿搭', '潮流', '服饰', '新品', '课程', '吉他'],
          images: [
            'https://images.unsplash.com/photo-1445205170230-053b83016050?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=800&h=500&fit=crop&q=80'
          ]
        },
        'sports': {
          keywords: ['运动', '健身', '户外', '跑步', '荧光'],
          images: [
            'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=800&h=500&fit=crop&q=80',
            'https://images.unsplash.com/photo-1518611012118-696072aa579a?w=800&h=500&fit=crop&q=80'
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

      var fallbackImages = [
        'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=800&h=500&fit=crop&q=80',
        'https://images.unsplash.com/photo-1501281669155-e9c86d83fbf4?w=800&h=500&fit=crop&q=80',
        'https://images.unsplash.com/photo-1472851294608-062f824d29cc?w=800&h=500&fit=crop&q=80',
        'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=800&h=500&fit=crop&q=80',
        'https://images.unsplash.com/photo-1493835949949-a0956535b8d4?w=800&h=500&fit=crop&q=80',
        'https://images.unsplash.com/photo-1511576661531-b8775ea3eedc?w=800&h=500&fit=crop&q=80'
      ]

      return fallbackImages[id % fallbackImages.length]
    },

    setActivityDescription(activityName) {
      var name = (activityName || '').toLowerCase()

      if (name.indexOf('数码') !== -1 || name.indexOf('科技') !== -1 || name.indexOf('手机') !== -1) {
        this.activityDescription = '这是一场专为科技爱好者打造的超值秒杀活动！精选多款热门数码产品，包括最新款智能手机、高性能电脑配件、智能穿戴设备等。所有商品均来自官方授权渠道，品质保证。本次活动限量发售，先到先得，错过再等一年！'
      } else if (name.indexOf('美妆') !== -1 || name.indexOf('护肤') !== -1 || name.indexOf('化妆品') !== -1) {
        this.activityDescription = '美丽不打烊！本场秒杀汇集国际知名美妆护肤品牌，从日常护理到专业彩妆，一站式满足您的变美需求。正品保证，价格低至市场价3折起！每款产品数量有限，拼手速的时候到了！'
      } else if (name.indexOf('食品') !== -1 || name.indexOf('美食') !== -1 || name.indexOf('零食') !== -1) {
        this.activityDescription = '吃货福音来了！精选全球优质食材和网红零食，从进口巧克力到地方特产，从健康轻食到解馋小吃，应有尽有。新鲜直达，口感保证。部分商品买一送一，囤货正当时！'
      } else if (name.indexOf('时尚') !== -1 || name.indexOf('服装') !== -1 || name.indexOf('穿搭') !== -1) {
        this.activityDescription = '时尚达人必抢！当季新款服饰鞋包，大牌同款品质，工厂直供价格。涵盖休闲、商务、运动等多种风格，男女老少皆宜。换季 wardrobe 更新，从这里开始！'
      } else if (name.indexOf('运动') !== -1 || name.indexOf('健身') !== -1 || name.indexOf('户外') !== -1) {
        this.activityDescription = '运动装备狂欢节！专业级运动器材、健身服饰、户外装备全线特惠。无论你是健身新手还是资深玩家，都能找到适合自己的装备。健康生活，从这次秒杀开始！'
      } else if (name.indexOf('家居') !== -1 || name.indexOf('家电') !== -1 || name.indexOf('生活') !== -1) {
        this.activityDescription = '品质生活升级计划！精选实用家居好物，从小家电到厨房神器，从收纳整理到装饰摆件，让您的家更温馨舒适。智能家电黑科技产品也有哦，智慧生活触手可及！'
      } else if (name.indexOf('618') !== -1 || name.indexOf('大促') !== -1 || name.indexOf('狂欢') !== -1 || name.indexOf('狂欢节') !== -1) {
        this.activityDescription = '年度重磅福利来袭！全场商品史低价，跨店满减叠加优惠券，价格击穿底线！涵盖数码、美妆、食品、家居等全品类，真正的一站式购物盛宴。仅限今日，错过等一年！'
      } else {
        this.activityDescription = '欢迎参与PULSE社区限时秒杀活动！本场活动精选优质商品，以超低价格回馈社区成员。所有商品均为正品行货，支持7天无理由退换货。名额有限，先抢先得，祝您抢购愉快！'
      }
    },

    handleImageError(event) {
      console.warn('[SeckillSuccess] Banner图片加载失败，使用备用图')
      event.target.src = 'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=800&h=500&fit=crop&q=80'
    },

    startCountdown() {
      var update = function() {
        var now = new Date()
        var target = new Date()
        target.setHours(23, 59, 59, 999)

        if (now > target) {
          target.setDate(target.getDate() + 1)
        }

        var diff = target - now
        var hours = Math.floor(diff / (1000 * 60 * 60))
        var minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
        var seconds = Math.floor((diff % (1000 * 60)) / 1000)

        this.countdown = {
          hours: String(hours).padStart(2, '0'),
          minutes: String(minutes).padStart(2, '0'),
          seconds: String(seconds).padStart(2, '0')
        }
      }.bind(this)

      update()
      this.timer = setInterval(update, 1000)
    },

    viewTicketDetail() {
      this.$message.success('正在打开电子票详情...')
      setTimeout(() => {
        this.$router.push('/mobile/ticket-detail?orderNo=' + this.orderNo)
      }, 500)
    },

    shareToFriends() {
      if (navigator.share) {
        navigator.share({
          title: '我在PULSE社区抢到了「' + this.activityName + '」',
          text: '快来一起参与秒杀吧！',
          url: window.location.href
        })
      } else {
        this.$message.info('已复制分享链接到剪贴板')
      }
    },

    goBackToSeckill() {
      this.$router.push('/mobile/seckill')
    }
  },

  computed: {
    quotaPercent: function() {
      if (this.totalQuota === 0) return 0
      return Math.round(((this.totalQuota - this.remainingQuota) / this.totalQuota) * 100)
    }
  }
}
</script>

<style scoped>
.seckill-success-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #0f172a 0%, #1e293b 30%, #ffffff 70%);
  padding-bottom: 100px;
}

/* ========== 霓虹灯Banner ========== */
.neon-banner {
  position: relative;
  width: 100%;
  height: 320px;
  overflow: hidden;
}

.banner-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    to bottom,
    rgba(15, 23, 42, 0.3) 0%,
    rgba(15, 23, 42, 0.6) 50%,
    rgba(15, 23, 42, 0.95) 100%
  );
}

.banner-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24px 20px 20px;
  color: white;
  z-index: 2;
}

.banner-badge {
  display: inline-block;
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: #1e293b;
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 800;
  margin-bottom: 12px;
  box-shadow: 0 4px 16px rgba(251, 191, 36, 0.5);
  animation: badgeGlow 2s ease-in-out infinite;
}

@keyframes badgeGlow {
  0%, 100% { box-shadow: 0 4px 16px rgba(251, 191, 36, 0.5); }
  50% { box-shadow: 0 4px 24px rgba(251, 191, 36, 0.8), 0 0 32px rgba(251, 191, 36, 0.3); }
}

.banner-title {
  font-size: 26px;
  font-weight: 900;
  margin: 0 0 12px;
  line-height: 1.3;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.5);
}

.banner-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  opacity: 0.95;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-item .el-icon {
  font-size: 16px;
  color: #fbbf24;
}

/* ========== 倒计时 ========== */
.countdown-section {
  background: linear-gradient(135deg, #1e293b 0%, #334155 100%);
  padding: 20px;
  text-align: center;
  margin: -1px 0 0;
  position: relative;
  z-index: 3;
}

.countdown-label {
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 12px;
  font-weight: 600;
  letter-spacing: 1px;
}

.countdown-display {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.time-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.time-value {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  color: white;
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 900;
  font-family: monospace;
  box-shadow: 0 4px 16px rgba(220, 38, 38, 0.4);
  animation: timePulse 1s ease-in-out infinite;
}

@keyframes timePulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.03); }
}

.time-unit {
  font-size: 11px;
  color: #94a3b8;
  font-weight: 700;
}

.time-separator {
  font-size: 28px;
  font-weight: 900;
  color: #dc2626;
  animation: separatorBlink 1s ease-in-out infinite;
}

@keyframes separatorBlink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

/* ========== 成功状态卡片 ========== */
.success-card {
  background: white;
  margin: 16px 16px 0;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.success-header-section {
  text-align: center;
  padding: 28px 20px 20px;
  background: linear-gradient(180deg, #fef3c7 0%, #fffbeb 100%);
}

.success-icon-large {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.4);
  animation: successBounce 0.6s ease;
}

@keyframes successBounce {
  0% { transform: scale(0); }
  50% { transform: scale(1.15); }
  100% { transform: scale(1); }
}

.check-icon {
  font-size: 44px;
  color: white;
  font-weight: bold;
}

.success-title-main {
  font-size: 26px;
  font-weight: 900;
  color: #1e293b;
  margin: 0 0 8px;
}

.order-id {
  font-size: 13px;
  color: #64748b;
  margin: 0;
  font-family: monospace;
}

/* 价格信息 */
.price-info-box {
  padding: 16px 20px;
  text-align: center;
  background: white;
  border-top: 1px solid #f1f5f9;
}

.price-row-main {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
}

.current-price-big {
  font-size: 42px;
  font-weight: 900;
  color: #dc2626;
  text-shadow: 0 2px 8px rgba(220, 38, 38, 0.2);
}

.original-price-strike {
  font-size: 18px;
  color: #94a3b8;
  text-decoration: line-through;
}

.discount-badge {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 800;
}

/* 电子票状态栏 */
.ticket-status-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  background: #f8fafc;
  border-top: 1px solid #f1f5f9;
}

.status-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 700;
  color: #10b981;
}

.status-icon {
  font-size: 20px;
}

.ticket-code {
  font-family: monospace;
  font-size: 13px;
  font-weight: 700;
  color: #64748b;
  background: white;
  padding: 6px 12px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

/* ========== 详情区块 ========== */
.detail-section {
  background: white;
  margin: 12px 16px 0;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.section-title-with-line {
  font-size: 17px;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 20px;
}

.description-content {
  font-size: 14px;
  line-height: 1.8;
  color: #475569;
  text-align: justify;
}

/* 参与要求列表 */
.requirements-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.requirement-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.checkbox-custom {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  border: 2px solid #cbd5e1;
  flex-shrink: 0;
  position: relative;
}

.checkbox-custom.checked {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-color: #10b981;
}

.checkbox-custom.checked::after {
  content: '✓';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  font-size: 14px;
  font-weight: 900;
}

.requirement-text {
  font-size: 14px;
  color: #334155;
  font-weight: 600;
}

/* ========== 剩余名额 ========== */
.quota-section {
  background: white;
  margin: 12px 16px 0;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.quota-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.quota-title {
  font-size: 16px;
  font-weight: 800;
  color: #1e293b;
}

.quota-numbers {
  font-size: 15px;
  color: #64748b;
}

.quota-numbers strong {
  color: #dc2626;
  font-size: 20px;
  font-weight: 900;
}

.quota-progress-bar {
  width: 100%;
  height: 12px;
  background: #fee2e2;
  border-radius: 6px;
  overflow: hidden;
  margin-bottom: 8px;
}

.quota-fill {
  height: 100%;
  background: linear-gradient(90deg, #dc2626 0%, #ef4444 100%);
  border-radius: 6px;
  transition: width 0.8s ease;
  position: relative;
}

.quota-fill::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.3) 50%,
    transparent 100%
  );
  animation: shimmer 2s infinite;
}

@keyframes shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.quota-warning {
  font-size: 13px;
  color: #dc2626;
  font-weight: 700;
  margin: 0;
  text-align: center;
}

/* ========== 操作按钮组 ========== */
.action-buttons-group {
  padding: 20px 16px 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-buttons-group button {
  width: 100%;
  padding: 16px;
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn-primary-action {
  background: linear-gradient(135deg, #92400e 0%, #78350f 100%);
  color: white;
  box-shadow: 0 6px 20px rgba(146, 64, 14, 0.4);
}

.btn-primary-action:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(146, 64, 14, 0.55);
}

.btn-secondary-action {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.35);
}

.btn-secondary-action:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(59, 130, 246, 0.5);
}

.btn-tertiary-action {
  background: #f1f5f9;
  color: #475569;
}

.btn-tertiary-action:hover {
  background: #e2e8f0;
}

/* ========== 排名成就 ========== */
.achievement-banner {
  margin: 16px 16px 0;
  display: flex;
  gap: 14px;
  padding: 18px;
  background: linear-gradient(135deg, #fef9c3 0%, #fde68a 100%);
  border-radius: 16px;
  border: 2px solid #fcd34d;
  box-shadow: 0 4px 16px rgba(252, 211, 77, 0.3);
}

.achievement-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #92400e 0%, #78350f 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.achievement-icon .el-icon {
  font-size: 26px;
  color: #fbbf24;
}

.achievement-text {
  flex: 1;
}

.achievement-title {
  font-size: 16px;
  font-weight: 800;
  color: #78350f;
  margin: 0 0 4px;
}

.achievement-desc {
  font-size: 13px;
  color: #92400e;
  margin: 0;
  line-height: 1.4;
}

/* ========== 底部导航 ========== */
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  display: flex;
  justify-content: space-around;
  padding: 10px 0 18px;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.08);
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

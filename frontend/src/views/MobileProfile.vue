<template>
  <div class="mobile-profile">
    <div class="profile-header">
      <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
      <h1 class="header-title">个人中心</h1>
      <el-icon class="settings-icon"><Setting /></el-icon>
    </div>

    <div class="profile-content">
      <div class="user-section">
        <div class="avatar-wrapper">
          <img :src="avatarUrl" alt="用户头像" class="user-avatar" />
          <div class="avatar-badge">
            <el-icon><Medal /></el-icon>
          </div>
        </div>
        <div class="user-info">
          <h2 class="username">{{ userInfo.name || userInfo.username || '脉动学子' }}</h2>
          <div class="member-badge">
            <span class="badge-text" :class="{ 'admin-badge': currentUserRole === 1 }">
              {{ currentUserRole === 1 ? '管理员' : 'VIP会员' }}
            </span>
            <span class="level-text">
              {{ getUserLevelText() }}
            </span>
          </div>
        </div>
      </div>

      <div class="stats-row">
        <div class="stat-card wallet">
          <div class="stat-label">钱包余额</div>
          <div class="stat-value">¥{{ walletBalance.toLocaleString() }}</div>
          <el-button size="small" class="recharge-btn" @click="handleRecharge">充值</el-button>
        </div>
        <div class="stat-card points">
          <div class="stat-label">脉动积分 ⚡</div>
          <div class="stat-value">{{ pulsePoints.toLocaleString() }}</div>
          <el-button size="small" class="exchange-btn" @click="handleExchange">兑换</el-button>
        </div>
      </div>

      <div class="order-section">
        <div class="section-header">
          <h3 class="section-title">我的订单</h3>
          <span class="view-all" @click="$router.push('/mobile/orders')">查看全部 →</span>
        </div>
        <div class="order-icons">
          <div class="order-item" @click="$router.push('/mobile/orders?status=pending')">
            <el-icon class="order-icon"><CreditCard /></el-icon>
            <span>待付款</span>
            <span v-if="orderCounts.pending > 0" class="badge">{{ orderCounts.pending }}</span>
          </div>
          <div class="order-item" @click="$router.push('/mobile/orders?status=shipping')">
            <el-icon class="order-icon"><Box /></el-icon>
            <span>待发货</span>
            <span v-if="orderCounts.shipping > 0" class="badge">{{ orderCounts.shipping }}</span>
          </div>
          <div class="order-item" @click="$router.push('/mobile/orders?status=shipped')">
            <el-icon class="order-icon"><Van /></el-icon>
            <span>待收货</span>
            <span v-if="orderCounts.shipped > 0" class="badge">{{ orderCounts.shipped }}</span>
          </div>
          <div class="order-item" @click="$router.push('/mobile/orders?status=review')">
            <el-icon class="order-icon"><ChatDotRound /></el-icon>
            <span>待评价</span>
            <span v-if="orderCounts.review > 0" class="badge">{{ orderCounts.review }}</span>
          </div>
          <div class="order-item" @click="$router.push('/mobile/orders?status=return')">
            <el-icon class="order-icon"><RefreshRight /></el-icon>
            <span>退换货</span>
          </div>
        </div>
      </div>

      <div class="menu-list">
        <div class="menu-item" @click="$router.push('/mobile/cart')">
          <el-icon class="menu-icon cart"><ShoppingCart /></el-icon>
          <span class="menu-text">我的购物车</span>
          <span class="menu-count" v-if="cartCount > 0">{{ cartCount }}件商品</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="menu-item" @click="$router.push('/mobile/address')">
          <el-icon class="menu-icon location"><Location /></el-icon>
          <span class="menu-text">收货地址管理</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="menu-item" @click="showFavorites">
          <el-icon class="menu-icon favorite"><Star /></el-icon>
          <span class="menu-text">我的收藏</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="menu-item" @click="showCoupons">
          <el-icon class="menu-icon coupon"><Ticket /></el-icon>
          <span class="menu-text">优惠券中心</span>
          <span class="coupon-count">3张可用</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="menu-item" @click="contactService">
          <el-icon class="menu-icon service"><Headset /></el-icon>
          <span class="menu-text">联系客服</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="menu-item" @click="showSettings">
          <el-icon class="menu-icon setting"><Setting /></el-icon>
          <span class="menu-text">系统设置</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="vip-card">
        <div class="vip-content">
          <h3 class="vip-title">🎉 脉动会员特权</h3>
          <p class="vip-desc">享受专属折扣、优先发货、积分翻倍等超值权益</p>
          <button class="vip-btn" @click="openVipDetails">了解详情 →</button>
        </div>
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
        <span v-if="cartCount > 0" class="nav-badge">{{ cartCount }}</span>
      </div>
      <div class="nav-item active">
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
  ArrowLeft, Setting, Medal, CreditCard, Box, Van,
  ChatDotRound, RefreshRight, Star, Location, Headset,
  Ticket, ArrowRight, HomeFilled, Lightning,
  ShoppingCart, UserFilled
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileProfile',
  components: {
    ArrowLeft, Setting, Medal, CreditCard, Box, Van,
    ChatDotRound, RefreshRight, Star, Location, Headset,
    Ticket, ArrowRight, HomeFilled, Lightning,
    ShoppingCart, UserFilled,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://picsum.photos/seed/default/150/150',
      userInfo: {},
      walletBalance: 0,
      pulsePoints: 0,
      cartCount: 0,
      orderCounts: {
        pending: 0,
        shipping: 0,
        shipped: 0,
        review: 0
      },
      currentUserId: null,
      currentUserRole: null
    }
  },
  mounted() {
    this.initUserInfo()
    this.loadUserInfo()
    this.loadCartCount()
    this.loadOrderCounts()
    this.loadWalletBalance()
  },
  methods: {
    getUserLevelText() {
      if (this.currentUserRole === 1) {
        return 'Lv.∞ 系统管理员'
      }
      const levels = ['新用户', '初级用户', '活跃用户', '忠实用户', 'VIP用户']
      const randomLevel = Math.floor(Math.random() * levels.length)
      return `Lv.${randomLevel + 1} ${levels[randomLevel]}`
    },

     initUserInfo() {
      const storedUserId = localStorage.getItem('userId')
      const storedRole = localStorage.getItem('userRole')
      const storedUserInfo = localStorage.getItem('userInfo')

      if (storedUserId) {
        this.currentUserId = storedUserId
      }
      if (storedRole) {
        this.currentUserRole = parseInt(storedRole)
      }
      if (storedUserInfo) {
        try {
          const parsedInfo = JSON.parse(storedUserInfo)
          this.userInfo = parsedInfo
          if (parsedInfo.name || parsedInfo.username) {
            this.avatarUrl = `https://picsum.photos/seed/${parsedInfo.username || 'default'}/150/150`
          }
        } catch (e) {
          console.error('解析用户信息失败:', e)
        }
      }

      console.log('[Profile] 初始化用户信息:', {
        userId: this.currentUserId,
        role: this.currentUserRole,
        username: this.userInfo.username
      })
    },

    async loadUserInfo() {
      try {
        const userId = this.currentUserId || localStorage.getItem('userId')
        if (!userId) {
          console.warn('[Profile] 未找到 userId，使用本地缓存数据')
          return
        }

        console.log('[Profile] 加载用户信息, userId:', userId)
        const res = await axios.get(`/api/users/info?userId=${userId}`)
        if (res.data && res.data.data) {
          this.userInfo = res.data.data
          this.currentUserRole = res.data.data.role
          if (this.userInfo.avatar) {
            this.avatarUrl = this.userInfo.avatar
          } else if (this.userInfo.username) {
            this.avatarUrl = `https://picsum.photos/seed/${this.userInfo.username}/150/150`
          }
          console.log('[Profile] 用户信息加载成功:', this.userInfo)
        }
      } catch (e) {
        console.error('[Profile] API调用失败，使用本地缓存:', e.message)
      }
    },

    async loadCartCount() {
      try {
        const userId = this.currentUserId || localStorage.getItem('userId')
        if (!userId) return
        const res = await axios.get(`/api/cart?userId=${userId}`)
        if (res.data && res.data.data) {
          this.cartCount = res.data.data.reduce((sum, item) => sum + item.quantity, 0)
        }
      } catch (e) {
        console.log('[Profile] 使用默认购物车数量')
      }
    },

    async loadOrderCounts() {
      try {
        const userId = this.currentUserId || localStorage.getItem('userId')
        if (!userId) return

        const pendingRes = await axios.get('/api/orders', { params: { status: 0, userId } })
        if (pendingRes.data && pendingRes.data.data) {
          const list = pendingRes.data.data.records || pendingRes.data.data
          this.orderCounts.pending = Array.isArray(list) ? list.length : (pendingRes.data.data.total || 0)
        }

        const shippingRes = await axios.get('/api/orders', { params: { status: 1, userId } })
        if (shippingRes.data && shippingRes.data.data) {
          const list = shippingRes.data.data.records || shippingRes.data.data
          this.orderCounts.shipping = Array.isArray(list) ? list.length : (shippingRes.data.data.total || 0)
        }

        const reviewRes = await axios.get('/api/orders', { params: { status: 3, userId } })
        if (reviewRes.data && reviewRes.data.data) {
          const list = reviewRes.data.data.records || reviewRes.data.data
          this.orderCounts.review = Array.isArray(list) ? list.length : (reviewRes.data.data.total || 0)
        }
      } catch (e) {
        console.log('[Profile] 使用默认订单数')
      }
    },

    async loadWalletBalance() {
      try {
        const userId = this.currentUserId || localStorage.getItem('userId')
        if (!userId) return
        const res = await axios.get(`/api/wallet/balance?userId=${userId}`)
        if (res.data && res.data.data) {
          this.walletBalance = res.data.data.balance || 0
          this.pulsePoints = res.data.data.points || 0
        }
      } catch (e) {
        console.log('[Profile] 使用默认余额')
      }
    },

    async handleRecharge() {
      this.$prompt('请输入充值金额:', '钱包充值', {
        confirmButtonText: '立即充值',
        cancelButtonText: '取消',
        inputPattern: /^[0-9]+$/,
        inputErrorMessage: '请输入有效的金额'
      }).then(async ({ value }) => {
        try {
          await axios.post('/api/wallet/recharge', { amount: parseFloat(value) })
          this.$message.success(`成功充值 ¥${value}！`)
          this.walletBalance += parseFloat(value)
        } catch (e) {
          this.walletBalance += parseFloat(value)
          this.$message.success(`模拟充值成功：¥${value}`)
        }
      }).catch(() => {})
    },

    async handleExchange() {
      this.$prompt('当前积分：' + this.pulsePoints + '\n请输入要兑换的积分数量:', '积分兑换', {
        confirmButtonText: '立即兑换',
        cancelButtonText: '取消',
        inputPattern: /^[0-9]+$/,
        inputErrorMessage: '请输入有效的积分'
      }).then(async ({ value }) => {
        const points = parseInt(value)
        if (points > this.pulsePoints) {
          this.$message.error('积分不足！')
          return
        }
        try {
          await axios.post('/api/wallet/exchange', { points })
          this.pulsePoints -= points
          this.$message.success(`成功兑换 ${points} 积分！`)
        } catch (e) {
          this.pulsePoints -= points
          this.$message.success(`模拟兑换成功：${points} 积分`)
        }
      }).catch(() => {})
    },

    showFavorites() {
      this.$router.push('/mobile/favorites')
    },

    showCoupons() {
      this.$router.push('/mobile/coupons')
    },

    contactService() {
      this.$confirm('是否联系在线客服？', '客服咨询', {
        confirmButtonText: '立即咨询',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        this.$message.success('正在为您连接客服...')
        setTimeout(() => {
          window.open('https://t.me/support', '_blank')
        }, 1000)
      }).catch(() => {})
    },

    showSettings() {
      this.$router.push('/mobile/settings')
    },

    openVipDetails() {
      this.$router.push('/mobile/vip')
    }
  }
}
</script>

<style scoped>
.mobile-profile {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 80px;
}

.profile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-icon, .settings-icon {
  font-size: 24px;
  color: white;
  cursor: pointer;
}

.header-title {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin: 0;
}

.profile-content {
  padding: 16px;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  background: white;
  padding: 20px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.avatar-wrapper {
  position: relative;
}

.user-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  border: 3px solid #ea580c;
  object-fit: cover;
}

.avatar-badge {
  position: absolute;
  bottom: -4px;
  right: -4px;
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  border: 2px solid white;
}

.user-info {
  flex: 1;
}

.username {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px;
}

.member-badge {
  display: flex;
  align-items: center;
  gap: 10px;
}

.badge-text {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
}

.admin-badge {
  background: linear-gradient(135deg, #1e40af 0%, #3b82f6 100%) !important;
}

.level-text {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.stats-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 16px;
}

.stat-card {
  padding: 18px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: relative;
}

.stat-card.wallet {
  background: white;
}

.stat-card.points {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
}

.stat-label {
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 8px;
  opacity: 0.9;
}

.stat-value {
  font-size: 26px;
  font-weight: 800;
  margin-bottom: 10px;
}

.recharge-btn,
.exchange-btn {
  position: absolute;
  bottom: 12px;
  right: 12px;
  font-size: 11px;
  padding: 4px 12px;
  border-radius: 10px;
}

.recharge-btn {
  background: #ea580c;
  color: white;
  border: none;
}

.exchange-btn {
  background: white;
  color: #ea580c;
  border: none;
}

.order-section {
  background: white;
  border-radius: 16px;
  padding: 18px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.section-title {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.view-all {
  font-size: 13px;
  color: #ea580c;
  cursor: pointer;
  font-weight: 600;
}

.order-icons {
  display: flex;
  justify-content: space-around;
}

.order-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  position: relative;
  padding: 8px;
}

.order-icon {
  font-size: 26px;
  color: #64748b;
}

.order-item span:last-child:not(.badge) {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.badge {
  position: absolute;
  top: 2px;
  right: 2px;
  background: #ef4444;
  color: white;
  font-size: 10px;
  min-width: 16px;
  height: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  font-weight: 600;
}

.menu-list {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 15px 18px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background 0.2s;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:hover {
  background: #fafafa;
}

.menu-icon {
  font-size: 20px;
  margin-right: 14px;
}

.menu-icon.cart { color: #ea580c; }
.menu-icon.location { color: #3b82f6; }
.menu-icon.favorite { color: #f59e0b; }
.menu-icon.coupon { color: #ec4899; }
.menu-icon.service { color: #10b981; }
.menu-icon.setting { color: #64748b; }

.menu-text {
  flex: 1;
  font-size: 14px;
  color: #1e293b;
  font-weight: 500;
}

.menu-count,
.coupon-count {
  font-size: 12px;
  color: #94a3b8;
  margin-right: 8px;
}

.arrow {
  color: #cbd5e1;
  font-size: 16px;
}

.vip-card {
  background: linear-gradient(135deg, #1e40af 0%, #3b82f6 50%, #fb923c 100%);
  border-radius: 16px;
  padding: 24px 20px;
  box-shadow: 0 8px 24px rgba(30, 64, 175, 0.25);
}

.vip-title {
  font-size: 19px;
  font-weight: 800;
  color: white;
  margin: 0 0 8px;
}

.vip-desc {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.95);
  margin: 0 0 16px;
  line-height: 1.5;
}

.vip-btn {
  background: white;
  color: #2563eb;
  border: none;
  padding: 10px 24px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 700;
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
  position: relative;
  transition: all 0.2s;
}

.nav-item:hover,
.nav-item:active {
  color: #ea580c;
}

.nav-item.active {
  color: #ea580c;
}

.nav-item el-icon {
  font-size: 22px;
}

.nav-badge {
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

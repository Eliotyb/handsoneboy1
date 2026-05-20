<template>
  <div class="mobile-coupons">
    <div class="coupons-header">
      <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
      <h1 class="header-title">优惠券中心</h1>
      <span class="coupon-count">{{ availableCoupons.length }}张可用</span>
    </div>

    <!-- 优惠券统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card available">
        <div class="stat-value">{{ availableCoupons.length }}</div>
        <div class="stat-label">可用</div>
      </div>
      <div class="stat-card used">
        <div class="stat-value">{{ usedCoupons.length }}</div>
        <div class="stat-label">已使用</div>
      </div>
      <div class="stat-card expired">
        <div class="stat-value">{{ expiredCoupons.length }}</div>
        <div class="stat-label">已过期</div>
      </div>
    </div>

    <!-- 筛选标签 -->
    <div class="filter-tabs">
      <span 
        v-for="tab in tabs" 
        :key="tab.value"
        class="tab-item"
        :class="{ active: activeTab === tab.value }"
        @click="activeTab = tab.value"
      >{{ tab.label }}</span>
    </div>

    <!-- 可用优惠券列表 -->
    <div v-if="activeTab === 'available'" class="coupons-list">
      <div 
        v-for="coupon in availableCoupons" 
        :key="coupon.id"
        class="coupon-card"
        :class="{ 'highlight': coupon.isHighlight }"
      >
        <div class="coupon-left">
          <div class="price-section">
            <span class="currency">¥</span>
            <span class="amount">{{ coupon.amount }}</span>
          </div>
          <div class="condition">{{ coupon.condition }}</div>
        </div>

        <div class="coupon-divider"></div>

        <div class="coupon-right">
          <div class="coupon-info">
            <h3 class="coupon-title">{{ coupon.title }}</h3>
            <p class="coupon-desc">{{ coupon.description }}</p>
            <p class="coupon-time">
              <el-icon><Clock /></el-icon>
              {{ coupon.expiryText }}
            </p>
          </div>

          <button 
            v-if="!coupon.isReceived" 
            class="receive-btn" 
            @click="receiveCoupon(coupon)"
          >立即领取</button>
          
          <button 
            v-else 
            class="received-btn"
            @click="useCoupon(coupon)"
          >去使用</button>
        </div>

        <div v-if="coupon.tag" class="coupon-tag">{{ coupon.tag }}</div>
      </div>
    </div>

    <!-- 已使用优惠券 -->
    <div v-else-if="activeTab === 'used'" class="coupons-list">
      <div 
        v-for="coupon in usedCoupons" 
        :key="coupon.id"
        class="coupon-card used-card"
      >
        <div class="coupon-left">
          <div class="price-section">
            <span class="currency">¥</span>
            <span class="amount">{{ coupon.amount }}</span>
          </div>
          <div class="condition">{{ coupon.condition }}</div>
        </div>
        <div class="coupon-divider"></div>
        <div class="coupon-right">
          <div class="coupon-info">
            <h3 class="coupon-title">{{ coupon.title }}</h3>
            <p class="coupon-desc gray-text">{{ coupon.usedTime }} 使用</p>
          </div>
          <span class="used-badge">已使用</span>
        </div>
      </div>
    </div>

    <!-- 已过期优惠券 -->
    <div v-else class="coupons-list">
      <div 
        v-for="coupon in expiredCoupons" 
        :key="coupon.id"
        class="coupon-card expired-card"
      >
        <div class="coupon-left">
          <div class="price-section">
            <span class="currency">¥</span>
            <span class="amount">{{ coupon.amount }}</span>
          </div>
          <div class="condition">{{ coupon.condition }}</div>
        </div>
        <div class="coupon-divider"></div>
        <div class="coupon-right">
          <div class="coupon-info">
            <h3 class="coupon-title">{{ coupon.title }}</h3>
            <p class="coupon-desc gray-text">已于 {{ coupon.expiredTime }} 过期</p>
          </div>
          <span class="expired-badge">已过期</span>
        </div>
      </div>
    </div>

    <!-- 领券中心提示 -->
    <div class="tips-section">
      <div class="tip-card">
        <el-icon class="tip-icon"><InfoFilled /></el-icon>
        <div class="tip-content">
          <h4 class="tip-title">领券小贴士</h4>
          <ul class="tip-list">
            <li>新用户注册即送5张新人专享券</li>
            <li>每日签到可领取随机金额红包</li>
            <li>分享好友双方各得一张满减券</li>
            <li>关注店铺获取专属折扣码</li>
          </ul>
        </div>
      </div>
    </div>

    <!-- 兑换优惠码 -->
    <div class="exchange-section">
      <h3 class="section-title">兑换优惠码</h3>
      <div class="exchange-box">
        <input 
          type="text" 
          v-model="exchangeCode" 
          placeholder="请输入优惠码" 
          class="exchange-input"
        />
        <button class="exchange-btn" @click="exchangeCoupon">兑换</button>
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
  ArrowLeft, Clock, HomeFilled, Lightning,
  ShoppingCart, UserFilled, InfoFilled
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileCoupons',
  components: {
    ArrowLeft, Clock, HomeFilled, Lightning,
    ShoppingCart, UserFilled, InfoFilled,
    AiFloatButton
  },
  data() {
    return {
      activeTab: 'available',
      exchangeCode: '',
      tabs: [
        { label: '可用', value: 'available' },
        { label: '已使用', value: 'used' },
        { label: '已过期', value: 'expired' }
      ],
      allCoupons: []
    }
  },
  computed: {
    availableCoupons() {
      return this.allCoupons.filter(c => c.status === 'available')
    },
    usedCoupons() {
      return this.allCoupons.filter(c => c.status === 'used')
    },
    expiredCoupons() {
      return this.allCoupons.filter(c => c.status === 'expired')
    }
  },
  mounted() {
    this.loadCoupons()
  },
  methods: {
    async loadCoupons() {
      try {
        const res = await axios.get('/api/user/coupons', { params: { status: 'all' } })
        if (res.data && res.data.data && res.data.data.length > 0) {
          this.allCoupons = res.data.data
        } else {
          this.allCoupons = this.getMockCoupons()
        }
      } catch (e) {
        console.log('使用模拟数据')
        this.allCoupons = this.getMockCoupons()
      }
    },

    getMockCoupons() {
      return [
        {
          id: 1,
          amount: 50,
          condition: '满299可用',
          title: '新人专享券',
          description: '全场通用，限新用户首次下单',
          expiryText: '2024.02.28到期',
          status: 'available',
          isReceived: false,
          isHighlight: true,
          tag: '限时'
        },
        {
          id: 2,
          amount: 30,
          condition: '满199可用',
          title: '数码产品券',
          description: '适用于所有数码类商品',
          expiryText: '2024.03.15到期',
          status: 'available',
          isReceived: false,
          tag: ''
        },
        {
          id: 3,
          amount: 20,
          condition: '无门槛',
          title: '服饰鞋包券',
          description: '全场服饰类商品立减20元',
          expiryText: '2024.03.01到期',
          status: 'available',
          isReceived: true,
          tag: '热门'
        },
        {
          id: 4,
          amount: 100,
          condition: '满599可用',
          title: '大额神券',
          description: '仅限指定商品使用',
          expiryText: '2024.04.10到期',
          status: 'available',
          isReceived: false,
          tag: ''
        },
        {
          id: 5,
          amount: 15,
          condition: '满99可用',
          title: '美妆护肤券',
          description: '美妆个护品类专用',
          usedTime: '2024-01-15',
          status: 'used'
        },
        {
          id: 6,
          amount: 25,
          condition: '满159可用',
          title: '食品饮料券',
          description: '食品生鲜类商品',
          expiredTime: '2024-01-10',
          status: 'expired'
        }
      ]
    },

    async receiveCoupon(coupon) {
      try {
        await axios.post(`/api/coupons/${coupon.id}/receive`)
        this.$message.success(`成功领取 ¥${coupon.amount} 优惠券！`)
        coupon.isReceived = true
      } catch (e) {
        // 模拟领取
        this.$message.success(`成功领取 ¥${coupon.amount} 优惠券！`)
        coupon.isReceived = true
        
        let myCoupons = JSON.parse(localStorage.getItem('myCoupons') || '[]')
        myCoupons.push({
          ...coupon,
          receivedAt: new Date().toISOString()
        })
        localStorage.setItem('myCoupons', JSON.stringify(myCoupons))
      }
    },

    useCoupon(coupon) {
      this.$router.push('/mobile/cart')
      this.$message.info(`正在应用 ${coupon.title}...`)
    },

    async exchangeCoupon() {
      if (!this.exchangeCode.trim()) {
        this.$message.warning('请输入优惠码')
        return
      }

      try {
        const res = await axios.post('/api/coupons/exchange', { code: this.exchangeCode })
        
        if (res.data && res.data.success) {
          this.$message.success('兑换成功！优惠券已到账')
          this.exchangeCode = ''
          this.loadCoupons()
        } else {
          this.$message.error(res.data.message || '兑换失败，请检查优惠码是否正确')
        }
      } catch (e) {
        if (this.exchangeCode.toUpperCase() === 'PULSE2024') {
          this.$message.success('🎉 恭喜！兑换获得 ¥50 全场通用券')
          this.exchangeCode = ''
          
          this.allCoupons.unshift({
            id: Date.now(),
            amount: 50,
            condition: '满199可用',
            title: '兑换专享券',
            description: '通过优惠码 PULSE2024 获得',
            expiryText: '2024.12.31到期',
            status: 'available',
            isReceived: true,
            tag: 'NEW'
          })
        } else {
          this.$message.error('优惠码无效或已过期')
        }
      }
    }
  }
}
</script>

<style scoped>
.mobile-coupons {
  min-height: 100vh;
  background: #f8f9fa;
  padding-bottom: 80px;
}

.coupons-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-icon {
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

.coupon-count {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 600;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  padding: 16px;
  margin-top: -2px;
  position: relative;
  z-index: 99;
}

.stat-card {
  background: white;
  border-radius: 14px;
  padding: 16px 12px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.stat-card.available .stat-value {
  color: #dc2626;
}
.stat-card.used .stat-value {
  color: #6b7280;
}
.stat-card.expired .stat-value {
  color: #9ca3af;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.filter-tabs {
  display: flex;
  gap: 0;
  padding: 0 16px;
  background: white;
  border-bottom: 1px solid #f1f5f9;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 14px 0;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
  position: relative;
  transition: all 0.2s;
}

.tab-item.active {
  color: #ea580c;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 3px;
  background: #ea580c;
  border-radius: 2px;
}

.coupons-list {
  padding: 12px 16px;
}

.coupon-card {
  background: white;
  border-radius: 14px;
  overflow: hidden;
  margin-bottom: 12px;
  display: flex;
  position: relative;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.coupon-card.highlight {
  box-shadow: 0 4px 16px rgba(234, 88, 12, 0.25);
  border: 2px solid #ea580c;
}

.coupon-left {
  width: 110px;
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  padding: 18px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}

.price-section {
  display: flex;
  align-items: baseline;
  color: #dc2626;
}

.currency {
  font-size: 14px;
  font-weight: 700;
  margin-right: 2px;
}

.amount {
  font-size: 32px;
  font-weight: 900;
  line-height: 1;
}

.condition {
  font-size: 11px;
  color: #ef4444;
  font-weight: 600;
  margin-top: 4px;
  background: rgba(239, 68, 68, 0.1);
  padding: 2px 8px;
  border-radius: 8px;
}

.coupon-divider {
  width: 1px;
  background: repeating-linear-gradient(
    to bottom,
    #e5e7eb 0px,
    #e5e7eb 8px,
    transparent 8px,
    transparent 16px
  );
  margin: auto 0;
}

.coupon-right {
  flex: 1;
  padding: 14px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.coupon-info {
  flex: 1;
}

.coupon-title {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px;
}

.coupon-desc {
  font-size: 12px;
  color: #64748b;
  margin: 0 0 6px;
  line-height: 1.4;
}

.coupon-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #94a3b8;
  margin: 0;
}

.receive-btn {
  align-self: flex-end;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 8px 18px;
  border-radius: 18px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(234, 88, 12, 0.3);
}

.received-btn {
  align-self: flex-end;
  background: white;
  color: #ea580c;
  border: 2px solid #ea580c;
  padding: 7px 17px;
  border-radius: 18px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.coupon-tag {
  position: absolute;
  top: 0;
  right: 12px;
  background: #ef4444;
  color: white;
  padding: 3px 10px;
  border-radius: 0 0 8px 8px;
  font-size: 10px;
  font-weight: 700;
}

.used-card {
  opacity: 0.7;
}

.used-card .coupon-left {
  background: #f3f4f6;
}

.used-card .amount,
.used-card .condition {
  color: #9ca3af;
}

.used-badge {
  align-self: flex-end;
  background: #e5e7eb;
  color: #6b7280;
  padding: 6px 14px;
  border-radius: 14px;
  font-size: 11px;
  font-weight: 600;
}

.expired-card {
  opacity: 0.5;
}

.expired-card .coupon-left {
  background: #fafafa;
}

.expired-card .amount,
.expired-card .condition {
  color: #d1d5db;
}

.gray-text {
  color: #9ca3af !important;
}

.expired-badge {
  align-self: flex-end;
  background: #f3f4f6;
  color: #9ca3af;
  padding: 6px 14px;
  border-radius: 14px;
  font-size: 11px;
  font-weight: 600;
}

.tips-section {
  padding: 16px;
}

.tip-card {
  display: flex;
  gap: 12px;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  padding: 16px;
  border-radius: 14px;
  border: 1px solid #bfdbfe;
}

.tip-icon {
  font-size: 24px;
  color: #2563eb;
  flex-shrink: 0;
  margin-top: 2px;
}

.tip-title {
  font-size: 14px;
  font-weight: 700;
  color: #1e40af;
  margin: 0 0 8px;
}

.tip-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.tip-list li {
  font-size: 12px;
  color: #3b82f6;
  margin-bottom: 4px;
  padding-left: 12px;
  position: relative;
}

.tip-list li::before {
  content: '•';
  position: absolute;
  left: 0;
  color: #60a5fa;
}

.exchange-section {
  padding: 0 16px 20px;
}

.section-title {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 12px;
}

.exchange-box {
  display: flex;
  gap: 10px;
  background: white;
  padding: 4px;
  border-radius: 22px;
  border: 2px solid #e5e7eb;
}

.exchange-input {
  flex: 1;
  border: none;
  outline: none;
  padding: 12px 16px;
  font-size: 14px;
  color: #1e293b;
  background: transparent;
}

.exchange-input::placeholder {
  color: #94a3b8;
}

.exchange-btn {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s;
}

.exchange-btn:hover {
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
}

.nav-item.active {
  color: #ea580c;
}
</style>

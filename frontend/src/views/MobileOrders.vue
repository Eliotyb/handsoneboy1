<template>
  <div class="mobile-orders">
    <!-- 图一：我的订单主页 -->
    <div v-if="!currentStatus" class="orders-home">
      <div class="orders-header">
        <h1 class="header-title">我的订单</h1>
        <span class="view-all" @click="$router.push('/mobile/orders?status=all')">查看全部 →</span>
      </div>

      <!-- 5个状态标签 + 角标 -->
      <div class="status-tabs">
        <div 
          class="status-tab-item" 
          @click="$router.push('/mobile/orders?status=pending')"
        >
          <el-icon class="tab-icon"><CreditCard /></el-icon>
          <span>待付款</span>
          <span v-if="orderCounts.pending > 0" class="tab-badge">{{ orderCounts.pending }}</span>
        </div>
        <div 
          class="status-tab-item"
          @click="$router.push('/mobile/orders?status=shipping')"
        >
          <el-icon class="tab-icon"><Box /></el-icon>
          <span>待发货</span>
          <span v-if="orderCounts.shipping > 0" class="tab-badge">{{ orderCounts.shipping }}</span>
        </div>
        <div 
          class="status-tab-item"
          @click="$router.push('/mobile/orders?status=shipped')"
        >
          <el-icon class="tab-icon"><Van /></el-icon>
          <span>待收货</span>
        </div>
        <div 
          class="status-tab-item"
          @click="$router.push('/mobile/orders?status=review')"
        >
          <el-icon class="tab-icon"><ChatDotRound /></el-icon>
          <span>待评价</span>
          <span v-if="orderCounts.review > 0" class="tab-badge">{{ orderCounts.review }}</span>
        </div>
        <div 
          class="status-tab-item"
          @click="$router.push('/mobile/orders?status=return')"
        >
          <el-icon class="tab-icon"><RefreshRight /></el-icon>
          <span>退换货</span>
        </div>
      </div>

      <!-- 最近订单预览 -->
      <div class="recent-orders">
        <h3 class="section-title">最近订单</h3>
        <div 
          v-for="order in recentOrders" 
          :key="order.id"
          class="order-preview-card"
          @click="goToOrderDetail(order)"
        >
          <img :src="order.productImage" :alt="order.productName" class="preview-img" />
          <div class="preview-info">
            <h4 class="preview-name">{{ order.productName }}</h4>
            <p class="preview-price">¥{{ order.totalAmount }}</p>
          </div>
          <span class="preview-status" :class="order.statusClass">{{ order.statusText }}</span>
        </div>
      </div>
    </div>

    <!-- 图二：待付款订单页 -->
    <div v-else-if="currentStatus === 'pending'" class="orders-detail-page">
      <div class="orders-header">
        <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
        <h1 class="header-title">待付款订单</h1>
      </div>

      <!-- 支付倒计时横幅 -->
      <div class="payment-banner">
        <div class="banner-left">
          <span class="banner-label">支付剩余时间</span>
          <div class="countdown-timer">
            <el-icon><Clock /></el-icon>
            <span>{{ paymentCountdown }}</span>
          </div>
        </div>
        <span class="pending-tag">待付款</span>
      </div>

      <!-- 订单列表 -->
      <div class="orders-list">
        <div 
          v-for="order in pendingOrders" 
          :key="order.id"
          class="order-card"
        >
          <div class="product-section">
            <div class="product-badge" v-if="order.badge">{{ order.badge }}</div>
            <img :src="order.productImage" :alt="order.productName" class="product-image" />
            <div class="product-info">
              <h3 class="product-name">{{ order.productName }}</h3>
              <p class="product-specs">数量: {{ order.quantity }}</p>
              <p class="product-price">¥{{ order.price }}</p>
            </div>
          </div>

          <div class="order-summary-box">
            <div class="summary-left">
              <span class="summary-label">订单摘要</span>
              <span class="summary-desc">{{ order.summaryDesc }}</span>
            </div>
            <div class="summary-right">
              <span class="amount-label">应付总额</span>
              <span class="total-amount">¥{{ order.totalAmount }}</span>
            </div>
          </div>

          <div class="action-buttons">
            <button class="btn-cancel" @click="cancelOrder(order)">取消订单</button>
            <button class="btn-pay" @click="payNow(order)">立即支付 →</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 图三：待发货订单页 -->
    <div v-else-if="currentStatus === 'shipping'" class="orders-detail-page">
      <div class="orders-header">
        <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
        <h1 class="header-title">待发货</h1>
        <el-icon class="search-icon"><Search /></el-icon>
      </div>

      <!-- 已支付提示横幅 -->
      <div class="shipped-banner">
        <el-icon class="banner-icon"><Box /></el-icon>
        <div class="banner-text">
          <p class="banner-title">订单已支付</p>
          <p class="banner-desc">商家正在积极配货中，请耐心等待...</p>
        </div>
      </div>

      <!-- 订单列表 -->
      <div class="orders-list">
        <div
          v-for="order in shippedOrders"
          :key="order.id"
          class="order-card"
        >
          <div class="order-header-info">
            <span class="order-number">{{ order.orderNo }}</span>
            <span class="status-tag shipping-tag">待发货</span>
          </div>

          <div class="product-section">
            <img :src="order.productImage" :alt="order.productName" class="product-image" />
            <div class="product-info">
              <h3 class="product-name">{{ order.productName }}</h3>
              <p class="product-specs">{{ order.specs }}</p>
              <div class="price-row">
                <span class="price-text">¥{{ order.price }}</span>
                <span class="qty-text">x{{ order.quantity }}</span>
              </div>
            </div>
          </div>

          <div class="order-total-row">
            <span>共{{ order.quantity }}件商品 实付款:</span>
            <span class="total-money">¥{{ order.totalAmount }}</span>
          </div>

          <div class="action-buttons">
            <button class="btn-remind" @click="remindShipping(order)">提醒发货</button>
            <button class="btn-detail" @click="viewOrderDetail(order)">订单详情</button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="shippedOrders.length === 0" class="empty-state">
        <el-icon class="empty-icon"><Box /></el-icon>
        <p class="empty-text">暂无待发货订单</p>
        <p class="empty-subtext">预订单 · 加载更多好物</p>
      </div>
    </div>

    <!-- 图三增强版：待收货订单页（物流信息） -->
    <div v-else-if="currentStatus === 'shipped'" class="orders-detail-page">
      <div class="orders-header">
        <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
        <h1 class="header-title">待收货</h1>
        <el-icon><Tickets /></el-icon>
      </div>

      <!-- 物流信息横幅 -->
      <div class="logistics-banner">
        <div class="logistics-status">
          <span class="status-label">🚚 配送动态</span>
          <span class="status-time">今天 {{ logisticsTime }}</span>
        </div>
        <h3 class="logistics-title">包裹已到达上海分拨中心</h3>
        <p class="logistics-desc">
          <el-icon><Location /></el-icon>
          即将进入派送环节，请保持电话畅通。
        </p>
      </div>

      <!-- 订单列表 -->
      <div class="orders-list">
        <div
          v-for="order in receivingOrders"
          :key="order.id"
          class="order-card"
        >
          <div class="order-header-info">
            <span>订单号: {{ order.orderNo }}</span>
            <span class="status-tag received-tag">待收货</span>
          </div>

          <div class="product-section">
            <img :src="order.productImage" :alt="order.productName" class="product-image" />
            <div class="product-info">
              <h3 class="product-name">{{ order.productName }}</h3>
              <p class="product-specs">{{ order.specs }}</p>
              <div class="price-row">
                <span class="price-text">¥{{ order.price }}</span>
                <span class="qty-text">x{{ order.quantity }}</span>
              </div>
            </div>
          </div>

          <!-- 价格汇总 -->
          <div class="order-total-row">
            <div class="total-left">
              <span>商品总计</span>
              <span>运费</span>
              <strong>应付总额</strong>
            </div>
            <div class="total-right">
              <span>¥{{ (parseFloat(order.price) * order.quantity).toFixed(2) }}</span>
              <span class="free-shipping">免费</span>
              <span class="final-amount">¥{{ order.totalAmount }}</span>
            </div>
          </div>

          <!-- 配送信息 -->
          <div class="shipping-info-box">
            <div class="info-header">
              <el-icon><Calendar /></el-icon>
              <span>配送信息</span>
            </div>
            <div class="info-content">
              <p><strong>收货地址</strong></p>
              <p>{{ order.address || '张小野 138****9012 上海市浦东新区某某路888号A1座1502室' }}</p>
              <div class="info-meta">
                <span>配送方式: {{ order.shippingMethod || '顺丰速运' }}</span>
                <span>支付方式: {{ order.payMethod || '微信支付' }}</span>
              </div>
            </div>
          </div>

          <div class="action-buttons">
            <button class="btn-logistics" @click="viewLogistics(order)">
              <el-icon><Location /></el-icon> 查看物流
            </button>
            <button class="btn-confirm-receive" @click="confirmReceive(order)">
              <el-icon><CircleCheck /></el-icon> 确认收货
            </button>
          </div>

          <!-- 售后入口 -->
          <div class="after-sale-entry" @click="goToReturn(order)">
            <el-icon><Service /></el-icon>
            <div class="entry-text">
              <strong>遇到问题了？</strong>
              <span>24小时在线客服为您排忧解难</span>
            </div>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 图四：待评价订单页 -->
    <div v-else-if="currentStatus === 'review'" class="orders-detail-page">
      <div class="orders-header">
        <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
        <h1 class="header-title">待评价</h1>
      </div>

      <div class="orders-list">
        <div 
          v-for="order in reviewOrders" 
          :key="order.id"
          class="order-card"
        >
          <div class="order-header-info">
            <span class="order-number">订单号: {{ order.orderNo }}</span>
            <span class="status-tag received-tag">已收货</span>
          </div>

          <div class="product-section">
            <img :src="order.productImage" :alt="order.productName" class="product-image" />
            <div class="product-info">
              <h3 class="product-name">{{ order.productName }}</h3>
              <p class="product-specs">{{ order.specs }}</p>
              <div class="price-row">
                <span class="price-text">¥{{ order.price }}</span>
                <span class="qty-text">x{{ order.quantity }}</span>
              </div>
            </div>
          </div>

          <div class="order-total-row">
            <span>合计:</span>
            <span class="total-money">¥{{ order.totalAmount }}</span>
          </div>

          <div class="action-buttons">
            <button class="btn-view" @click="viewOrderDetail(order)">查看详情</button>
            <button class="btn-review" @click="writeReview(order)">立即评价</button>
          </div>
        </div>
      </div>

      <!-- 底部提示 -->
      <div class="bottom-tip">
        <p>没有更多待评价订单啦</p>
        <a href="/mobile/home" class="discover-link">去发现更多好物</a>
      </div>
    </div>

    <!-- 图五：退换货/售后页 -->
    <div v-else-if="currentStatus === 'return'" class="orders-detail-page">
      <div class="orders-header">
        <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
        <h1 class="header-title">退换货/售后</h1>
        <el-icon class="search-icon"><Search /></el-icon>
      </div>

      <!-- 售后状态筛选标签 -->
      <div class="return-filter-tabs">
        <span 
          v-for="filter in returnFilters" 
          :key="filter.value"
          class="filter-tab"
          :class="{ active: activeReturnFilter === filter.value }"
          @click="activeReturnFilter = filter.value"
        >{{ filter.label }}</span>
      </div>

      <div class="orders-list">
        <div 
          v-for="order in returnOrders" 
          :key="order.id"
          class="order-card"
        >
          <div class="order-header-info">
            <span class="order-number">订单号: {{ order.orderNo }}</span>
            <span class="status-tag" :class="order.returnStatusClass">{{ order.returnStatusText }}</span>
          </div>

          <div class="product-section">
            <div class="return-badge" v-if="order.returnBadge">{{ order.returnBadge }}</div>
            <img :src="order.productImage" :alt="order.productName" class="product-image" />
            <div class="product-info">
              <h3 class="product-name">{{ order.productName }}</h3>
              <p class="product-specs">{{ order.specs }}</p>
              <p class="quantity-text">数量: {{ order.quantity }}</p>
            </div>
          </div>

          <!-- 售后进度提示 -->
          <div v-if="order.returnProgress" class="return-progress-tip">
            <el-icon><InfoFilled /></el-icon>
            <span>{{ order.returnProgress }}</span>
          </div>

          <div class="action-buttons">
            <button class="btn-contact" @click="contactService(order)">联系客服</button>
            <button 
              :class="order.returnBtnClass || 'btn-detail'"
              @click="handleReturnAction(order)"
            >{{ order.returnBtnText || '查看详情' }}</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 统一底部导航 -->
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
        <span>订单</span>
      </div>
    </div>
    <AiFloatButton />
  </div>
</template>

<script>
import axios from 'axios'
import {
  ArrowLeft, CreditCard, Box, Van, ChatDotRound, RefreshRight,
  Clock, Search, HomeFilled, Lightning, ShoppingCart, UserFilled,
  InfoFilled, Location, Calendar, Tickets, CircleCheck, Service,
  ArrowRight
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileOrders',
  components: {
    ArrowLeft, CreditCard, Box, Van, ChatDotRound, RefreshRight,
    Clock, Search, HomeFilled, Lightning, ShoppingCart, UserFilled,
    InfoFilled, Location, Calendar, Tickets, CircleCheck, Service,
    ArrowRight,
    AiFloatButton
  },
  data() {
    return {
      currentStatus: null,
      paymentCountdown: '14:59',
      activeReturnFilter: 'all',
      orderCounts: {
        pending: 2,
        shipping: 1,
        review: 3
      },
      returnFilters: [
        { label: '全部售后', value: 'all' },
        { label: '待审核', value: 'pending' },
        { label: '处理中', value: 'processing' },
        { label: '已完成', value: 'completed' }
      ],
      recentOrders: [],
      pendingOrders: [],
      shippedOrders: [],
      receivingOrders: [],
      reviewOrders: [],
      returnOrders: [],
      logisticsTime: '14:52'
    }
  },
  mounted: function() {
    var status = this.$route.query.status
    console.log('[Orders] URL参数status:', status)
    
    if (status && status !== 'all' && status !== '') {
      this.currentStatus = String(status)
      console.log('[Orders] 设置当前状态为:', this.currentStatus)
    } else {
      this.currentStatus = null
      console.log('[Orders] 显示主页')
    }
    
    this.loadOrderData()
    
    if (this.currentStatus === 'pending') {
      this.startPaymentCountdown()
    }
  },
  
  watch: {
    '$route.query.status': function(newStatus) {
      console.log('[Orders] 路由状态变化:', newStatus)
      
      if (newStatus && newStatus !== 'all' && newStatus !== '') {
        this.currentStatus = String(newStatus)
      } else {
        this.currentStatus = null
      }
      
      this.loadOrderData()
      
      if (this.currentStatus === 'pending') {
        this.startPaymentCountdown()
      }
    }
  },
  methods: {
    loadOrderData: function() {
      var self = this
      var userId = localStorage.getItem('userId')

      console.log('[Orders] 开始加载数据, 当前状态:', this.currentStatus)

      if (userId) {
        console.log('[Orders] 从后端加载订单, userId:', userId)
        axios.get('/api/orders/user/' + userId)
          .then(function(res) {
            if (res.data && res.data.data) {
              var orders = res.data.data
              console.log('[Orders] 获取到', orders.length, '条订单')
              
              self.recentOrders = orders.filter(function(o) { return o.status === 0 }).slice(0, 2).map(function(order) {
                return {
                  id: order.id,
                  productName: order.productName || '未知商品',
                  totalAmount: (parseFloat(order.amount) || 0).toFixed(2),
                  statusText: '待付款',
                  statusClass: 'pending',
                  productImage: order.productImage || 'https://via.placeholder.com/100'
                }
              })
              
              self.pendingOrders = orders.filter(function(o) { return o.status === 0 }).map(function(order) {
                return {
                  id: order.id,
                  badge: 'HOT ITEM',
                  productName: order.productName || '未知商品',
                  quantity: order.quantity || 1,
                  price: (parseFloat(order.price || order.amount) || 0).toFixed(2),
                  totalAmount: (parseFloat(order.amount) || 0).toFixed(2),
                  summaryDesc: '含运费和税费',
                  productImage: order.productImage || 'https://via.placeholder.com/200'
                }
              })
              
              self.shippedOrders = orders.filter(function(o) { return o.status === 1 }).map(function(order) {
                return {
                  id: order.id,
                  orderNo: order.orderNo || ('NO. ' + order.id),
                  productName: order.productName || '未知商品',
                  specs: order.specs || '标准版',
                  price: (parseFloat(order.price || order.amount) || 0).toFixed(2),
                  quantity: order.quantity || 1,
                  totalAmount: (parseFloat(order.amount) || 0).toFixed(2),
                  productImage: order.productImage || 'https://via.placeholder.com/200'
                }
              })
              
              self.receivingOrders = orders.filter(function(o) { return o.status === 2 }).map(function(order) {
                return {
                  id: order.id,
                  orderNo: order.orderNo || ('NO. ' + order.id),
                  productName: order.productName || '未知商品',
                  specs: order.specs || '标准版',
                  price: (parseFloat(order.price || order.amount) || 0).toFixed(2),
                  quantity: order.quantity || 1,
                  totalAmount: (parseFloat(order.amount) || 0).toFixed(2),
                  address: order.address || '',
                  shippingMethod: order.shippingMethod || '顺丰速运',
                  payMethod: order.payMethod || '微信支付',
                  productImage: order.productImage || 'https://via.placeholder.com/200'
                }
              })
              
              console.log('[Orders] 后端订单数据加载完成')
              console.log('[Orders] shippedOrders数量:', self.shippedOrders.length)
            } else {
              console.warn('[Orders] API返回空数据, 使用Mock数据')
              self.loadMockOrders()
            }
          })
          .catch(function(e) {
            console.error('[Orders] 后端加载失败, 使用Mock数据:', e.message)
            self.loadMockOrders()
          })
      } else {
        console.warn('[Orders] 未登录, 使用Mock数据')
        self.loadMockOrders()
      }
    },

    loadMockOrders: function() {
      // 最近订单（图一主页用）
      this.recentOrders = [
        { id: 1, productName: 'Pro Runner V1', totalAmount: '899.00', statusText: '待付款', statusClass: 'pending', productImage: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=100&h=100&fit=crop' },
        { id: 2, productName: 'Smart Chrono Azure', totalAmount: '2,480.00', statusText: '待付款', statusClass: 'pending', productImage: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=100&h=100&fit=crop' }
      ]

      // 待付款订单（图二）
      this.pendingOrders = [
        {
          id: 1,
          badge: 'SECKILL LIMITED',
          productName: 'Pro Runner V1 "Ignition"',
          quantity: 1,
          price: '899.00',
          totalAmount: '899.00',
          summaryDesc: '含运费和税费',
          productImage: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=200&h=200&fit=crop'
        },
        {
          id: 2,
          badge: 'HOT ITEM',
          productName: 'Smart Chrono Azure',
          quantity: 2,
          price: '1,240.00',
          totalAmount: '2,480.00',
          summaryDesc: '已应用批量折扣',
          productImage: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=200&h=200&fit=crop'
        }
      ]

      // 待发货订单（图三）
      this.shippedOrders = [
        {
          id: 3,
          orderNo: 'NO. 8829471052',
          productName: 'Pulse Velocity 无线降噪耳机 Gen 2',
          specs: '颜色：经典黑 / 热情 / 标准版',
          price: '1,299.00',
          quantity: 1,
          totalAmount: '1,299.00',
          productImage: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop'
        },
        {
          id: 4,
          orderNo: 'NO. 8829471091',
          productName: 'Kinetic Pulse 极速系列运动鞋',
          specs: '颜色：极昼蓝 / 尺码：42码',
          price: '899.00',
          quantity: 1,
          totalAmount: '899.00',
          productImage: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=200&h=200&fit=crop'
        }
      ]

      // 待收货订单（物流信息页）
      this.receivingOrders = [
        {
          id: 10,
          orderNo: '82330412847',
          productName: 'Editorial Energy 限量版运动板鞋',
          specs: '尺码: 42|颜色: 橙鸳鸯',
          price: '799.00',
          quantity: 1,
          totalAmount: '799.00',
          address: '张小野 138****9012 上海市浦东新区某某路888号A1座1502室',
          shippingMethod: '顺丰速运',
          payMethod: '微信支付',
          productImage: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=200&h=200&fit=crop'
        },
        {
          id: 11,
          orderNo: '82330523456',
          productName: 'Pulse Pro Max 智能手表 Ultra',
          specs: '版本: 钛金属 | 表带: 运动款',
          price: '2,999.00',
          quantity: 1,
          totalAmount: '2,999.00',
          address: '李明 139****8888 北京市朝阳区建国路88号SOHO现代城',
          shippingMethod: '京东快递',
          payMethod: '支付宝',
          productImage: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=200&h=200&fit=crop'
        }
      ]

      // 待评价订单（图四）
      this.reviewOrders = [
        {
          id: 5,
          orderNo: 'SK-992847551',
          productName: '至尊降噪无线蓝牙耳机',
          specs: '规格:石墨灰 / 新版版',
          price: '1,299.00',
          quantity: 1,
          totalAmount: '1,299.00',
          productImage: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop'
        },
        {
          id: 6,
          orderNo: 'SK-884721094',
          productName: '极速之影 专业运动跑鞋',
          specs: '规格:火焰 / 42码',
          price: '599.00',
          quantity: 1,
          totalAmount: '599.00',
          productImage: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=200&h=200&fit=crop'
        },
        {
          id: 7,
          orderNo: 'SK-773210455',
          productName: '智奢 智能健康运动手表',
          specs: '规格: 铂金金属 / 皮表带',
          price: '899.00',
          quantity: 1,
          totalAmount: '899.00',
          productImage: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=200&h=200&fit=crop'
        }
      ]

      // 退换货/售后订单（图五）
      this.returnOrders = [
        {
          id: 8,
          orderNo: 'AS-88294710',
          returnStatusText: '审核中',
          returnStatusClass: 'reviewing',
          returnBadge: '退货退款',
          productName: '极速动力 2.0跑鞋 - 炽热限量版',
          specs: '尺码: 42|颜色: 闪电橙',
          quantity: 1,
          returnBtnText: '查看详情',
          returnBtnClass: 'btn-detail',
          productImage: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=200&h=200&fit=crop'
        },
        {
          id: 9,
          orderNo: 'AS-88301142',
          returnStatusText: '等待回寄',
          returnStatusClass: 'waiting',
          returnBadge: '换货',
          productName: '声动脉冲 无线降噪耳机 PRO',
          specs: '款式: 天际蓝 | 配件: 全套',
          quantity: 1,
          returnProgress: '您的换货申请已通过，请 48小时内将商品寄回，逾期申请将自动失效。',
          returnBtnText: '填写查库',
          returnBtnClass: 'btn-fill-form',
          productImage: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop'
        },
        {
          id: 10,
          orderNo: 'AS-88210943',
          returnStatusText: '退款成功',
          returnStatusClass: 'success',
          returnBadge: '仅退款',
          productName: '极简脉搏 智能腕表 Lite',
          specs: '版本: 全球联保 | 表带: 黑色',
          quantity: 1,
          returnBtnText: '详情',
          returnBtnClass: 'btn-disabled',
          productImage: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=200&h=200&fit=crop'
        }
      ]
      console.log('[Orders] Mock订单数据加载完成, 共', this.pendingOrders.length + this.shippedOrders.length + this.reviewOrders.length + this.returnOrders.length, '条')
    },

    mapOrderStatus(status) {
      const statusMap = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '已完成',
        4: '已取消'
      }
      return statusMap[status] || '未知状态'
    },

    mapReturnStatus(status) {
      const statusMap = {
        0: '待审核',
        1: '审核中',
        2: '等待回寄',
        3: '处理中',
        4: '退款成功',
        5: '已拒绝'
      }
      return statusMap[status] || '未知状态'
    },

    mapReturnStatusClass(status) {
      const classMap = {
        0: 'pending',
        1: 'reviewing',
        2: 'waiting',
        3: 'processing',
        4: 'success',
        5: 'rejected'
      }
      return classMap[status] || 'pending'
    },

    startPaymentCountdown: function() {
      var self = this
      var seconds = 14 * 60 + 59
      setInterval(function() {
        if (seconds > 0) {
          seconds--
          var mins = String(Math.floor(seconds / 60)).padStart(2, '0')
          var secs = String(seconds % 60).padStart(2, '0')
          self.paymentCountdown = mins + ':' + secs
        }
      }, 1000)
    },

    goToOrderDetail(order) {
      if (order.statusClass === 'pending') {
        this.$router.push('/mobile/orders?status=pending')
      } else if (order.statusClass === 'shipped') {
        this.$router.push('/mobile/orders?status=shipping')
      } else if (order.statusClass === 'review') {
        this.$router.push('/mobile/orders?status=review')
      }
    },

    cancelOrder: function(order) {
      var self = this
      self.$confirm('确定要取消该订单吗？', '取消订单', {
        confirmButtonText: '确定取消',
        cancelButtonText: '再想想',
        type: 'warning'
      }).then(function() {
        self.$message.success('订单已取消')
      }).catch(function() {})
    },

    payNow: function(order) {
      var self = this
      self.$confirm('确认支付 ¥' + order.totalAmount + '？', '确认支付', {
        confirmButtonText: '立即支付',
        cancelButtonText: '取消',
        type: 'success'
      }).then(function() {
        self.$message.success('支付成功！')
        setTimeout(function() {
          self.$router.push('/mobile/orders?status=shipping')
        }, 1500)
      }).catch(function() {})
    },

    remindShipping(order) {
      this.$message.success('已提醒卖家尽快发货')
    },

    viewOrderDetail(order) {
      console.log('查看订单详情:', order)
      this.$message.info('订单详情功能开发中...')
    },

    writeReview: function(order) {
      var self = this
      self.$prompt('请输入您的评价内容:', '写评价', {
        confirmButtonText: '提交评价',
        cancelButtonText: '取消',
        inputPattern: /.+/,
        inputErrorMessage: '评价内容不能为空'
      }).then(function(result) {
        self.$message.success('评价提交成功！感谢您的反馈')
      }).catch(function() {})
    },

    contactService(order) {
      this.$message.info('正在连接客服...')
    },

    handleReturnAction(order) {
      if (order.returnBtnText === '填写查库') {
        this.$message.info('跳转到填写物流信息页面')
      } else {
        this.viewOrderDetail(order)
      }
    },

    viewLogistics(order) {
      this.$alert(
        `<div style="text-align: left; line-height: 1.8;">
          <p><strong>物流公司：</strong>顺丰速运</p>
          <p><strong>运单号：</strong>SF1234567890</p>
          <p><strong>当前状态：</strong>运输中</p>
          <p><strong>最新位置：</strong>上海市浦东新区分拨中心</p>
          <p style="color: #666; font-size: 12px;">预计明天 14:00 前送达</p>
        </div>`,
        '物流信息',
        { dangerouslyUseHTMLString: true, confirmButtonText: '关闭' }
      )
    },

    confirmReceive: function(order) {
      var self = this
      self.$confirm('确认已收到商品？确认后订单将变为已完成状态。', '确认收货', {
        confirmButtonText: '确认收货',
        cancelButtonText: '再等等',
        type: 'success'
      }).then(function() {
        self.$message.success('🎉 确认收货成功！')
        setTimeout(function() {
          self.$router.push('/mobile/orders?status=review')
        }, 1000)
      }).catch(function() {})
    },

    goToReturn(order) {
      this.$router.push('/mobile/orders?status=return')
    }
  }
}
</script>

<style scoped>
.mobile-orders {
  min-height: 100vh;
  background: #fafafa;
  padding-bottom: 80px;
}

/* ========== 图一：我的订单主页 ========== */
.orders-home {
  padding-top: 16px;
}

.orders-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: white;
}

.header-title {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.view-all {
  font-size: 14px;
  color: #ea580c;
  font-weight: 600;
  cursor: pointer;
}

.status-tabs {
  display: flex;
  justify-content: space-around;
  padding: 24px 12px;
  background: white;
  margin: 12px 16px;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.status-tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  position: relative;
}

.tab-icon {
  font-size: 28px;
  color: #64748b;
}

.status-tab-item span:last-of-type:not(.tab-badge) {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.tab-badge {
  position: absolute;
  top: -4px;
  right: -8px;
  background: #ef4444;
  color: white;
  font-size: 10px;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  font-weight: 700;
}

.recent-orders {
  padding: 0 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 20px 0 16px;
}

.order-preview-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background: white;
  padding: 14px;
  border-radius: 12px;
  margin-bottom: 12px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.03);
  cursor: pointer;
}

.preview-img {
  width: 70px;
  height: 70px;
  border-radius: 10px;
  object-fit: cover;
}

.preview-info {
  flex: 1;
}

.preview-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 4px;
}

.preview-price {
  font-size: 14px;
  color: #dc2626;
  font-weight: 700;
  margin: 0;
}

.preview-status {
  font-size: 11px;
  padding: 4px 10px;
  border-radius: 10px;
  font-weight: 600;
}

.preview-status.pending {
  background: #fef3c7;
  color: #92400e;
}

/* ========== 通用头部 ========== */
.orders-detail-page .orders-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-icon, .search-icon {
  font-size: 24px;
  color: #ea580c;
  cursor: pointer;
}

/* ========== 图二：待付款 ========== */
.payment-banner {
  margin: 12px 16px;
  padding: 20px;
  background: linear-gradient(135deg, #ff7a45 0%, #ff5722 100%);
  border-radius: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: white;
}

.banner-left {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.banner-label {
  font-size: 13px;
  opacity: 0.95;
}

.countdown-timer {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 32px;
  font-weight: 800;
}

.pending-tag {
  background: rgba(255, 255, 255, 0.25);
  padding: 8px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
}

/* ========== 图三：待发货 ========== */
.shipped-banner {
  margin: 12px 16px;
  padding: 20px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  color: white;
}

.banner-icon {
  font-size: 36px;
}

.banner-text {
  flex: 1;
}

.banner-text .banner-title {
  font-size: 17px;
  font-weight: 700;
  margin: 0 0 4px;
}

.banner-text .banner-desc {
  font-size: 13px;
  opacity: 0.95;
  margin: 0;
}

/* ========== 图三增强版：待收货（物流信息） ========== */
.logistics-banner {
  margin: 12px 16px;
  padding: 20px;
  background: linear-gradient(135deg, #ea580c 0%, #f97316 100%);
  border-radius: 16px;
  color: white;
}

.logistics-status {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 12px;
}

.status-label {
  background: rgba(255,255,255,0.2);
  padding: 4px 10px;
  border-radius: 12px;
  font-weight: 600;
}

.status-time {
  opacity: 0.9;
}

.logistics-title {
  font-size: 18px;
  font-weight: 800;
  margin: 8px 0;
}

.logistics-desc {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  opacity: 0.95;
  margin: 0;
}

.shipping-info-box {
  background: #fff7ed;
  border-radius: 12px;
  padding: 14px;
  margin: 12px 0;
  border: 1px solid #fed7aa;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 700;
  color: #ea580c;
  margin-bottom: 8px;
  font-size: 14px;
}

.info-content p {
  margin: 4px 0;
  font-size: 13px;
  color: #475569;
  line-height: 1.5;
}

.info-meta {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  font-size: 12px;
  color: #64748b;
}

.total-left, .total-right {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
}

.total-right {
  text-align: right;
}

.free-shipping {
  color: #22c55e;
  font-weight: 600;
}

.final-amount {
  font-size: 18px;
  font-weight: 900;
  color: #dc2626;
}

.btn-logistics {
  flex: 1;
  padding: 12px;
  background: #dbeafe;
  color: #2563eb;
  border: none;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-logistics:hover {
  background: #bfdbfe;
}

.btn-confirm-receive {
  flex: 1.5;
  padding: 12px;
  background: linear-gradient(135deg, #dc2626 0%, #ea580c 100%);
  color: white;
  border: none;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

.btn-confirm-receive:hover {
  transform: scale(1.02);
  box-shadow: 0 6px 20px rgba(220, 38, 38, 0.4);
}

.after-sale-entry {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: white;
  border-radius: 12px;
  margin-top: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid #e2e8f0;
}

.after-sale-entry:hover {
  border-color: #3b82f6;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.15);
}

.entry-text {
  flex: 1;
}

.entry-text strong {
  display: block;
  font-size: 14px;
  color: #1e293b;
  margin-bottom: 2px;
}

.entry-text span {
  font-size: 12px;
  color: #64748b;
}

/* ========== 图五：售后筛选 ========== */
.return-filter-tabs {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  overflow-x: auto;
  background: white;
}

.filter-tab {
  padding: 8px 18px;
  border-radius: 20px;
  font-size: 13px;
  color: #64748b;
  background: #f1f5f9;
  white-space: nowrap;
  cursor: pointer;
  font-weight: 500;
}

.filter-tab.active {
  background: #ea580c;
  color: white;
}

/* ========== 订单列表通用样式 ========== */
.orders-list {
  padding: 0 16px;
}

.order-card {
  background: white;
  border-radius: 16px;
  padding: 18px;
  margin-bottom: 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.order-header-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.order-number {
  font-size: 12px;
  color: #2563eb;
  font-weight: 600;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
}

.status-tag.pending { background: #fef3c7; color: #92400e; }
.status-tag.shipping-tag { background: #dbeafe; color: #1e40af; }
.status-tag.received-tag { background: #d1fae5; color: #065f46; }
.status-tag.reviewing { background: #fee2e2; color: #991b1b; }
.status-tag.waiting { background: #fef3c7; color: #92400e; }
.status-tag.success { background: #f1f5f9; color: #64748b; }

/* 商品信息区 */
.product-section {
  display: flex;
  gap: 14px;
  margin-bottom: 14px;
  position: relative;
}

.product-badge {
  position: absolute;
  top: 0;
  left: 0;
  background: #2563eb;
  color: white;
  padding: 3px 10px;
  border-radius: 8px 0 8px 0;
  font-size: 10px;
  font-weight: 700;
  z-index: 1;
}

.return-badge {
  position: absolute;
  top: 0;
  left: 0;
  background: #2563eb;
  color: white;
  padding: 3px 10px;
  border-radius: 8px 0 8px 0;
  font-size: 10px;
  font-weight: 700;
  z-index: 1;
}

.product-image {
  width: 90px;
  height: 90px;
  border-radius: 12px;
  object-fit: cover;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 6px;
  line-height: 1.3;
}

.product-specs {
  font-size: 12px;
  color: #94a3b8;
  margin: 0 0 6px;
}

.quantity-text {
  font-size: 12px;
  color: #64748b;
  margin: 0;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-text {
  font-size: 17px;
  font-weight: 700;
  color: #dc2626;
}

.qty-text {
  font-size: 13px;
  color: #64748b;
}

.product-price {
  font-size: 17px;
  font-weight: 700;
  color: #dc2626;
  margin: 0;
}

/* 订单摘要/总计 */
.order-summary-box {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding: 12px;
  background: #fafafa;
  border-radius: 10px;
  margin-bottom: 14px;
}

.summary-left {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.summary-label {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.summary-desc {
  font-size: 12px;
  color: #94a3b8;
}

.summary-right {
  text-align: right;
}

.amount-label {
  font-size: 12px;
  color: #2563eb;
  font-weight: 600;
  display: block;
}

.total-amount {
  font-size: 26px;
  font-weight: 800;
  color: #dc2626;
}

.order-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-top: 1px solid #f1f5f9;
  margin-bottom: 14px;
  font-size: 13px;
  color: #64748b;
}

.total-money {
  font-size: 18px;
  font-weight: 800;
  color: #1e293b;
}

/* 售后进度提示 */
.return-progress-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px;
  background: #fffbeb;
  border-radius: 10px;
  margin-bottom: 14px;
  font-size: 12px;
  color: #92400e;
  line-height: 1.5;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 10px;
}

.action-buttons button {
  flex: 1;
  padding: 12px;
  border-radius: 22px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.btn-cancel {
  background: white;
  color: #64748b;
  border: 1px solid #e2e8f0;
}

.btn-pay {
  background: linear-gradient(135deg, #92400e 0%, #78350f 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(146, 64, 14, 0.3);
}

.btn-remind {
  background: white;
  color: #2563eb;
  border: 2px solid #2563eb;
}

.btn-detail {
  background: linear-gradient(135deg, #92400e 0%, #78350f 100%);
  color: white;
}

.btn-view {
  background: white;
  color: #2563eb;
  border: 2px solid #2563eb;
}

.btn-review {
  background: linear-gradient(135deg, #92400e 0%, #78350f 100%);
  color: white;
}

.btn-contact {
  background: white;
  color: #64748b;
  border: 1px solid #e2e8f0;
}

.btn-fill-form {
  background: linear-gradient(135deg, #92400e 0%, #78350f 100%);
  color: white;
}

.btn-disabled {
  background: #f1f5f9;
  color: #94a3b8;
  cursor: not-allowed;
}

/* 图四底部提示 */
.bottom-tip {
  text-align: center;
  padding: 30px 20px;
}

.bottom-tip p {
  font-size: 14px;
  color: #94a3b8;
  margin: 0 0 12px;
}

.discover-link {
  font-size: 15px;
  color: #2563eb;
  font-weight: 600;
  text-decoration: none;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 72px;
  color: #cbd5e1;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: #64748b;
  margin: 0 0 8px;
}

.empty-subtext {
  font-size: 13px;
  color: #94a3b8;
  margin: 0;
}

/* 统一底部导航 */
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

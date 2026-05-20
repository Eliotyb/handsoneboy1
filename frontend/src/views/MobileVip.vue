<template>
  <div class="vip-page">
    <div class="vip-header">
      <div class="back-btn" @click="$router.back()">
        <i class="el-icon-arrow-left"></i>
      </div>
      <h2 class="title">VIP会员中心</h2>
      <div class="placeholder"></div>
    </div>

    <div class="vip-content">
      <!-- 会员卡片 -->
      <div class="vip-card">
        <div class="card-bg"></div>
        <div class="card-content">
          <div class="user-info">
            <div class="avatar">
              <img :src="userInfo.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20profile%20picture&image_size=square'" alt="头像">
              <div class="vip-badge" :class="'level-' + vipLevel">
                {{ vipLevelText }}
              </div>
            </div>
            <div class="info">
              <h3>{{ userInfo.nickname || userInfo.username || '未登录' }}</h3>
              <p class="expire-date" v-if="isVip">
                有效期至：{{ vipExpireDate }}
              </p>
              <p class="not-vip" v-else>
                开通VIP，享受专属特权
              </p>
            </div>
          </div>

          <!-- 进度条 -->
          <div class="progress-section" v-if="!isVip">
            <div class="progress-label">
              <span>再消费 <strong>¥{{ needToUpgrade }}</strong> 升级VIP</span>
              <span>{{ currentPoints }}/{{ needPoints }} 积分</span>
            </div>
            <el-progress :percentage="progressPercent" :color="'#FFD700'" :stroke-width="8" />
          </div>

          <!-- VIP权益 -->
          <div class="privileges">
            <h4>VIP专享权益</h4>
            <div class="privilege-grid">
              <div class="privilege-item" v-for="(item, index) in privileges" :key="index">
                <div class="icon">{{ item.icon }}</div>
                <span>{{ item.name }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 会员套餐 -->
      <div class="packages" v-if="!isVip">
        <h3>选择会员套餐</h3>
        <div class="package-list">
          <div
            class="package-item"
            :class="{ active: selectedPackage === pkg.id }"
            v-for="pkg in packages"
            :key="pkg.id"
            @click="selectedPackage = pkg.id"
          >
            <div class="package-header">
              <h4>{{ pkg.name }}</h4>
              <span class="tag" v-if="pkg.tag">{{ pkg.tag }}</span>
            </div>
            <div class="price">
              <span class="currency">¥</span>
              <span class="amount">{{ pkg.price }}</span>
              <span class="unit">/{{ pkg.unit }}</span>
            </div>
            <ul class="benefits">
              <li v-for="(benefit, idx) in pkg.benefits" :key="idx">
                <i class="el-icon-check"></i>
                {{ benefit }}
              </li>
            </ul>
          </div>
        </div>

        <button class="upgrade-btn" @click="handleUpgrade">
          立即开通
        </button>
      </div>

      <!-- 已是VIP -->
      <div class="vip-status" v-else>
        <div class="status-card">
          <i class="el-icon-medal"></i>
          <h3>您已是尊贵VIP会员</h3>
          <p>感谢您对脉动商城的支持！</p>
          <div class="stats">
            <div class="stat-item">
              <strong>{{ vipStats.totalSaved }}</strong>
              <span>累计节省(元)</span>
            </div>
            <div class="stat-item">
              <strong>{{ vipStats.totalOrders }}</strong>
              <span>VIP订单数</span>
            </div>
            <div class="stat-item">
              <strong>{{ vipStats.couponsReceived }}</strong>
              <span>领取优惠券</span>
            </div>
          </div>
          <button class="renew-btn" @click="handleRenew">
            续费会员
          </button>
        </div>
      </div>

      <!-- 专属优惠 -->
      <div class="exclusive-deals">
        <h3>
          <i class="el-icon-gift"></i>
          VIP专享优惠
        </h3>
        <div class="deal-list">
          <div class="deal-item" v-for="(deal, index) in exclusiveDeals" :key="index">
            <div class="deal-info">
              <h4>{{ deal.title }}</h4>
              <p>{{ deal.description }}</p>
              <div class="deal-meta">
                <span class="discount">{{ deal.discount }}折</span>
                <span class="expiry">剩余{{ deal.daysLeft }}天</span>
              </div>
            </div>
            <button class="get-btn" @click="handleGetDeal(deal)">
              领取
            </button>
          </div>
        </div>
      </div>

      <!-- 积分任务 -->
      <div class="points-tasks">
        <h3>
          <i class="el-icon-star-on"></i>
          积分任务
        </h3>
        <div class="task-list">
          <div class="task-item" v-for="(task, index) in tasks" :key="index">
            <div class="task-info">
              <h4>{{ task.name }}</h4>
              <p>+{{ task.points }}积分</p>
            </div>
            <button
              class="task-btn"
              :class="{ completed: task.completed }"
              :disabled="task.completed"
              @click="handleCompleteTask(task)"
            >
              {{ task.completed ? '已完成' : '去完成' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 常见问题 -->
      <div class="faq">
        <h3>常见问题</h3>
        <el-collapse v-model="activeFaq">
          <el-collapse-item title="VIP会员有哪些权益？" name="1">
            <p>VIP会员可享受专属折扣、免运费、优先客服、生日礼包等多项特权，具体权益请查看上方"VIP专享权益"。</p>
          </el-collapse-item>
          <el-collapse-item title="如何升级VIP会员？" name="2">
            <p>累计消费满指定金额或直接购买会员套餐即可成为VIP会员。不同等级享受不同权益。</p>
          </el-collapse-item>
          <el-collapse-item title="VIP会员可以退款吗？" name="3">
            <p>购买后7天内未使用任何会员权益，可申请全额退款。详情请咨询在线客服。</p>
          </el-collapse-item>
          <el-collapse-item title="积分如何获取和使用？" name="3">
            <p>通过签到、购物、完成任务等方式获取积分，积分可用于兑换商品或抵扣现金。</p>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>

    <!-- AI助手 -->
    <div class="ai-assistant-fab" @click="showAiAssistant = true">
      <i class="el-icon-magic-stick"></i>
    </div>

    <el-drawer
      title="AI智能助手"
      v-model="showAiAssistant"
      direction="btt"
      size="70%"
      :with-header="true"
    >
      <div class="ai-chat-container">
        <div class="chat-messages" ref="chatMessages">
          <div
            class="message"
            :class="{ 'user-msg': msg.role === 'user' }"
            v-for="(msg, idx) in chatMessages"
            :key="idx"
          >
            <div class="msg-avatar">
              <i :class="msg.role === 'user' ? 'el-icon-user-solid' : 'el-icon-magic-stick'"></i>
            </div>
            <div class="msg-content">{{ msg.content }}</div>
          </div>
        </div>
        <div class="chat-input">
          <input
            v-model="userInput"
            placeholder="输入您的问题..."
            @keyup.enter="sendMessage"
          />
          <button @click="sendMessage">
            <i class="el-icon-s-promotion"></i>
          </button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import axios from '../api'
import { ElMessage } from 'element-plus'

export default {
  name: 'MobileVip',
  data() {
    return {
      userInfo: {},
      isVip: false,
      vipLevel: 0,
      vipExpireDate: '',
      currentPoints: 1280,
      needPoints: 2000,
      selectedPackage: 1,
      showAiAssistant: false,
      userInput: '',
      chatMessages: [
        { role: 'assistant', content: '您好！我是AI助手，可以帮您解答关于VIP会员的任何问题。' }
      ],
      activeFaq: ['1'],
      privileges: [
        { icon: '🎁', name: '专属折扣' },
        { icon: '🚚', name: '免运费' },
        { icon: '⭐', name: '双倍积分' },
        { icon: '🎂', name: '生日礼包' },
        { icon: '💎', name: '优先客服' },
        { icon: '🎫', name: '专属活动' }
      ],
      packages: [
        {
          id: 1,
          name: '月度VIP',
          price: 19.9,
          unit: '月',
          tag: '人气推荐',
          benefits: ['全场95折', '免运费', '双倍积分', '专属客服']
        },
        {
          id: 2,
          name: '季度VIP',
          price: 49.9,
          unit: '季',
          tag: '超值之选',
          benefits: ['全场9折', '免运费', '3倍积分', '每月优惠券', '优先发货']
        },
        {
          id: 3,
          name: '年度VIP',
          price: 168,
          unit: '年',
          tag: '最划算',
          benefits: ['全场85折', '免运费', '5倍积分', '专属大额券', '生日礼包', '一对一客服']
        }
      ],
      vipStats: {
        totalSaved: 1268,
        totalOrders: 56,
        couponsReceived: 23
      },
      exclusiveDeals: [
        {
          id: 1,
          title: '数码产品专享券',
          description: '满500减50，限VIP使用',
          discount: 9,
          daysLeft: 7
        },
        {
          id: 2,
          title: '美妆护肤8折券',
          description: '全场美妆类目可用',
          discount: 8,
          daysLeft: 3
        },
        {
          id: 3,
          title: '新人专享礼包',
          description: '含3张优惠券+500积分',
          discount: 0,
          daysLeft: 15
        }
      ],
      tasks: [
        { id: 1, name: '每日签到', points: 10, completed: false },
        { id: 2, name: '完成一笔订单', points: 100, completed: false },
        { id: 3, name: '邀请好友注册', points: 200, completed: true },
        { id: 4, name: '发布商品评价', points: 30, completed: false },
        { id: 5, name: '完善个人信息', points: 50, completed: true }
      ]
    }
  },
  computed: {
    vipLevelText() {
      const levels = ['普通用户', '银卡会员', '金卡会员', '钻石会员']
      return levels[this.vipLevel] || '普通用户'
    },
    needToUpgrade() {
      return Math.max(0, this.needPoints - this.currentPoints)
    },
    progressPercent() {
      return Math.min(100, (this.currentPoints / this.needPoints) * 100)
    }
  },
  mounted() {
    this.loadUserInfo()
  },
  methods: {
    async loadUserInfo() {
      try {
        const userId = localStorage.getItem('userId') || 2
        const res = await axios.get(`/api/users/info?userId=${userId}`)
        if (res.data && res.data.code === 200) {
          this.userInfo = res.data.data || {}
          this.checkVipStatus()
        } else {
          this.loadMockUserInfo()
        }
      } catch (e) {
        console.warn('加载用户信息失败，使用Mock数据')
        this.loadMockUserInfo()
      }
    },

    loadMockUserInfo() {
      this.userInfo = {
        id: 2,
        username: 'user1',
        nickname: '脉动达人',
        avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=young%20asian%20man%20smiling%20portrait%20photo&image_size=square',
        phone: '138****8001'
      }

      const storedInfo = localStorage.getItem('userInfo')
      if (storedInfo) {
        try {
          const parsed = JSON.parse(storedInfo)
          this.userInfo = { ...this.userInfo, ...parsed }
        } catch (e) {}
      }

      this.isVip = localStorage.getItem('isVip') === 'true'
      this.vipLevel = parseInt(localStorage.getItem('vipLevel') || '0')
      const expireDate = localStorage.getItem('vipExpireDate')
      if (expireDate) {
        this.vipExpireDate = expireDate
      } else {
        const future = new Date()
        future.setFullYear(future.getFullYear() + 1)
        this.vipExpireDate = future.toLocaleDateString('zh-CN')
      }
    },

    checkVipStatus() {
      if (this.userInfo.vipLevel && this.userInfo.vipLevel > 0) {
        this.isVip = true
        this.vipLevel = this.userInfo.vipLevel
      }
    },

    handleUpgrade() {
      if (!this.selectedPackage) {
        ElMessage.warning('请选择一个会员套餐')
        return
      }

      const pkg = this.packages.find(p => p.id === this.selectedPackage)

      this.$confirm(
        `确认开通${pkg.name}？<br/>价格：¥${pkg.price}/${pkg.unit}`,
        '确认开通',
        {
          confirmButtonText: '立即支付',
          cancelButtonText: '再想想',
          type: 'success',
          dangerouslyUseHTMLString: true
        }
      ).then(() => {
        ElMessage.success('🎉 恭喜！成功开通VIP会员！')

        this.isVip = true
        this.vipLevel = 1

        const expire = new Date()
        if (pkg.unit === '月') expire.setMonth(expire.getMonth() + 1)
        else if (pkg.unit === '季') expire.setMonth(expire.getMonth() + 3)
        else if (pkg.unit === '年') expire.setFullYear(expire.getFullYear() + 1)

        this.vipExpireDate = expire.toLocaleDateString('zh-CN')

        localStorage.setItem('isVip', 'true')
        localStorage.setItem('vipLevel', '1')
        localStorage.setItem('vipExpireDate', this.vipExpireDate)

        this.$nextTick(() => {
          this.$forceUpdate()
        })
      }).catch(() => {})
    },

    handleRenew() {
      this.$confirm('是否续费VIP会员？', '续费提示', {
        confirmButtonText: '立即续费',
        cancelButtonText: '暂不需要',
        type: 'info'
      }).then(() => {
        ElMessage.success('已跳转到支付页面...')
      })
    },

    handleGetDeal(deal) {
      ElMessage.success(`🎁 成功领取「${deal.title}」！`)
    },

    handleCompleteTask(task) {
      if (task.id === 1) {
        ElMessage.success('✅ 签到成功！+10积分')
        this.currentPoints += 10
        task.completed = true
      } else {
        ElMessage.info(`正在跳转完成「${task.name}」...`)
      }
    },

    sendMessage() {
      if (!this.userInput.trim()) return

      this.chatMessages.push({ role: 'user', content: this.userInput })
      const question = this.userInput
      this.userInput = ''

      setTimeout(() => {
        let reply = ''
        if (question.includes('权益') || question.includes('特权')) {
          reply = 'VIP会员享有6大权益：专属折扣（85-95折）、免运费、多倍积分、生日礼包、优先客服和专属活动。不同等级享受不同力度的优惠！'
        } else if (question.includes('价格') || question.includes('多少钱')) {
          reply = '我们提供3种套餐：月度VIP ¥19.9/月、季度VIP ¥49.9/季（最热门）、年度VIP ¥168/年（最划算）。年度套餐平均每天不到5毛钱！'
        } else if (question.includes('积分')) {
          reply = `您当前有${this.currentPoints}积分，距离升级VIP还需${this.needToUpgrade}积分。可通过签到(+10)、购物(1元=1积分)、邀请好友(+200)等方式获取！`
        } else if (question.includes('退款')) {
          reply = '购买后7天内未使用任何会员权益，可申请全额退款。如需退款请联系客服：400-123-4567'
        } else {
          reply = '感谢您的咨询！关于VIP会员的问题，您可以询问权益、价格、积分、退款等关键词，我会为您详细解答。也可以拨打客服热线：400-123-4567'
        }

        this.chatMessages.push({ role: 'assistant', content: reply })
        this.$nextTick(() => {
          if (this.$refs.chatMessages) {
            this.$refs.chatMessages.scrollTop = this.$refs.chatMessages.scrollHeight
          }
        })
      }, 500)
    }
  }
}
</script>

<style scoped>
.vip-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding-bottom: 80px;
}

.vip-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
}

.back-btn,
.placeholder {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  cursor: pointer;
}

.title {
  color: white;
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.vip-content {
  padding: 20px;
}

/* VIP卡片 */
.vip-card {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  margin-bottom: 24px;
}

.card-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  opacity: 0.9;
}

.card-content {
  position: relative;
  padding: 24px;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.avatar {
  position: relative;
  width: 70px;
  height: 70px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid white;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.vip-badge {
  position: absolute;
  bottom: -5px;
  left: 50%;
  transform: translateX(-50%);
  padding: 2px 12px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: bold;
  color: white;
  white-space: nowrap;
}

.level-0 { background: #999; }
.level-1 { background: linear-gradient(135deg, #C0C0C0, #E8E8E8); color: #333; }
.level-2 { background: linear-gradient(135deg, #FFD700, #FFA500); }
.level-3 { background: linear-gradient(135deg, #B9F2FF, #00B4DB); }

.info h3 {
  margin: 0 0 6px 0;
  font-size: 18px;
  color: #333;
}

.expire-date {
  margin: 0;
  font-size: 13px;
  color: #666;
}

.not-vip {
  margin: 0;
  font-size: 13px;
  color: #FF6B6B;
  font-weight: 500;
}

.progress-section {
  background: rgba(255, 255, 255, 0.9);
  padding: 14px;
  border-radius: 12px;
  margin-bottom: 18px;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 8px;
  color: #555;
}

.privileges {
  background: rgba(255, 255, 255, 0.95);
  padding: 16px;
  border-radius: 12px;
}

.privileges h4 {
  margin: 0 0 14px 0;
  font-size: 15px;
  color: #333;
}

.privilege-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.privilege-item {
  text-align: center;
  padding: 10px;
}

.privilege-item .icon {
  font-size: 28px;
  margin-bottom: 6px;
}

.privilege-item span {
  font-size: 12px;
  color: #666;
  display: block;
}

/* 套餐 */
.packages {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.packages h3 {
  margin: 0 0 16px 0;
  font-size: 17px;
  color: #333;
}

.package-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.package-item {
  border: 2px solid #eee;
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.package-item.active {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05), rgba(118, 75, 162, 0.05));
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.package-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.package-header h4 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.tag {
  background: linear-gradient(135deg, #FF6B6B, #FF8E53);
  color: white;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.price {
  margin: 10px 0;
  display: flex;
  align-items: baseline;
}

.currency {
  font-size: 18px;
  color: #FF6B6B;
  font-weight: bold;
}

.amount {
  font-size: 36px;
  color: #FF6B6B;
  font-weight: bold;
  margin: 0 4px;
}

.unit {
  font-size: 14px;
  color: #999;
}

.benefits {
  list-style: none;
  padding: 0;
  margin: 12px 0 0 0;
}

.benefits li {
  padding: 4px 0;
  font-size: 13px;
  color: #666;
}

.benefits li i {
  color: #67C23A;
  margin-right: 6px;
}

.upgrade-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  border-radius: 25px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
}

.upgrade-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

/* VIP状态 */
.vip-status .status-card {
  background: linear-gradient(135deg, #FFF9E6, #FFE6CC);
  border-radius: 16px;
  padding: 30px 24px;
  text-align: center;
  box-shadow: 0 4px 16px rgba(255, 165, 0, 0.2);
}

.status-card i {
  font-size: 48px;
  color: #FFD700;
  margin-bottom: 12px;
}

.status-card h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
}

.status-card p {
  margin: 0 0 20px 0;
  color: #666;
  font-size: 14px;
}

.stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
  padding: 16px 0;
  border-top: 1px solid rgba(0,0,0,0.05);
  border-bottom: 1px solid rgba(0,0,0,0.05);
}

.stat-item {
  text-align: center;
}

.stat-item strong {
  display: block;
  font-size: 22px;
  color: #FF6B6B;
  margin-bottom: 4px;
}

.stat-item span {
  font-size: 12px;
  color: #999;
}

.renew-btn {
  width: 80%;
  padding: 12px;
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: #333;
  border: none;
  border-radius: 22px;
  font-size: 15px;
  font-weight: bold;
  cursor: pointer;
}

/* 专属优惠 */
.exclusive-deals {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.exclusive-deals h3,
.points-tasks h3,
.faq h3 {
  margin: 0 0 16px 0;
  font-size: 17px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.exclusive-deals h3 i { color: #FF6B6B; }
.points-tasks h3 i { color: #FFD700; }

.deal-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.deal-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px;
  background: linear-gradient(135deg, #FFF5F5, #FFF);
  border-radius: 12px;
  border-left: 4px solid #FF6B6B;
}

.deal-info h4 {
  margin: 0 0 4px 0;
  font-size: 15px;
  color: #333;
}

.deal-info p {
  margin: 0 0 8px 0;
  font-size: 12px;
  color: #999;
}

.deal-meta {
  display: flex;
  gap: 12px;
  align-items: center;
}

.discount {
  background: #FF6B6B;
  color: white;
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: bold;
}

.expiry {
  font-size: 11px;
  color: #FFA500;
}

.get-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #FF6B6B, #FF8E53);
  color: white;
  border: none;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
}

/* 积分任务 */
.points-tasks {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #FAFAFA;
  border-radius: 10px;
}

.task-info h4 {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #333;
}

.task-info p {
  margin: 0;
  font-size: 12px;
  color: #FFD700;
  font-weight: 500;
}

.task-btn {
  padding: 6px 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  border-radius: 14px;
  font-size: 12px;
  cursor: pointer;
}

.task-btn.completed {
  background: #ccc;
  cursor: not-allowed;
}

/* FAQ */
.faq {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.faq p {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

/* AI助手 */
.ai-assistant-fab {
  position: fixed;
  bottom: 100px;
  right: 20px;
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
  z-index: 999;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.message {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.message.user-msg {
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.msg-content {
  max-width: 75%;
  padding: 12px 16px;
  border-radius: 16px;
  background: #F5F5F5;
  font-size: 14px;
  line-height: 1.5;
  color: #333;
}

.user-msg .msg-content {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
}

.chat-input {
  display: flex;
  padding: 12px;
  border-top: 1px solid #eee;
  gap: 8px;
}

.chat-input input {
  flex: 1;
  padding: 10px 16px;
  border: 1px solid #ddd;
  border-radius: 20px;
  outline: none;
  font-size: 14px;
}

.chat-input button {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  border: none;
  cursor: pointer;
}
</style>

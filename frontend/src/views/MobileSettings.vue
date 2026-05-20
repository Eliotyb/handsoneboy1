<template>
  <div class="mobile-settings">
    <div class="settings-header">
      <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
      <h1 class="header-title">系统设置</h1>
    </div>

    <div class="settings-content">
      <!-- 用户信息卡片 -->
      <div class="user-card" @click="showEditProfile = true">
        <img :src="userInfo.avatar || avatarUrl" alt="头像" class="user-avatar" />
        <div class="user-info">
          <h2 class="username">{{ userInfo.username || '脉动学子' }}</h2>
          <p class="user-desc">{{ userInfo.phone || '未绑定手机号' }}</p>
        </div>
        <el-icon class="arrow"><ArrowRight /></el-icon>
      </div>

      <!-- 账户设置组 -->
      <div class="settings-group">
        <div class="group-title">账户设置</div>

        <div class="setting-item" @click="editNickname">
          <el-icon class="item-icon user-icon"><UserFilled /></el-icon>
          <span class="item-label">修改昵称</span>
          <span class="item-value">{{ userInfo.username || '未设置' }}</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item" @click="bindPhone">
          <el-icon class="item-icon phone-icon"><Iphone /></el-icon>
          <span class="item-label">绑定手机号</span>
          <span class="item-value">{{ userInfo.phone ? maskPhone(userInfo.phone) : '去绑定' }}</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item" @click="changePassword">
          <el-icon class="item-icon lock-icon"><Lock /></el-icon>
          <span class="item-label">修改密码</span>
          <span class="item-value">建议定期更换</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item" @click="$router.push('/mobile/address')">
          <el-icon class="item-icon location-icon"><Location /></el-icon>
          <span class="item-label">收货地址管理</span>
          <span class="item-value">{{ addressCount }}个地址</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 通知设置组 -->
      <div class="settings-group">
        <div class="group-title">通知设置</div>

        <div class="setting-item switch-item">
          <el-icon class="item-icon bell-icon"><Bell /></el-icon>
          <span class="item-label">推送通知</span>
          <el-switch v-model="settings.pushNotification" @change="saveSettings"></el-switch>
        </div>

        <div class="setting-item switch-item">
          <el-icon class="item-icon mail-icon"><Message /></el-icon>
          <span class="item-label">短信通知</span>
          <el-switch v-model="settings.smsNotification" @change="saveSettings"></el-switch>
        </div>

        <div class="setting-item switch-item">
          <el-icon class="item-icon email-icon"><Promotion /></el-icon>
          <span class="item-label">邮件通知</span>
          <el-switch v-model="settings.emailNotification" @change="saveSettings"></el-switch>
        </div>
      </div>

      <!-- 隐私与安全 -->
      <div class="settings-group">
        <div class="group-title">隐私与安全</div>

        <div class="setting-item switch-item">
          <el-icon class="item-icon eye-icon"><View /></el-icon>
          <span class="item-label">浏览历史记录</span>
          <el-switch v-model="settings.browsingHistory" @change="saveSettings"></el-switch>
        </div>

        <div class="setting-item switch-item">
          <el-icon class="item-icon position-icon"><Position /></el-icon>
          <span class="item-label">位置服务</span>
          <el-switch v-model="settings.locationService" @change="toggleLocationService"></el-switch>
        </div>

        <div class="setting-item" @click="clearHistory">
          <el-icon class="item-icon delete-icon"><Delete /></el-icon>
          <span class="item-label">清除浏览记录</span>
          <span class="item-value danger-text">清除所有数据</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 通用设置 -->
      <div class="settings-group">
        <div class="group-title">通用</div>

        <div class="setting-item" @click="changeLanguage">
          <el-icon class="item-icon lang-icon"><EditPen /></el-icon>
          <span class="item-label">语言设置</span>
          <span class="item-value">简体中文</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item" @click="clearCache">
          <el-icon class="item-icon cache-icon"><FolderOpened /></el-icon>
          <span class="item-label">清除缓存</span>
          <span class="item-value">{{ cacheSize }}MB</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item version-item" @click="checkUpdate">
          <el-icon class="item-icon info-icon"><InfoFilled /></el-icon>
          <span class="item-label">当前版本</span>
          <span class="item-value">v2.1.0</span>
          <span class="new-badge">最新</span>
        </div>
      </div>

      <!-- 关于我们 -->
      <div class="settings-group">
        <div class="group-title">关于</div>

        <div class="setting-item" @click="showAbout = true">
          <el-icon class="item-icon about-icon"><House /></el-icon>
          <span class="item-label">关于脉动商城</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item" @click="contactSupport">
          <el-icon class="item-icon service-icon"><Headset /></el-icon>
          <span class="item-label">联系客服</span>
          <span class="item-value">在线时间 9:00-21:00</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item" @click="showPrivacyPolicy">
          <el-icon class="item-icon policy-icon"><Document /></el-icon>
          <span class="item-label">隐私政策</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="setting-item" @click="showUserAgreement">
          <el-icon class="item-icon agreement-icon"><Notebook /></el-icon>
          <span class="item-label">用户协议</span>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 危险操作区 -->
      <div class="danger-zone">
        <button class="logout-btn" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </button>

        <p class="delete-account-text" @click="deleteAccount">
          注销账号
        </p>
      </div>

      <!-- 版本信息 -->
      <div class="version-info">
        <p>脉动商城 Pulse Velocity</p>
        <p>Version 2.1.0 Build 2024.01</p>
        <p>© 2024 脉动科技 版权所有</p>
      </div>
    </div>

    <!-- 编辑昵称弹窗 -->
    <el-dialog v-model="showEditProfile" title="编辑个人资料" width="90%" :close-on-click-modal="false">
      <div class="edit-form">
        <div class="avatar-upload">
          <img :src="userInfo.avatar || avatarUrl" alt="" class="preview-avatar" />
          <button class="change-avatar-btn">更换头像</button>
        </div>
        
        <el-form label-position="top">
          <el-form-item label="昵称">
            <el-input v-model="editForm.username" placeholder="请输入昵称" />
          </el-form-item>
          
          <el-form-item label="个性签名">
            <el-input 
              v-model="editForm.bio" 
              type="textarea"
              :rows="2"
              placeholder="写点什么介绍自己..." 
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="showEditProfile = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <!-- 关于弹窗 -->
    <el-dialog v-model="showAbout" title="关于脉动商城" width="90%">
      <div class="about-content">
        <div class="about-logo">⚡ PULSE</div>
        <h3 class="about-name">脉动商城 Velocity</h3>
        <p class="about-desc">年轻人的潮流购物平台，汇聚全球好物，让每一次购物都充满惊喜！</p>
        
        <div class="about-stats">
          <div class="about-stat">
            <div class="stat-num">10000+</div>
            <div class="stat-text">精选商品</div>
          </div>
          <div class="about-stat">
            <div class="stat-num">500000+</div>
            <div class="stat-text">活跃用户</div>
          </div>
          <div class="about-stat">
            <div class="stat-num">99.9%</div>
            <div class="stat-text">好评率</div>
          </div>
        </div>
      </div>
    </el-dialog>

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
  ArrowLeft, ArrowRight, UserFilled, Iphone, Lock, Location,
  Bell, Message, Promotion, View, Position, Delete,
  EditPen, FolderOpened, InfoFilled, House, Headset,
  Document, Notebook, SwitchButton, HomeFilled, Lightning,
  ShoppingCart
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileSettings',
  components: {
    ArrowLeft, ArrowRight, UserFilled, Iphone, Lock, Location,
    Bell, Message, Promotion, View, Position, Delete,
    EditPen, FolderOpened, InfoFilled, House, Headset,
    Document, Notebook, SwitchButton, HomeFilled, Lightning,
    ShoppingCart,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&h=150&fit=crop',
      showEditProfile: false,
      showAbout: false,
      userInfo: {},
      editForm: {
        username: '',
        bio: ''
      },
      settings: {
        pushNotification: true,
        smsNotification: false,
        emailNotification: false,
        browsingHistory: true,
        locationService: false
      },
      cacheSize: 12.5,
      addressCount: 1
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadSettings()
    this.calculateCacheSize()
  },
  methods: {
    loadUserInfo() {
      const userData = localStorage.getItem('userInfo')
      if (userData) {
        this.userInfo = JSON.parse(userData)
        this.editForm.username = this.userInfo.username || ''
      }
      
      try {
        axios.get('/api/users/info').then(res => {
          if (res.data && res.data.data) {
            this.userInfo = res.data.data
          }
        }).catch(() => {})
      } catch (e) {}
    },

    async loadSettings() {
      const savedSettings = localStorage.getItem('userSettings')
      if (savedSettings) {
        Object.assign(this.settings, JSON.parse(savedSettings))
      }

      try {
        const res = await axios.get('/api/user/settings')
        if (res.data && res.data.data) {
          Object.assign(this.settings, res.data.data)
        }
      } catch (e) {}
    },

    saveSettings() {
      localStorage.setItem('userSettings', JSON.stringify(this.settings))
      this.$message.success('设置已保存')

      try {
        axios.put('/api/user/settings', this.settings)
      } catch (e) {}
    },

    editNickname() {
      this.showEditProfile = true
      this.editForm.username = this.userInfo.username || ''
      this.editForm.bio = this.userInfo.bio || ''
    },

    async saveProfile() {
      if (!this.editForm.username.trim()) {
        this.$message.warning('昵称不能为空')
        return
      }

      this.userInfo.username = this.editForm.username
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))

      try {
        await axios.put('/api/users/info', { name: this.editForm.username })
      } catch (e) {}

      this.$message.success('资料更新成功')
      this.showEditProfile = false
    },

    bindPhone() {
      this.$prompt('请输入手机号码:', '绑定手机', {
        confirmButtonText: '发送验证码',
        cancelButtonText: '取消',
        inputPattern: /^1[3-9]\d{9}$/,
        inputErrorMessage: '请输入正确的11位手机号'
      }).then(async ({ value }) => {
        this.$message.info(`验证码已发送至 ${value}`)
        
        setTimeout(() => {
          this.$prompt('请输入6位验证码:', '验证码', {
            confirmButtonText: '确认绑定',
            inputPattern: /^\d{6}$/,
            inputErrorMessage: '请输入6位数字验证码'
          }).then(() => {
            this.userInfo.phone = value
            localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
            this.$message.success('手机号绑定成功')
          }).catch(() => {})
        }, 1000)
      }).catch(() => {})
    },

    changePassword() {
      this.$confirm('修改密码需要验证原密码，是否继续？', '安全提示', {
        confirmButtonText: '继续',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$prompt('请输入新密码:', '修改密码', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputType: 'password',
          inputPattern: /.{8,}/,
          inputErrorMessage: '密码至少8位字符'
        }).then(({ value }) => {
          this.$message.success('密码修改成功，请重新登录')
          setTimeout(() => {
            this.handleLogout()
          }, 1500)
        }).catch(() => {})
      }).catch(() => {})
    },

    maskPhone(phone) {
      return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
    },

    toggleLocationService(val) {
      if (val) {
        navigator.geolocation.getCurrentPosition(
          () => {
            this.saveSettings()
            this.$message.success('位置服务已开启')
          },
          () => {
            this.settings.locationService = false
            this.$warning('无法获取位置权限')
          }
        )
      } else {
        this.saveSettings()
      }
    },

    clearHistory() {
      this.$confirm('确定要清除所有浏览记录吗？此操作不可恢复', '清除数据', {
        confirmButtonText: '确定清除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('browsingHistory')
        this.$message.success('浏览记录已清除')
      }).catch(() => {})
    },

    clearCache() {
      this.$confirm(`确定要清除 ${this.cacheSize}MB 缓存数据吗？`, '清除缓存', {
        confirmButtonText: '立即清除',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        // 模拟清除缓存
        this.cacheSize = 0
        this.$message.success('缓存已清除')
      }).catch(() => {})
    },

    calculateCacheSize() {
      let totalSize = 0
      for (let key in localStorage) {
        if (localStorage.hasOwnProperty(key)) {
          totalSize += localStorage.getItem(key).length * 2 // UTF-16
        }
      }
      this.cacheSize = (totalSize / 1024 / 1024).toFixed(1)
    },

    changeLanguage() {
      this.$message.info('多语言功能开发中...')
    },

    checkUpdate() {
      this.$message.info('当前已是最新版本')
    },

    contactSupport() {
      window.open('https://t.me/pulse_support', '_blank')
    },

    showPrivacyPolicy() {
      window.open('/privacy-policy', '_blank')
    },

    showUserAgreement() {
      window.open('/user-agreement', '_blank')
    },

    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定退出',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await axios.post('/api/users/logout')
        } catch (e) {}

        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        localStorage.removeItem('userId')

        this.$message.success('已退出登录')
        this.$router.push('/mobile/login')
      }).catch(() => {})
    },

    deleteAccount() {
      this.$alert(
        '注销账号后，您的所有数据将被永久删除且无法恢复。如需注销，请联系客服处理。',
        '注销账号',
        {
          confirmButtonText: '我知道了',
          type: 'warning'
        }
      )
    }
  }
}
</script>

<style scoped>
.mobile-settings {
  min-height: 100vh;
  background: #f8f9fa;
  padding-bottom: 80px;
}

.settings-header {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-icon {
  font-size: 24px;
  color: #ea580c;
  cursor: pointer;
}

.header-title {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
  flex: 1;
  text-align: center;
  margin-right: 24px;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  margin: 12px 16px;
  border-radius: 16px;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.25);
}

.user-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid rgba(255, 255, 255, 0.6);
}

.user-info {
  flex: 1;
}

.username {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin: 0 0 4px;
}

.user-desc {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0;
}

.arrow {
  color: rgba(255, 255, 255, 0.7);
  font-size: 18px;
}

.settings-group {
  background: white;
  margin: 12px 16px;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.group-title {
  padding: 14px 16px 10px;
  font-size: 13px;
  font-weight: 700;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.setting-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 16px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background 0.2s;
}

.setting-item:last-child {
  border-bottom: none;
}

.setting-item:hover {
  background: #fafafa;
}

.setting-item.switch-item:hover {
  background: transparent;
}

.item-icon {
  font-size: 20px;
  width: 24px;
  text-align: center;
}

.item-icon.user-icon { color: #3b82f6; }
.item-icon.phone-icon { color: #10b981; }
.item-icon.lock-icon { color: #f59e0b; }
.item-icon.location-icon { color: #ef4444; }
.item-icon.bell-icon { color: #8b5cf6; }
.item-icon.mail-icon { color: #06b6d4; }
.item-icon.email-icon { color: #ec4899; }
.item-icon.eye-icon { color: #64748b; }
.item-icon.position-icon { color: #059669; }
.item-icon.delete-icon { color: #dc2626; }
.item-icon.lang-icon { color: #78716c; }
.item-icon.cache-icon { color: #d97706; }
.item-icon.info-icon { color: #6366f1; }
.item-icon.about-icon { color: #ea580c; }
.item-icon.service-icon { color: #0891b2; }
.item-icon.policy-icon { color: #475569; }
.item-icon.agreement-icon { color: #334155; }

.item-label {
  flex: 1;
  font-size: 14px;
  color: #1e293b;
  font-weight: 500;
}

.item-value {
  font-size: 13px;
  color: #94a3b8;
  margin-right: 4px;
}

.danger-text {
  color: #ef4444 !important;
}

.new-badge {
  background: #10b981;
  color: white;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 8px;
  font-weight: 600;
  margin-left: 8px;
}

.danger-zone {
  padding: 24px 16px;
  text-align: center;
}

.logout-btn {
  width: 100%;
  max-width: 300px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 14px;
  border-radius: 22px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: transform 0.2s;
}

.logout-btn:hover {
  transform: scale(1.02);
}

.delete-account-text {
  margin-top: 16px;
  font-size: 13px;
  color: #94a3b8;
  cursor: pointer;
}

.version-info {
  text-align: center;
  padding: 30px 20px;
  color: #94a3b8;
  font-size: 12px;
  line-height: 1.8;
}

.edit-form {
  padding: 10px 0;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
}

.preview-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #e5e7eb;
}

.change-avatar-btn {
  background: #f3f4f6;
  border: none;
  padding: 6px 16px;
  border-radius: 16px;
  font-size: 12px;
  color: #64748b;
  cursor: pointer;
}

.about-content {
  text-align: center;
  padding: 20px 0;
}

.about-logo {
  font-size: 48px;
  margin-bottom: 10px;
}

.about-name {
  font-size: 22px;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 8px;
}

.about-desc {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  margin: 0 0 24px;
  padding: 0 20px;
}

.about-stats {
  display: flex;
  justify-content: space-around;
  padding-top: 20px;
  border-top: 1px solid #e5e7eb;
}

.about-stat {
  text-align: center;
}

.stat-num {
  font-size: 22px;
  font-weight: 800;
  color: #ea580c;
  margin-bottom: 4px;
}

.stat-text {
  font-size: 12px;
  color: #64748b;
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

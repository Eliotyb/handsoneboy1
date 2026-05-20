<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="brand">
          <el-icon class="brand-icon"><Odometer /></el-icon>
          <div class="brand-text">
            <div class="brand-name">脉动商城</div>
            <div class="brand-tag">后台管理系统</div>
          </div>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div 
          v-for="item in menuItems" 
          :key="item.path"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
          @click="$router.push(item.path)"
        >
          <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
          <span v-if="item.badge" class="menu-badge">{{ item.badge }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="user-profile">
          <img :src="avatarUrl" alt="管理员" class="user-avatar" />
          <div class="user-info">
            <div class="user-name">{{ username }}</div>
            <div class="user-role">{{ role }}</div>
          </div>
        </div>
        
        <button class="create-btn" @click="$router.push('/seckill-activities')">
          <el-icon><Plus /></el-icon>创建秒杀
        </button>

        <button class="logout-btn" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>退出登录
        </button>
      </div>
    </aside>

    <main class="main-content">
      <header class="top-header">
        <div class="header-left">
          <span class="header-brand">脉动 Velocity</span>
        </div>
        <div class="header-center">
          <div class="search-box">
            <el-icon><Search /></el-icon>
            <input type="text" placeholder="搜索功能..." class="search-input" />
          </div>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-dropdown">
              <img :src="avatarUrl" alt="" class="header-avatar" />
              <span>{{ username }}</span>
              <el-icon class="arrow-down"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人设置</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <div class="content-area">
        <slot></slot>
      </div>
    </main>

    <AiFloatButton />
  </div>
</template>

<script>
import {
  Odometer, Box, Lightning, Document, UserFilled,
  MagicStick, Plus, Search, SwitchButton, ArrowDown, Setting
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'AdminLayout',
  components: {
    Odometer, Box, Lightning, Document, UserFilled,
    MagicStick, Plus, Search, SwitchButton, ArrowDown,
    AiFloatButton
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop',
      username: '管理员',
      role: '超级管理员',
      menuItems: [
        { path: '/dashboard', label: '仪表盘', icon: 'Odometer' },
        { path: '/products', label: '商品管理', icon: 'Box' },
        { path: '/seckill-activities', label: '秒杀活动', icon: 'Lightning' },
        { path: '/orders', label: '订单管理', icon: 'Document' },
        { path: '/users', label: '用户管理', icon: 'UserFilled' },
        { path: '/system-settings', label: '系统设置', icon: 'Setting' },
        { path: '/ai-assistant', label: 'AI助手', icon: 'MagicStick', badge: 'NEW' }
      ]
    }
  },
  mounted() {
    this.loadUserInfo()
  },
  methods: {
    loadUserInfo() {
      const userData = localStorage.getItem('userInfo')
      if (userData) {
        const user = JSON.parse(userData)
        this.username = user.username || this.username
        if (user.avatar) {
          this.avatarUrl = user.avatar
        }
      }
    },

    isActive(path) {
      return this.$route.path === path
    },

    handleCommand(command) {
      switch(command) {
        case 'profile':
          this.$message.info('个人设置功能开发中...')
          break
        case 'password':
          this.$prompt('请输入新密码:', '修改密码', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            inputType: 'password'
          }).then(() => {
            this.$message.success('密码修改成功！')
          }).catch(() => {})
          break
        case 'logout':
          this.handleLogout()
          break
      }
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
        this.$message.success('已退出登录')
        this.$router.push('/login')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}

/* 侧边栏 */
.sidebar {
  width: 260px;
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  color: white;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  box-shadow: 4px 0 12px rgba(0, 0, 0, 0.1);
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-icon {
  font-size: 32px;
  color: #ea580c;
}

.brand-text {
  flex: 1;
}

.brand-name {
  font-size: 18px;
  font-weight: 800;
  margin-bottom: 2px;
}

.brand-tag {
  font-size: 11px;
  opacity: 0.6;
  letter-spacing: 0.5px;
}

/* 导航菜单 */
.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;
  position: relative;
  font-weight: 500;
  font-size: 14px;
}

.nav-item:hover {
  background: rgba(234, 88, 12, 0.2);
  transform: translateX(4px);
}

.nav-item.active {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
}

.nav-icon {
  font-size: 20px;
  width: 24px;
  text-align: center;
}

.menu-badge {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  background: #ef4444;
  color: white;
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 8px;
  font-weight: 700;
}

/* 底部区域 */
.sidebar-footer {
  padding: 16px 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  margin-bottom: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #ea580c;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 2px;
}

.user-role {
  font-size: 11px;
  opacity: 0.6;
}

.create-btn, .logout-btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 8px;
}

.create-btn {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.3);
}

.create-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(234, 88, 12, 0.4);
}

.logout-btn {
  background: transparent;
  color: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.logout-btn:hover {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
  border-color: #ef4444;
}

/* 主内容区 */
.main-content {
  flex: 1;
  margin-left: 260px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.top-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 28px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  position: sticky;
  top: 0;
  z-index: 99;
}

.header-brand {
  font-size: 20px;
  font-weight: 800;
  color: #1e293b;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #f1f5f9;
  padding: 10px 18px;
  border-radius: 22px;
  max-width: 400px;
  width: 100%;
}

.search-box .el-icon {
  color: #94a3b8;
}

.search-input {
  border: none;
  background: transparent;
  outline: none;
  flex: 1;
  font-size: 14px;
  color: #1e293b;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 20px;
  transition: all 0.2s;
}

.user-dropdown:hover {
  background: #f1f5f9;
}

.header-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.arrow-down {
  font-size: 12px;
  color: #64748b;
}

.content-area {
  flex: 1;
  padding: 28px;
  overflow-y: auto;
}
</style>

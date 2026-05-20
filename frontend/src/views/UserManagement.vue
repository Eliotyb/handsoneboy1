<template>
  <AdminLayout>
      <header class="top-header">
        <div class="header-left">
          <span class="header-brand">Pulse Velocity</span>
        </div>
        <div class="header-center">
          <div class="search-box">
            <el-icon><Search /></el-icon>
            <input type="text" v-model="searchKeyword" placeholder="搜索用户名或手机号..." class="search-input" @keyup.enter="handleSearch" />
          </div>
        </div>
        <div class="header-right">
          <el-icon class="header-icon"><Bell /></el-icon>
          <el-icon class="header-icon"><Setting /></el-icon>
          <div class="user-avatar-small">
            <img :src="avatarUrl" alt="用户" />
          </div>
        </div>
      </header>

      <div class="content-area">
        <div class="page-header">
          <div class="page-title-section">
            <span class="page-breadcrumb">COMMUNITY HUB</span>
            <h1 class="page-title">用户管理中心</h1>
            <p class="page-desc">查看并管理社区秒杀系统中的所有活跃用户及权限。</p>
          </div>
          <div class="page-actions">
            <el-button type="danger" :disabled="selectedUsers.length === 0" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon>批量删除 ({{ selectedUsers.length }})
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增用户
            </el-button>
          </div>
        </div>

        <div class="stats-row">
          <div class="stat-card">
            <div class="stat-icon-wrap blue-icon">
              <el-icon><UserFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalUsers.toLocaleString() }}</div>
              <div class="stat-label">总用户数</div>
              <div class="stat-trend positive">
                <el-icon><ArrowUp /></el-icon>
                <span>活跃用户</span>
              </div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon-wrap orange-icon">
              <el-icon><Lock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.adminCount }}</div>
              <div class="stat-label">活跃管理员</div>
              <div class="stat-trend">
                <span>权限管控中</span>
              </div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon-wrap green-icon">
              <el-icon><Avatar /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.newUsersThisMonth }}</div>
              <div class="stat-label">本月新注册</div>
              <div class="stat-trend positive">
                <el-icon><ArrowUp /></el-icon>
                <span>{{ stats.totalUsers > 0 ? ((stats.newUsersThisMonth / stats.totalUsers) * 100).toFixed(1) : 0 }}%</span>
              </div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon-wrap purple-icon">
              <el-icon><Top /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.participationRate }}</div>
              <div class="stat-label">秒杀参与率</div>
              <div class="stat-trend high">
                <span>高强度</span>
              </div>
            </div>
          </div>
        </div>

        <div class="table-container">
          <div class="table-header">
            <h3 class="table-title">用户列表</h3>
            <div class="table-tabs">
              <span class="tab" :class="{ active: currentRole === '' }" @click="filterByRole('')">全部 {{ pagination.total }}</span>
              <span class="tab" :class="{ active: currentRole === '1' }" @click="filterByRole('1')">管理员 {{ stats.adminCount }}</span>
              <span class="tab" :class="{ active: currentRole === '0' }" @click="filterByRole('0')">普通用户 {{ pagination.total - stats.adminCount }}</span>
            </div>
            <div class="table-actions">
              <el-icon class="action-icon" @click="loadUsers"><Refresh /></el-icon>
            </div>
          </div>
          <el-table :data="users" border class="user-table" v-loading="loading" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="基本信息" width="240">
              <template #default="scope">
                <div class="user-info-cell">
                  <div class="user-initials" :style="{ background: scope.row.initialBg }">
                    {{ scope.row.initial }}
                  </div>
                  <div class="user-detail">
                    <div class="user-name">{{ scope.row.name }}</div>
                    <div class="user-username">({{ scope.row.username }})</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="联系方式" width="140" />
            <el-table-column prop="address" label="送货地址" min-width="150" show-overflow-tooltip />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.role === 1 || scope.row.role === 'ADMIN' ? 'warning' : 'primary'" closable @close="handleRoleChange(scope.row)">
                  {{ getRoleText(scope.row.role) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间" width="160" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleEdit(scope.row)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-popconfirm title="确定删除该用户吗？" confirm-button-text="确定" cancel-button-text="取消" @confirm="handleDelete(scope.row.id)">
                  <template #reference>
                    <el-button size="small" type="danger">
                      <el-icon><Delete /></el-icon>删除
                    </el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-bar">
            <span class="pagination-info">显示 {{ (pagination.currentPage - 1) * pagination.pageSize + 1 }} 到 {{ Math.min(pagination.currentPage * pagination.pageSize, pagination.total) }}，共 {{ pagination.total }} 用户</span>
            <el-pagination layout="prev, pager, next, jumper" :total="pagination.total" :current-page="pagination.currentPage" :page-size="pagination.pageSize" @current-change="handlePageChange" />
          </div>
        </div>

        <!-- 新增/编辑对话框 -->
        <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
          <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="formData.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item label="昵称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="密码" prop="password" v-if="!editingId">
              <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="地址" prop="address">
              <el-input v-model="formData.address" type="textarea" :rows="2" placeholder="请输入地址" />
            </el-form-item>
            <el-form-item label="角色" prop="role">
              <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%">
                <el-option label="普通用户" value="0" />
                <el-option label="管理员" value="1" />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
          </template>
        </el-dialog>

        <div class="bottom-section">
          <div class="role-card">
            <div class="role-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="role-content">
              <h3 class="role-title">角色管理权限控制</h3>
              <p class="role-desc">通过为用户分配不同的角色，您可以精细化控制他们对秒杀活动、库存、订单及系统设置的访问权限。</p>
            </div>
            <div class="role-action">
              <el-button type="primary">进入权限编辑器 →</el-button>
            </div>
          </div>
          <div class="security-card">
            <div class="security-icon">
              <el-icon><Lock /></el-icon>
            </div>
            <div class="security-content">
              <h3 class="security-title">安全性审计</h3>
              <p class="security-desc">所有权限变更记录均会被永久保存。您可以随时查看管理员的操作日志以确保系统安全。</p>
            </div>
            <div class="security-action">
              <span class="security-link">查看审计日志 →</span>
            </div>
          </div>
        </div>

        <div class="floating-btn" @click="handleAdd">
          <el-icon><Plus /></el-icon>
        </div>
    </div>
  </AdminLayout>
</template>

<script>
import axios from 'axios'
import AdminLayout from '../layouts/AdminLayout.vue'
import {
  UserFilled, Plus, Search,
  Bell, Setting, View, ArrowUp, Lock, Avatar, Top,
  Filter, Refresh, CircleCheck, Edit, Delete
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'UserManagement',
  components: {
    AdminLayout,
    UserFilled, Plus, Search,
    Bell, Setting, View, ArrowUp, Lock, Avatar, Top,
    Filter, Refresh, CircleCheck, Edit, Delete
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop',
      users: [],
      loading: true,
      searchKeyword: '',
      currentRole: '',
      selectedUsers: [],
      dialogVisible: false,
      dialogTitle: '新增用户',
      submitLoading: false,
      editingId: null,
      formData: {
        username: '',
        name: '',
        password: '',
        phone: '',
        address: '',
        role: '0'
      },
      formRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        name: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ]
      },
      stats: {
        totalUsers: 0,
        adminCount: 0,
        newUsersThisMonth: 0,
        participationRate: '0%'
      },
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadUsers()
  },
  methods: {
    async loadUsers() {
      this.loading = true
      console.log('[User] 开始加载用户数据...')
      try {
        const params = {
          page: this.pagination.currentPage,
          pageSize: this.pagination.pageSize
        }
        if (this.currentRole !== '') {
          params.role = this.currentRole
        }
        if (this.searchKeyword) {
          params.keyword = this.searchKeyword
        }

        const res = await axios.get('/api/users', { params })
        console.log('[User] API响应:', res.data)

        if (res && res.data) {
          const apiData = res.data.data || res.data
          const list = Array.isArray(apiData) ? apiData : (apiData.records || apiData.list || [])

          if (list.length > 0 || apiData.total !== undefined) {
            this.users = list.map((item, index) => ({
              id: item.id,
              userId: `#US-${String(item.id || '00000').padStart(5, '0')}`,
              name: item.name || item.nickname || item.username || `用户${index}`,
              username: item.username,
              initial: (item.name || item.nickname || item.username || 'U').charAt(0),
              initialBg: ['#ea580c', '#3b82f6', '#8b5cf6', '#10b981'][index % 4],
              phone: item.phone || '未绑定',
              address: item.address ? (item.address.length > 15 ? `${item.address.substring(0, 15)}...` : item.address) : '未设置',
              role: item.role !== undefined ? item.role : (item.role === 'ADMIN' ? 1 : 0),
              createTime: item.createTime ? new Date(item.createTime).toLocaleString('zh-CN') : '-'
            }))
            this.pagination.total = apiData.total || list.length
            this.calculateStats(list)
            console.log('[User] 成功加载', this.users.length, '个用户')
          } else {
            console.warn('[User] API返回空数据')
            this.users = []
            this.pagination.total = 0
            this.setMockStats()
          }
        }
      } catch (e) {
        console.error('[User] API调用失败:', e.message)
        ElMessage.error('加载用户数据失败：' + e.message)
        this.users = []
        this.setMockStats()
      } finally {
        this.loading = false
        console.log('[User] 最终用户数量:', this.users.length)
      }
    },

    handleSearch() {
      this.pagination.currentPage = 1
      this.loadUsers()
    },

    filterByRole(role) {
      this.currentRole = role
      this.pagination.currentPage = 1
      this.loadUsers()
    },

    handleSelectionChange(selection) {
      this.selectedUsers = selection.map(item => item.id)
    },

    handlePageChange(page) {
      this.pagination.currentPage = page
      this.loadUsers()
    },

    calculateStats(users) {
      const now = new Date()
      const thisMonthStart = new Date(now.getFullYear(), now.getMonth(), 1)

      this.stats.totalUsers = users.length
      this.stats.adminCount = users.filter(u => u.role === 1 || u.role === 'ADMIN').length
      this.stats.newUsersThisMonth = users.filter(u => {
        if (u.createTime) {
          const createDate = new Date(u.createTime)
          return createDate >= thisMonthStart
        }
        return false
      }).length
      this.stats.participationRate = users.length > 0 ?
        ((users.filter(u => u.role !== null).length / users.length) * 100).toFixed(1) + '%' : '0%'
    },

    setMockStats() {
      this.stats.totalUsers = 12482
      this.stats.adminCount = 24
      this.stats.newUsersThisMonth = 856
      this.stats.participationRate = '94.2%'
    },

    resetForm() {
      this.formData = {
        username: '',
        name: '',
        password: '',
        phone: '',
        address: '',
        role: '0'
      }
      this.editingId = null
      if (this.$refs.formRef) {
        this.$refs.formRef.resetFields()
      }
    },

    handleAdd() {
      this.resetForm()
      this.dialogTitle = '新增用户'
      this.dialogVisible = true
    },

    handleEdit(row) {
      this.resetForm()
      this.editingId = row.id
      this.dialogTitle = '编辑用户'
      this.formData = {
        username: row.username,
        name: row.name,
        password: '',
        phone: row.phone !== '未绑定' ? row.phone : '',
        address: row.address !== '未设置' ? row.address : '',
        role: String(row.role === 'ADMIN' ? 1 : row.role)
      }
      this.dialogVisible = true
    },

    async handleSubmit() {
      if (!this.$refs.formRef) return

      try {
        await this.$refs.formRef.validate()
      } catch (e) {
        return
      }

      this.submitLoading = true
      try {
        const data = { ...this.formData }
        if (!data.password) {
          delete data.password
        }

        if (this.editingId) {
          await axios.put(`/api/users/${this.editingId}`, data)
          ElMessage.success('用户更新成功')
        } else {
          await axios.post('/api/users', data)
          ElMessage.success('用户创建成功')
        }
        this.dialogVisible = false
        this.loadUsers()
      } catch (e) {
        console.error('[User] 提交失败:', e.message)
        ElMessage.error(e.response?.data?.message || '操作失败，请重试')
      } finally {
        this.submitLoading = false
      }
    },

    async handleDelete(id) {
      try {
        await axios.delete(`/api/users/${id}`)
        ElMessage.success('删除成功')
        this.loadUsers()
      } catch (e) {
        console.error('[User] 删除失败:', e.message)
        ElMessage.error('删除失败：' + e.message)
      }
    },

    async handleBatchDelete() {
      if (this.selectedUsers.length === 0) {
        ElMessage.warning('请选择要删除的用户')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除选中的 ${this.selectedUsers.length} 个用户吗？此操作不可恢复！`,
          '批量删除确认',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        await axios.delete('/api/users', { data: this.selectedUsers })
        ElMessage.success(`成功删除 ${this.selectedUsers.length} 个用户`)
        this.selectedUsers = []
        this.loadUsers()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('[User] 批量删除失败:', e.message)
          ElMessage.error('批量删除失败：' + e.message)
        }
      }
    },

    async handleRoleChange(row) {
      const newRole = row.role === 1 || row.role === 'ADMIN' ? 0 : 1
      const roleText = newRole === 1 ? '管理员' : '普通用户'

      try {
        await ElMessageBox.confirm(
          `确定要将用户 "${row.name}" 的角色更改为"${roleText}"吗？`,
          '角色变更确认',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'info'
          }
        )

        await axios.put(`/api/users/${row.id}/role`, { role: newRole })
        ElMessage.success(`角色已更改为${roleText}`)
        this.loadUsers()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('[User] 角色变更失败:', e.message)
          ElMessage.error('角色变更失败：' + e.message)
        }
      }
    },

    getRoleText(role) {
      if (role === 1 || role === 'ADMIN') return 'ADMIN'
      if (role === 0 || role === 'USER') return 'USER'
      return String(role)
    },

    viewUser(row) {
      console.log('查看用户:', row)
      this.$message.info(`查看用户：${row.name}`)
    },
    editUser(row) {
      console.log('编辑用户:', row)
      this.handleEdit(row)
    }
  }
}
</script>

<style scoped>
.admin-dashboard { display: flex; min-height: 100vh; background: #fff5f5; }

.sidebar {
  width: 220px;
  background: #ffffff;
  display: flex;
  flex-direction: column;
  padding: 24px 16px;
  border-right: 1px solid #f0f0f0;
}

.sidebar-header { margin-bottom: 32px; }
.brand-name { font-size: 20px; font-weight: 700; color: #ea580c; }
.brand-tag { font-size: 10px; color: #94a3b8; margin-top: 2px; text-transform: uppercase; letter-spacing: 1px; }

.sidebar-nav { flex: 1; display: flex; flex-direction: column; gap: 4px; }
.nav-item {
  display: flex; align-items: center; gap: 12px;
  padding: 12px 14px; border-radius: 10px;
  cursor: pointer; color: #64748b; font-size: 13px; font-weight: 500;
  transition: all 0.2s;
}
.nav-item:hover { background: #fff1e6; color: #ea580c; }
.nav-item.active {
  background: linear-gradient(135deg, #fff7ed 0%, #ffedd5 100%);
  color: #c2410c; font-weight: 600;
}
.nav-icon { font-size: 18px; }

.sidebar-footer { margin-top: auto; }

.create-btn {
  width: 100%; height: 40px; border-radius: 20px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white; font-weight: 600; font-size: 12px;
  display: flex; align-items: center; justify-content: center; gap: 6px;
}

.main-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; }

.top-header {
  height: 64px; background: white;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 32px; border-bottom: 1px solid #f3f4f6;
}

.header-brand { font-size: 18px; font-weight: 700; color: #ea580c; }

.search-box {
  display: flex; align-items: center; gap: 10px;
  background: #fef3c7; padding: 8px 16px;
  border-radius: 20px; width: 300px;
}
.search-input {
  flex: 1; border: none; background: transparent;
  font-size: 13px; outline: none;
}

.header-right { display: flex; align-items: center; gap: 20px; }
.header-icon { font-size: 20px; color: #64748b; cursor: pointer; }

.user-avatar-small {
  width: 36px; height: 36px; border-radius: 50%;
  overflow: hidden; border: 2px solid #ea580c;
}
.user-avatar-small img { width: 100%; height: 100%; object-fit: cover; }

.content-area { flex: 1; overflow-y: auto; padding: 24px 32px; }

.page-header {
  display: flex; justify-content: space-between;
  margin-bottom: 24px;
}
.page-breadcrumb { font-size: 11px; color: #2563eb; font-weight: 600; text-transform: uppercase; letter-spacing: 1px; }
.page-title { font-size: 28px; font-weight: 700; color: #1e293b; margin: 8px 0 8px 0; }
.page-desc { font-size: 13px; color: #64748b; margin: 0; }

.page-actions { display: flex; gap: 12px; }
.page-actions .el-button:first-child {
  background: #f8fafc; color: #64748b; border-color: #e2e8f0;
}

.stats-row {
  display: grid; grid-template-columns: repeat(4, 1fr);
  gap: 16px; margin-bottom: 24px;
}

.stat-card {
  background: white; border-radius: 16px; padding: 20px;
}

.stat-icon-wrap {
  width: 48px; height: 48px; border-radius: 14px;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px; color: white;
  margin-bottom: 12px;
}
.blue-icon { background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%); }
.orange-icon { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
.green-icon { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
.purple-icon { background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%); }

.stat-value { font-size: 28px; font-weight: 700; color: #1e293b; }
.stat-label { font-size: 13px; color: #64748b; margin: 4px 0; }
.stat-trend {
  display: flex; align-items: center; gap: 4px;
  font-size: 12px; color: #64748b;
}
.stat-trend.positive { color: #10b981; }
.stat-trend.high { color: #ea580c; font-weight: 600; }

.table-container {
  background: white; border-radius: 16px;
  padding: 20px; margin-bottom: 24px;
}

.table-header {
  display: flex; justify-content: space-between;
  align-items: center; margin-bottom: 20px;
}
.table-title { font-size: 16px; font-weight: 600; color: #1e293b; margin: 0; }

.table-tabs { display: flex; gap: 10px; }
.table-tabs .tab {
  padding: 6px 16px; border-radius: 16px;
  font-size: 13px; cursor: pointer;
  background: #f8fafc; color: #64748b;
  transition: all 0.2s;
}
.table-tabs .tab:hover {
  background: #fef3c7;
}
.table-tabs .tab.active {
  background: #fff7ed; color: #ea580c; font-weight: 600;
}

.table-actions { display: flex; gap: 12px; }
.action-icon { font-size: 18px; color: #94a3b8; cursor: pointer; }
.action-icon:hover { color: #ea580c; }

.user-info-cell {
  display: flex; align-items: center; gap: 12px;
}
.user-initials {
  width: 40px; height: 40px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: white; font-size: 15px; font-weight: 600;
}
.user-name { font-size: 14px; font-weight: 600; color: #1e293b; }
.user-username { font-size: 12px; color: #94a3b8; }

.action-btn {
  color: #ea580c; border-color: #fef3c7;
  background: #fff7ed;
}

.pagination-bar {
  display: flex; justify-content: space-between;
  align-items: center; margin-top: 20px;
  padding-top: 16px; border-top: 1px solid #f3f4f6;
}
.pagination-info { font-size: 13px; color: #64748b; }

.bottom-section {
  display: grid; grid-template-columns: 2fr 1fr;
  gap: 16px;
}

.role-card {
  background: linear-gradient(135deg, #dc2626 0%, #ea580c 100%);
  border-radius: 20px; padding: 24px;
  display: flex; gap: 20px; color: white;
}

.role-icon {
  width: 64px; height: 64px; border-radius: 16px;
  background: rgba(255, 255, 255, 0.2);
  display: flex; align-items: center; justify-content: center;
  font-size: 28px;
}

.role-content { flex: 1; }
.role-title { font-size: 16px; font-weight: 700; margin: 0 0 8px 0; }
.role-desc { font-size: 13px; opacity: 0.9; line-height: 1.6; margin: 0; }

.role-action .el-button {
  background: white; color: #dc2626; border: none;
  border-radius: 16px; padding: 10px 24px;
  font-weight: 600;
}

.security-card {
  background: #fef3c7; border-radius: 20px; padding: 24px;
}

.security-icon {
  width: 48px; height: 48px; border-radius: 12px;
  background: rgba(234, 88, 12, 0.2);
  display: flex; align-items: center; justify-content: center;
  font-size: 20px; color: #ea580c;
  margin-bottom: 12px;
}

.security-title { font-size: 15px; font-weight: 600; color: #1e293b; margin: 0 0 8px 0; }
.security-desc { font-size: 12px; color: #64748b; line-height: 1.5; margin: 0 0 16px 0; }

.security-link {
  font-size: 13px; color: #ea580c; font-weight: 600;
}

.floating-btn {
  position: fixed;
  right: 40px; bottom: 40px;
  width: 56px; height: 56px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: white; font-size: 24px;
  box-shadow: 0 8px 24px rgba(234, 88, 12, 0.4);
  cursor: pointer;
  z-index: 100;
  transition: transform 0.2s;
}
.floating-btn:hover {
  transform: scale(1.1);
}
</style>

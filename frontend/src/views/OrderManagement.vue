<template>
  <AdminLayout>
      <header class="top-header">
        <div class="header-left">
          <span class="header-brand">Pulse Velocity</span>
        </div>
        <div class="header-center">
          <div class="search-box">
            <el-icon><Search /></el-icon>
            <input type="text" v-model="searchKeyword" placeholder="搜索订单编号、用户..." class="search-input" @keyup.enter="handleSearch" />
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
            <span class="page-breadcrumb">MANAGEMENT HUB</span>
            <h1 class="page-title">订单管理</h1>
          </div>
          <div class="page-actions">
            <el-button type="danger" :disabled="selectedOrders.length === 0" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon>批量删除 ({{ selectedOrders.length }})
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>新增订单
            </el-button>
          </div>
        </div>

        <div class="filter-tabs">
          <span class="filter-tab" :class="{ active: currentStatus === '' }" @click="filterByStatus('')">全部</span>
          <span class="filter-tab" :class="{ active: currentStatus === '0' }" @click="filterByStatus('0')">待付款</span>
          <span class="filter-tab" :class="{ active: currentStatus === '1' }" @click="filterByStatus('1')">已支付</span>
          <span class="filter-tab" :class="{ active: currentStatus === '2' }" @click="filterByStatus('2')">待发货</span>
          <span class="filter-tab" :class="{ active: currentStatus === '3' }" @click="filterByStatus('3')">已发货</span>
          <span class="filter-tab" :class="{ active: currentStatus === '4' }" @click="filterByStatus('4')">已完成</span>
          <span class="filter-tab" :class="{ active: currentStatus === '5' }" @click="filterByStatus('5')">已取消</span>
        </div>

        <div class="table-container">
          <el-table :data="orders" border class="order-table" v-loading="loading" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="orderNo" label="订单编号" width="180" />
            <el-table-column label="用户信息" width="180">
              <template #default="scope">
                <div class="user-info-cell">
                  <div class="user-initials" :style="{ background: scope.row.initialBg }">
                    {{ scope.row.initial }}
                  </div>
                  <div class="user-detail">
                    <div class="user-name">{{ scope.row.username }}</div>
                    <div class="user-id">ID: {{ scope.row.userId }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="productName" label="秒杀商品" width="180" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="scope">
                <span class="price-text">¥{{ scope.row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="totalAmount" label="订单总额" width="120">
              <template #default="scope">
                <span class="amount-text">¥{{ scope.row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="payAmount" label="实付金额" width="120">
              <template #default="scope">
                <span :class="scope.row.payAmount > 0 ? 'pay-amount-text' : ''">¥{{ scope.row.payAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" width="160" />
            <el-table-column label="操作" width="240" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleEdit(scope.row)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-dropdown trigger="click" @command="(cmd) => handleStatusChange(cmd, scope.row)">
                  <el-button size="small">
                    状态<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="0">待付款</el-dropdown-item>
                      <el-dropdown-item command="1">已支付</el-dropdown-item>
                      <el-dropdown-item command="2">待发货</el-dropdown-item>
                      <el-dropdown-item command="3">已发货</el-dropdown-item>
                      <el-dropdown-item command="4">已完成</el-dropdown-item>
                      <el-dropdown-item command="5">已取消</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
                <el-popconfirm title="确定删除该订单吗？" confirm-button-text="确定" cancel-button-text="取消" @confirm="handleDelete(scope.row.id)">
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
            <span class="pagination-info">显示 {{ (pagination.currentPage - 1) * pagination.pageSize + 1 }} 到 {{ Math.min(pagination.currentPage * pagination.pageSize, pagination.total) }}，共 {{ pagination.total }} 个订单</span>
            <el-pagination layout="prev, pager, next, jumper" :total="pagination.total" :current-page="pagination.currentPage" :page-size="pagination.pageSize" @current-change="handlePageChange" />
          </div>
        </div>

        <!-- 新增/编辑对话框 -->
        <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" destroy-on-close>
          <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
            <el-form-item label="用户ID" prop="userId">
              <el-input-number v-model="formData.userId" :min="1" placeholder="请输入用户ID" style="width: 100%" />
            </el-form-item>
            <el-form-item label="商品ID" prop="productId">
              <el-input-number v-model="formData.productId" :min="1" placeholder="请输入商品ID" style="width: 100%" />
            </el-form-item>
            <el-form-item label="购买数量" prop="quantity">
              <el-input-number v-model="formData.quantity" :min="1" :max="999" placeholder="请输入数量" style="width: 100%" />
            </el-form-item>
            <el-divider content-position="left">订单状态</el-divider>
            <el-form-item label="订单状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择订单状态" style="width: 100%">
                <el-option label="待付款" :value="0" />
                <el-option label="已支付" :value="1" />
                <el-option label="待发货" :value="2" />
                <el-option label="已发货" :value="3" />
                <el-option label="已完成" :value="4" />
                <el-option label="已取消" :value="5" />
              </el-select>
            </el-form-item>
            <el-form-item label="支付方式" prop="paymentType">
              <el-select v-model="formData.paymentType" placeholder="请选择支付方式" style="width: 100%" clearable>
                <el-option label="微信支付" :value="1" />
                <el-option label="支付宝" :value="2" />
              </el-select>
            </el-form-item>
            <el-alert
              v-if="!editingId"
              title="提示"
              type="info"
              :closable="false"
              show-icon
              style="margin-bottom: 16px;"
            >
              <template #default>
                <p style="margin: 0; font-size: 12px; color: #666;">
                  系统将自动根据商品ID获取商品信息（名称、图片、价格），并自动计算订单总额
                </p>
              </template>
            </el-alert>
          </el-form>
          <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
              {{ editingId ? '更新订单' : '创建订单' }}
            </el-button>
          </template>
        </el-dialog>

        <div class="bottom-section">
          <div class="revenue-card">
            <div class="revenue-icon">
              <el-icon><Top /></el-icon>
            </div>
            <div class="revenue-content">
              <div class="revenue-label">今日成交总额</div>
              <div class="revenue-value">¥48,290</div>
              <div class="revenue-trend">
                <el-icon><ArrowUp /></el-icon>
                <span>+12.5% 较昨日</span>
              </div>
            </div>
          </div>
          <div class="stat-cards">
            <div class="small-stat-card">
              <div class="small-stat-icon blue-icon">
                <el-icon><ShoppingCart /></el-icon>
              </div>
              <div class="small-stat-content">
                <div class="small-stat-value">852</div>
                <div class="small-stat-label">活跃秒杀单</div>
              </div>
              <div class="small-stat-bar">
                <div class="bar-fill" style="width: 75%"></div>
              </div>
            </div>
            <div class="small-stat-card">
              <div class="small-stat-icon orange-icon">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="small-stat-content">
                <div class="small-stat-value">24</div>
                <div class="small-stat-label">待处理订单</div>
              </div>
              <div class="small-stat-bar">
                <div class="bar-fill" style="width: 100%"></div>
              </div>
            </div>
          </div>
        </div>
      </div>
  </AdminLayout>
</template>

<script>
import {
  Odometer, Box, Lightning, Document, UserFilled, Plus, Search,
  Bell, Setting, View, Top, ArrowUp, ShoppingCart, Clock,
  Edit, Delete, ArrowDown
} from '@element-plus/icons-vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'OrderManagement',
  components: {
    AdminLayout,
    Odometer, Box, Lightning, Document, UserFilled, Plus, Search,
    Bell, Setting, View, Top, ArrowUp, ShoppingCart, Clock,
    Edit, Delete, ArrowDown
  },
  data() {
    return {
      avatarUrl: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop',
      orders: [],
      loading: true,
      searchKeyword: '',
      currentStatus: '',
      selectedOrders: [],
      dialogVisible: false,
      dialogTitle: '新增订单',
      submitLoading: false,
      editingId: null,
      formData: {
        userId: null,
        productId: null,
        quantity: 1,
        status: 0,
        paymentType: null
      },
      formRules: {
        userId: [
          { required: true, message: '请输入用户ID', trigger: 'blur' }
        ],
        productId: [
          { required: true, message: '请输入商品ID', trigger: 'blur' }
        ],
        quantity: [
          { required: true, message: '请输入购买数量', trigger: 'blur' },
          { type: 'number', min: 1, max: 999, message: '数量范围1-999', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择订单状态', trigger: 'change' }
        ]
      },
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadOrders()
  },
  methods: {
    async loadOrders() {
      this.loading = true
      try {
        const params = {
          pageNum: this.pagination.currentPage,
          pageSize: this.pagination.pageSize
        }
        if (this.currentStatus !== '') {
          params.status = parseInt(this.currentStatus)
        }
        if (this.searchKeyword) {
          params.keyword = this.searchKeyword
        }

        console.log('[Order] 请求参数:', params)
        const res = await axios.get('/api/orders', { params })
        console.log('[Order] API响应:', res.data)

        if (res && res.data) {
          const apiData = res.data.data || res.data
          const list = Array.isArray(apiData) ? apiData : (apiData.records || apiData.list || [])

          if (list.length > 0 || apiData.total !== undefined) {
            this.orders = list.map((item, index) => ({
              id: item.id,
              orderNo: item.orderNo || `ORD${String(item.id || '000').padStart(6, '0')}`,
              userId: item.userId,
              username: item.username || `用户${item.userId || index + 1}`,
              userPhone: item.userPhone || '',
              initial: (item.username || `U${index}`).charAt(0).toUpperCase(),
              initialBg: ['#3b82f6', '#f59e0b', '#ea580c', '#10b981', '#8b5cf6'][index % 5],
              productId: item.productId,
              productName: item.productName || '未知商品',
              productImage: item.productImage || '',
              price: item.price ? parseFloat(item.price).toFixed(2) : '0.00',
              quantity: parseInt(item.quantity || 1),
              totalAmount: item.totalAmount ? parseFloat(item.totalAmount).toFixed(2) : '0.00',
              payAmount: item.payAmount ? parseFloat(item.payAmount).toFixed(2) : '0.00',
              status: item.status !== undefined ? item.status : 0,
              createTime: item.createTime ? new Date(item.createTime).toLocaleString('zh-CN') : '-',
              payTime: item.payTime ? new Date(item.payTime).toLocaleString('zh-CN') : null,
              shipTime: item.shipTime ? new Date(item.shipTime).toLocaleString('zh-CN') : null,
              completeTime: item.completeTime ? new Date(item.completeTime).toLocaleString('zh-CN') : null
            }))
            this.pagination.total = apiData.total || list.length
            console.log('[Order] ✅ 成功加载', this.orders.length, '条订单')
            console.log('[Order] 订单数据示例:', this.orders[0])
          } else {
            console.warn('[Order] ⚠️ API返回空数据')
            this.orders = []
            this.pagination.total = 0
          }
        }
      } catch (e) {
        console.error('[Order] ❌ API调用失败:', e.message)
        ElMessage.error('加载订单数据失败：' + e.message)
        this.orders = []
      } finally {
        this.loading = false
      }
    },

    handleSearch() {
      this.pagination.currentPage = 1
      this.loadOrders()
    },

    filterByStatus(status) {
      this.currentStatus = status
      this.pagination.currentPage = 1
      this.loadOrders()
    },

    handleSelectionChange(selection) {
      this.selectedOrders = selection.map(item => item.id)
    },

    handlePageChange(page) {
      this.pagination.currentPage = page
      this.loadOrders()
    },

    resetForm() {
      this.formData = {
        userId: null,
        productId: null,
        quantity: 1,
        status: 0,
        paymentType: null
      }
      this.editingId = null
      if (this.$refs.formRef) {
        this.$refs.formRef.resetFields()
      }
    },

    handleAdd() {
      this.resetForm()
      this.dialogTitle = '新增订单'
      this.dialogVisible = true
    },

    handleEdit(row) {
      this.resetForm()
      this.editingId = row.id
      this.dialogTitle = '编辑订单 - ' + row.orderNo
      this.formData = {
        userId: row.userId,
        productId: row.productId,
        quantity: row.quantity,
        status: row.status !== undefined ? row.status : 0,
        paymentType: row.paymentType || null
      }
      this.dialogVisible = true
    },

    async handleSubmit() {
      if (!this.$refs.formRef) return

      try {
        await this.$refs.formRef.validate()
        console.log('[Order] 表单验证通过，提交数据:', this.formData)
      } catch (e) {
        console.warn('[Order] 表单验证失败')
        return
      }

      this.submitLoading = true
      try {
        const data = {
          userId: this.formData.userId,
          productId: this.formData.productId,
          quantity: this.formData.quantity,
          status: this.formData.status,
          paymentType: this.formData.paymentType
        }

        if (this.editingId) {
          console.log('[Order] 更新订单:', this.editingId, data)
          const res = await axios.put(`/api/orders/${this.editingId}`, data)
          console.log('[Order] 更新响应:', res.data)
          ElMessage.success('✅ 订单更新成功')
        } else {
          console.log('[Order] 创建订单:', data)
          const res = await axios.post('/api/orders', data)
          console.log('[Order] 创建响应:', res.data)
          if (res.data && res.data.data) {
            ElMessage.success(`🎉 订单创建成功！订单编号：${res.data.data.orderNo}`)
          } else {
            ElMessage.success('✅ 订单创建成功')
          }
        }
        this.dialogVisible = false
        this.loadOrders()
      } catch (e) {
        console.error('[Order] ❌ 提交失败:', e.response?.data || e.message)
        const errorMsg = e.response?.data?.message || e.message || '操作失败，请重试'
        ElMessage.error('❌ ' + errorMsg)
      } finally {
        this.submitLoading = false
      }
    },

    async handleDelete(id) {
      try {
        await axios.delete(`/api/orders/${id}`)
        ElMessage.success('删除成功')
        this.loadOrders()
      } catch (e) {
        console.error('[Order] 删除失败:', e.message)
        ElMessage.error('删除失败：' + e.message)
      }
    },

    async handleBatchDelete() {
      if (this.selectedOrders.length === 0) {
        ElMessage.warning('请选择要删除的订单')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除选中的 ${this.selectedOrders.length} 条订单吗？此操作不可恢复！`,
          '批量删除确认',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        await axios.delete('/api/orders', { data: this.selectedOrders })
        ElMessage.success(`成功删除 ${this.selectedOrders.length} 条订单`)
        this.selectedOrders = []
        this.loadOrders()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('[Order] 批量删除失败:', e.message)
          ElMessage.error('批量删除失败：' + e.message)
        }
      }
    },

    async handleStatusChange(status, row) {
      try {
        await axios.put(`/api/orders/${row.id}/status`, { status: parseInt(status) })
        ElMessage.success('状态更新成功')
        this.loadOrders()
      } catch (e) {
        console.error('[Order] 状态更新失败:', e.message)
        ElMessage.error('状态更新失败：' + e.message)
      }
    },

    getStatusText(statusCode) {
      const map = {
        0: '待付款',
        1: '已支付',
        2: '待发货',
        3: '已发货',
        4: '已完成',
        5: '已取消'
      }
      return map[statusCode] || map[String(statusCode)] || '未知'
    },

    getStatusType(status) {
      const types = {
        0: 'warning',   // 待付款 - 橙色
        1: 'primary',   // 已支付 - 蓝色
        2: '',          // 待发货 - 默认
        3: '',          // 已发货 - 默认
        4: 'success',   // 已完成 - 绿色
        5: 'info'       // 已取消 - 灰色
      }
      return types[status] || types[this.getStatusText(status)] || 'default'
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
.brand-tag { font-size: 11px; color: #94a3b8; margin-top: 2px; }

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

.sidebar-footer {
  margin-top: auto; padding-top: 20px;
  border-top: 1px solid #f3f4f6;
}

.user-profile {
  display: flex; align-items: center; gap: 10px;
  padding: 10px; margin-bottom: 16px;
}
.user-avatar {
  width: 40px; height: 40px; border-radius: 50%; overflow: hidden;
  border: 2px solid #f3f4f6;
}
.user-avatar img { width: 100%; height: 100%; object-fit: cover; }
.user-name { font-size: 12px; font-weight: 600; color: #1e293b; }
.user-role { font-size: 10px; color: #94a3b8; }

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

.page-header { margin-bottom: 20px; }
.page-breadcrumb { font-size: 11px; color: #2563eb; font-weight: 600; text-transform: uppercase; letter-spacing: 1px; }
.page-title { font-size: 28px; font-weight: 700; color: #1e293b; margin: 8px 0 0 0; }

.page-actions { display: flex; gap: 12px; }
.page-actions .el-button:first-child {
  background: #f8fafc; color: #64748b; border-color: #e2e8f0;
}

.filter-tabs {
  display: flex; gap: 12px; margin-bottom: 20px;
}
.filter-tab {
  padding: 8px 20px; border-radius: 20px;
  font-size: 13px; cursor: pointer;
  background: #fff7ed; color: #ea580c;
  transition: all 0.2s;
}
.filter-tab:hover {
  background: #ffedd5;
}
.filter-tab.active {
  background: white; color: #ea580c; font-weight: 600;
  box-shadow: 0 2px 8px rgba(234, 88, 12, 0.15);
}

.table-container {
  background: white; border-radius: 16px;
  padding: 20px; margin-bottom: 24px;
}

.user-info-cell {
  display: flex; align-items: center; gap: 12px;
}
.user-initials {
  width: 36px; height: 36px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: white; font-size: 14px; font-weight: 600;
}
.user-name { font-size: 13px; font-weight: 600; color: #1e293b; }
.user-id { font-size: 11px; color: #94a3b8; }

.price-text { font-size: 13px; font-weight: 500; color: #1e293b; }
.amount-text { font-size: 14px; font-weight: 700; color: #dc2626; }

.pay-amount-text { font-size: 14px; font-weight: 600; color: #059669; }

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
  display: grid; grid-template-columns: 1fr 2fr;
  gap: 16px;
}

.revenue-card {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  border-radius: 20px; padding: 24px;
  display: flex; gap: 20px; color: white;
}

.revenue-icon {
  width: 60px; height: 60px; border-radius: 16px;
  background: rgba(255, 255, 255, 0.2);
  display: flex; align-items: center; justify-content: center;
  font-size: 24px;
}

.revenue-content { flex: 1; }
.revenue-label { font-size: 13px; opacity: 0.9; }
.revenue-value { font-size: 32px; font-weight: 700; margin: 8px 0; }
.revenue-trend {
  display: flex; align-items: center; gap: 6px;
  font-size: 12px; opacity: 0.9;
}

.stat-cards {
  display: flex; gap: 16px;
}

.small-stat-card {
  flex: 1;
  background: white; border-radius: 16px;
  padding: 20px;
}

.small-stat-icon {
  width: 44px; height: 44px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  font-size: 18px; color: white;
  margin-bottom: 12px;
}
.blue-icon { background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%); }
.orange-icon { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }

.small-stat-value { font-size: 24px; font-weight: 700; color: #1e293b; }
.small-stat-label { font-size: 12px; color: #64748b; margin: 4px 0 12px; }

.small-stat-bar {
  height: 6px; background: #f3f4f6; border-radius: 3px;
  overflow: hidden;
}
.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #ea580c 0%, #dc2626 100%);
  border-radius: 3px;
}
</style>

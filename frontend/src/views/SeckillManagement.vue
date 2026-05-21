<template>
  <AdminLayout>
    <div class="seckill-management">
      <div v-if="!hasError" class="page-header">
        <h1 class="page-title">秒杀活动管理</h1>
        <div class="page-actions">
          <el-button type="danger" :disabled="selectedActivities.length === 0" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon>批量删除 ({{ selectedActivities.length }})
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新建活动
          </el-button>
        </div>
      </div>

      <!-- 错误状态显示 -->
      <div v-if="hasError" class="error-state">
        <el-icon class="error-icon"><Warning /></el-icon>
        <h2>页面加载失败</h2>
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="retryLoad">重新加载</el-button>
      </div>

      <template v-if="!hasError">
        <div class="stats-row">
          <div class="stat-card">
            <div class="stat-icon-wrap active-icon">
              <el-icon><Lightning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ activeCount }}</div>
              <div class="stat-label">正在进行</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon-wrap waiting-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ waitingCount }}</div>
              <div class="stat-label">待开始</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon-wrap revenue-icon">
              <el-icon><Top /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥128,400</div>
              <div class="stat-label">本月成交额</div>
            </div>
          </div>
          <div class="stat-card warning-card">
            <div class="stat-icon-wrap warning-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">03</div>
              <div class="stat-label">库存预警</div>
            </div>
          </div>
        </div>

        <div class="table-container">
          <div class="table-header">
            <h3 class="table-title">活动列表</h3>
            <div class="table-tabs">
              <span class="tab" :class="{ active: currentStatus === '' }" @click="filterByStatus('')">全部</span>
              <span class="tab" :class="{ active: currentStatus === '1' }" @click="filterByStatus('1')">进行中</span>
              <span class="tab" :class="{ active: currentStatus === '0' }" @click="filterByStatus('0')">未开始</span>
              <span class="tab" :class="{ active: currentStatus === '2' }" @click="filterByStatus('2')">已结束</span>
            </div>
            <div class="table-actions">
              <el-icon class="action-icon" @click="loadActivities"><Refresh /></el-icon>
            </div>
          </div>

          <el-table :data="activities" border class="activity-table" v-loading="loading" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="活动名称" min-width="180" show-overflow-tooltip />
            <el-table-column label="起止时间" width="220">
              <template #default="scope">
                <div class="time-cell">
                  <div class="time-item">
                    <el-icon><Clock /></el-icon>
                    {{ scope.row.startTime || '--' }}
                  </div>
                  <div class="time-item end-time">
                    <el-icon><Clock /></el-icon>
                    {{ scope.row.endTime || '--' }}
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="dark">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleEdit(scope.row)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-dropdown trigger="click" @command="(cmd) => handleStatusChange(cmd, scope.row)" v-if="scope.row.status !== 2 && scope.row.status !== -1">
                  <el-button size="small">
                    状态<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="1" v-if="scope.row.status !== 1">启用</el-dropdown-item>
                      <el-dropdown-item command="0" v-if="scope.row.status !== 0">停用</el-dropdown-item>
                      <el-dropdown-item command="-1" divided>结束活动</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
                <el-popconfirm title="确定删除该活动吗？关联的商品也会被删除！" confirm-button-text="确定" cancel-button-text="取消" @confirm="handleDelete(scope.row.id)">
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
            <span class="pagination-info">显示 {{ (pagination.currentPage - 1) * pagination.pageSize + 1 }} 到 {{ Math.min(pagination.currentPage * pagination.pageSize, pagination.total) }}，共 {{ pagination.total }} 条记录</span>
            <el-pagination layout="prev, pager, next, jumper" :total="pagination.total" :current-page="pagination.currentPage" :page-size="pagination.pageSize" @current-change="handlePageChange" />
          </div>
        </div>

        <!-- 新增/编辑对话框 -->
        <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
          <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
            <el-form-item label="活动名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入活动名称" />
            </el-form-item>
            <el-form-item label="活动描述" prop="description">
              <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入活动描述" />
            </el-form-item>
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="formData.startTime"
                type="datetime"
                placeholder="选择开始时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="formData.endTime"
                type="datetime"
                placeholder="选择结束时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="未开始" :value="0" />
                <el-option label="进行中" :value="1" />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
          </template>
        </el-dialog>

        <!-- 活动详情对话框 -->
        <el-dialog v-model="detailDialogVisible" title="活动详情" width="800px" destroy-on-close>
          <div class="detail-header">
            <h3>{{ currentActivity ? currentActivity.name : '' }}</h3>
            <p>{{ currentActivity ? currentActivity.description : '' }}</p>
            <div class="detail-meta">
              <el-tag :type="getStatusType(currentActivity ? currentActivity.status : 0)">{{ getStatusText(currentActivity ? currentActivity.status : 0) }}</el-tag>
              <span>时间：{{ currentActivity ? currentActivity.startTime : '' }} 至 {{ currentActivity ? currentActivity.endTime : '' }}</span>
            </div>
          </div>
          <el-divider content-position="left">商品列表</el-divider>
          <el-table :data="activityProducts" border v-loading="detailLoading" empty-text="暂无商品数据">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="商品名称" min-width="150" />
            <el-table-column prop="originalPrice" label="原价" width="100">
              <template #default="scope">
                ¥{{ scope.row.originalPrice }}
              </template>
            </el-table-column>
            <el-table-column prop="seckillPrice" label="秒杀价" width="100">
              <template #default="scope">
                <span class="seckill-price">¥{{ scope.row.seckillPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="80" />
            <el-table-column prop="soldCount" label="已售" width="80" />
          </el-table>
          <template #footer>
            <el-button @click="detailDialogVisible = false">关闭</el-button>
          </template>
        </el-dialog>

        <!-- 底部策略卡片 -->
        <div class="bottom-section">
          <div class="strategy-card">
            <div class="strategy-icon">⚡</div>
            <div class="strategy-content">
              <h4>智能推荐策略</h4>
              <p>基于历史数据分析，建议在以下时段开启秒杀活动以获得最佳效果</p>
            </div>
          </div>
          <div class="strategy-list">
            <div class="strategy-item">
              <span class="strategy-time">10:00 - 12:00</span>
              <span class="strategy-reason">上午高峰期，用户活跃度最高</span>
              <el-button size="small" type="success" plain>一键创建</el-button>
            </div>
            <div class="strategy-item">
              <span class="strategy-time">20:00 - 22:00</span>
              <span class="strategy-reason">晚间休闲时段，转化率最优</span>
              <el-button size="small" type="success" plain>一键创建</el-button>
            </div>
          </div>
        </div>
      </template>
    </div>
  </AdminLayout>
</template>

<script>
import axios from 'axios'
import {
  Plus, Search, Edit, Delete, View, Clock, Warning,
  ArrowDown, Refresh, Lightning, Top
} from '@element-plus/icons-vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'SeckillManagement',
  components: {
    Plus, Search, Edit, Delete, View, Clock, Warning,
    ArrowDown, Refresh, Lightning, Top,
    AdminLayout
  },
  data() {
    return {
      activities: [],
      loading: true,
      hasError: false,
      errorMessage: '',
      currentStatus: '',
      selectedActivities: [],
      dialogVisible: false,
      dialogTitle: '新建活动',
      submitLoading: false,
      editingId: null,
      formData: {
        name: '',
        description: '',
        startTime: '',
        endTime: '',
        status: 0
      },
      formRules: {
        name: [
          { required: true, message: '请输入活动名称', trigger: 'blur' },
          { min: 2, max: 50, message: '活动名称长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
        endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      },
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      detailDialogVisible: false,
      detailLoading: false,
      currentActivity: null,
      activityProducts: []
    }
  },
  computed: {
    activeCount: function() {
      return this.activities.filter(function(a) { return a.status === 1 }).length
    },
    waitingCount: function() {
      return this.activities.filter(function(a) { return a.status === 0 }).length
    }
  },
  mounted: function() {
    this.loadActivities()
  },
  methods: {
    loadActivities: async function() {
      var self = this
      self.loading = true
      self.hasError = false
      self.errorMessage = ''
      
      console.log('[Seckill] 开始加载活动数据...')
      
      try {
        var params = {
          page: self.pagination.currentPage,
          pageSize: self.pagination.pageSize
        }
        
        if (self.currentStatus !== '' && self.currentStatus !== '2') {
          params.status = parseInt(self.currentStatus)
        }

        var res = await axios.get('/api/seckill/activities', { params })
        console.log('[Seckill] API响应:', res.data)

        if (res && res.data) {
          var apiData = res.data.data || res.data
          var list = Array.isArray(apiData) ? apiData : (apiData.records || apiData.list || [])

          if (list.length > 0 || apiData.total !== undefined) {
            self.activities = list.map(function(item) {
              var itemId = item.id || 0
              var paddedId = String(itemId).padStart(3, '0')
              return {
                id: item.id,
                orderNo: '#ACT-' + paddedId,
                name: item.name || item.title || '未命名活动',
                description: item.description || '秒杀特惠',
                startTime: self.formatDate(item.startTime),
                endTime: self.formatDate(item.endTime),
                status: item.status !== undefined ? item.status : (item.statusText ? self.parseStatus(item.statusText) : 0)
              }
            })
            self.pagination.total = apiData.total || list.length
            console.log('[Seckill] 成功加载', self.activities.length, '个活动')
          } else {
            console.warn('[Seckill] API返回空数据')
            self.activities = []
            self.pagination.total = 0
          }
        }
      } catch (e) {
        console.error('[Seckill] API调用失败:', e.message)
        self.hasError = true
        self.errorMessage = e.message || '网络请求失败'
        ElMessage.error('加载活动数据失败：' + e.message)
        self.activities = []
      } finally {
        self.loading = false
        console.log('[Seckill] 最终活动数量:', self.activities.length)
      }
    },

    retryLoad: function() {
      this.loadActivities()
    },

    formatDate: function(dateStr) {
      if (!dateStr) return '--'
      try {
        return new Date(dateStr).toLocaleString('zh-CN', {
          year: 'numeric', month: '2-digit', day: '2-digit',
          hour: '2-digit', minute: '2-digit'
        })
      } catch (e) {
        return String(dateStr)
      }
    },

    parseStatus: function(statusText) {
      var map = {
        '1': '进行中',
        '0': '未开始',
        '2': '已结束',
        '-1': '已结束'
      }
      return map[String(statusText)] || 0
    },

    getStatusText: function(status) {
      var map = {
        '1': '进行中',
        '0': '未开始',
        '2': '已结束',
        '-1': '已结束'
      }
      return map[String(status)] || '未知'
    },

    getStatusType: function(status) {
      var types = {
        '1': 'success',
        '0': 'warning',
        '2': 'info',
        '-1': 'info'
      }
      return types[String(status)] || 'default'
    },

    filterByStatus: function(status) {
      this.currentStatus = status
      this.pagination.currentPage = 1
      this.loadActivities()
    },

    handleSelectionChange: function(selection) {
      this.selectedActivities = selection.map(function(item) { return item.id })
    },

    handlePageChange: function(page) {
      this.pagination.currentPage = page
      this.loadActivities()
    },

    resetForm: function() {
      this.formData = {
        name: '',
        description: '',
        startTime: '',
        endTime: '',
        status: 0
      }
      this.editingId = null
      if (this.$refs.formRef) {
        this.$refs.formRef.resetFields()
      }
    },

    handleAdd: function() {
      this.resetForm()
      this.dialogTitle = '新建活动'
      this.dialogVisible = true
    },

    handleEdit: function(row) {
      this.resetForm()
      this.editingId = row.id
      this.dialogTitle = '编辑活动'
      this.formData = {
        name: row.name,
        description: row.description || '',
        startTime: row.rawStartTime || '',
        endTime: row.rawEndTime || '',
        status: row.status
      }
      this.dialogVisible = true
    },

    handleSubmit: async function() {
      if (!this.$refs.formRef) return

      try {
        await this.$refs.formRef.validate()
      } catch (e) {
        return
      }

      this.submitLoading = true

      try {
        var data = Object.assign({}, this.formData)
        
        console.log('[Seckill] 原始表单数据:', data)
        
        // 转换日期格式为 ISO 格式，确保后端能正确解析
        if (data.startTime) {
          data.startTime = new Date(data.startTime).toISOString()
          console.log('[Seckill] 转换后 startTime:', data.startTime)
        }
        if (data.endTime) {
          data.endTime = new Date(data.endTime).toISOString()
          console.log('[Seckill] 转换后 endTime:', data.endTime)
        }
        
        console.log('[Seckill] 最终提交数据:', data)

        if (this.editingId) {
          var updateRes = await axios.put('/api/seckill/activities/' + this.editingId, data)
          console.log('[Seckill] 更新响应:', updateRes.data)
          ElMessage.success('活动更新成功')
        } else {
          var createRes = await axios.post('/api/seckill/activities', data)
          console.log('[Seckill] 创建响应:', createRes.data)
          ElMessage.success('活动创建成功')
        }

        this.dialogVisible = false
        this.loadActivities()
      } catch (e) {
        console.error('[Seckill] 操作失败完整信息:', e)
        console.error('[Sekill] 响应数据:', e.response?.data)
        console.error('[Sekill] 响应状态:', e.response?.status)
        console.error('[Sekill] 响应头:', e.response?.headers)
        
        var errorMsg = '操作失败'
        if (e.response?.data) {
          if (e.response.data.message) {
            errorMsg += ': ' + e.response.data.message
          }
          if (e.response.data.errors) {
            errorMsg += '\n详细错误: ' + e.response.data.errors
          }
        } else if (e.message) {
          errorMsg += ': ' + e.message
        }
        
        ElMessage.error(errorMsg)
      } finally {
        this.submitLoading = false
      }
    },

    handleStatusChange: function(command, row) {
      var self = this
      var statusMap = {
        '1': '启用',
        '0': '停用',
        '-1': '结束'
      }
      var action = statusMap[command] || '更新'

      ElMessageBox.confirm(
        '确定要' + action + '活动 "' + row.name + '" 吗？',
        '确认操作',
        { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
      ).then(async function() {
        try {
          await axios.put('/api/seckill/activities/' + row.id + '/status', { status: parseInt(command) })
          ElMessage.success('状态更新成功')
          self.loadActivities()
        } catch (e) {
          ElMessage.error('状态更新失败')
        }
      }).catch(function() {})
    },

    handleDelete: async function(id) {
      try {
        await axios.delete('/api/seckill/activities/' + id)
        ElMessage.success('活动删除成功')
        this.loadActivities()
      } catch (e) {
        ElMessage.error('删除失败')
      }
    },

    handleBatchDelete: function() {
      var self = this
      if (self.selectedActivities.length === 0) {
        ElMessage.warning('请先选择要删除的活动')
        return
      }

      ElMessageBox.confirm(
        '确定要删除选中的 ' + self.selectedActivities.length + ' 个活动吗？此操作不可恢复！',
        '批量删除确认',
        { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'error' }
      ).then(async function() {
        try {
          await axios.post('/api/seckill/activities/batch-delete', { ids: self.selectedActivities })
          ElMessage.success('批量删除成功')
          self.selectedActivities = []
          self.loadActivities()
        } catch (e) {
          ElMessage.error('批量删除失败')
        }
      }).catch(function() {})
    },

    viewDetail: async function(row) {
      var self = this
      self.detailDialogVisible = true
      self.detailLoading = true
      self.currentActivity = row

      try {
        var res = await axios.get('/api/seckill/activities/' + row.id + '/products')
        if (res.data && res.data.data) {
          self.activityProducts = res.data.data
        }
      } catch (e) {
        console.error('[Seckill] 加载商品失败:', e)
        self.activityProducts = []
      } finally {
        self.detailLoading = false
      }
    }
  }
}
</script>

<style scoped>
.seckill-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.error-state {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 12px;
  margin: 20px;
}

.error-icon {
  font-size: 64px;
  color: #ef4444;
  margin-bottom: 16px;
}

.error-state h2 {
  color: #1e293b;
  margin: 16px 0 8px;
}

.error-state p {
  color: #64748b;
  margin-bottom: 24px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.stat-icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.active-icon {
  background: linear-gradient(135deg, #dc2626 0%, #ea580c 100%);
  color: white;
}

.waiting-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
  color: white;
}

.revenue-icon {
  background: linear-gradient(135deg, #22c55e 0%, #84cc16 100%);
  color: white;
}

.warning-icon {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
  color: white;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

.table-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.table-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.table-tabs {
  display: flex;
  gap: 8px;
}

.tab {
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.tab:hover {
  background: #f1f5f9;
}

.tab.active {
  background: linear-gradient(135deg, #dc2626 0%, #ea580c 100%);
  color: white;
}

.action-icon {
  font-size: 18px;
  cursor: pointer;
  color: #64748b;
  transition: color 0.2s;
}

.action-icon:hover {
  color: #dc2626;
}

.activity-table {
  margin-top: 16px;
}

.time-cell {
  line-height: 1.6;
}

.time-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #475569;
}

.end-time {
  color: #94a3b8;
  margin-top: 4px;
}

.seckill-price {
  color: #dc2626;
  font-weight: 700;
  font-size: 15px;
}

.pagination-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #e2e8f0;
}

.pagination-info {
  font-size: 13px;
  color: #64748b;
}

.detail-header {
  margin-bottom: 16px;
}

.detail-header h3 {
  margin: 0 0 8px;
  font-size: 18px;
  color: #1e293b;
}

.detail-header p {
  margin: 0 0 12px;
  color: #64748b;
  font-size: 14px;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #64748b;
}

.bottom-section {
  margin-top: 32px;
  padding: 24px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}

.strategy-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.strategy-icon {
  font-size: 40px;
}

.strategy-content h4 {
  margin: 0 0 4px;
  font-size: 16px;
  color: #92400e;
}

.strategy-content p {
  margin: 0;
  font-size: 13px;
  color: #b45309;
}

.strategy-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.strategy-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.strategy-time {
  font-weight: 700;
  color: #1e293b;
  min-width: 120px;
}

.strategy-reason {
  flex: 1;
  margin-left: 16px;
  color: #64748b;
  font-size: 14px;
}
</style>

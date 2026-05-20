<template>
  <AdminLayout>
      <header class="top-header">
        <div class="header-left">
          <span class="header-brand">Pulse Velocity</span>
        </div>
        <div class="header-center">
          <div class="search-box">
            <el-icon><Search /></el-icon>
            <input type="text" placeholder="搜索..." class="search-input" />
          </div>
        </div>
        <div class="header-right">
          <el-icon class="header-icon"><Bell /></el-icon>
          <el-icon class="header-icon"><Setting /></el-icon>
          <div class="header-brand-text">Pulse Velocity</div>
        </div>
      </header>

      <div class="content-area">
        <div class="page-header">
          <div class="page-title-section">
            <div class="page-breadcrumb">仪表盘</div>
            <h1 class="page-title">数据概览</h1>
          </div>
          <div class="page-actions">
            <el-select v-model="timeRange" class="time-select">
              <el-option label="今日" value="today" />
              <el-option label="本周" value="week" />
              <el-option label="本月" value="month" />
              <el-option label="本季度" value="quarter" />
            </el-select>
          </div>
        </div>

        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon-wrap sales-icon">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(12847) }}</div>
              <div class="stat-label">今日订单</div>
              <div class="stat-change positive">
                <el-icon><Top /></el-icon>
                <span>+12.5%</span>
              </div>
            </div>
          </div>

          <div class="stat-card">
            <div class="stat-icon-wrap revenue-icon">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">¥{{ formatNumber(892650) }}</div>
              <div class="stat-label">今日销售额</div>
              <div class="stat-change positive">
                <el-icon><Top /></el-icon>
                <span>+8.3%</span>
              </div>
            </div>
          </div>

          <div class="stat-card">
            <div class="stat-icon-wrap user-icon">
              <el-icon><UserFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(2847) }}</div>
              <div class="stat-label">新增用户</div>
              <div class="stat-change positive">
                <el-icon><Top /></el-icon>
                <span>+15.2%</span>
              </div>
            </div>
          </div>

          <div class="stat-card">
            <div class="stat-icon-wrap activity-icon">
              <el-icon><Lightning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">8</div>
              <div class="stat-label">进行中秒杀</div>
              <div class="stat-change neutral">
                <el-icon><Clock /></el-icon>
                <span>正常</span>
              </div>
            </div>
          </div>
        </div>

        <div class="charts-section">
          <div class="chart-card">
            <div class="chart-header">
              <h3 class="chart-title">销售趋势</h3>
              <div class="chart-tabs">
                <span class="tab active">订单量</span>
                <span class="tab">销售额</span>
              </div>
            </div>
            <div class="chart-content">
              <div class="mini-chart">
                <div class="chart-bars">
                  <div class="bar" style="height: 45%;"><span>一</span></div>
                  <div class="bar" style="height: 62%;"><span>二</span></div>
                  <div class="bar" style="height: 55%;"><span>三</span></div>
                  <div class="bar" style="height: 78%;"><span>四</span></div>
                  <div class="bar" style="height: 85%;"><span>五</span></div>
                  <div class="bar" style="height: 92%;"><span>六</span></div>
                  <div class="bar highlight" style="height: 100%;"><span>日</span></div>
                </div>
              </div>
            </div>
          </div>

          <div class="chart-card">
            <div class="chart-header">
              <h3 class="chart-title">商品分类占比</h3>
            </div>
            <div class="chart-content">
              <div class="category-pie">
                <div class="pie-chart">
                  <div class="pie-segment segment-1"></div>
                  <div class="pie-segment segment-2"></div>
                  <div class="pie-segment segment-3"></div>
                  <div class="pie-segment segment-4"></div>
                  <div class="pie-segment segment-5"></div>
                </div>
                <div class="pie-legend">
                  <div class="legend-item"><span class="legend-color c1"></span><span>数码产品</span><span>35%</span></div>
                  <div class="legend-item"><span class="legend-color c2"></span><span>服饰鞋包</span><span>25%</span></div>
                  <div class="legend-item"><span class="legend-color c3"></span><span>食品饮料</span><span>20%</span></div>
                  <div class="legend-item"><span class="legend-color c4"></span><span>美妆护肤</span><span>12%</span></div>
                  <div class="legend-item"><span class="legend-color c5"></span><span>其他</span><span>8%</span></div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="bottom-section">
          <div class="chart-card wide">
            <div class="chart-header">
              <h3 class="chart-title">热门秒杀活动</h3>
            </div>
            <div class="hot-activities">
              <div class="activity-item" v-for="activity in hotActivities" :key="activity.id">
                <div class="activity-image">
                  <img :src="activity.image" :alt="activity.name" />
                  <div class="discount-tag">{{ activity.discount }}折</div>
                </div>
                <div class="activity-info">
                  <h4 class="activity-name">{{ activity.name }}</h4>
                  <div class="activity-meta">
                    <span class="activity-status" :class="activity.status">{{ activity.statusText }}</span>
                    <span class="activity-participants">{{ activity.participants }}人参与</span>
                  </div>
                  <div class="activity-progress">
                    <div class="progress-bar">
                      <div class="progress-fill" :style="{ width: activity.progress + '%' }"></div>
                    </div>
                    <span class="progress-text">{{ activity.progress }}%</span>
                  </div>
                </div>
                <div class="activity-action">
                  <el-button type="primary" size="small">查看详情</el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
  </AdminLayout>
</template>

<script>
import axios from 'axios'
import AdminLayout from '../layouts/AdminLayout.vue'
import {
  Odometer, Box, Lightning, Document, UserFilled, Plus, Search,
  Bell, Setting, ShoppingCart, Wallet, Top, Clock, MagicStick
} from '@element-plus/icons-vue'

export default {
  name: 'Dashboard',
  components: {
    AdminLayout,
    Odometer, Box, Lightning, Document, UserFilled, Plus, Search,
    Bell, Setting, ShoppingCart, Wallet, Top, Clock, MagicStick
  },
  data() {
    return {
      timeRange: 'today',
      avatarUrl: 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop',
      hotActivities: [
        {
          id: 1,
          name: '夏季数码狂欢节',
          image: 'https://images.unsplash.com/photo-1468495244123-9065247bbb33?w=300&h=200&fit=crop',
          discount: '5',
          status: 'active',
          statusText: '进行中',
          participants: 3256,
          progress: 85
        },
        {
          id: 2,
          name: '服饰新品首发',
          image: 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=300&h=200&fit=crop',
          discount: '6',
          status: 'active',
          statusText: '进行中',
          participants: 1847,
          progress: 62
        },
        {
          id: 3,
          name: '美妆护肤专场',
          image: 'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=300&h=200&fit=crop',
          discount: '4',
          status: 'waiting',
          statusText: '即将开始',
          participants: 0,
          progress: 0
        }
      ]
    }
  },
  methods: {
    formatNumber(num) {
      if (num >= 10000) {
        return (num / 10000).toFixed(1) + '万'
      }
      return num.toLocaleString()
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
  cursor: pointer; color: #64748b; font-size: 14px; font-weight: 500;
  transition: all 0.2s;
}
.nav-item:hover { background: #fff1e6; color: #ea580c; }
.nav-item.active {
  background: linear-gradient(135deg, #fff7ed 0%, #ffedd5 100%);
  color: #c2410c; font-weight: 600;
}
.nav-icon { font-size: 18px; }

.ai-assistant-btn {
  background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
  color: #4f46e5;
  position: relative;
}

.ai-assistant-btn:hover {
  background: linear-gradient(135deg, #c7d2fe 0%, #a5b4fc 100%);
  color: #4338ca;
  box-shadow: 0 4px 15px rgba(99, 102, 241, 0.3);
}

.ai-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: linear-gradient(135deg, #f472b6 0%, #ec4899 100%);
  color: white;
  font-size: 9px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 8px;
  letter-spacing: 0.5px;
  animation: badgePulse 2s ease-in-out infinite;
}

@keyframes badgePulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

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
.user-name { font-size: 13px; font-weight: 600; color: #1e293b; }
.user-role { font-size: 11px; color: #94a3b8; }

.create-btn {
  width: 100%; height: 42px; border-radius: 21px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white; font-weight: 600;
  display: flex; align-items: center; justify-content: center; gap: 6px;
}

.main-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; }

.top-header {
  height: 64px; background: white;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 32px; border-bottom: 1px solid #f3f4f6;
}

.header-brand { font-size: 18px; font-weight: 700; color: #ea580c; }
.header-brand-text { padding-left: 24px; border-left: 1px solid #e2e8f0; font-size: 16px; font-weight: 700; color: #ea580c; }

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

.content-area { flex: 1; overflow-y: auto; padding: 24px 32px; }

.page-header {
  display: flex; justify-content: space-between;
  align-items: flex-end; margin-bottom: 24px;
}
.page-title-section { display: flex; flex-direction: column; gap: 8px; }
.page-breadcrumb { font-size: 12px; color: #2563eb; font-weight: 600; }
.page-title { font-size: 28px; font-weight: 700; color: #1e293b; margin: 0; }

.stats-grid {
  display: grid; grid-template-columns: repeat(4, 1fr);
  gap: 16px; margin-bottom: 24px;
}

.stat-card {
  background: white; border-radius: 16px; padding: 20px;
  display: flex; align-items: center; gap: 16px;
}

.stat-icon-wrap {
  width: 48px; height: 48px; border-radius: 14px;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px; color: white;
}
.sales-icon { background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%); }
.revenue-icon { background: linear-gradient(135deg, #10b981 0%, #059669 100%); }
.user-icon { background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%); }
.activity-icon { background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%); }

.stat-value { font-size: 28px; font-weight: 700; color: #1e293b; }
.stat-label { font-size: 13px; color: #64748b; margin-top: 4px; }
.stat-change { display: flex; align-items: center; gap: 4px; font-size: 12px; font-weight: 600; }
.stat-change.positive { color: #10b981; }
.stat-change.neutral { color: #64748b; }

.charts-section {
  display: grid; grid-template-columns: 1fr 1fr;
  gap: 16px; margin-bottom: 24px;
}

.chart-card {
  background: white; border-radius: 16px; padding: 20px;
}

.chart-header {
  display: flex; justify-content: space-between;
  align-items: center; margin-bottom: 20px;
}
.chart-title { font-size: 16px; font-weight: 600; color: #1e293b; margin: 0; }

.chart-tabs { display: flex; gap: 16px; }
.chart-tabs .tab {
  font-size: 13px; color: #64748b; cursor: pointer;
  padding: 6px 16px; border-radius: 16px;
}
.chart-tabs .tab.active {
  background: #fef3c7; color: #d97706; font-weight: 600;
}

.mini-chart { padding: 20px 0; }
.chart-bars {
  display: flex; justify-content: space-around; align-items: flex-end;
  height: 120px; gap: 8px;
}
.bar {
  flex: 1; background: linear-gradient(180deg, #f97316 0%, #fb923c 100%);
  border-radius: 8px 8px 0 0;
  display: flex; flex-direction: column; align-items: center;
  position: relative;
}
.bar span {
  position: absolute; bottom: -24px; font-size: 12px; color: #94a3b8;
}
.bar.highlight {
  background: linear-gradient(180deg, #ea580c 0%, #f97316 100%);
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.4);
}

.category-pie {
  display: flex; align-items: center; gap: 32px;
  padding: 20px 0;
}

.pie-chart {
  width: 120px; height: 120px; border-radius: 50%;
  background: conic-gradient(
    #f97316 0deg 126deg,
    #3b82f6 126deg 216deg,
    #10b981 216deg 288deg,
    #8b5cf6 288deg 331.2deg,
    #6b7280 331.2deg 360deg
  );
  position: relative;
}
.pie-chart::before {
  content: ''; position: absolute; top: 50%; left: 50%;
  width: 70px; height: 70px; background: white; border-radius: 50%;
  transform: translate(-50%, -50%);
}

.pie-legend {
  flex: 1; display: flex; flex-direction: column; gap: 12px;
}
.legend-item {
  display: flex; align-items: center; gap: 10px; font-size: 13px;
}
.legend-color { width: 12px; height: 12px; border-radius: 3px; }
.legend-color.c1 { background: #f97316; }
.legend-color.c2 { background: #3b82f6; }
.legend-color.c3 { background: #10b981; }
.legend-color.c4 { background: #8b5cf6; }
.legend-color.c5 { background: #6b7280; }
.legend-item span:last-child { margin-left: auto; color: #94a3b8; font-weight: 600; }

.bottom-section { margin-bottom: 24px; }
.chart-card.wide { grid-column: span 2; }

.hot-activities { display: flex; flex-direction: column; gap: 16px; }

.activity-item {
  display: flex; align-items: center; gap: 20px; padding: 20px;
  background: #fafafa; border-radius: 16px;
}

.activity-image { position: relative; width: 120px; height: 80px; border-radius: 12px; overflow: hidden; }
.activity-image img { width: 100%; height: 100%; object-fit: cover; }
.discount-tag {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: linear-gradient(to top, rgba(234,88,12,0.9) 0%, transparent 100%);
  color: white; padding: 15px 10px 5px; font-size: 20px; font-weight: 800;
}

.activity-info { flex: 1; }
.activity-name { font-size: 16px; font-weight: 700; color: #1e293b; margin: 0 0 10px; }
.activity-meta { display: flex; gap: 16px; font-size: 13px; color: #94a3b8; margin-bottom: 12px; }
.activity-status {
  padding: 4px 12px; border-radius: 12px; font-weight: 600;
}
.activity-status.active { background: #dcfce7; color: #166534; }
.activity-status.waiting { background: #fef3c7; color: #92400e; }

.activity-progress { display: flex; align-items: center; gap: 12px; }
.progress-bar { flex: 1; height: 6px; background: #e5e7eb; border-radius: 3px; overflow: hidden; }
.progress-fill {
  height: 100%; background: linear-gradient(90deg, #f97316 0%, #ea580c 100%);
  border-radius: 3px;
}
.progress-text { font-size: 12px; color: #f97316; font-weight: 600; }

.activity-action .el-button {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  border: none; border-radius: 12px;
}
</style>
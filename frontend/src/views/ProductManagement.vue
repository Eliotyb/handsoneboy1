<template>
  <AdminLayout>
      <header class="top-header">
        <div class="header-search">
          <el-icon class="search-icon"><Search /></el-icon>
          <input type="text" placeholder="搜索商品..." class="search-input" />
        </div>
        <div class="header-actions">
          <el-icon class="action-icon"><Bell /></el-icon>
          <el-icon class="action-icon"><Setting /></el-icon>
          <div class="header-brand"><span>Pulse Velocity</span></div>
        </div>
      </header>

      <div class="content-area">
        <div class="page-header">
          <div class="page-title-section">
            <div class="page-breadcrumb">商品管理</div>
            <h1 class="page-title">商品列表</h1>
          </div>
          <div class="page-actions">
            <el-button type="primary" @click="showAddModal = true">
              <el-icon><Plus /></el-icon>添加商品
            </el-button>
          </div>
        </div>

        <div class="filter-bar">
          <el-select v-model="filterCategory" placeholder="选择分类" class="filter-select">
            <el-option label="全部" value="" />
            <el-option label="数码产品" value="digital" />
            <el-option label="服饰鞋包" value="fashion" />
            <el-option label="食品饮料" value="food" />
            <el-option label="美妆护肤" value="beauty" />
          </el-select>
          <el-select v-model="filterStatus" placeholder="选择状态" class="filter-select">
            <el-option label="全部" value="" />
            <el-option label="上架" value="active" />
            <el-option label="下架" value="inactive" />
          </el-select>
          <el-date-picker v-model="filterDate" type="date" placeholder="选择日期" class="filter-date" />
        </div>

        <el-table :data="products" border class="product-table">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="商品图片" width="120">
            <template #default="scope">
              <img :src="scope.row.image" class="product-image" />
            </template>
          </el-table-column>
          <el-table-column prop="name" label="商品名称" />
          <el-table-column prop="category" label="分类" />
          <el-table-column prop="price" label="原价" width="100">
            <template #default="scope">¥{{ scope.row.price.toLocaleString() }}</template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="80" />
          <el-table-column prop="sales" label="销量" width="80" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'active' ? 'success' : 'warning'">
                {{ scope.row.status === 'active' ? '上架' : '下架' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160" />
          <el-table-column label="操作" width="160">
            <template #default="scope">
              <el-button size="small" @click="editProduct(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteProduct(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-bar">
          <el-pagination layout="prev, pager, next, jumper" :total="100" />
        </div>
      </div>

    <el-dialog title="添加商品" v-model="showAddModal" width="600px">
      <el-form :model="productForm" class="add-form">
        <el-form-item label="商品名称">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类">
          <el-select v-model="productForm.category">
            <el-option label="数码产品" value="数码产品" />
            <el-option label="服饰鞋包" value="服饰鞋包" />
            <el-option label="食品饮料" value="食品饮料" />
            <el-option label="美妆护肤" value="美妆护肤" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品价格">
          <el-input v-model="productForm.price" type="number" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input v-model="productForm.stock" type="number" placeholder="请输入库存" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="productForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script>
import { Search, Bell, Setting, Plus, Grid, Lightning, UserFilled, Box, Document } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import AdminLayout from '../layouts/AdminLayout.vue'

export default {
  name: 'ProductManagement',
  components: { Search, Bell, Setting, Plus, Grid, Lightning, UserFilled, Box, Document, AdminLayout },
  data() {
    return {
      showAddModal: false,
      filterCategory: '',
      filterStatus: '',
      filterDate: '',
      productForm: {
        name: '',
        category: '',
        price: 0,
        stock: 0,
        description: ''
      },
      products: [
        { id: 1, name: 'iPhone 15 Pro', category: '数码产品', price: 7999, stock: 100, sales: 3256, status: 'active', image: 'https://images.unsplash.com/photo-1592750435968-9a8e1b5b84f2?w=200&h=200&fit=crop', createTime: '2024-01-15 10:30:00' },
        { id: 2, name: 'AirPods Pro 2', category: '数码产品', price: 1899, stock: 200, sales: 1847, status: 'active', image: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop', createTime: '2024-01-14 09:15:00' },
        { id: 3, name: 'Nike运动鞋', category: '服饰鞋包', price: 899, stock: 500, sales: 5621, status: 'active', image: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=200&h=200&fit=crop', createTime: '2024-01-13 14:20:00' },
        { id: 4, name: '雅诗兰黛面霜', category: '美妆护肤', price: 599, stock: 300, sales: 2847, status: 'inactive', image: 'https://images.unsplash.com/photo-1620916566398-37f467252540?w=200&h=200&fit=crop', createTime: '2024-01-12 11:00:00' },
        { id: 5, name: '可口可乐礼盒', category: '食品饮料', price: 68, stock: 1000, sales: 8934, status: 'active', image: 'https://images.unsplash.com/photo-1554866585-cd9485f8ff4f?w=200&h=200&fit=crop', createTime: '2024-01-11 16:45:00' }
      ]
    }
  },
  methods: {
    saveProduct() {
      if (!this.productForm.name) {
        ElMessage.error('请输入商品名称')
        return
      }
      this.showAddModal = false
      ElMessage.success('商品添加成功')
      this.productForm = { name: '', category: '', price: 0, stock: 0, description: '' }
    },
    editProduct(row) {
      ElMessage.info(`编辑商品: ${row.name}`)
    },
    deleteProduct(row) {
      ElMessageBox.confirm('确定删除此商品吗？', '提示', { type: 'warning' })
        .then(() => {
          ElMessage.success('删除成功')
        }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.admin-dashboard { display: flex; min-height: 100vh; background: linear-gradient(135deg, #f8fafc 0%, #fff7f5 100%); }
.sidebar { width: 260px; background: white; border-right: 1px solid #f0f0f0; padding: 32px 20px; display: flex; flex-direction: column; }
.sidebar-header { margin-bottom: 40px; }
.brand-name { font-size: 20px; font-weight: 800; color: #1e293b; }
.brand-tag { font-size: 11px; color: #f97316; }
.sidebar-nav { flex: 1; display: flex; flex-direction: column; gap: 8px; }
.nav-item { display: flex; align-items: center; gap: 14px; padding: 14px 16px; border-radius: 12px; cursor: pointer; color: #64748b; font-size: 14px; }
.nav-item:hover { background: #fff1e6; color: #f97316; }
.nav-item.active { background: linear-gradient(135deg, #fff7ed 0%, #ffedd5 100%); color: #c2410c; border-left: 3px solid #ea580c; }
.nav-icon { font-size: 20px; }
.main-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.top-header { height: 72px; background: white; border-bottom: 1px solid #f3f4f6; display: flex; align-items: center; justify-content: space-between; padding: 0 40px; }
.header-search { display: flex; align-items: center; background: #f8fafc; border-radius: 24px; padding: 10px 18px; gap: 10px; width: 320px; }
.search-icon { color: #94a3b8; font-size: 18px; }
.search-input { flex: 1; border: none; background: transparent; font-size: 14px; outline: none; }
.header-actions { display: flex; align-items: center; gap: 24px; }
.action-icon { font-size: 22px; color: #475569; cursor: pointer; }
.action-icon:hover { color: #f97316; }
.header-brand { padding-left: 24px; border-left: 1px solid #e2e8f0; }
.header-brand span { font-size: 16px; font-weight: 700; color: #f97316; }
.content-area { flex: 1; overflow-y: auto; padding: 32px 40px; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 28px; }
.page-title-section { display: flex; flex-direction: column; gap: 8px; }
.page-breadcrumb { font-size: 12px; color: #2563eb; font-weight: 600; }
.page-title { font-size: 32px; font-weight: 800; color: #1e293b; margin: 0; }
.filter-bar { display: flex; gap: 16px; margin-bottom: 20px; }
.filter-select { width: 160px; }
.filter-date { width: 200px; }
.product-table { background: white; border-radius: 16px; overflow: hidden; }
.product-image { width: 60px; height: 60px; border-radius: 8px; object-fit: cover; }
.pagination-bar { display: flex; justify-content: center; margin-top: 24px; }
.add-form { padding: 20px 0; }
</style>

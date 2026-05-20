<template>
  <div class="mobile-favorites">
    <div class="favorites-header">
      <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
      <h1 class="header-title">我的收藏</h1>
      <span class="manage-btn" @click="isManaging = !isManaging">
        {{ isManaging ? '完成' : '管理' }}
      </span>
    </div>

    <!-- 空状态 -->
    <div v-if="favorites.length === 0 && !isLoading" class="empty-state">
      <div class="empty-icon-wrapper">
        <el-icon class="empty-icon"><Star /></el-icon>
      </div>
      <h2 class="empty-title">暂无收藏</h2>
      <p class="empty-desc">去发现心仪的商品，点击❤️即可收藏</p>
      <button class="go-shop-btn" @click="$router.push('/mobile/home')">
        去逛逛
      </button>
    </div>

    <!-- 收藏列表 -->
    <div v-else class="favorites-content">
      <div class="filter-tabs">
        <span 
          v-for="tab in filterTabs" 
          :key="tab.value"
          class="filter-tab"
          :class="{ active: activeFilter === tab.value }"
          @click="activeFilter = tab.value"
        >{{ tab.label }}</span>
      </div>

      <div class="favorites-list">
        <div 
          v-for="item in filteredFavorites" 
          :key="item.id"
          class="favorite-item"
        >
          <div v-if="isManaging" class="select-box">
            <el-checkbox v-model="item.selected"></el-checkbox>
          </div>

          <img :src="item.image" :alt="item.name" class="item-image" @click="viewProduct(item)" />

          <div class="item-info" @click="viewProduct(item)">
            <h3 class="item-name">{{ item.name }}</h3>
            <p class="item-category">{{ item.category }}</p>
            <div class="price-row">
              <span class="current-price">¥{{ item.price.toFixed(2) }}</span>
              <span v-if="item.originalPrice" class="original-price">¥{{ item.originalPrice.toFixed(2) }}</span>
            </div>
            <div class="meta-row">
              <span class="favorite-time">收藏于 {{ item.favoriteTime }}</span>
              <button class="remove-btn" @click.stop="removeFavorite(item)">取消收藏</button>
            </div>
          </div>

          <button class="add-cart-btn" @click="addToCart(item)">
            <el-icon><ShoppingCart /></el-icon>
          </button>
        </div>
      </div>

      <!-- 批量操作栏 -->
      <div v-if="isManaging && favorites.length > 0" class="batch-actions">
        <label>
          <el-checkbox v-model="selectAll" @change="toggleSelectAll">全选</el-checkbox>
        </label>
        <button class="batch-delete-btn" @click="batchRemove" :disabled="selectedCount === 0">
          删除 ({{ selectedCount }})
        </button>
      </div>

      <!-- 推荐商品 -->
      <div class="recommend-section">
        <h3 class="section-title">猜你还喜欢</h3>
        <div class="recommend-grid">
          <div 
            v-for="product in recommendProducts" 
            :key="product.id"
            class="recommend-card"
            @click="$router.push('/mobile/home')"
          >
            <img :src="product.image" :alt="product.name" class="recommend-img" />
            <p class="recommend-name">{{ product.name }}</p>
            <p class="recommend-price">¥{{ product.price.toFixed(2) }}</p>
          </div>
        </div>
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
  ArrowLeft, Star, HomeFilled, Lightning, ShoppingCart, UserFilled
} from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileFavorites',
  components: {
    ArrowLeft, Star, HomeFilled, Lightning, ShoppingCart, UserFilled,
    AiFloatButton
  },
  data() {
    return {
      isLoading: false,
      isManaging: false,
      selectAll: false,
      activeFilter: 'all',
      favorites: [],
      filterTabs: [
        { label: '全部', value: 'all' },
        { label: '数码产品', value: '数码产品' },
        { label: '服饰鞋包', value: '服饰鞋包' },
        { label: '美妆护肤', value: '美妆护肤' }
      ],
      recommendProducts: []
    }
  },
  computed: {
    filteredFavorites() {
      if (this.activeFilter === 'all') {
        return this.favorites
      }
      return this.favorites.filter(f => f.category === this.activeFilter)
    },
    selectedCount() {
      return this.favorites.filter(f => f.selected).length
    }
  },
  mounted() {
    this.loadFavorites()
    this.loadRecommendProducts()
  },
  methods: {
    async loadFavorites() {
      this.isLoading = true
      try {
        const res = await axios.get('/api/favorites')
        if (res.data && res.data.data && res.data.data.length > 0) {
          this.favorites = res.data.data.map(item => ({
            ...item,
            selected: false,
            favoriteTime: this.formatTime(item.createTime)
          }))
        } else {
          this.favorites = this.getMockFavorites()
        }
      } catch (e) {
        console.log('使用本地数据')
        this.favorites = this.getMockFavorites()
      }
      this.isLoading = false
    },

    getMockFavorites() {
      return [
        {
          id: 1,
          name: '智能手表 S3',
          category: '数码产品',
          price: 1299.00,
          originalPrice: 1499.00,
          image: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=300&h=300&fit=crop',
          favoriteTime: '2024-01-15'
        },
        {
          id: 2,
          name: 'Nike Air Max 270',
          category: '服饰鞋包',
          price: 899.00,
          originalPrice: 1299.00,
          image: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=300&h=300&fit=crop',
          favoriteTime: '2024-01-14'
        },
        {
          id: 3,
          name: 'SK-II神仙水套装',
          category: '美妆护肤',
          price: 1540.00,
          originalPrice: 2080.00,
          image: 'https://images.unsplash.com/photo-1620916566398-37f467252540?w=300&h=300&fit=crop',
          favoriteTime: '2024-01-13'
        }
      ]
    },

    formatTime(timeStr) {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      return `${date.getMonth() + 1}月${date.getDate()}日`
    },

    async removeFavorite(item) {
      try {
        await axios.delete(`/api/favorites/${item.id}`)
        this.$message.success('已取消收藏')
      } catch (e) {}
      
      const index = this.favorites.findIndex(f => f.id === item.id)
      if (index > -1) {
        this.favorites.splice(index, 1)
      }

      // 同步更新localStorage
      let localFav = JSON.parse(localStorage.getItem('favorites') || '[]')
      localFav = localFav.filter(f => f.productId !== item.id)
      localStorage.setItem('favorites', JSON.stringify(localFav))
    },

    batchRemove() {
      const selectedItems = this.favorites.filter(f => f.selected)
      
      this.$confirm(`确定删除选中的 ${selectedItems.length} 个收藏吗？`, '批量删除', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        selectedItems.forEach(item => {
          const index = this.favorites.findIndex(f => f.id === item.id)
          if (index > -1) {
            this.favorites.splice(index, 1)
          }
        })
        
        this.$message.success(`成功删除 ${selectedItems.length} 个收藏`)
        this.isManaging = false
        this.selectAll = false
      }).catch(() => {})
    },

    toggleSelectAll(checked) {
      this.favorites.forEach(item => {
        item.selected = checked
      })
    },

    viewProduct(item) {
      console.log('查看商品:', item)
      this.$message.info(`查看：${item.name}`)
    },

    addToCart(product) {
      let cart = JSON.parse(localStorage.getItem('cart') || '[]')
      const existingItem = cart.find(c => c.productId === product.id)

      if (existingItem) {
        existingItem.quantity += 1
      } else {
        cart.push({
          productId: product.id,
          name: product.name,
          price: product.price,
          image: product.image,
          quantity: 1
        })
      }

      localStorage.setItem('cart', JSON.stringify(cart))
      this.$message.success(`已添加 ${product.name} 到购物车`)
    },

    async loadRecommendProducts() {
      try {
        const res = await axios.get('/api/products', { params: { size: 6 } })
        if (res.data && res.data.data) {
          this.recommendProducts = res.data.data.slice(0, 6).map(p => ({
            id: p.id,
            name: p.name,
            price: parseFloat(p.price),
            image: p.image || `https://images.unsplash.com/photo-${1500000000000 + p.id}?w=200&h=200&fit=crop`
          }))
        }
      } catch (e) {
        this.recommendProducts = [
          { id: 101, name: '无线蓝牙耳机', price: 299.00, image: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop' },
          { id: 102, name: '便携充电宝', price: 159.00, image: 'https://images.unsplash.com/photo-1609091839311-d5365f9fc0c5?w=200&h=200&fit=crop' },
          { id: 103, name: '智能手环', price: 199.00, image: 'https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=200&h=200&fit=crop' }
        ]
      }
    }
  }
}
</script>

<style scoped>
.mobile-favorites {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 80px;
}

.favorites-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
}

.manage-btn {
  font-size: 14px;
  color: #ea580c;
  font-weight: 600;
  cursor: pointer;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 40px;
  text-align: center;
}

.empty-icon-wrapper {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
}

.empty-icon {
  font-size: 56px;
  color: #f59e0b;
}

.empty-title {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px;
}

.empty-desc {
  font-size: 14px;
  color: #94a3b8;
  margin: 0 0 32px;
}

.go-shop-btn {
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 14px 48px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(234, 88, 12, 0.4);
}

.filter-tabs {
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

.favorites-list {
  padding: 12px 16px;
}

.favorite-item {
  display: flex;
  gap: 12px;
  background: white;
  border-radius: 14px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  position: relative;
}

.select-box {
  position: absolute;
  top: 14px;
  left: 14px;
}

.item-image {
  width: 110px;
  height: 110px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
  cursor: pointer;
}

.item-info {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.item-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-category {
  font-size: 11px;
  color: #94a3b8;
  margin: 0 0 8px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 6px;
}

.current-price {
  font-size: 17px;
  font-weight: 700;
  color: #dc2626;
}

.original-price {
  font-size: 12px;
  color: #94a3b8;
  text-decoration: line-through;
}

.meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.favorite-time {
  font-size: 11px;
  color: #94a3b8;
}

.remove-btn {
  background: none;
  border: none;
  color: #ef4444;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.add-cart-btn {
  position: absolute;
  bottom: 14px;
  right: 14px;
  width: 34px;
  height: 34px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
  box-shadow: 0 2px 8px rgba(234, 88, 12, 0.35);
  border: none;
  cursor: pointer;
}

.batch-actions {
  position: fixed;
  bottom: 70px;
  left: 0;
  right: 0;
  background: white;
  padding: 14px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
  z-index: 99;
}

.batch-delete-btn {
  background: #ef4444;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 18px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.batch-delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.recommend-section {
  padding: 20px 16px;
}

.section-title {
  font-size: 17px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 16px;
}

.recommend-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.recommend-card {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
}

.recommend-img {
  width: 100%;
  height: 100px;
  object-fit: cover;
}

.recommend-name {
  font-size: 12px;
  font-weight: 500;
  color: #1e293b;
  margin: 6px 8px 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recommend-price {
  font-size: 13px;
  font-weight: 700;
  color: #dc2626;
  margin: 0 8px 8px;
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

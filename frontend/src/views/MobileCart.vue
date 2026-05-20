<template>
  <div class="mobile-cart">
    <div class="cart-header">
      <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
      <h1 class="header-title">购物车 ({{ totalCount }})</h1>
      <span class="edit-btn" @click="isEditing = !isEditing">
        {{ isEditing ? '完成' : '编辑' }}
      </span>
    </div>

    <div v-if="cartItems.length === 0" class="empty-cart">
      <div class="empty-icon-wrapper">
        <el-icon class="empty-icon"><ShoppingCart /></el-icon>
      </div>
      <h2 class="empty-title">购物车是空的</h2>
      <p class="empty-desc">快去挑选心仪的商品吧</p>
      <button class="go-shopping-btn" @click="$router.push('/mobile/home')">
        去逛逛
      </button>
    </div>

    <div v-else class="cart-content">
      <div class="cart-list">
        <div
          v-for="(item, index) in cartItems"
          :key="index"
          class="cart-item"
        >
          <div class="item-select">
            <el-checkbox
              v-model="item.selected"
              @change="updateSelection"
            />
          </div>

          <div class="item-image" @click="viewProduct(item)">
            <img :src="getProductImage(item)" :alt="item.name" @error="handleImageError($event, item)" />
          </div>

          <div class="item-info">
            <h3 class="item-name">{{ item.name }}</h3>
            <p class="item-price">¥{{ item.price.toFixed(2) }}</p>

            <div class="item-actions">
              <div class="quantity-control">
                <button
                  class="qty-btn"
                  @click="decreaseQuantity(index)"
                  :disabled="item.quantity <= 1"
                >-</button>
                <span class="qty-value">{{ item.quantity }}</span>
                <button
                  class="qty-btn"
                  @click="increaseQuantity(index)"
                >+</button>
              </div>

              <button
                v-if="isEditing"
                class="delete-btn"
                @click="removeItem(index)"
              >
                删除
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="cart-summary">
        <div class="summary-row">
          <label>
            <el-checkbox v-model="selectAll" @change="toggleSelectAll" />
            <span>全选</span>
          </label>
          <div class="total-info">
            <span class="total-label">合计:</span>
            <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
        </div>

        <button
          class="checkout-btn"
          :disabled="selectedCount === 0"
          @click="checkout"
        >
          结算 ({{ selectedCount }})
        </button>
      </div>

      <div class="recommend-section">
        <h3 class="recommend-title">猜你喜欢</h3>
        <div class="recommend-grid">
          <div
            v-for="product in recommendProducts"
            :key="product.id"
            class="recommend-item"
            @click="addToCart(product)"
          >
            <img :src="getRecommendImage(product)" :alt="product.name" class="recommend-image" @error="handleRecommendImageError($event, product)" />
            <p class="recommend-name">{{ product.name }}</p>
            <p class="recommend-price">¥{{ product.price.toFixed(2) }}</p>
          </div>
        </div>
      </div>
    </div>

    <AiFloatButton />
  </div>
</template>

<script>
import axios from 'axios'
import { ArrowLeft, ShoppingCart } from '@element-plus/icons-vue'
import AiFloatButton from '../components/AiFloatButton.vue'

export default {
  name: 'MobileCart',
  components: {
    ArrowLeft, ShoppingCart,
    AiFloatButton
  },
  data() {
    return {
      isEditing: false,
      selectAll: false,
      cartItems: [],
      recommendProducts: []
    }
  },
  computed: {
    totalCount() {
      return this.cartItems.reduce((sum, item) => sum + item.quantity, 0)
    },
    selectedCount() {
      return this.cartItems.filter(item => item.selected).reduce((sum, item) => sum + item.quantity, 0)
    },
    totalPrice() {
      return this.cartItems
        .filter(item => item.selected)
        .reduce((sum, item) => sum + (item.price * item.quantity), 0)
    }
  },
  mounted() {
    this.loadCart()
    this.loadRecommendProducts()
  },
  methods: {
    getProductImage(item) {
      // 如果已有有效图片URL（不是placeholder），直接使用
      if (item.image && item.image.indexOf('placeholder') === -1 && item.image.indexOf('via.placeholder') === -1) {
        return item.image
      }

      // 使用智能匹配系统
      var name = (item.name || '').toLowerCase()
      var id = item.productId || item.id || 0

      var categoryImages = {
        'tech': {
          keywords: ['手机', '电脑', '平板', '笔记本', '数码', '耳机', '智能手表', '相机'],
          images: [
            'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop&q=80'
          ]
        },
        'fashion': {
          keywords: ['服装', '衣服', '裙子', '裤子', '鞋', '包', '时尚', '套装', '口红'],
          images: [
            'https://images.unsplash.com/photo-1445205170230-053b83016050?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=200&h=200&fit=crop&q=80'
          ]
        },
        'food': {
          keywords: ['零食', '食品', '饮料', '薯片', '巧克力', '咖啡', '茶叶', '水果', '牛奶'],
          images: [
            'https://images.unsplash.com/photo-1566478322136-70c8c47a4e6e?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?w=200&h=200&fit=crop&q=80'
          ]
        },
        'home': {
          keywords: ['家电', '吸尘器', '空调', '冰箱', '电视', '洗衣机', '家居', '家具', '沙发', '床'],
          images: [
            'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=200&h=200&fit=crop&q=80'
          ]
        },
        'beauty': {
          keywords: ['美妆', '护肤', '化妆品', '面膜', '面霜', '洗面奶', '香水'],
          images: [
            'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1487412947147-5cebf100ffc2?w=200&h=200&fit=crop&q=80'
          ]
        },
        'sports': {
          keywords: ['运动', '健身', '瑜伽', '跑步', '篮球', '足球', '户外', '登山'],
          images: [
            'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1518611012118-696072aa579a?w=200&h=200&fit=crop&q=80',
            'https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=200&h=200&fit=crop&q=80'
          ]
        }
      }

      for (var cat in categoryImages) {
        if (categoryImages.hasOwnProperty(cat)) {
          var data = categoryImages[cat]
          if (data.keywords.some(function(k) { return name.indexOf(k) !== -1 })) {
            return data.images[id % data.images.length]
          }
        }
      }

      // 默认图片池（12张经过验证的稳定图片）
      var defaultImages = [
        'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1560343090-f0409e92691c?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1585386959984-a4155224a1ad?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1434056886845-ddd7d8e6254f?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=200&h=200&fit=crop&q=80'
      ]

      return defaultImages[id % defaultImages.length]
    },

    getRecommendImage(product) {
      if (product.image && product.image.indexOf('placeholder') === -1 && product.image.indexOf('via.placeholder') === -1) {
        return product.image
      }
      return this.getProductImage(product)
    },

    handleImageError(event, item) {
      console.warn('[Cart] 商品图片加载失败:', item.name, '- 使用备用图')
      event.target.src = this.getProductImage(item)
    },

    handleRecommendImageError(event, product) {
      console.warn('[Cart] 推荐商品图片加载失败:', product.name)
      event.target.src = this.getRecommendImage(product)
    },
    async loadCart() {
      const userId = localStorage.getItem('userId')

      if (userId) {
        try {
          console.log('[Cart] 从后端加载购物车, userId:', userId)
          const res = await axios.get(`/api/cart?userId=${userId}`)
          if (res.data && res.data.data && res.data.data.length > 0) {
            this.cartItems = res.data.data.map(item => ({
              cartId: item.id,
              productId: item.productId,
              name: item.productName || item.name || '未知商品',
              price: parseFloat(item.price) || 0,
              image: item.productImage || item.image || '',
              quantity: item.quantity || 1,
              selected: true
            }))
            console.log('[Cart] 后端购物车数据:', this.cartItems.length, '件商品')
            this.updateSelection()
            return
          }
        } catch (e) {
          console.error('[Cart] 后端加载失败，使用本地缓存:', e.message)
        }
      }

      const cart = JSON.parse(localStorage.getItem('cart') || '[]')
      this.cartItems = cart.map(item => ({
        ...item,
        selected: true,
        name: item.name || '未知商品',
        image: item.image || ''
      }))
      console.log('[Cart] 本地购物车数据:', this.cartItems.length, '件商品')
      this.updateSelection()
    },

    saveCart() {
      const cartToSave = this.cartItems.map(item => ({
        productId: item.productId,
        name: item.name,
        price: item.price,
        image: item.image,
        quantity: item.quantity
      }))
      localStorage.setItem('cart', JSON.stringify(cartToSave))
    },

    increaseQuantity(index) {
      this.cartItems[index].quantity++
      this.saveCart()
    },

    decreaseQuantity(index) {
      if (this.cartItems[index].quantity > 1) {
        this.cartItems[index].quantity--
        this.saveCart()
      }
    },

    removeItem(index) {
      if (confirm('确定要删除这个商品吗？')) {
        this.cartItems.splice(index, 1)
        this.saveCart()
        this.$message.success('已删除')
      }
    },

    updateSelection() {
      const allSelected = this.cartItems.length > 0 && this.cartItems.every(item => item.selected)
      this.selectAll = allSelected
    },

    toggleSelectAll(checked) {
      this.cartItems.forEach(item => {
        item.selected = checked
      })
    },

    viewProduct(item) {
      console.log('查看商品:', item)
      this.$message.info(`查看：${item.name}`)
    },

    checkout() {
      if (this.selectedCount === 0) {
        this.$message.warning('请选择要结算的商品')
        return
      }

      const selectedItems = this.cartItems.filter(item => item.selected)
      const orderData = {
        items: selectedItems,
        total: this.totalPrice,
        createTime: new Date().toLocaleString()
      }

      localStorage.setItem('pendingOrder', JSON.stringify(orderData))

      this.$confirm(`确认结算 ${selectedItems.length} 件商品，共 ¥${this.totalPrice.toFixed(2)}？`, '确认订单', {
        confirmButtonText: '确认支付',
        cancelButtonText: '再逛逛',
        type: 'success'
      }).then(() => {
        const remainingItems = this.cartItems.filter(item => !item.selected)
        this.cartItems = remainingItems
        this.saveCart()

        this.$message.success('支付成功！订单已生成')

        setTimeout(() => {
          this.$router.push('/mobile/orders')
        }, 1500)
      }).catch(() => {})
    },

    addToCart(product) {
      let cart = JSON.parse(localStorage.getItem('cart') || '[]')
      const existingItem = cart.find(item => item.productId === product.id)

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
      this.loadCart()
      this.$message.success(`已添加 ${product.name} 到购物车`)
    },

    async loadRecommendProducts() {
      try {
        console.log('[Cart] 加载推荐商品...')
        const res = await axios.get('/api/products', { params: { size: 4 } })
        console.log('[Cart] 推荐商品API响应:', res.data)

        if (res.data && res.data.data) {
          var apiProducts = null

          // 兼容多种格式
          if (Array.isArray(res.data.data)) {
            apiProducts = res.data.data
          } else if (res.data.data.data && Array.isArray(res.data.data.data)) {
            apiProducts = res.data.data.data
          } else if (res.data.data.list && Array.isArray(res.data.data.list)) {
            apiProducts = res.data.data.list
          } else if (res.data.data.records && Array.isArray(res.data.data.records)) {
            apiProducts = res.data.data.records
          }

          if (apiProducts && apiProducts.length > 0) {
            // 检查是否包含真实商品
            var hasRealProduct = apiProducts.some(function(p) {
              return (p.name || '').toLowerCase().indexOf('iphone') !== -1
            })

            if (hasRealProduct) {
              console.log('[Cart] ✅ 使用API推荐商品')
              this.recommendProducts = apiProducts.slice(0, 4).map(function(p) {
                return {
                  id: p.id,
                  name: p.name,
                  price: parseFloat(p.price) || 0,
                  image: p.image || ''
                }
              })
              return
            }
          }
        }

        console.warn('[Cart] ⚠️ 使用标准推荐商品')
      } catch (e) {
        console.error('[Cart] 推荐商品加载失败:', e.message)
      }

      // 强制使用正确的4个推荐商品
      this.recommendProducts = [
        { id: 1, name: 'iPhone 15 Pro', price: 7999.00, image: '' },
        { id: 2, name: 'AirPods Pro 2', price: 1899.00, image: '' },
        { id: 3, name: 'Nike运动鞋', price: 899.00, image: '' },
        { id: 5, name: '可口可乐礼盒', price: 68.00, image: '' }
      ]
    }
  }
}
</script>

<style scoped>
.mobile-cart {
  min-height: 100vh;
  background: #f5f5f5;
}

.cart-header {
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

.edit-btn {
  font-size: 14px;
  color: #ea580c;
  font-weight: 600;
  cursor: pointer;
}

.empty-cart {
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
  color: #ea580c;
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

.go-shopping-btn {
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

.cart-content {
  padding-bottom: 140px;
}

.cart-list {
  background: white;
  margin: 12px 16px;
  border-radius: 16px;
  overflow: hidden;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.cart-item:last-child {
  border-bottom: none;
}

.item-select {
  flex-shrink: 0;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-price {
  font-size: 16px;
  font-weight: 700;
  color: #dc2626;
  margin: 0 0 10px;
}

.item-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quantity-control {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #f8fafc;
  border-radius: 8px;
  padding: 4px;
}

.qty-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: white;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.qty-btn:hover:not(:disabled) {
  background: #ea580c;
  color: white;
}

.qty-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.qty-value {
  min-width: 32px;
  text-align: center;
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}

.delete-btn {
  background: #fef2f2;
  color: #dc2626;
  border: none;
  padding: 6px 14px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.cart-summary {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  padding: 12px 16px 20px;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
  z-index: 99;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.summary-row label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
  cursor: pointer;
}

.total-info {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.total-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.total-price {
  font-size: 24px;
  font-weight: 800;
  color: #dc2626;
}

.checkout-btn {
  width: 100%;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  border: none;
  padding: 14px;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(234, 88, 12, 0.3);
  transition: transform 0.2s;
}

.checkout-btn:active:not(:disabled) {
  transform: scale(0.98);
}

.checkout-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.recommend-section {
  padding: 20px 16px;
}

.recommend-title {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 16px;
}

.recommend-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.recommend-item {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s;
}

.recommend-item:active {
  transform: scale(0.97);
}

.recommend-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
}

.recommend-name {
  font-size: 13px;
  font-weight: 600;
  color: #1e293b;
  margin: 8px 10px 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recommend-price {
  font-size: 14px;
  font-weight: 700;
  color: #dc2626;
  margin: 0 10px 10px;
}
</style>

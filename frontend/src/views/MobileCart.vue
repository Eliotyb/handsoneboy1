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
      <button class="go-shopping-btn" @click="$router.push('/mobile/shop')">
        🛍️ 去逛逛
      </button>
    </div>

    <div v-else class="cart-content">
      <div class="cart-list">
        <transition-group name="cart-list">
          <div
            v-for="(item, index) in cartItems"
            :key="'cart-' + (item.cartId || item.productId || index)"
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
              <div class="item-quantity-badge" v-if="item.quantity > 1">
                ×{{ item.quantity }}
              </div>
            </div>

            <div class="item-info">
              <h3 class="item-name">{{ item.name }}</h3>
              <p class="item-price">¥{{ formatPrice(item.price) }}</p>
              <p class="item-subtotal" v-if="item.quantity > 1">
                小计: ¥{{ formatPrice(parseFloat(item.price) * item.quantity) }}
              </p>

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
        </transition-group>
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
          💳 结算 ({{ selectedCount }})
        </button>
      </div>

      <div class="recommend-section">
        <h3 class="recommend-title">猜你喜欢</h3>
        <div class="recommend-grid">
          <div
            v-for="product in recommendProducts"
            :key="product.id"
            class="recommend-item"
            @click="buyFromCart(product)"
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
        .reduce((sum, item) => sum + (parseFloat(item.price) * item.quantity), 0)
    }
  },
  mounted() {
    // 1. 检查是否有从商城跳转过来的商品参数
    this.checkAndAddFromUrlParams()

    // 2. 加载购物车数据（优先本地，确保立即显示）
    this.loadCart()

    // 3. 加载推荐商品
    this.loadRecommendProducts()
  },
  methods: {
    checkAndAddFromUrlParams() {
      try {
        const addProductParam = this.$route.query.addProduct

        if (addProductParam) {
          console.log('[Cart] 🎯 检测到从商城跳转的商品参数')

          const newProduct = JSON.parse(decodeURIComponent(addProductParam))
          console.log('[Cart] 新增商品:', newProduct)

          // 立即添加到本地购物车
          let cart = JSON.parse(localStorage.getItem('cart') || '[]')

          const existingIndex = cart.findIndex(item => item.productId === newProduct.productId)

          if (existingIndex >= 0) {
            cart[existingIndex].quantity += (newProduct.quantity || 1)
            console.log('[Cart] ✅ 已有商品，数量+1:', cart[existingIndex].name)
          } else {
            cart.push({
              ...newProduct,
              selected: true,
              addedAt: new Date().toISOString()
            })
            console.log('[Cart] ✅ 新商品已添加:', newProduct.name)
          }

          localStorage.setItem('cart', JSON.stringify(cart))

          // 清除URL参数（避免刷新重复添加）
          this.$router.replace({ query: {} })

          this.$message.success(`🛒 ${newProduct.name} 已加入购物车`)
        }
      } catch (e) {
        console.error('[Cart] ❌ 解析URL参数失败:', e.message)
      }
    },

    async loadCart() {
      // 策略：优先使用本地购物车（确保立即显示），然后异步同步后端
      const localCart = JSON.parse(localStorage.getItem('cart') || '[]')

      if (localCart.length > 0) {
        console.log('[Cart] ✅ 使用本地购物车数据:', localCart.length, '件商品')

        this.cartItems = localCart.map(item => ({
          ...item,
          selected: item.selected !== false,
          name: item.name || '未知商品',
          price: parseFloat(item.price) || 0,
          image: item.image || ''
        }))

        this.updateSelection()

        // 异步同步到后端（不阻塞渲染）
        this.syncLocalCartToBackend(localCart)
        return
      }

      // 本地为空，尝试从后端加载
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

            // 同步到本地
            localStorage.setItem('cart', JSON.stringify(this.cartItems))
            return
          }
        } catch (e) {
          console.error('[Cart] 后端加载失败:', e.message)
        }
      }

      // 都没有数据
      console.log('[Cart] 购物车为空')
      this.cartItems = []
      this.updateSelection()
    },

    async syncLocalCartToBackend(localCart) {
      const userId = localStorage.getItem('userId')
      if (!userId || localCart.length === 0) return

      try {
        for (const item of localCart) {
          await axios.post('/api/cart', {
            userId: parseInt(userId),
            productId: item.productId,
            quantity: item.quantity || 1,
            productName: item.name,
            productImage: item.image,
            price: item.price
          })
        }
        console.log('[Cart] ✅ 本地购物车已同步到后端')
      } catch (e) {
        console.warn('[Cart] ⚠️ 后端同步失败（本地缓存仍可用）:', e.message)
      }
    },

    formatPrice(price) {
      return (parseFloat(price) || 0).toFixed(2)
    },

    getProductImage(item) {
      if (item.image && item.image.indexOf('placeholder') === -1 && item.image.indexOf('via.placeholder') === -1) {
        return item.image
      }

      var name = (item.name || '').toLowerCase()
      var id = item.productId || item.id || 0

      var categoryImages = {
        'tech': { keywords: ['手机', '电脑', '平板', '笔记本', '数码', '耳机', '智能手表', '相机'], images: ['https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=200&h=200&fit=crop&q=80', 'https://images.unsplash.com/photo-1498049794561-7780e7231661?w=200&h=200&fit=crop&q=80'] },
        'fashion': { keywords: ['服装', '衣服', '裙子', '鞋', '包'], images: ['https://images.unsplash.com/photo-1445205170230-053b83016050?w=200&h=200&fit=crop&q=80'] },
        'food': { keywords: ['零食', '食品', '饮料', '咖啡'], images: ['https://images.unsplash.com/photo-1566478322136-70c8c47a4e6e?w=200&h=200&fit=crop&q=80'] }
      }

      for (var cat in categoryImages) {
        if (categoryImages[cat].keywords.some(k => name.indexOf(k) !== -1)) {
          return categoryImages[cat].images[id % categoryImages[cat].images.length]
        }
      }

      var defaultImages = [
        'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=200&h=200&fit=crop&q=80',
        'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=200&h=200&fit=crop&q=80'
      ]
      return defaultImages[id % defaultImages.length]
    },

    getRecommendImage(product) {
      if (product.image && product.image.indexOf('placeholder') === -1) {
        return product.image
      }
      return this.getProductImage(product)
    },

    handleImageError(event, item) {
      event.target.src = this.getProductImage(item)
    },

    handleRecommendImageError(event, product) {
      event.target.src = this.getRecommendImage(product)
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
      this.$message.success(`数量已增加到 ${this.cartItems[index].quantity}`)
    },

    decreaseQuantity(index) {
      if (this.cartItems[index].quantity > 1) {
        this.cartItems[index].quantity--
        this.saveCart()
        this.$message.info(`数量已减少到 ${this.cartItems[index].quantity}`)
      } else {
        this.$message.warning('商品数量不能少于1')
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
      this.cartItems.forEach(item => { item.selected = checked })
    },

    viewProduct(item) {
      this.$message.info(`查看：${item.name}`)
    },

    buyFromCart(product) {
      console.log('[Cart] 从购物车推荐购买:', product)

      let cart = JSON.parse(localStorage.getItem('cart') || '[]')
      const existingItem = cart.find(item => item.productId === product.id)

      if (existingItem) {
        existingItem.quantity += 1
      } else {
        cart.push({
          productId: product.id,
          name: product.name,
          price: product.price,
          image: product.image || '',
          quantity: 1
        })
      }

      localStorage.setItem('cart', JSON.stringify(cart))
      this.loadCart()
      this.$message.success(`🛒 已添加 ${product.name} 到购物车`)
    },

    checkout() {
      if (this.selectedCount === 0) {
        this.$message.warning('请选择要结算的商品')
        return
      }

      const selectedItems = this.cartItems.filter(item => item.selected)
      const totalAmount = this.totalPrice

      console.log('[Cart] 开始结算:', selectedItems.length, '件商品, 总计: ¥', totalAmount)

      this.$confirm(
        `确认结算 ${selectedItems.length} 件商品，共 ¥${totalAmount.toFixed(2)}？`,
        '🛒 确认订单',
        {
          confirmButtonText: '💳 确认支付',
          cancelButtonText: '继续购物',
          type: 'success',
          center: true,
          customClass: 'cart-confirm-dialog'
        }
      ).then(() => {
        console.log('[Cart] 用户确认支付')

        const remainingItems = this.cartItems.filter(item => !item.selected)

        this.cartItems = remainingItems
        this.saveCart()

        this.$message({
          message: '✅ 支付成功！订单已生成，感谢您的购买！',
          type: 'success',
          duration: 2000,
          showClose: true
        })

        setTimeout(() => {
          console.log('[Cart] 跳转到订单页面')
          this.$router.push('/mobile/orders')
        }, 1500)
      }).catch((action) => {
        if (action === 'cancel') {
          console.log('[Cart] 用户取消支付，继续购物')
        }
      })
    },

    async loadRecommendProducts() {
      try {
        const res = await axios.get('/api/products', { params: { page: 1, pageSize: 4 } })

        if (res.data && res.data.data) {
          const apiData = res.data.data
          const list = Array.isArray(apiData) ? apiData : (apiData.records || [])

          if (list.length > 0) {
            this.recommendProducts = list.slice(0, 4).map(p => ({
              id: p.id,
              name: p.name,
              price: parseFloat(p.price) || 0,
              image: p.image || ''
            }))
            return
          }
        }
      } catch (e) {
        console.error('[Cart] 推荐商品加载失败:', e.message)
      }

      this.recommendProducts = [
        { id: 1, name: '智能手表', price: 1301.00, image: '' },
        { id: 2, name: '便携蓝牙音箱', price: 600.00, image: '' },
        { id: 7, name: '运动蓝牙耳机', price: 399.00, image: '' },
        { id: 19, name: '可口可乐礼盒', price: 168.00, image: '' }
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
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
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

.item-quantity-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: linear-gradient(135deg, #ea580c 0%, #dc2626 100%);
  color: white;
  font-size: 11px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(234, 88, 12, 0.3);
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
  margin: 0 0 4px;
}

.item-subtotal {
  font-size: 12px;
  color: #64748b;
  margin: 0 0 8px;
  font-weight: 500;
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

.cart-list-enter-active,
.cart-list-leave-active {
  transition: all 0.3s ease;
}

.cart-list-enter-from,
.cart-list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

.cart-list-move {
  transition: transform 0.3s ease;
}
</style>
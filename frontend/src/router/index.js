import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/mobile/login',
    name: 'MobileLogin',
    component: () => import('../views/MobileLogin.vue')
  },
  {
    path: '/mobile/register',
    name: 'MobileRegister',
    component: () => import('../views/MobileRegister.vue')
  },
  {
    path: '/mobile/address',
    name: 'MobileAddress',
    component: () => import('../views/MobileAddress.vue')
  },
  {
    path: '/mobile/home',
    name: 'MobileHome',
    component: () => import('../views/MobileHome.vue')
  },
  {
    path: '/mobile/shop',
    name: 'MobileShop',
    component: () => import('../views/MobileShop.vue')
  },
  {
    path: '/mobile/cart',
    name: 'MobileCart',
    component: () => import('../views/MobileCart.vue')
  },
  {
    path: '/mobile/seckill-success',
    name: 'MobileSeckillSuccess',
    component: () => import('../views/MobileSeckillSuccess.vue')
  },
  {
    path: '/mobile/profile',
    name: 'MobileProfile',
    component: () => import('../views/MobileProfile.vue')
  },
  {
    path: '/mobile/orders',
    name: 'MobileOrders',
    component: () => import('../views/MobileOrders.vue')
  },
  {
    path: '/mobile/favorites',
    name: 'MobileFavorites',
    component: () => import('../views/MobileFavorites.vue')
  },
  {
    path: '/mobile/coupons',
    name: 'MobileCoupons',
    component: () => import('../views/MobileCoupons.vue')
  },
  {
    path: '/mobile/settings',
    name: 'MobileSettings',
    component: () => import('../views/MobileSettings.vue')
  },
  {
    path: '/mobile/vip',
    name: 'MobileVip',
    component: () => import('../views/MobileVip.vue')
  },
  {
    path: '/mobile/seckill',
    name: 'MobileSeckill',
    component: () => import('../views/MobileSeckill.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue')
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('../views/ProductManagement.vue')
  },
  {
    path: '/seckill-activities',
    name: 'SeckillActivities',
    component: () => import('../views/SeckillManagement.vue')
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('../views/OrderManagement.vue')
  },
  {
    path: '/users',
    name: 'Users',
    component: () => import('../views/UserManagement.vue')
  },
  {
    path: '/system-settings',
    name: 'SystemSettings',
    component: () => import('../views/SystemSettings.vue')
  },
  {
    path: '/ai-assistant',
    name: 'AiAssistant',
    component: () => import('../views/AiAssistant.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router

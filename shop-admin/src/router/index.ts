import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { KITCHEN_ROLES, MERCHANT_ROLES, PLATFORM_ROLES, RIDER_ROLES, canAccess, homeOf } from '@/utils/roles'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/Login.vue'),
      meta: { public: true },
    },
    {
      path: '/',
      component: () => import('@/layouts/AdminLayout.vue'),
      children: [
        { path: '', redirect: '/dashboard' },
        { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/Dashboard.vue'), meta: { title: '数据概览', roles: MERCHANT_ROLES } },
        { path: 'products', name: 'Products', component: () => import('@/views/product/ProductList.vue'), meta: { title: '商品管理', roles: MERCHANT_ROLES } },
        { path: 'products/create', name: 'ProductCreate', component: () => import('@/views/product/ProductForm.vue'), meta: { title: '新增商品', roles: MERCHANT_ROLES } },
        { path: 'products/:id/edit', name: 'ProductEdit', component: () => import('@/views/product/ProductForm.vue'), meta: { title: '编辑商品', roles: MERCHANT_ROLES } },
        { path: 'categories', name: 'Categories', component: () => import('@/views/category/CategoryList.vue'), meta: { title: '分类管理', roles: MERCHANT_ROLES } },
        { path: 'orders', name: 'Orders', component: () => import('@/views/order/OrderList.vue'), meta: { title: '订单管理', roles: [...KITCHEN_ROLES, ...RIDER_ROLES] } },
        { path: 'orders/:id', name: 'OrderDetail', component: () => import('@/views/order/OrderDetail.vue'), meta: { title: '订单详情', roles: [...KITCHEN_ROLES, ...RIDER_ROLES] } },
        { path: 'kitchen', name: 'Kitchen', component: () => import('@/views/kitchen/KitchenBoard.vue'), meta: { title: '出餐看板', roles: KITCHEN_ROLES } },
        { path: 'rider', name: 'Rider', component: () => import('@/views/rider/RiderTasks.vue'), meta: { title: '配送任务', roles: RIDER_ROLES } },
        { path: 'refunds', name: 'Refunds', component: () => import('@/views/aftersale/RefundList.vue'), meta: { title: '退款处理', roles: MERCHANT_ROLES } },
        { path: 'reviews', name: 'Reviews', component: () => import('@/views/aftersale/ReviewList.vue'), meta: { title: '顾客评价', roles: MERCHANT_ROLES } },
        { path: 'users', name: 'Users', component: () => import('@/views/user/UserList.vue'), meta: { title: '用户管理', roles: PLATFORM_ROLES } },
        { path: 'coupons', name: 'Coupons', component: () => import('@/views/coupon/CouponList.vue'), meta: { title: '优惠券营销', roles: PLATFORM_ROLES } },
        { path: 'points/rules', name: 'PointRules', component: () => import('@/views/points/PointRuleList.vue'), meta: { title: '积分规则', roles: PLATFORM_ROLES } },
        { path: 'points/products', name: 'PointProducts', component: () => import('@/views/points/PointProductList.vue'), meta: { title: '积分商品', roles: PLATFORM_ROLES } },
        { path: 'points/records', name: 'PointRecords', component: () => import('@/views/points/PointRecordList.vue'), meta: { title: '积分流水', roles: PLATFORM_ROLES } },
        { path: 'points/users', name: 'PointUsers', component: () => import('@/views/points/PointUserList.vue'), meta: { title: '用户积分', roles: PLATFORM_ROLES } },
        { path: 'stores', name: 'Stores', component: () => import('@/views/store/StoreList.vue'), meta: { title: '门店管理', roles: MERCHANT_ROLES } },
        { path: 'banners', name: 'Banners', component: () => import('@/views/banner/BannerList.vue'), meta: { title: 'Banner管理', roles: PLATFORM_ROLES } },
        { path: 'feedbacks', name: 'Feedbacks', component: () => import('@/views/feedback/FeedbackList.vue'), meta: { title: '意见反馈', roles: PLATFORM_ROLES } },
        { path: 'settings', name: 'Settings', component: () => import('@/views/settings/Settings.vue'), meta: { title: '系统设置', roles: PLATFORM_ROLES } },
      ],
    },
  ],
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  if (!to.meta.public && !userStore.isLoggedIn()) {
    return '/login'
  }
  if (to.path === '/login' && userStore.isLoggedIn()) {
    return homeOf(userStore.userInfo?.role)
  }
  const role = userStore.userInfo?.role as string | undefined
  const restricted = [...to.matched].reverse().find(r => Array.isArray(r.meta.roles))
  if (restricted && !canAccess(role, restricted.meta.roles as string[])) {
    return homeOf(role)
  }
})

export default router

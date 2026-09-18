import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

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
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/Dashboard.vue'), meta: { title: '数据概览' } },
        { path: 'products', name: 'Products', component: () => import('@/views/product/ProductList.vue'), meta: { title: '商品管理' } },
        { path: 'products/create', name: 'ProductCreate', component: () => import('@/views/product/ProductForm.vue'), meta: { title: '新增商品' } },
        { path: 'products/:id/edit', name: 'ProductEdit', component: () => import('@/views/product/ProductForm.vue'), meta: { title: '编辑商品' } },
        { path: 'categories', name: 'Categories', component: () => import('@/views/category/CategoryList.vue'), meta: { title: '分类管理' } },
        { path: 'orders', name: 'Orders', component: () => import('@/views/order/OrderList.vue'), meta: { title: '订单管理' } },
        { path: 'orders/:id', name: 'OrderDetail', component: () => import('@/views/order/OrderDetail.vue'), meta: { title: '订单详情' } },
        { path: 'users', name: 'Users', component: () => import('@/views/user/UserList.vue'), meta: { title: '用户管理' } },
        { path: 'coupons', name: 'Coupons', component: () => import('@/views/coupon/CouponList.vue'), meta: { title: '优惠券营销' } },
        { path: 'points/rules', name: 'PointRules', component: () => import('@/views/points/PointRuleList.vue'), meta: { title: '积分规则' } },
        { path: 'points/products', name: 'PointProducts', component: () => import('@/views/points/PointProductList.vue'), meta: { title: '积分商品' } },
        { path: 'points/records', name: 'PointRecords', component: () => import('@/views/points/PointRecordList.vue'), meta: { title: '积分流水' } },
        { path: 'points/users', name: 'PointUsers', component: () => import('@/views/points/PointUserList.vue'), meta: { title: '用户积分' } },
        { path: 'stores', name: 'Stores', component: () => import('@/views/store/StoreList.vue'), meta: { title: '门店管理' } },
        { path: 'banners', name: 'Banners', component: () => import('@/views/banner/BannerList.vue'), meta: { title: 'Banner管理' } },
        { path: 'feedbacks', name: 'Feedbacks', component: () => import('@/views/feedback/FeedbackList.vue'), meta: { title: '意见反馈' } },
        { path: 'settings', name: 'Settings', component: () => import('@/views/settings/Settings.vue'), meta: { title: '系统设置' } },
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
    return '/dashboard'
  }
})

export default router

import request from '@/utils/request'

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

/** 管理员登录 */
export function adminLogin(data: { account: string; password: string; captcha?: string }) {
  return request.post<any, { token: string; userInfo: Record<string, any> }>('/admin/auth/login', data)
}

/** 仪表盘统计 */
export function getDashboardStats() {
  return request.get<any, {
    todayOrders: number
    todayRevenue: number
    todayUsers: number
    pendingOrders: number
    totalProducts: number
    totalUsers: number
  }>('/admin/dashboard/stats')
}

/** 仪表盘图表 */
export function getDashboardCharts(days = 7) {
  return request.get<any, {
    dates: string[]
    revenues: number[]
    orderStatusDistribution: Record<string, number>
    hotProducts: { id: number; name: string; image: string; monthlySales: number; price: number }[]
    recentOrders: { id: number; orderNo: string; payAmount: number; status: string; createdAt: string }[]
  }>('/admin/dashboard/charts', { params: { days } })
}

/** 商品 */
export function getProducts(params: Record<string, any>) {
  return request.get<any, PageResult<any>>('/admin/products', { params })
}
export function getProduct(id: number) {
  return request.get(`/admin/products/${id}`)
}
export function createProduct(data: any) {
  return request.post('/admin/products', data)
}
export function updateProduct(id: number, data: any) {
  return request.put(`/admin/products/${id}`, data)
}
export function deleteProduct(id: number) {
  return request.delete(`/admin/products/${id}`)
}
export function getProductSkus(productId: number) {
  return request.get(`/admin/products/${productId}/skus`)
}
export function createSku(productId: number, data: any) {
  return request.post(`/admin/products/${productId}/skus`, data)
}
export function deleteSku(skuId: number) {
  return request.delete(`/admin/skus/${skuId}`)
}

/** 分类 */
export function getCategories(storeId?: number) {
  return request.get<any, any[]>('/admin/categories', { params: { storeId } })
}
export function createCategory(data: any) {
  return request.post('/admin/categories', data)
}
export function updateCategory(id: number, data: any) {
  return request.put(`/admin/categories/${id}`, data)
}
export function deleteCategory(id: number) {
  return request.delete(`/admin/categories/${id}`)
}

/** 订单 */
export function getOrders(params: Record<string, any>) {
  return request.get<any, PageResult<any>>('/admin/orders', { params })
}
export function getOrder(id: number) {
  return request.get(`/admin/orders/${id}`)
}
export function updateOrderStatus(id: number, status: string) {
  return request.put(`/admin/orders/${id}/status`, { status })
}

/** 用户 */
export function getUsers(params: Record<string, any>) {
  return request.get<any, PageResult<any>>('/admin/users', { params })
}
export function getUser(id: number) {
  return request.get(`/admin/users/${id}`)
}

/** 优惠券 */
export function getCoupons() {
  return request.get<any, any[]>('/admin/coupons')
}
export function createCoupon(data: any) {
  return request.post('/admin/coupons', data)
}
export function updateCoupon(id: number, data: any) {
  return request.put(`/admin/coupons/${id}`, data)
}
export function deleteCoupon(id: number) {
  return request.delete(`/admin/coupons/${id}`)
}

/** Banner */
export function getBanners() {
  return request.get<any, any[]>('/admin/banners')
}
export function createBanner(data: any) {
  return request.post('/admin/banners', data)
}
export function updateBanner(id: number, data: any) {
  return request.put(`/admin/banners/${id}`, data)
}
export function deleteBanner(id: number) {
  return request.delete(`/admin/banners/${id}`)
}

/** 意见反馈 */
export function getFeedbacks(params: Record<string, any>) {
  return request.get<any, PageResult<any>>('/admin/feedbacks', { params })
}
export function processFeedback(id: number, data: { status: string; adminReply?: string }) {
  return request.put(`/admin/feedbacks/${id}`, data)
}
export function deleteFeedback(id: number) {
  return request.delete(`/admin/feedbacks/${id}`)
}

/** 积分管理 */
export function getPointRules() {
  return request.get<any, any[]>('/admin/points/rules')
}
export function updatePointRule(id: number, data: any) {
  return request.put(`/admin/points/rules/${id}`, data)
}
export function getPointProducts() {
  return request.get<any, any[]>('/admin/points/products')
}
export function createPointProduct(data: any) {
  return request.post('/admin/points/products', data)
}
export function updatePointProduct(id: number, data: any) {
  return request.put(`/admin/points/products/${id}`, data)
}
export function deletePointProduct(id: number) {
  return request.delete(`/admin/points/products/${id}`)
}
export function getPointRecords(params: Record<string, any>) {
  return request.get<any, PageResult<any>>('/admin/points/records', { params })
}
export function getAdminUserPoints(userId: number) {
  return request.get<any, any>(`/admin/points/users/${userId}`)
}
export function adminAddUserPoints(userId: number, data: { points: number; remark?: string }) {
  return request.post(`/admin/points/users/${userId}/add`, data)
}
export function adminReduceUserPoints(userId: number, data: { points: number; remark?: string }) {
  return request.post(`/admin/points/users/${userId}/reduce`, data)
}

/** 门店 */
export function getStores() {
  return request.get<any, any[]>('/admin/stores')
}
export function createStore(data: any) {
  return request.post('/admin/stores', data)
}
export function updateStore(id: number, data: any) {
  return request.put(`/admin/stores/${id}`, data)
}
export function deleteStore(id: number) {
  return request.delete(`/admin/stores/${id}`)
}

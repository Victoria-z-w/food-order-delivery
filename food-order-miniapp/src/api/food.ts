import type {
  IAddress,
  IBanner,
  ICartItem,
  ICategory,
  IOrder,
  IPointProduct,
  IPointRecord,
  IPointsSummary,
  IProduct,
  IProductDetail,
  IStore,
  ICoupon,
  IUserCoupon,
  IUserCouponItem,
  IUserProfile,
  IWxLoginRes,
} from '@/types/food'
import { http } from '@/http/http'

/** 微信登录 */
export function wxLoginApi(data: { code: string; nickname?: string; avatar?: string }) {
  return http.post<IWxLoginRes>('/api/auth/wx-login', data)
}

export function logoutApi() {
  return http.post<void>('/api/auth/logout', {}, undefined, undefined, { hideErrorToast: true })
}

/** 获取用户资料 */
export function getUserProfile() {
  return http.get<IUserProfile>('/api/user/profile')
}

/** 门店列表 */
export function getStores() {
  return http.get<IStore[]>('/api/stores')
}

/** Banner 列表 */
export function getBanners(storeId?: number) {
  return http.get<IBanner[]>('/api/banners', storeId ? { storeId } : undefined)
}

/** 分类列表 */
export function getCategories(storeId?: number) {
  return http.get<ICategory[]>('/api/categories', storeId ? { storeId } : undefined)
}

/** 商品列表 */
export function getProducts(params?: { storeId?: number; categoryId?: number; tag?: string }) {
  return http.get<IProduct[]>('/api/products', params)
}

/** 商品详情 */
export function getProductDetail(id: number) {
  return http.get<IProductDetail>(`/api/products/${id}`)
}

/** 搜索商品 */
export function searchProducts(keyword: string, storeId?: number) {
  return http.get<IProduct[]>('/api/products/search', { keyword, storeId })
}

/** 购物车列表 */
export function getCart() {
  return http.get<ICartItem[]>('/api/cart')
}

/** 加入购物车 */
export function addToCart(data: { productId: number; skuId?: number; quantity: number }) {
  return http.post<ICartItem>('/api/cart', data)
}

/** 更新购物车数量 */
export function updateCartItem(id: number, quantity: number) {
  return http.put<ICartItem>(`/api/cart/${id}`, { quantity })
}

/** 删除购物车项 */
export function removeCartItem(id: number) {
  return http.delete<void>(`/api/cart/${id}`)
}

/** 清空购物车 */
export function clearCart() {
  return http.delete<void>('/api/cart')
}

/** 创建订单 */
export function createOrder(data: {
  storeId: number
  deliveryType: string
  addressId?: number
  userCouponId?: number
  remark?: string
  items?: { productId: number; skuId?: number; quantity: number }[]
}) {
  return http.post<IOrder>('/api/orders', data)
}

/** 订单列表 */
export function getOrders(status?: string) {
  return http.get<IOrder[]>('/api/orders', status ? { status } : undefined)
}

/** 订单详情 */
export function getOrderDetail(id: number) {
  return http.get<IOrder>(`/api/orders/${id}`)
}

/** 取消订单 */
export function cancelOrder(id: number) {
  return http.post<IOrder>(`/api/orders/${id}/cancel`)
}

/** 支付订单 */
export function payOrder(id: number, useCoupon = false) {
  return http.post<IOrder>(`/api/orders/${id}/pay`, undefined, { useCoupon })
}

/** 确认收货 */
export function confirmOrder(id: number) {
  return http.post<IOrder>(`/api/orders/${id}/confirm`)
}

/** 申请退款 */
export function applyRefund(id: number, data: { reasonType: string, amount?: number, description: string }) {
  return http.post<IOrder>(`/api/orders/${id}/refund`, data)
}

/** 申请平台介入 */
export function escalateRefund(id: number) {
  return http.post<IOrder>(`/api/orders/${id}/refund/platform`)
}

/** 评价订单 */
export function reviewOrder(id: number, data: { productScore: number, storeScore: number, content?: string }) {
  return http.post(`/api/orders/${id}/review`, data)
}

/** 地址列表 */
export function getAddresses() {
  return http.get<IAddress[]>('/api/addresses')
}

/** 新增地址 */
export function createAddress(data: Partial<IAddress>) {
  return http.post<IAddress>('/api/addresses', data)
}

/** 更新地址 */
export function updateAddress(id: number, data: Partial<IAddress>) {
  return http.put<IAddress>(`/api/addresses/${id}`, data)
}

/** 删除地址 */
export function deleteAddress(id: number) {
  return http.delete<void>(`/api/addresses/${id}`)
}

/** 收藏列表 */
export function getFavorites() {
  return http.get<IProduct[]>('/api/favorites')
}

/** 添加收藏 */
export function addFavorite(productId: number) {
  return http.post<void>(`/api/favorites/${productId}`)
}

/** 取消收藏 */
export function removeFavorite(productId: number) {
  return http.delete<void>(`/api/favorites/${productId}`)
}

/** 可领取优惠券 */
export function listAvailableCoupons() {
  return http.get<ICoupon[]>('/api/coupons')
}

/** 领取优惠券 */
export function receiveCoupon(couponId: number) {
  return http.post<void>(`/api/coupons/${couponId}/receive`)
}

/** 用户优惠券 */
export function getUserCoupons(status?: string) {
  return http.get<IUserCouponItem[]>('/api/user/coupons', status ? { status } : undefined)
}

/** 提交意见反馈 */
export function submitFeedback(data: { content: string; contact?: string; productId?: number }) {
  return http.post<void>('/api/feedback', data)
}

/** 积分概览 */
export function getPointsSummary() {
  return http.get<IPointsSummary>('/api/points')
}

/** 积分流水 */
export function getPointRecords(params?: { page?: number; size?: number }) {
  return http.get<IPointRecord[]>('/api/points/records', params)
}

/** 积分商城商品 */
export function getPointProducts() {
  return http.get<IPointProduct[]>('/api/points/products')
}

/** 积分兑换 */
export function exchangePointProduct(id: number) {
  return http.post<void>(`/api/points/exchange/${id}`)
}

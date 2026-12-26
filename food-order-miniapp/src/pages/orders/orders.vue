<script lang="ts" setup>
import type { IOrder } from '@/types/food'
import { confirmOrder, getOrders, payOrder } from '@/api/food'
import { ensureLogin } from '@/utils/auth'
import { formatPrice, getOrderStatusClass, getOrderStatusText, resolveImageUrl } from '@/utils/food'

defineOptions({
  name: 'Orders',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '我的订单',
  },
})

type FilterTab = '全部' | '待付款' | '进行中' | '已完成'

const IN_PROGRESS = new Set([
  'PAID', 'ACCEPTED', 'PREPARING', 'READY', 'ASSIGNED', 'WAIT_PICKUP', 'DELIVERING', 'DELIVERED', 'REFUNDING',
])

const tabs: FilterTab[] = ['全部', '待付款', '进行中', '已完成']

const loading = ref(true)
const activeTab = ref<FilterTab>('全部')
const orders = ref<IOrder[]>([])

async function loadOrders() {
  loading.value = true
  try {
    await ensureLogin()
    const status = activeTab.value === '待付款'
      ? 'PENDING_PAYMENT'
      : activeTab.value === '已完成' ? 'COMPLETED' : undefined
    const list = await getOrders(status)
    orders.value = activeTab.value === '进行中'
      ? list.filter(order => IN_PROGRESS.has(order.status))
      : list
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function selectTab(tab: FilterTab) {
  activeTab.value = tab
  loadOrders()
}

function getItemCount(order: IOrder) {
  return order.items?.reduce((s, i) => s + i.quantity, 0) || 0
}

function getThumbImages(order: IOrder) {
  return (order.items || []).slice(0, 3).map(i => resolveImageUrl(i.productImage))
}

function formatTime(time?: string) {
  if (!time)
    return ''
  return time.replace('T', ' ').slice(0, 16)
}

function goSuccess(order: IOrder) {
  uni.navigateTo({
    url: `/pages/order/success?orderNo=${order.orderNo}&id=${order.id}`,
  })
}

function askUseCoupon(order: IOrder) {
  const discount = Number(order.discountAmount || 0)
  if (discount <= 0)
    return Promise.resolve(false)
  return new Promise<boolean>((resolve) => {
    uni.showModal({
      title: '是否使用优惠券',
      content: `这张券可减免 ¥${formatPrice(discount)}。点「去使用」支付后才会核销；点「暂不使用」按原价支付，券继续留着。`,
      confirmText: '去使用',
      cancelText: '暂不使用',
      success: res => resolve(!!res.confirm),
      fail: () => resolve(false),
    })
  })
}

async function handlePay(order: IOrder) {
  try {
    const useCoupon = await askUseCoupon(order)
    await payOrder(order.id, useCoupon)
    uni.showToast({ title: useCoupon ? '支付成功，优惠券已核销' : '支付成功', icon: 'success' })
    loadOrders()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '支付失败', icon: 'none' })
  }
}

async function handleConfirm(order: IOrder) {
  try {
    await confirmOrder(order.id)
    uni.showToast({ title: '已确认收餐', icon: 'success' })
    loadOrders()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '确认失败', icon: 'none' })
  }
}
function reOrder() {
  uni.switchTab({ url: '/pages/menu/menu' })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}

onShow(() => {
  loadOrders()
})
</script>

<template>
  <view class="page food-page">
    <view class="page-nav-bar pt-safe">
      <view class="page-nav-left" @tap="goHome">
        <text class="i-carbon-chevron-left nav-icon" />
      </view>
      <view class="page-nav-title">我的订单</view>
      <view class="page-nav-right" />
    </view>

    <view class="order-filter-tabs">
      <view
        v-for="tab in tabs"
        :key="tab"
        class="filter-tab-item"
        :class="{ active: activeTab === tab }"
        @tap="selectTab(tab)"
      >
        {{ tab }}
      </view>
    </view>

    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>

    <view v-else-if="!orders.length" class="state-box empty">
      <text>暂无订单</text>
    </view>

    <view v-else class="order-cards-list">
      <view v-for="order in orders" :key="order.id" class="order-history-card">
        <view class="order-card-header">
          <view class="store-name">
            <text>{{ order.storeName || '门店' }}</text>
            <text class="i-carbon-chevron-right store-arrow" />
          </view>
          <view class="order-status-badge" :class="getOrderStatusClass(order.status)">
            {{ getOrderStatusText(order.status) }}
          </view>
        </view>

        <view class="order-card-thumbs" @tap="goSuccess(order)">
          <view class="thumbs-group">
            <image
              v-for="(img, idx) in getThumbImages(order)"
              :key="idx"
              :src="img"
              mode="aspectFill"
            />
          </view>
          <view class="order-summary-right">
            <view class="order-price-bold">
              共{{ getItemCount(order) }}件 ¥{{ formatPrice(order.payAmount) }}
            </view>
            <view
              v-if="order.status === 'DELIVERING'"
              class="order-status-tip"
            >
              <text class="i-carbon-time tip-icon" />
              配送中
            </view>
            <view v-else class="order-time-tip">
              下单时间: {{ formatTime(order.createdAt) }}
            </view>
          </view>
        </view>

        <view class="order-card-actions">
          <view class="action-pill-btn default" @tap="goSuccess(order)">查看详情</view>
          <view
            v-if="order.status === 'PENDING_PAYMENT'"
            class="action-pill-btn orange"
            @tap="handlePay(order)"
          >
            去付款
          </view>
          <view
            v-if="order.status === 'DELIVERED'"
            class="action-pill-btn orange"
            @tap="handleConfirm(order)"
          >
            确认收餐
          </view>
          <view
            v-else-if="order.status !== 'PENDING_PAYMENT'"
            class="action-pill-btn orange"
            @tap="reOrder"
          >
            再来一单
          </view>
        </view>
      </view>
    </view>

    <view class="food-tab-bar-space" />
  </view>
</template>

<style lang="scss" scoped>
$primary: #FF5722;
$text-main: #1F2937;
$text-muted: #6B7280;
$text-light: #9CA3AF;
$border-color: #F0F2F5;
$tag-green: #10B981;
$bg-app: #F6F7F9;

.page {
  min-height: 100vh;
  background: $bg-app;
  padding-bottom: 0;
}

.page-nav-bar {
  height: 88rpx;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32rpx;
  border-bottom: 1rpx solid $border-color;
}

.page-nav-left,
.page-nav-right {
  min-width: 64rpx;
}

.page-nav-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $text-main;
}

.nav-icon {
  font-size: 32rpx;
  color: $text-main;
}

.order-filter-tabs {
  background: #fff;
  display: flex;
  border-bottom: 1rpx solid $border-color;
}

.filter-tab-item {
  flex: 1;
  text-align: center;
  padding: 22rpx 0;
  font-size: 26rpx;
  color: $text-muted;
  position: relative;

  &.active {
    color: $primary;
    font-weight: 700;

    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 28%;
      right: 28%;
      height: 5rpx;
      background: $primary;
      border-radius: 8rpx;
    }
  }
}

.order-cards-list {
  padding: 24rpx 28rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.order-history-card {
  background: #fff;
  border-radius: 28rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.order-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #F3F4F6;
}

.store-name {
  font-size: 27rpx;
  font-weight: 700;
  color: $text-main;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.store-arrow {
  font-size: 20rpx;
  color: $text-light;
}

.order-status-badge {
  font-size: 23rpx;
  font-weight: 600;

  &.status-pending {
    color: $primary;
  }

  &.status-delivering {
    color: $tag-green;
  }

  &.status-completed {
    color: $text-muted;
  }

  &.status-default {
    color: $text-muted;
  }
}

.order-card-thumbs {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
}

.thumbs-group {
  display: flex;
  gap: 16rpx;

  image {
    width: 100rpx;
    height: 100rpx;
    border-radius: 16rpx;
  }
}

.order-summary-right {
  text-align: right;
}

.order-price-bold {
  font-size: 28rpx;
  font-weight: 700;
  color: $text-main;
}

.order-status-tip {
  font-size: 20rpx;
  color: $tag-green;
  margin-top: 4rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 4rpx;
}

.tip-icon {
  font-size: 20rpx;
}

.order-time-tip {
  font-size: 20rpx;
  color: $text-light;
  margin-top: 4rpx;
}

.order-card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #F3F4F6;
}

.action-pill-btn {
  padding: 10rpx 28rpx;
  border-radius: 999rpx;
  font-size: 24rpx;

  &.default {
    border: 1rpx solid #E5E7EB;
    background: #fff;
    color: $text-main;
  }

  &.orange {
    border: 1rpx solid $primary;
    background: #fff;
    color: $primary;
    font-weight: 600;
  }
}

.state-box {
  padding: 120rpx 32rpx;
  text-align: center;
  color: $text-muted;
  font-size: 28rpx;
}
</style>

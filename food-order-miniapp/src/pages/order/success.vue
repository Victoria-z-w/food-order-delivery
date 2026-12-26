<script lang="ts" setup>
import type { IOrder } from '@/types/food'
import { confirmOrder, escalateRefund, getOrderDetail, payOrder, applyRefund, reviewOrder } from '@/api/food'
import { formatPrice } from '@/utils/food'
import { useAppStore } from '@/store/app'
import { getOrderStatusText } from '@/utils/food'

defineOptions({
  name: 'OrderSuccess',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '下单成功',
  },
})

const appStore = useAppStore()

const loading = ref(true)
const orderNo = ref('')
const orderId = ref(0)
const order = ref<IOrder | null>(null)

const progressSteps = [
  { key: 'ordered', label: '已下单' },
  { key: 'accepted', label: '商家接单' },
  { key: 'preparing', label: '制作出餐' },
  { key: 'delivering', label: '骑手配送' },
  { key: 'done', label: '确认收餐' },
]

function getActiveStepIndex(status: string) {
  const map: Record<string, number> = {
    PENDING_PAYMENT: 0,
    PAID: 0,
    REJECTED: 0,
    ACCEPTED: 1,
    PREPARING: 2,
    READY: 2,
    ASSIGNED: 3,
    WAIT_PICKUP: 3,
    DELIVERING: 3,
    DELIVERED: 4,
    COMPLETED: 4,
    REFUNDING: 4,
    REFUNDED: 4,
  }
  return map[status] ?? 0
}

const activeStep = computed(() => getActiveStepIndex(order.value?.status || 'PENDING_PAYMENT'))
const isPendingPayment = computed(() => order.value?.status === 'PENDING_PAYMENT')
const isRefunded = computed(() => order.value?.status === 'REFUNDED')
const isRefunding = computed(() => order.value?.status === 'REFUNDING')
const resultTitle = computed(() => {
  if (isRefunded.value)
    return '退款成功'
  if (isRefunding.value)
    return '退款处理中'
  if (isPendingPayment.value)
    return '订单已提交'
  return '下单成功'
})
const resultSubtitle = computed(() => {
  if (isRefunded.value)
    return '退款已完成，款项将原路退回'
  if (isRefunding.value)
    return '退款正在处理，请耐心等待'
  if (isPendingPayment.value)
    return '请尽快完成支付，超时订单将自动取消'
  return '感谢您的支持，期待再次光临！'
})
const canConfirm = computed(() => order.value?.status === 'DELIVERED' || (order.value?.deliveryType === 'PICKUP' && order.value?.status === 'READY'))
const canRefund = computed(() => {
  const status = order.value?.status
  return !!status && ['PAID', 'ACCEPTED', 'PREPARING', 'READY', 'ASSIGNED', 'WAIT_PICKUP', 'DELIVERING', 'DELIVERED', 'COMPLETED'].includes(status)
})
const canEscalate = computed(() => order.value?.refund?.status === 'MERCHANT_REJECTED')
const canReview = computed(() => order.value?.status === 'COMPLETED' && !order.value?.review)
const paying = ref(false)
const POLL_MS = 1000
let pollTimer = 0
let refreshing = false

const estimateTime = computed(() => {
  const d = new Date()
  d.setMinutes(d.getMinutes() + 30)
  const h = String(d.getHours()).padStart(2, '0')
  const m = String(d.getMinutes()).padStart(2, '0')
  return `${h}:${m}`
})

async function loadOrder(silent = false) {
  if (!orderId.value) {
    loading.value = false
    return
  }
  if (!silent)
    loading.value = true
  try {
    order.value = await getOrderDetail(orderId.value)
    orderNo.value = order.value.orderNo
  }
  catch (e) {
    if (!silent)
      console.error(e)
  }
  finally {
    if (!silent)
      loading.value = false
  }
}

function stopPoll() {
  if (!pollTimer)
    return
  clearInterval(pollTimer)
  pollTimer = 0
}

function startPoll() {
  stopPoll()
  pollTimer = setInterval(() => {
    if (refreshing || paying.value)
      return
    refreshing = true
    loadOrder(true).finally(() => {
      refreshing = false
    })
  }, POLL_MS) as unknown as number
}

function copyOrderNo() {
  const num = orderNo.value || order.value?.orderNo
  if (!num)
    return
  uni.setClipboardData({
    data: num,
    success: () => {
      uni.showToast({ title: '单号已复制', icon: 'none' })
    },
  })
}

function contactMerchant() {
  const phone = appStore.currentStore?.phone
  if (phone) {
    uni.makePhoneCall({ phoneNumber: phone })
    return
  }
  uni.showToast({ title: '正在联系商家...', icon: 'none' })
}

function viewOrders() {
  uni.switchTab({ url: '/pages/orders/orders' })
}

function askUseCoupon() {
  const discount = Number(order.value?.discountAmount || 0)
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

async function handlePay() {
  if (!orderId.value || paying.value)
    return
  const useCoupon = await askUseCoupon()
  paying.value = true
  try {
    order.value = await payOrder(orderId.value, useCoupon)
    uni.showToast({
      title: useCoupon ? '支付成功，优惠券已核销' : '支付成功，等待商家接单',
      icon: 'success',
    })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '支付失败', icon: 'none' })
  }
  finally {
    paying.value = false
  }
}

function askText(title: string, placeholder: string) {
  return new Promise<string | null>((resolve) => {
    uni.showModal({
      title,
      editable: true,
      placeholderText: placeholder,
      success: (res) => resolve(res.confirm ? ((res as { content?: string }).content || '') : null),
      fail: () => resolve(null),
    })
  })
}

async function handleConfirm() {
  try {
    order.value = await confirmOrder(orderId.value)
    uni.showToast({ title: '已确认收餐', icon: 'success' })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '暂时不能确认收餐', icon: 'none' })
  }
}

async function handleRefund() {
  const description = await askText('申请退款', '请描述问题，例如少餐、餐品有问题')
  if (!description)
    return
  try {
    order.value = await applyRefund(orderId.value, {
      reasonType: 'OTHER',
      amount: order.value?.payAmount,
      description,
    })
    uni.showToast({ title: '退款申请已提交', icon: 'success' })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '申请失败', icon: 'none' })
  }
}

async function handleEscalate() {
  try {
    order.value = await escalateRefund(orderId.value)
    uni.showToast({ title: '已申请平台介入', icon: 'success' })
  }
  catch (e) {
    console.error(e)
  }
}

async function handleReview() {
  const productText = await askText('商品评分', '请输入 1 到 5 的整数')
  if (!productText)
    return
  const storeText = await askText('商家评分', '请输入 1 到 5 的整数')
  if (!storeText)
    return
  const content = await askText('文字评价', '说说这次用餐体验')
  if (content == null)
    return
  try {
    await reviewOrder(orderId.value, {
      productScore: Number(productText),
      storeScore: Number(storeText),
      content,
    })
    order.value = await getOrderDetail(orderId.value)
    uni.showToast({ title: '评价成功', icon: 'success' })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '评价失败', icon: 'none' })
  }
}

onLoad((options) => {
  orderNo.value = options?.orderNo || ''
  orderId.value = Number(options?.id || 0)
  loadOrder()
})

onShow(() => {
  if (order.value)
    loadOrder(true)
  startPoll()
})

onHide(stopPoll)
onUnload(stopPoll)
</script>

<template>
  <view class="page">
    <view class="success-banner pt-safe">
      <view class="success-icon-wrap">
        <text class="i-carbon-checkmark-filled check-icon" />
      </view>
      <view class="success-title">{{ resultTitle }}</view>
      <view class="success-subtitle">{{ resultSubtitle }}</view>
    </view>

    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>

    <view v-else class="order-detail-card">
      <view class="order-num-row">
        <text>订单编号 {{ orderNo || order?.orderNo }}</text>
        <view class="copy-btn" @tap="copyOrderNo">复制</view>
      </view>

      <view class="delivery-estimate-card">
        <view>
          <view class="estimate-time-title">预计送达时间</view>
          <view class="estimate-time">
            {{ estimateTime }}
            <text class="estimate-sub">(约 30 分钟)</text>
          </view>
          <view v-if="order" class="status-text">
            当前状态：{{ getOrderStatusText(order.status) }}
          </view>
        </view>
        <view class="scooter-illustration">
          <text class="i-carbon-delivery-truck truck-icon" />
        </view>
      </view>

      <view class="progress-stepper">
        <view
          v-for="(step, index) in progressSteps"
          :key="step.key"
          class="progress-step-item"
          :class="{ active: index <= activeStep, current: index === activeStep }"
        >
          <view class="step-bullet" />
          <view class="step-label">{{ step.label }}</view>
        </view>
      </view>
    </view>

    <view class="success-actions">
      <view
        v-if="isPendingPayment"
        class="pay-now-btn"
        :class="{ disabled: paying }"
        @tap="handlePay"
      >
        {{ paying ? '支付中...' : `模拟支付 ¥${formatPrice(order?.payAmount)}` }}
      </view>
      <view v-if="canConfirm" class="pay-now-btn" @tap="handleConfirm">确认收餐</view>
      <view v-if="canReview" class="pay-now-btn" @tap="handleReview">评价订单</view>
      <view v-if="canRefund" class="contact-merchant-btn" @tap="handleRefund">申请退款</view>
      <view v-if="canEscalate" class="contact-merchant-btn" @tap="handleEscalate">申请平台介入</view>
      <view class="contact-merchant-btn" @tap="contactMerchant">
        <text class="i-carbon-phone" />
        <text>联系商家</text>
      </view>
      <view class="view-order-btn" @tap="viewOrders">查看订单</view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
$primary: #FF5722;
$text-main: #1F2937;
$text-muted: #6B7280;
$text-light: #9CA3AF;
$border-color: #F0F2F5;
$tag-green: #10B981;
$bg-app: #F8F9FA;

.page {
  min-height: 100vh;
  background: $bg-app;
}

.success-banner {
  padding: 52rpx 32rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  background: #fff;
}

.success-icon-wrap {
  width: 128rpx;
  height: 128rpx;
  background: #DCFCE7;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #16A34A;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(22, 163, 74, 0.2);
}

.check-icon {
  font-size: 64rpx;
}

.success-title {
  font-size: 36rpx;
  font-weight: 800;
  color: $text-main;
  margin-bottom: 8rpx;
}

.success-subtitle {
  font-size: 24rpx;
  color: $text-light;
}

.order-detail-card {
  margin: 24rpx 28rpx;
  background: #fff;
  border-radius: 28rpx;
  padding: 32rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.order-num-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 24rpx;
  color: $text-muted;
  padding-bottom: 24rpx;
  border-bottom: 1rpx solid $border-color;
}

.copy-btn {
  background: #F3F4F6;
  color: $text-main;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
}

.delivery-estimate-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 0;
}

.estimate-time-title {
  font-size: 22rpx;
  color: $text-light;
  margin-bottom: 4rpx;
}

.estimate-time {
  font-size: 44rpx;
  font-weight: 800;
  color: $text-main;
}

.estimate-sub {
  font-size: 22rpx;
  font-weight: normal;
  color: $text-muted;
  margin-left: 8rpx;
}

.status-text {
  font-size: 22rpx;
  color: $tag-green;
  margin-top: 8rpx;
}

.scooter-illustration {
  color: $primary;
}

.truck-icon {
  font-size: 76rpx;
}

.progress-stepper {
  display: flex;
  justify-content: space-between;
  margin-top: 20rpx;
  padding-top: 20rpx;
}

.progress-step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  flex: 1;

  .step-bullet {
    width: 20rpx;
    height: 20rpx;
    border-radius: 50%;
    background: #E5E7EB;
  }

  .step-label {
    font-size: 20rpx;
    color: $text-light;
    text-align: center;
  }

  &.active {
    .step-bullet {
      background: $tag-green;
      box-shadow: 0 0 0 6rpx rgba(16, 185, 129, 0.2);
    }

    .step-label {
      color: $text-main;
      font-weight: 600;
    }
  }

  &.current {
    .step-bullet {
      background: $primary;
      box-shadow: 0 0 0 6rpx rgba(255, 87, 34, 0.2);
    }

    .step-label {
      color: $primary;
    }
  }
}

.success-actions {
  padding: 0 28rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-top: 28rpx;
}

.pay-now-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #FF6F3C 0%, #FF4500 100%);
  color: #fff;
  border-radius: 999rpx;
  font-size: 30rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 28rpx rgba(255, 87, 34, 0.35);

  &.disabled {
    opacity: 0.6;
  }
}

.contact-merchant-btn {
  width: 100%;
  height: 80rpx;
  border: 1rpx solid $tag-green;
  background: #fff;
  color: $tag-green;
  border-radius: 999rpx;
  font-size: 26rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.view-order-btn {
  width: 100%;
  height: 80rpx;
  border: 1rpx solid #E5E7EB;
  background: #fff;
  color: $text-main;
  border-radius: 999rpx;
  font-size: 26rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.state-box {
  padding: 60rpx 32rpx;
  text-align: center;
  color: $text-muted;
  font-size: 28rpx;
}
</style>

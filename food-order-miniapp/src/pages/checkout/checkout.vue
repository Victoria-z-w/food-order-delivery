<script lang="ts" setup>
import type { IAddress } from '@/types/food'
import { createOrder, getAddresses } from '@/api/food'
import { useAppStore } from '@/store/app'
import { useCartStore } from '@/store/cart'
import { ensureLogin } from '@/utils/auth'
import { formatAddress, formatPrice, resolveImageUrl } from '@/utils/food'

defineOptions({
  name: 'Checkout',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '确认订单',
  },
})

const appStore = useAppStore()
const cartStore = useCartStore()

const loading = ref(true)
const submitting = ref(false)
const deliveryType = ref<'DELIVERY' | 'PICKUP'>('DELIVERY')
const payMethod = ref<'wechat' | 'alipay'>('wechat')
const addresses = ref<IAddress[]>([])
const selectedAddress = ref<IAddress | null>(null)
const remark = ref('')

const payAmount = computed(() => {
  const base = cartStore.totalAmount
  if (deliveryType.value === 'DELIVERY') {
    return base + appStore.deliveryFee
  }
  return base
})

async function loadAddresses() {
  loading.value = true
  try {
    await ensureLogin()
    await cartStore.fetchCart()
    addresses.value = await getAddresses()
    selectedAddress.value = addresses.value.find(a => a.isDefault === 1) || addresses.value[0] || null
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function getAddressText(addr: IAddress) {
  return formatAddress(addr)
}

function maskPhone(phone: string) {
  if (!phone || phone.length < 7)
    return phone
  return `${phone.slice(0, 3)} **** ${phone.slice(-4)}`
}

async function submitOrder() {
  if (!appStore.currentStore) {
    uni.showToast({ title: '请先选择门店', icon: 'none' })
    return
  }
  if (deliveryType.value === 'DELIVERY' && !selectedAddress.value) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' })
    return
  }
  if (!cartStore.items.length) {
    uni.showToast({ title: '购物车为空', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const order = await createOrder({
      storeId: appStore.currentStore.id,
      deliveryType: deliveryType.value,
      addressId: deliveryType.value === 'DELIVERY' ? selectedAddress.value?.id : undefined,
      userCouponId: cartStore.couponDiscount > 0 ? cartStore.selectedCoupon?.userCouponId : undefined,
      remark: remark.value || undefined,
    })
    cartStore.selectCoupon(null)
    await cartStore.fetchCart()
    uni.redirectTo({
      url: `/pages/order/success?orderNo=${order.orderNo}&id=${order.id}`,
    })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '提交失败', icon: 'none' })
  }
  finally {
    submitting.value = false
  }
}

function goBack() {
  uni.navigateBack()
}

function goAddressManage() {
  uni.navigateTo({ url: '/pages/me/address-list' })
}

function openCoupons() {
  uni.navigateTo({ url: '/pages/me/coupons?mode=select' })
}

onShow(() => {
  loadAddresses()
})
</script>

<template>
  <view class="page">
    <view class="page-nav-bar pt-safe">
      <view class="page-nav-left" @tap="goBack">
        <text class="i-carbon-chevron-left nav-icon" />
      </view>
      <view class="page-nav-title">确认订单</view>
      <view class="page-nav-right" />
    </view>

    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>

    <template v-else>
      <view class="checkout-segmented-control">
        <view class="segmented-wrapper">
          <view
            class="segmented-item"
            :class="{ active: deliveryType === 'DELIVERY' }"
            @tap="deliveryType = 'DELIVERY'"
          >
            外卖配送
          </view>
          <view
            class="segmented-item"
            :class="{ active: deliveryType === 'PICKUP' }"
            @tap="deliveryType = 'PICKUP'"
          >
            到店自取
          </view>
        </view>
      </view>

      <view class="checkout-container">
        <view v-if="deliveryType === 'DELIVERY'" class="checkout-card">
          <view v-if="selectedAddress" class="address-row" @tap="goAddressManage">
            <text class="i-carbon-location-filled address-icon" />
            <view class="address-content">
              <view class="address-detail">{{ getAddressText(selectedAddress) }}</view>
              <view class="address-contact">
                {{ selectedAddress.name }} {{ maskPhone(selectedAddress.phone) }}
              </view>
            </view>
            <text class="i-carbon-chevron-right address-arrow" />
          </view>
          <view v-else class="address-empty" @tap="goAddressManage">
            <text class="i-carbon-add" />
            <text>添加收货地址</text>
          </view>
        </view>

        <view class="checkout-card">
          <view class="form-info-row">
            <text class="form-label">送达时间</text>
            <text class="form-val">
              预计 30 分钟送达
              <text class="i-carbon-chevron-right row-arrow" />
            </text>
          </view>
          <view class="form-info-row">
            <text class="form-label">订单备注</text>
            <input
              v-model="remark"
              class="remark-input"
              placeholder="口味、偏好等"
              placeholder-class="remark-placeholder"
            />
          </view>
        </view>

        <view class="checkout-card">
          <view class="form-label payment-title">支付方式</view>
          <view class="payment-options">
            <view class="payment-item" @tap="payMethod = 'wechat'">
              <view class="payment-brand">
                <text class="i-carbon-logo-wechat wechat-icon" />
                <text>微信支付</text>
              </view>
              <view class="radio-circle" :class="{ checked: payMethod === 'wechat' }">
                <text v-if="payMethod === 'wechat'" class="i-carbon-checkmark" />
              </view>
            </view>
            <view class="payment-item" @tap="payMethod = 'alipay'">
              <view class="payment-brand">
                <text class="i-carbon-wallet alipay-icon" />
                <text>支付宝支付</text>
              </view>
              <view class="radio-circle" :class="{ checked: payMethod === 'alipay' }">
                <text v-if="payMethod === 'alipay'" class="i-carbon-checkmark" />
              </view>
            </view>
          </view>
        </view>

        <view class="checkout-card order-items-card">
          <view class="form-label order-items-title">商品清单</view>
          <view
            v-for="item in cartStore.items"
            :key="item.id"
            class="order-item-row"
          >
            <image class="order-item-img" :src="resolveImageUrl(item.productImage)" mode="aspectFill" />
            <view class="order-item-info">
              <view class="order-item-name">{{ item.productName }}</view>
              <view v-if="item.skuName" class="order-item-spec">{{ item.skuName }}</view>
              <view class="order-item-meta">
                <text class="order-item-price">¥{{ formatPrice(item.price) }}</text>
                <text class="order-item-qty">x{{ item.quantity }}</text>
              </view>
            </view>
            <view class="order-item-total">
              ¥{{ formatPrice(Number(item.price) * item.quantity) }}
            </view>
          </view>
        </view>

        <view class="checkout-card fee-summary">
          <view class="fee-row">
            <text>商品金额</text>
            <text>¥{{ formatPrice(cartStore.itemsPrice) }}</text>
          </view>
          <view class="fee-row">
            <text>打包费</text>
            <text>¥{{ formatPrice(cartStore.packingFee) }}</text>
          </view>
          <view v-if="deliveryType === 'DELIVERY'" class="fee-row">
            <text>配送费</text>
            <text>¥{{ formatPrice(appStore.deliveryFee) }}</text>
          </view>
          <view class="fee-row coupon-row" @tap="openCoupons">
            <text>优惠券</text>
            <text class="coupon-value">
              <text v-if="cartStore.selectedCoupon && cartStore.couponDiscount > 0">{{ cartStore.selectedCoupon.name }} -¥{{ formatPrice(cartStore.couponDiscount) }}</text>
              <text v-else-if="cartStore.selectedCoupon">已选{{ cartStore.selectedCoupon.name }}，未满使用条件</text>
              <text v-else>选择优惠券</text>
              <text class="i-carbon-chevron-right row-arrow" />
            </text>
          </view>
        </view>
      </view>
    </template>

    <view class="cart-checkout-bar pb-safe">
      <view class="cart-total-info">
        <text>实付:</text>
        <text class="amount">
          <text class="amount-symbol">¥</text>{{ formatPrice(payAmount) }}
        </text>
      </view>
      <view
        class="checkout-submit-btn"
        :class="{ disabled: submitting }"
        @tap="submitOrder"
      >
        {{ submitting ? '提交中...' : '提交订单' }}
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
$primary: #FF5722;
$text-main: #1F2937;
$text-muted: #6B7280;
$text-light: #9CA3AF;
$border-color: #F0F2F5;
$bg-app: #F6F7F9;
$wechat-green: #07C160;
$alipay-blue: #1677FF;

.page {
  min-height: 100vh;
  background: $bg-app;
  padding-bottom: 140rpx;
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

.checkout-segmented-control {
  padding: 20rpx 32rpx;
  background: #fff;
}

.segmented-wrapper {
  display: flex;
  background: #F3F4F6;
  border-radius: 999rpx;
  padding: 6rpx;
}

.segmented-item {
  flex: 1;
  text-align: center;
  padding: 14rpx 0;
  font-size: 26rpx;
  font-weight: 600;
  color: $text-muted;
  border-radius: 999rpx;

  &.active {
    background: $primary;
    color: #fff;
    box-shadow: 0 4rpx 12rpx rgba(255, 87, 34, 0.3);
  }
}

.checkout-container {
  padding: 24rpx 28rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.checkout-card {
  background: #fff;
  border-radius: 28rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.address-row {
  display: flex;
  gap: 20rpx;
  align-items: flex-start;
}

.address-icon {
  color: $primary;
  font-size: 36rpx;
  margin-top: 4rpx;
}

.address-content {
  flex: 1;
}

.address-detail {
  font-size: 28rpx;
  font-weight: 700;
  color: $text-main;
  line-height: 1.4;
  margin-bottom: 8rpx;
}

.address-contact {
  font-size: 24rpx;
  color: $text-muted;
}

.address-arrow {
  color: $text-light;
  font-size: 24rpx;
  margin-top: 8rpx;
}

.address-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  color: $primary;
  font-size: 28rpx;
  padding: 20rpx 0;
}

.form-info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid $border-color;
  font-size: 26rpx;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  &:first-child {
    padding-top: 0;
  }
}

.form-label {
  color: $text-main;
  font-weight: 500;
}

.form-val {
  color: $text-muted;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.row-arrow {
  font-size: 20rpx;
}

.coupon-row {
  cursor: pointer;
}

.coupon-value {
  display: flex;
  align-items: center;
  gap: 8rpx;
  color: $primary;
  font-weight: 600;
}

.remark-input {
  flex: 1;
  text-align: right;
  font-size: 26rpx;
  color: $text-main;
}

.remark-placeholder {
  color: $text-light;
}

.payment-title {
  margin-bottom: 16rpx;
}

.payment-options {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.payment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.payment-brand {
  display: flex;
  align-items: center;
  gap: 20rpx;
  font-size: 27rpx;
  font-weight: 500;
}

.wechat-icon {
  font-size: 40rpx;
  color: $wechat-green;
}

.alipay-icon {
  font-size: 40rpx;
  color: $alipay-blue;
}

.radio-circle {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  border: 3rpx solid #D1D5DB;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  color: #fff;

  &.checked {
    background: $primary;
    border-color: $primary;
  }
}

.order-items-title {
  margin-bottom: 20rpx;
}

.order-item-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 20rpx 0;
  border-bottom: 1rpx solid $border-color;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  &:first-of-type {
    padding-top: 0;
  }
}

.order-item-img {
  width: 96rpx;
  height: 96rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.order-item-info {
  flex: 1;
  min-width: 0;
}

.order-item-name {
  font-size: 28rpx;
  font-weight: 600;
  color: $text-main;
}

.order-item-spec {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: $text-light;
}

.order-item-meta {
  margin-top: 8rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
  font-size: 24rpx;
  color: $text-muted;
}

.order-item-price {
  color: $primary;
  font-weight: 600;
}

.order-item-total {
  font-size: 28rpx;
  font-weight: 700;
  color: $text-main;
  flex-shrink: 0;
}

.fee-summary {
  .fee-row {
    display: flex;
    justify-content: space-between;
    padding: 12rpx 0;
    font-size: 26rpx;
    color: $text-muted;

    &.discount {
      color: $primary;
    }
  }
}

.cart-checkout-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 124rpx;
  background: #fff;
  border-top: 1rpx solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32rpx;
  z-index: 50;
}

.cart-total-info {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
  font-size: 26rpx;
  font-weight: 500;
}

.amount {
  color: $primary;
  font-size: 36rpx;
  font-weight: 800;
}

.amount-symbol {
  font-size: 26rpx;
}

.checkout-submit-btn {
  background: linear-gradient(135deg, #FF6F3C 0%, #FF4500 100%);
  color: #fff;
  padding: 18rpx 44rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
  font-weight: 700;
  box-shadow: 0 8rpx 28rpx rgba(255, 87, 34, 0.35);

  &.disabled {
    opacity: 0.6;
  }
}

.state-box {
  padding: 120rpx 32rpx;
  text-align: center;
  color: $text-muted;
  font-size: 28rpx;
}
</style>

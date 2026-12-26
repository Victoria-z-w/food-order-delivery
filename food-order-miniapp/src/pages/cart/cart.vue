<script lang="ts" setup>
import { useCartStore } from '@/store/cart'
import { ensureLogin } from '@/utils/auth'
import { formatPrice, resolveImageUrl } from '@/utils/food'

defineOptions({
  name: 'Cart',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '购物车',
  },
})

const cartStore = useCartStore()

async function changeQty(id: number, delta: number) {
  const item = cartStore.items.find(i => i.id === id)
  if (!item)
    return
  const newQty = item.quantity + delta
  try {
    await cartStore.changeQty(id, newQty)
    if (newQty <= 0) {
      uni.showToast({ title: '商品已移除', icon: 'none' })
    }
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

async function handleClear() {
  if (!cartStore.items.length)
    return
  uni.showModal({
    title: '提示',
    content: '确定清空购物车吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await cartStore.clear()
          uni.showToast({ title: '购物车已清空', icon: 'none' })
        }
        catch (e) {
          console.error(e)
        }
      }
    },
  })
}

function goCheckout() {
  if (!cartStore.items.length) {
    uni.showToast({ title: '购物车为空', icon: 'none' })
    return
  }
  uni.navigateTo({ url: '/pages/checkout/checkout' })
}

function goBack() {
  uni.navigateBack()
}

function goMenu() {
  uni.switchTab({ url: '/pages/menu/menu' })
}

function openCoupons() {
  uni.navigateTo({ url: '/pages/me/coupons?mode=select' })
}

onShow(async () => {
  try {
    await ensureLogin()
    await cartStore.fetchCart()
  }
  catch (e) {
    console.error(e)
  }
})
</script>

<template>
  <view class="page">
    <view class="page-nav-bar pt-safe">
      <view class="page-nav-left" @tap="goBack">
        <text class="i-carbon-chevron-left nav-icon" />
      </view>
      <view class="page-nav-title">购物车</view>
      <view class="page-nav-right clear-btn" @tap="handleClear">清空</view>
    </view>

    <view v-if="cartStore.loading" class="state-box">
      <text>加载中...</text>
    </view>

    <view v-else-if="!cartStore.items.length" class="state-box empty">
      <text>购物车是空的</text>
      <view class="empty-btn" @tap="goMenu">去点餐</view>
    </view>

    <view v-else class="cart-list-container">
      <view v-for="item in cartStore.items" :key="item.id" class="cart-item-card">
        <image :src="resolveImageUrl(item.productImage)" mode="aspectFill" />
        <view class="cart-item-details">
          <view class="cart-item-name">{{ item.productName }}</view>
          <view v-if="item.skuName" class="cart-item-spec">{{ item.skuName }}</view>
          <view class="cart-item-price-stepper">
            <view class="price">
              <text class="price-symbol">¥</text>{{ formatPrice(item.price) }}
            </view>
            <view class="quantity-stepper">
              <view class="stepper-btn" @tap="changeQty(item.id, -1)">
                <text class="i-carbon-subtract" />
              </view>
              <view class="stepper-count">{{ item.quantity }}</view>
              <view class="stepper-btn primary" @tap="changeQty(item.id, 1)">
                <text class="i-carbon-add" />
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="coupon-card" @tap="openCoupons">
        <view class="coupon-left">
          <text class="i-carbon-ticket coupon-icon" />
          <text>优惠券</text>
        </view>
        <view class="coupon-right">
          <text v-if="cartStore.selectedCoupon && cartStore.couponDiscount > 0">-¥{{ formatPrice(cartStore.couponDiscount) }} · 支付后核销</text>
          <text v-else-if="cartStore.selectedCoupon" class="pick-coupon">已选{{ cartStore.selectedCoupon.name }}，还差 ¥{{ formatPrice(Math.max(0, cartStore.selectedCoupon.minimumAmount - cartStore.itemsPrice)) }}</text>
          <text v-else class="pick-coupon">选择优惠券</text>
          <text class="i-carbon-chevron-right arrow" />
        </view>
      </view>

      <view class="package-fee-row">
        <text>打包费</text>
        <text>¥{{ formatPrice(cartStore.packingFee) }}</text>
      </view>
    </view>

    <view v-if="cartStore.items.length" class="cart-checkout-bar pb-safe">
      <view class="cart-total-info">
        <text>合计:</text>
        <text class="amount">
          <text class="amount-symbol">¥</text>{{ formatPrice(cartStore.totalAmount) }}
        </text>
      </view>
      <view class="checkout-submit-btn" @tap="goCheckout">
        去结算 ({{ cartStore.totalCount }})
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

.clear-btn {
  font-size: 26rpx;
  color: $text-light;
  text-align: right;
}

.cart-list-container {
  padding: 24rpx 28rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.cart-item-card {
  background: #fff;
  border-radius: 28rpx;
  padding: 24rpx;
  display: flex;
  gap: 20rpx;
  align-items: center;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

  image {
    width: 128rpx;
    height: 128rpx;
    border-radius: 16rpx;
    flex-shrink: 0;
  }
}

.cart-item-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.cart-item-name {
  font-size: 27rpx;
  font-weight: 600;
  color: $text-main;
}

.cart-item-spec {
  font-size: 22rpx;
  color: $text-light;
}

.cart-item-price-stepper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8rpx;
}

.price {
  color: $primary;
  font-size: 30rpx;
  font-weight: 700;
}

.price-symbol {
  font-size: 22rpx;
}

.quantity-stepper {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.stepper-btn {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  border: 1rpx solid #D1D5DB;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;

  &.primary {
    background: $primary;
    border-color: $primary;
    color: #fff;
  }
}

.stepper-count {
  font-size: 26rpx;
  font-weight: 600;
  min-width: 32rpx;
  text-align: center;
}

.coupon-card {
  background: #fff;
  border-radius: 28rpx;
  padding: 24rpx 28rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.coupon-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
  font-size: 26rpx;
  font-weight: 600;
}

.coupon-icon {
  color: $primary;
  font-size: 28rpx;
}

.coupon-right {
  display: flex;
  align-items: center;
  gap: 8rpx;
  color: $primary;
  font-size: 26rpx;
  font-weight: 700;
}

.pick-coupon {
  color: $primary;
  font-weight: 600;
}

.arrow {
  font-size: 20rpx;
  color: $text-light;
}

.package-fee-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 28rpx;
  font-size: 24rpx;
  color: $text-muted;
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
}

.state-box {
  padding: 120rpx 32rpx;
  text-align: center;
  color: $text-muted;
  font-size: 28rpx;

  &.empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 32rpx;
  }
}

.empty-btn {
  background: $primary;
  color: #fff;
  padding: 16rpx 48rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
}
</style>

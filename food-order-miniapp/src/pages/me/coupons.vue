<script lang="ts" setup>
import type { ICoupon, IUserCouponItem } from '@/types/food'
import { getUserCoupons, listAvailableCoupons, receiveCoupon } from '@/api/food'
import { useCartStore } from '@/store/cart'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '我的优惠券',
  },
})

type Tab = 'UNUSED' | 'USED' | 'CLAIM'

const cartStore = useCartStore()
const selecting = ref(false)
const activeTab = ref<Tab>('UNUSED')
const loading = ref(true)
const list = ref<IUserCouponItem[]>([])
const available = ref<ICoupon[]>([])
const ownedCouponIds = ref<number[]>([])

const tabs = computed(() => {
  if (selecting.value) {
    return [
      { key: 'UNUSED' as Tab, label: '可用优惠券' },
      { key: 'CLAIM' as Tab, label: '去领取' },
    ]
  }
  return [
    { key: 'UNUSED' as Tab, label: '未使用' },
    { key: 'USED' as Tab, label: '已使用' },
    { key: 'CLAIM' as Tab, label: '领券' },
  ]
})

const orderAmount = computed(() => cartStore.itemsPrice)

async function loadOwnedIds() {
  const all = await getUserCoupons()
  ownedCouponIds.value = all.map(item => item.coupon?.id).filter((id): id is number => !!id)
}

async function loadList() {
  loading.value = true
  try {
    await ensureLogin()
    if (selecting.value)
      await cartStore.fetchCart()
    if (activeTab.value === 'CLAIM') {
      const [coupons] = await Promise.all([
        listAvailableCoupons(),
        loadOwnedIds(),
      ])
      available.value = coupons || []
    }
    else {
      list.value = await getUserCoupons(activeTab.value)
    }
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function selectTab(key: Tab) {
  activeTab.value = key
  loadList()
}

function formatMoney(val?: number) {
  return Number(val ?? 0).toFixed(0)
}

function canUse(item: IUserCouponItem) {
  return orderAmount.value >= Number(item.coupon?.minimumAmount || 0)
}

function shortfall(item: IUserCouponItem) {
  return Math.max(0, Number(item.coupon?.minimumAmount || 0) - orderAmount.value)
}

function owned(couponId: number) {
  return ownedCouponIds.value.includes(couponId)
}

function pickCoupon(item: IUserCouponItem) {
  cartStore.selectCoupon({
    userCouponId: item.userCouponId,
    name: item.coupon?.name || '优惠券',
    discountAmount: Number(item.coupon?.discountAmount || 0),
    minimumAmount: Number(item.coupon?.minimumAmount || 0),
  })
}

function useCoupon(item: IUserCouponItem) {
  if (selecting.value && !canUse(item)) {
    uni.showToast({ title: `还差 ¥${shortfall(item).toFixed(2)} 可用`, icon: 'none' })
    return
  }
  pickCoupon(item)
  if (selecting.value) {
    uni.showToast({ title: '已选中，支付成功后才会核销', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 300)
    return
  }
  uni.showToast({ title: '已选中，支付成功后才会核销', icon: 'none' })
  setTimeout(() => {
    if (cartStore.items.length)
      uni.navigateTo({ url: '/pages/cart/cart' })
    else
      uni.switchTab({ url: '/pages/menu/menu' })
  }, 400)
}

function clearCoupon() {
  cartStore.selectCoupon(null)
  uni.navigateBack()
}

async function claim(coupon: ICoupon) {
  if (owned(coupon.id))
    return
  try {
    await receiveCoupon(coupon.id)
    uni.showToast({ title: '领取成功', icon: 'none' })
    ownedCouponIds.value = [...ownedCouponIds.value, coupon.id]
    if (selecting.value)
      activeTab.value = 'UNUSED'
    await loadList()
  }
  catch (e) {
    console.error(e)
  }
}

onLoad((query) => {
  selecting.value = query?.mode === 'select'
})

onShow(() => {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1] as { options?: Record<string, string> }
  if (current?.options?.mode === 'select')
    selecting.value = true
  loadList()
})
</script>

<template>
  <view class="page">
    <view v-if="selecting" class="amount-bar">
      当前商品金额 ¥{{ orderAmount.toFixed(2) }}，点选一张优惠券即可使用
    </view>

    <view class="tabs">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab"
        :class="{ active: activeTab === tab.key }"
        @tap="selectTab(tab.key)"
      >
        {{ tab.label }}
      </view>
    </view>

    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>

    <template v-else-if="activeTab === 'CLAIM'">
      <view v-if="!available.length" class="state-box">
        <text>暂无可领取的优惠券</text>
      </view>
      <view v-else class="list">
        <view v-for="item in available" :key="item.id" class="coupon-card">
          <view class="amount">
            <text class="yen">¥</text>{{ formatMoney(item.discountAmount) }}
          </view>
          <view class="info">
            <view class="name">{{ item.name }}</view>
            <view class="rule">满 {{ formatMoney(item.minimumAmount) }} 元可用</view>
          </view>
          <view
            class="action"
            :class="{ disabled: owned(item.id) }"
            @tap="claim(item)"
          >
            {{ owned(item.id) ? '已领取' : '领取' }}
          </view>
        </view>
      </view>
    </template>

    <template v-else>
      <view v-if="selecting && activeTab === 'UNUSED'" class="clear-row" @tap="clearCoupon">
        不使用优惠券
      </view>
      <view v-if="!list.length" class="state-box">
        <text>{{ activeTab === 'USED' ? '还没有使用过的优惠券' : '还没有优惠券，去领一张吧' }}</text>
      </view>
      <view v-else class="list">
        <view
          v-for="item in list"
          :key="item.userCouponId"
          class="coupon-card"
          :class="{ disabled: selecting && activeTab === 'UNUSED' && !canUse(item) }"
        >
          <view class="amount">
            <text class="yen">¥</text>{{ formatMoney(item.coupon?.discountAmount) }}
          </view>
          <view class="info">
            <view class="name">{{ item.coupon?.name || '优惠券' }}</view>
            <view class="rule">满 {{ formatMoney(item.coupon?.minimumAmount) }} 元可用</view>
            <view v-if="activeTab === 'UNUSED'" class="short">
              {{ selecting && !canUse(item) ? `还差 ¥${shortfall(item).toFixed(2)}` : '支付成功后才会核销' }}
            </view>
          </view>
          <view
            v-if="activeTab === 'UNUSED'"
            class="use-btn"
            @tap.stop="useCoupon(item)"
          >
            去使用
          </view>
        </view>
      </view>
    </template>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
}

.amount-bar {
  padding: 20rpx 32rpx;
  background: #fff5f2;
  color: #ff5722;
  font-size: 24rpx;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 0 32rpx;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 28rpx 0;
  font-size: 28rpx;
  color: #6b7280;
  position: relative;

  &.active {
    color: #ff5722;
    font-weight: 600;

    &::after {
      content: '';
      position: absolute;
      left: 50%;
      bottom: 0;
      transform: translateX(-50%);
      width: 48rpx;
      height: 6rpx;
      background: #ff5722;
      border-radius: 3rpx;
    }
  }
}

.state-box {
  padding: 120rpx 32rpx;
  text-align: center;
  color: #6b7280;
  font-size: 28rpx;
}

.clear-row {
  margin: 24rpx 24rpx 0;
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  text-align: center;
  color: #6b7280;
  font-size: 28rpx;
}

.list {
  padding: 24rpx;
}

.coupon-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #fff5f2, #fff);
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  border: 1rpx solid #ffe0d6;

  &.disabled {
    opacity: 0.55;
  }
}

.amount {
  width: 180rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ff5722;
  font-size: 48rpx;
  font-weight: 800;
  background: rgba(255, 87, 34, 0.08);
  align-self: stretch;
}

.yen {
  font-size: 28rpx;
}

.info {
  flex: 1;
  min-width: 0;
  padding: 28rpx 16rpx 28rpx 24rpx;
}

.name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
}

.rule,
.short {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
}

.short {
  color: #ff5722;
}

.use-btn {
  flex-shrink: 0;
  margin-right: 20rpx;
  padding: 14rpx 22rpx;
  border-radius: 999rpx;
  background: #ff5722;
  color: #fff;
  font-size: 24rpx;
  font-weight: 600;
  line-height: 1.2;
}

.action {
  margin-right: 20rpx;
  padding: 12rpx 24rpx;
  border-radius: 999rpx;
  background: #ff5722;
  color: #fff;
  font-size: 24rpx;
  font-weight: 600;

  &.disabled {
    background: #e5e7eb;
    color: #9ca3af;
  }
}
</style>

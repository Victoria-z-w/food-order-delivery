<script lang="ts" setup>
import type { ICoupon } from '@/types/food'
import { listAvailableCoupons, receiveCoupon } from '@/api/food'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '积分商城',
  },
})

const userStore = useUserStore()
const loading = ref(true)
const coupons = ref<ICoupon[]>([])

/** 展示用：按券面额折算所需积分 */
function pointsCost(coupon: ICoupon) {
  return Math.max(50, Math.round(Number(coupon.discountAmount) * 10))
}

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    await userStore.fetchUserInfo()
    coupons.value = await listAvailableCoupons()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

async function onExchange(coupon: ICoupon) {
  const cost = pointsCost(coupon)
  uni.showModal({
    title: '积分兑换',
    content: `使用 ${cost} 积分兑换「${coupon.name}」？兑换后优惠券将放入「我的优惠券」。`,
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        await receiveCoupon(coupon.id)
        uni.showToast({ title: '兑换成功', icon: 'success' })
        uni.navigateTo({ url: '/pages/me/coupons' })
      }
      catch (e: any) {
        console.error(e)
        uni.showToast({ title: e?.message || '兑换失败', icon: 'none' })
      }
    },
  })
}

onShow(() => {
  loadData()
})
</script>

<template>
  <view class="page">
    <view class="points-banner">
      <view class="label">当前积分</view>
      <view class="value">{{ userStore.userInfo.points || 0 }}</view>
      <view class="hint">下单消费可获得积分，积分可兑换优惠券</view>
    </view>

    <view class="section-title">可兑换优惠券</view>

    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>
    <view v-else-if="!coupons.length" class="state-box">
      <text>暂无可兑换优惠券</text>
    </view>
    <view v-else class="list">
      <view v-for="item in coupons" :key="item.id" class="item">
        <view class="left">
          <view class="coupon-name">{{ item.name }}</view>
          <view class="coupon-desc">
            满 {{ Number(item.minimumAmount).toFixed(0) }} 减 {{ Number(item.discountAmount).toFixed(0) }}
          </view>
        </view>
        <view class="right">
          <view class="cost">{{ pointsCost(item) }} 积分</view>
          <view class="btn" @tap="onExchange(item)">兑换</view>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
  padding-bottom: 32rpx;
}

.points-banner {
  margin: 24rpx;
  padding: 40rpx 32rpx;
  border-radius: 24rpx;
  background: linear-gradient(135deg, #ff7b40, #ff501a);
  color: #fff;
}

.label {
  font-size: 26rpx;
  opacity: 0.9;
}

.value {
  font-size: 64rpx;
  font-weight: 800;
  margin: 8rpx 0 16rpx;
}

.hint {
  font-size: 22rpx;
  opacity: 0.85;
}

.section-title {
  padding: 8rpx 32rpx 16rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: #374151;
}

.state-box {
  padding: 80rpx 0;
  text-align: center;
  color: #6b7280;
  font-size: 28rpx;
}

.list {
  padding: 0 24rpx;
}

.item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.coupon-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
}

.coupon-desc {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
}

.right {
  text-align: center;
}

.cost {
  font-size: 24rpx;
  color: #ff5722;
  margin-bottom: 12rpx;
}

.btn {
  background: #ff5722;
  color: #fff;
  font-size: 24rpx;
  padding: 12rpx 28rpx;
  border-radius: 999rpx;
}
</style>

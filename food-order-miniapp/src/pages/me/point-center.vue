<script lang="ts" setup>
import { getPointsSummary } from '@/api/food'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '我的积分',
  },
})

const loading = ref(true)
const summary = ref({
  currentPoints: 0,
  totalPoints: 0,
  usedPoints: 0,
  todayEarned: 0,
})

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    summary.value = await getPointsSummary()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function goMall() {
  uni.navigateTo({ url: '/pages/me/point-mall' })
}

function goRecords() {
  uni.navigateTo({ url: '/pages/me/point-records' })
}

onShow(() => {
  loadData()
})
</script>

<template>
  <view class="page">
    <view class="hero-card">
      <view class="hero-label">当前积分</view>
      <view class="hero-value">{{ summary.currentPoints }}</view>
      <view class="hero-tip">下单消费可获得积分，积分可兑换优惠券</view>
    </view>

    <view class="stats-row">
      <view class="stat">
        <view class="num">{{ summary.totalPoints }}</view>
        <view class="label">累计获得</view>
      </view>
      <view class="stat">
        <view class="num">{{ summary.usedPoints }}</view>
        <view class="label">已使用</view>
      </view>
      <view class="stat">
        <view class="num">{{ summary.todayEarned }}</view>
        <view class="label">今日获得</view>
      </view>
    </view>

    <view class="menu-card">
      <view class="menu-item" @tap="goMall">
        <text class="i-carbon-gift menu-icon" />
        <text>积分商城</text>
        <text class="i-carbon-chevron-right arrow" />
      </view>
      <view class="menu-item" @tap="goRecords">
        <text class="i-carbon-list menu-icon" />
        <text>积分明细</text>
        <text class="i-carbon-chevron-right arrow" />
      </view>
    </view>

    <view v-if="loading" class="loading-tip">加载中...</view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
  padding: 24rpx;
}

.hero-card {
  border-radius: 20rpx;
  padding: 48rpx 32rpx;
  background: linear-gradient(135deg, #ff7b40, #ff501a);
  color: #fff;
}

.hero-label {
  font-size: 26rpx;
  opacity: 0.95;
}

.hero-value {
  font-size: 72rpx;
  font-weight: 800;
  margin: 8rpx 0 16rpx;
}

.hero-tip {
  font-size: 24rpx;
  opacity: 0.9;
  line-height: 1.5;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  background: #fff;
  border-radius: 20rpx;
  margin-top: 24rpx;
  padding: 28rpx 0;
}

.stat {
  text-align: center;
}

.num {
  font-size: 36rpx;
  font-weight: 700;
  color: #1f2937;
}

.label {
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #6b7280;
}

.menu-card {
  margin-top: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid #f3f4f6;
  font-size: 28rpx;
  color: #1f2937;

  &:last-child {
    border-bottom: none;
  }
}

.menu-icon {
  color: #ff5722;
  font-size: 32rpx;
  margin-right: 20rpx;
}

.arrow {
  margin-left: auto;
  color: #d1d5db;
}

.loading-tip {
  text-align: center;
  padding: 24rpx;
  color: #9ca3af;
  font-size: 24rpx;
}
</style>

<script lang="ts" setup>
import type { IUserCouponItem } from '@/types/food'
import { getUserCoupons } from '@/api/food'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '我的优惠券',
  },
})

type Tab = 'UNUSED' | 'USED'

const tabs: { key: Tab; label: string }[] = [
  { key: 'UNUSED', label: '未使用' },
  { key: 'USED', label: '已使用' },
]

const activeTab = ref<Tab>('UNUSED')
const loading = ref(true)
const list = ref<IUserCouponItem[]>([])

async function loadList() {
  loading.value = true
  try {
    await ensureLogin()
    list.value = await getUserCoupons(activeTab.value)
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

onShow(() => {
  loadList()
})
</script>

<template>
  <view class="page">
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
    <view v-else-if="!list.length" class="state-box">
      <text>暂无优惠券</text>
    </view>
    <view v-else class="list">
      <view v-for="item in list" :key="item.userCouponId" class="coupon-card">
        <view class="amount">
          <text class="yen">¥</text>{{ formatMoney(item.coupon?.discountAmount) }}
        </view>
        <view class="info">
          <view class="name">{{ item.coupon?.name || '优惠券' }}</view>
          <view class="rule">满 {{ formatMoney(item.coupon?.minimumAmount) }} 元可用</view>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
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
  padding: 120rpx 0;
  text-align: center;
  color: #6b7280;
  font-size: 28rpx;
}

.list {
  padding: 24rpx;
}

.coupon-card {
  display: flex;
  background: linear-gradient(135deg, #fff5f2, #fff);
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  border: 1rpx solid #ffe0d6;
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
}

.yen {
  font-size: 28rpx;
}

.info {
  flex: 1;
  padding: 28rpx 24rpx;
}

.name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
}

.rule {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
}
</style>

<script lang="ts" setup>
import type { IPointProduct } from '@/types/food'
import { exchangePointProduct, getPointProducts, getPointsSummary } from '@/api/food'
import { ensureLogin } from '@/utils/auth'
import { resolveImageUrl } from '@/utils/food'

definePage({
  style: {
    navigationBarTitleText: '积分商城',
  },
})

const loading = ref(true)
const currentPoints = ref(0)
const products = ref<IPointProduct[]>([])

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    const [summary, list] = await Promise.all([
      getPointsSummary(),
      getPointProducts(),
    ])
    currentPoints.value = summary.currentPoints
    products.value = list
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

async function onExchange(item: IPointProduct) {
  if (currentPoints.value < item.needPoints) {
    uni.showToast({ title: '积分不足', icon: 'none' })
    return
  }
  uni.showModal({
    title: '确认兑换',
    content: `使用 ${item.needPoints} 积分兑换「${item.name}」？`,
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        await exchangePointProduct(item.id)
        uni.showToast({ title: '兑换成功', icon: 'success' })
        await loadData()
      }
      catch (e: any) {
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
    <view class="balance-bar">
      当前积分：<text class="highlight">{{ currentPoints }}</text>
    </view>

    <view v-if="loading" class="state-box">加载中...</view>
    <view v-else-if="!products.length" class="state-box">暂无可兑换商品</view>
    <view v-else class="list">
      <view v-for="item in products" :key="item.id" class="card">
        <image class="thumb" :src="resolveImageUrl(item.image)" mode="aspectFill" />
        <view class="info">
          <view class="name">{{ item.name }}</view>
          <view class="need">{{ item.needPoints }} 积分</view>
        </view>
        <view
          class="btn"
          :class="{ disabled: currentPoints < item.needPoints }"
          @tap="onExchange(item)"
        >
          {{ currentPoints < item.needPoints ? '积分不足' : '立即兑换' }}
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
  padding: 24rpx;
}

.balance-bar {
  background: linear-gradient(135deg, #fff5f2, #fff);
  border-radius: 16rpx;
  padding: 24rpx 28rpx;
  font-size: 28rpx;
  color: #374151;
  margin-bottom: 24rpx;
}

.highlight {
  color: #ff5722;
  font-weight: 700;
  font-size: 32rpx;
}

.state-box {
  padding: 80rpx 0;
  text-align: center;
  color: #6b7280;
}

.card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  background: #fff;
  border-radius: 20rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.thumb {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.info {
  flex: 1;
}

.name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
}

.need {
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #ff5722;
}

.btn {
  padding: 16rpx 24rpx;
  background: #ff5722;
  color: #fff;
  font-size: 24rpx;
  border-radius: 999rpx;
  white-space: nowrap;

  &.disabled {
    background: #e5e7eb;
    color: #9ca3af;
  }
}
</style>

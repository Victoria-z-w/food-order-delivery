<script lang="ts" setup>
import type { IProduct } from '@/types/food'
import { getFavorites, removeFavorite } from '@/api/food'
import { ensureLogin } from '@/utils/auth'
import { formatPrice, resolveImageUrl } from '@/utils/food'

definePage({
  style: {
    navigationBarTitleText: '我的收藏',
  },
})

const loading = ref(true)
const list = ref<IProduct[]>([])

async function loadList() {
  loading.value = true
  try {
    await ensureLogin()
    list.value = await getFavorites()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function goProduct(id: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

async function onRemove(product: IProduct) {
  uni.showModal({
    title: '取消收藏',
    content: `确定取消收藏「${product.name}」吗？`,
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        await removeFavorite(product.id)
        list.value = list.value.filter(p => p.id !== product.id)
        uni.showToast({ title: '已取消收藏', icon: 'none' })
      }
      catch (e) {
        console.error(e)
        uni.showToast({ title: '操作失败', icon: 'none' })
      }
    },
  })
}

function goMenu() {
  uni.switchTab({ url: '/pages/menu/menu' })
}

onShow(() => {
  loadList()
})
</script>

<template>
  <view class="page">
    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>
    <view v-else-if="!list.length" class="state-box empty">
      <text class="i-carbon-favorite empty-icon" />
      <text>还没有收藏的商品</text>
      <view class="empty-btn" @tap="goMenu">
        去点餐
      </view>
    </view>
    <view v-else class="list">
      <view v-for="item in list" :key="item.id" class="card" @tap="goProduct(item.id)">
        <image class="thumb" :src="resolveImageUrl(item.image)" mode="aspectFill" />
        <view class="info">
          <view class="name">{{ item.name }}</view>
          <view class="price-row">
            <text class="price">¥{{ formatPrice(item.price) }}</text>
            <text class="sales">月售 {{ item.monthlySales }}</text>
          </view>
        </view>
        <text class="i-carbon-favorite-filled remove-btn" @tap.stop="onRemove(item)" />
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

.state-box {
  padding: 120rpx 0;
  text-align: center;
  color: #6b7280;
  font-size: 28rpx;

  &.empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16rpx;
  }
}

.empty-icon {
  font-size: 80rpx;
  color: #d1d5db;
}

.empty-btn {
  margin-top: 16rpx;
  padding: 16rpx 48rpx;
  background: #ff5722;
  color: #fff;
  border-radius: 999rpx;
  font-size: 28rpx;
}

.card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  background: #fff;
  border-radius: 20rpx;
  padding: 20rpx;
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
  min-width: 0;
}

.name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1f2937;
}

.price-row {
  margin-top: 12rpx;
  display: flex;
  align-items: baseline;
  gap: 16rpx;
}

.price {
  color: #ff5722;
  font-weight: 700;
  font-size: 30rpx;
}

.sales {
  font-size: 22rpx;
  color: #9ca3af;
}

.remove-btn {
  font-size: 36rpx;
  color: #ff5722;
  padding: 8rpx;
}
</style>

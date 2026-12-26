<script lang="ts" setup>
import type { IProduct } from '@/types/food'
import { searchProducts } from '@/api/food'
import { useAppStore } from '@/store/app'
import { formatPrice, resolveImageUrl } from '@/utils/food'

defineOptions({
  name: 'Search',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '搜索',
  },
})

const appStore = useAppStore()

const keyword = ref('')
const loading = ref(false)
const searched = ref(false)
const results = ref<IProduct[]>([])

let searchTimer: ReturnType<typeof setTimeout> | null = null

async function doSearch() {
  const kw = keyword.value.trim()
  if (!kw) {
    results.value = []
    searched.value = false
    return
  }
  loading.value = true
  searched.value = true
  try {
    await appStore.loadStores()
    results.value = await searchProducts(kw, appStore.currentStore?.id)
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '搜索失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function onInput(e: { detail: { value: string } }) {
  keyword.value = e.detail.value
  if (searchTimer)
    clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    doSearch()
  }, 400)
}

function onConfirm() {
  if (searchTimer)
    clearTimeout(searchTimer)
  doSearch()
}

function goProduct(id: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

function goBack() {
  uni.navigateBack()
}

onUnload(() => {
  if (searchTimer)
    clearTimeout(searchTimer)
})
</script>

<template>
  <view class="page">
    <view class="search-header pt-safe">
      <view class="search-nav">
        <text class="i-carbon-chevron-left back-icon" @tap="goBack" />
        <view class="search-input-wrap">
          <text class="i-carbon-search input-icon" />
          <input
            class="search-input"
            :value="keyword"
            placeholder="搜索你想吃的美味"
            placeholder-class="input-placeholder"
            confirm-type="search"
            focus
            @input="onInput"
            @confirm="onConfirm"
          />
        </view>
      </view>
    </view>

    <view v-if="loading" class="state-box">
      <text>搜索中...</text>
    </view>

    <view v-else-if="searched && !results.length" class="state-box empty">
      <text>未找到相关商品</text>
    </view>

    <view v-else-if="!searched" class="state-box hint">
      <text>输入关键词开始搜索</text>
    </view>

    <view v-else class="result-list">
      <view
        v-for="product in results"
        :key="product.id"
        class="result-item"
        @tap="goProduct(product.id)"
      >
        <image :src="resolveImageUrl(product.image, product.name)" mode="aspectFill" />
        <view class="result-info">
          <view class="result-name">{{ product.name }}</view>
          <view class="result-meta">
            <text class="price">
              <text class="price-symbol">¥</text>{{ formatPrice(product.price) }}
            </text>
            <text class="sales">月售 {{ product.monthlySales }}</text>
          </view>
        </view>
        <text class="i-carbon-chevron-right result-arrow" />
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
$primary: #FF5722;
$text-main: #1F2937;
$text-muted: #6B7280;
$text-light: #9CA3AF;
$bg-app: #F6F7F9;

.page {
  min-height: 100vh;
  background: $bg-app;
}

.search-header {
  background: #fff;
  padding: 16rpx 32rpx 24rpx;
  border-bottom: 1rpx solid #F0F2F5;
}

.search-nav {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.back-icon {
  font-size: 32rpx;
  color: $text-main;
  flex-shrink: 0;
}

.search-input-wrap {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16rpx;
  background: #F3F4F6;
  border-radius: 999rpx;
  padding: 16rpx 28rpx;
}

.input-icon {
  font-size: 28rpx;
  color: $text-light;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: $text-main;
}

.input-placeholder {
  color: $text-light;
}

.result-list {
  padding: 16rpx 0;
}

.result-item {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 24rpx 32rpx;
  background: #fff;
  border-bottom: 1rpx solid #F3F4F6;

  image {
    width: 120rpx;
    height: 120rpx;
    border-radius: 16rpx;
    flex-shrink: 0;
  }
}

.result-info {
  flex: 1;
  min-width: 0;
}

.result-name {
  font-size: 28rpx;
  font-weight: 600;
  color: $text-main;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.result-meta {
  display: flex;
  align-items: baseline;
  gap: 16rpx;
}

.price {
  color: $primary;
  font-size: 30rpx;
  font-weight: 700;
}

.price-symbol {
  font-size: 22rpx;
}

.sales {
  font-size: 22rpx;
  color: $text-light;
}

.result-arrow {
  font-size: 24rpx;
  color: $text-light;
}

.state-box {
  padding: 120rpx 32rpx;
  text-align: center;
  color: $text-muted;
  font-size: 28rpx;

  &.hint {
    color: $text-light;
  }
}
</style>

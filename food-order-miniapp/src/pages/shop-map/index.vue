<script lang="ts" setup>
import { getStores } from '@/api/food'
import type { IStore } from '@/types/food'

definePage({
  style: {
    navigationBarTitleText: '门店地图',
  },
})

const storeId = ref(0)
const store = ref<IStore | null>(null)

const amapSrc = computed(() => {
  const lng = Number(store.value?.longitude) || 119.1846
  const lat = Number(store.value?.latitude) || 36.714946
  return `https://www.amap.com/ssr/embed/view?lng=${lng}&lat=${lat}&zoom=17&source=toolbar&platform=pc`
})

async function loadData() {
  const stores = await getStores()
  store.value = stores.find(s => s.id === storeId.value) || null
  if (!store.value)
    uni.showToast({ title: '门店不存在', icon: 'none' })
}

onLoad((query) => {
  storeId.value = Number(query?.id || 0)
  loadData()
})
</script>

<template>
  <view class="page">
    <!-- #ifdef H5 -->
    <iframe
      class="map"
      :src="amapSrc"
      style="border:0"
      loading="lazy"
      allowfullscreen
      referrerpolicy="strict-origin-when-cross-origin"
    />
    <!-- #endif -->
    <!-- #ifndef H5 -->
    <web-view class="map" :src="amapSrc" />
    <!-- #endif -->
    <view v-if="store" class="info-card">
      <view class="name">{{ store.name }}</view>
      <view class="addr">{{ store.address }}</view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.map {
  flex: 1;
  width: 100%;
}

.info-card {
  padding: 24rpx 28rpx calc(24rpx + env(safe-area-inset-bottom));
  background: #fff;
}

.name {
  font-size: 32rpx;
  font-weight: 600;
  color: #1f2937;
}

.addr {
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #6b7280;
}
</style>

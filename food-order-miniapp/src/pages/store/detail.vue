<script lang="ts" setup>
import { getNearbyShops } from '@/api/map'
import { getStores } from '@/api/food'
import type { IStore } from '@/types/food'
import { useAppStore } from '@/store/app'
import { useLocationStore } from '@/store/location'

definePage({
  style: {
    navigationBarTitleText: '门店详情',
  },
})

const appStore = useAppStore()
const locationStore = useLocationStore()

const storeId = ref(0)
const store = ref<IStore | null>(null)
const distanceText = ref('')

const amapSrc = computed(() => {
  const lng = Number(store.value?.longitude) || 119.1846
  const lat = Number(store.value?.latitude) || 36.714946
  return `https://www.amap.com/ssr/embed/view?lng=${lng}&lat=${lat}&zoom=17&source=toolbar&platform=pc`
})

async function loadStore() {
  const list = await getStores()
  store.value = list.find(s => s.id === storeId.value) || null
  if (!store.value) {
    uni.showToast({ title: '门店不存在', icon: 'none' })
    return
  }
  locationStore.loadFromCache()
  const loc = locationStore.selectedLocation
  if (loc && store.value.latitude != null && store.value.longitude != null) {
    try {
      const nearby = await getNearbyShops(loc.latitude, loc.longitude, 50000)
      const hit = nearby.find(n => n.id === store.value!.id)
      if (hit)
        distanceText.value = hit.distanceText
    }
    catch {
      distanceText.value = ''
    }
  }
}

function openMap() {
  if (!store.value)
    return
  uni.navigateTo({ url: `/pages/shop-map/index?id=${store.value.id}` })
}

function openNavigation() {
  if (!store.value?.latitude || !store.value?.longitude) {
    uni.showToast({ title: '门店未设置坐标', icon: 'none' })
    return
  }
  uni.openLocation({
    latitude: Number(store.value.latitude),
    longitude: Number(store.value.longitude),
    name: store.value.name,
    address: store.value.address,
    scale: 16,
  })
}

function enterStore() {
  if (!store.value)
    return
  appStore.setStore(store.value)
  uni.switchTab({ url: '/pages/menu/menu' })
}

onLoad((query) => {
  storeId.value = Number(query?.id || 0)
  loadStore()
})
</script>

<template>
  <view class="page">
    <view v-if="store" class="card">
      <view class="title">{{ store.name }}</view>
      <view v-if="store.businessHours" class="row">
        营业时间：{{ store.businessHours }}
      </view>
      <view v-if="store.phone" class="row">
        电话：{{ store.phone }}
      </view>
      <view class="row">
        地址：{{ store.address }}
      </view>
      <!-- #ifdef H5 -->
      <iframe
        class="store-map"
        :src="amapSrc"
        style="border:0"
        loading="lazy"
        allowfullscreen
        referrerpolicy="strict-origin-when-cross-origin"
      />
      <!-- #endif -->
      <view v-if="distanceText" class="distance">
        距您 {{ distanceText }}
      </view>
      <view class="actions">
        <view class="btn outline" @tap="openMap">
          查看地图
        </view>
        <view class="btn primary" @tap="openNavigation">
          导航到店
        </view>
      </view>
      <view class="enter-btn" @tap="enterStore">
        进入门店点餐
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

.card {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx 28rpx;
}

.title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1f2937;
}

.row {
  margin-top: 16rpx;
  font-size: 28rpx;
  color: #4b5563;
  line-height: 1.5;
}

.distance {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #ff5722;
}

.store-map {
  width: 100%;
  height: 420rpx;
  margin-top: 24rpx;
  border-radius: 16rpx;
  background: #f3f4f6;
}

.actions {
  display: flex;
  gap: 20rpx;
  margin-top: 32rpx;
}

.btn {
  flex: 1;
  text-align: center;
  padding: 22rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
}

.outline {
  border: 1rpx solid #ff5722;
  color: #ff5722;
}

.primary {
  background: #ff5722;
  color: #fff;
}

.enter-btn {
  margin-top: 24rpx;
  text-align: center;
  padding: 24rpx;
  background: #1f2937;
  color: #fff;
  border-radius: 999rpx;
  font-size: 30rpx;
}
</style>

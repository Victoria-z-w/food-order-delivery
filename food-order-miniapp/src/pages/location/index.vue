<script lang="ts" setup>
import type { IPlaceItem } from '@/api/map'
import { reverseGeocode, searchPlaces } from '@/api/map'
import { isWeifangLocation, WEIFANG_LOCATION, useLocationStore } from '@/store/location'
import { openLocationSettings } from '@/utils/user-location'

definePage({
  style: {
    navigationBarTitleText: '选择位置',
  },
})

const locationStore = useLocationStore()

const mapLat = ref(36.7065)
const mapLng = ref(119.1618)
const scale = ref(16)
const selectedAddress = ref('正在获取地址...')
const selectedCity = ref('')
const selectedProvince = ref('')
const selectedDistrict = ref('')
const searchKeyword = ref('')
const searchResults = ref<IPlaceItem[]>([])
const searching = ref(false)
const reversing = ref(false)
let regionTimer: ReturnType<typeof setTimeout> | null = null

async function applyCenter(lat: number, lng: number) {
  mapLat.value = lat
  mapLng.value = lng
  reversing.value = true
  try {
    const geo = await reverseGeocode(lat, lng)
    selectedAddress.value = geo.address || '当前位置'
    selectedCity.value = geo.city || ''
    selectedProvince.value = geo.province || ''
    selectedDistrict.value = geo.district || ''
  }
  catch {
    selectedAddress.value = `${lat.toFixed(5)}, ${lng.toFixed(5)}`
  }
  finally {
    reversing.value = false
  }
}

async function initMap() {
  locationStore.loadFromCache()
  const cached = locationStore.selectedLocation
  if (cached && isWeifangLocation(cached)) {
    await applyCenter(cached.latitude, cached.longitude)
    return
  }
  await applyCenter(WEIFANG_LOCATION.latitude, WEIFANG_LOCATION.longitude)
  selectedAddress.value = WEIFANG_LOCATION.address
  selectedCity.value = WEIFANG_LOCATION.city || ''
  selectedProvince.value = WEIFANG_LOCATION.province || ''
  selectedDistrict.value = WEIFANG_LOCATION.district || ''
}

function onRegionChange(e: { type: string; detail?: { centerLocation?: { latitude: number, longitude: number } } }) {
  if (e.type !== 'end' || !e.detail?.centerLocation)
    return
  const { latitude, longitude } = e.detail.centerLocation
  if (regionTimer)
    clearTimeout(regionTimer)
  regionTimer = setTimeout(() => {
    applyCenter(latitude, longitude)
  }, 300)
}

async function onSearch() {
  const kw = searchKeyword.value.trim()
  if (!kw)
    return
  searching.value = true
  try {
    searchResults.value = await searchPlaces(kw, mapLat.value, mapLng.value)
  }
  catch {
    uni.showToast({ title: '搜索失败', icon: 'none' })
    searchResults.value = []
  }
  finally {
    searching.value = false
  }
}

function selectPlace(item: IPlaceItem) {
  searchResults.value = []
  searchKeyword.value = item.title
  selectedAddress.value = item.address || item.title
  selectedCity.value = item.city || ''
  selectedProvince.value = item.province || ''
  selectedDistrict.value = item.district || ''
  mapLat.value = item.latitude
  mapLng.value = item.longitude
}

function confirmLocation() {
  locationStore.saveLocation({
    latitude: mapLat.value,
    longitude: mapLng.value,
    address: selectedAddress.value,
    province: selectedProvince.value,
    city: selectedCity.value,
    district: selectedDistrict.value,
  })
  uni.navigateBack()
}

function onReauth() {
  openLocationSettings()
}

onLoad(() => {
  initMap()
})
</script>

<template>
  <view class="page">
    <view class="search-bar">
      <input
        v-model="searchKeyword"
        class="search-input"
        placeholder="搜索地址、小区、学校"
        confirm-type="search"
        @confirm="onSearch"
      >
      <view class="search-btn" @tap="onSearch">
        搜索
      </view>
    </view>

    <view v-if="searchResults.length" class="search-list">
      <view
        v-for="item in searchResults"
        :key="item.id"
        class="search-item"
        @tap="selectPlace(item)"
      >
        <view class="search-title">{{ item.title }}</view>
        <view class="search-addr">{{ item.address }}</view>
      </view>
    </view>

    <view class="map-wrap">
      <map
        class="map"
        :latitude="mapLat"
        :longitude="mapLng"
        :scale="scale"
        show-location
        @regionchange="onRegionChange"
      />
      <view class="center-pin">
        <text class="i-carbon-location-filled pin-icon" />
      </view>
    </view>

    <view v-if="locationStore.locationDenied" class="denied-tip">
      <text>需要获取您的位置才能查看附近商家</text>
      <view class="reauth-btn" @tap="onReauth">
        重新授权
      </view>
    </view>

    <view class="bottom-panel">
      <view class="addr-label">
        {{ reversing ? '解析地址中...' : selectedAddress }}
      </view>
      <view class="confirm-btn" @tap="confirmLocation">
        确定位置
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f6f7f9;
}

.search-bar {
  display: flex;
  gap: 16rpx;
  padding: 20rpx 24rpx;
  background: #fff;
}

.search-input {
  flex: 1;
  background: #f3f4f6;
  border-radius: 999rpx;
  padding: 16rpx 24rpx;
  font-size: 28rpx;
}

.search-btn {
  padding: 16rpx 28rpx;
  background: #ff5722;
  color: #fff;
  border-radius: 999rpx;
  font-size: 28rpx;
}

.search-list {
  max-height: 320rpx;
  overflow-y: auto;
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.search-item {
  padding: 20rpx 24rpx;
  border-bottom: 1rpx solid #f3f4f6;
}

.search-title {
  font-size: 28rpx;
  color: #1f2937;
}

.search-addr {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
}

.map-wrap {
  position: relative;
  flex: 1;
  min-height: 480rpx;
}

.map {
  width: 100%;
  height: 100%;
  min-height: 480rpx;
}

.center-pin {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -100%);
  pointer-events: none;
}

.pin-icon {
  font-size: 56rpx;
  color: #ff5722;
}

.denied-tip {
  padding: 16rpx 24rpx;
  background: #fff7ed;
  color: #9a3412;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.reauth-btn {
  color: #ff5722;
  font-weight: 600;
}

.bottom-panel {
  padding: 24rpx 24rpx calc(24rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.addr-label {
  font-size: 28rpx;
  color: #374151;
  margin-bottom: 20rpx;
  line-height: 1.5;
}

.confirm-btn {
  background: #ff5722;
  color: #fff;
  text-align: center;
  padding: 24rpx;
  border-radius: 999rpx;
  font-size: 30rpx;
  font-weight: 600;
}
</style>

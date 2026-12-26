<script lang="ts" setup>
import type { INearbyShop } from '@/api/map'
import type { IBanner, ICategory, IProduct } from '@/types/food'
import { getBanners, getCategories, getProducts } from '@/api/food'
import { getNearbyShops } from '@/api/map'
import { storeToRefs } from 'pinia'
import { useAppStore } from '@/store/app'
import { isWeifangLocation, locationFromStore, useLocationStore } from '@/store/location'
import { ensureLogin } from '@/utils/auth'
import { formatPrice, resolveImageUrl } from '@/utils/food'
import { useProductImage } from '@/utils/product-image'
import { openLocationSettings } from '@/utils/user-location'

defineOptions({
  name: 'Home',
})

definePage({
  type: 'home',
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '首页',
  },
})

const appStore = useAppStore()
const locationStore = useLocationStore()
const { getProductImage, onProductImageError } = useProductImage()
const { selectedLocation, locationDenied, locating } = storeToRefs(locationStore)

const locationTitle = computed(() => {
  const loc = selectedLocation.value
  if (!loc)
    return '请选择收货位置'
  return loc.district || loc.address || loc.city || '当前位置'
})

const locationCity = computed(() => {
  const loc = selectedLocation.value
  return loc?.city || appStore.currentStore?.city || ''
})

const loading = ref(true)
const banners = ref<IBanner[]>([])
const categories = ref<ICategory[]>([])
const recommendProducts = ref<IProduct[]>([])
const nearbyShops = ref<INearbyShop[]>([])
const nearbyLoading = ref(false)

async function loadNearbyShops() {
  locationStore.loadFromCache()
  const loc = locationStore.selectedLocation
  if (!loc) {
    nearbyShops.value = []
    return
  }
  nearbyLoading.value = true
  try {
    nearbyShops.value = await getNearbyShops(loc.latitude, loc.longitude)
  }
  catch {
    nearbyShops.value = []
  }
  finally {
    nearbyLoading.value = false
  }
}

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    locationStore.loadFromCache()
    await appStore.loadStores()
    if (!isWeifangLocation(locationStore.selectedLocation)) {
      locationStore.saveLocation(locationFromStore(appStore.currentStore))
    }
    const storeId = appStore.currentStore?.id
    const [bannerList, categoryList, recommendList] = await Promise.all([
      getBanners(storeId),
      getCategories(storeId),
      getProducts({ storeId, tag: 'recommend' }),
    ])
    banners.value = bannerList
    categories.value = categoryList.slice(0, 4)
    if (recommendList.length > 0) {
      recommendProducts.value = recommendList.slice(0, 4)
    }
    else {
      const allProducts = await getProducts({ storeId })
      recommendProducts.value = allProducts.slice(0, 4)
    }
    await loadNearbyShops()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function goLocationPicker() {
  uni.navigateTo({ url: '/pages/location/index' })
}

function onReauthLocation() {
  openLocationSettings()
}

function goStoreDetail(id: number) {
  uni.navigateTo({ url: `/pages/store/detail?id=${id}` })
}

function onStoreTap() {
  const names = appStore.stores.map(s => s.name)
  if (!names.length)
    return
  uni.showActionSheet({
    itemList: names,
    success: (res) => {
      const store = appStore.stores[res.tapIndex]
      if (store) {
        appStore.setStore(store)
        loadData()
      }
    },
  })
}

function goSearch() {
  uni.navigateTo({ url: '/pages/search/search' })
}

function goMenu(categoryId?: number) {
  if (categoryId != null)
    appStore.setPendingMenuCategory(categoryId)
  uni.switchTab({ url: '/pages/menu/menu' })
}

function goProduct(id: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

onShow(() => {
  loadData()
})
</script>

<template>
  <view class="page food-page">
    <view class="home-header pt-safe">
      <view class="header-pick-row">
        <view class="location-bar" @tap="goLocationPicker">
          <text class="location-pin">📍</text>
          <view class="location-text-wrap">
            <text class="location-title">{{ locationTitle }}</text>
            <text class="location-meta">
              {{ locationCity ? `${locationCity} · ` : '' }}切换位置
              <text v-if="locating" class="locating-hint">（定位中…）</text>
            </text>
          </view>
          <text class="location-arrow">›</text>
        </view>
        <view class="store-pill" @tap.stop="onStoreTap">
          <text class="store-label">门店</text>
          <text class="store-name">{{ appStore.currentStore?.name || '选择' }}</text>
          <text class="store-arrow">▾</text>
        </view>
      </view>
      <view class="search-box" @tap="goSearch">
        <text class="i-carbon-search search-icon" />
        <text>搜索你想吃的美味</text>
      </view>
    </view>

    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>

    <template v-else>
      <view v-if="locationDenied" class="location-denied">
        <text>需要获取您的位置才能查看附近商家</text>
        <text class="reauth-link" @tap="onReauthLocation">重新授权</text>
      </view>

      <view class="nearby-section">
        <view class="section-header">
          <view class="section-title">附近商家</view>
        </view>
        <view v-if="nearbyLoading" class="state-box mini">
          <text>加载附近门店...</text>
        </view>
        <view v-else-if="!nearbyShops.length" class="state-box mini empty">
          <text>{{ selectedLocation ? '附近暂无营业门店' : '请选择位置查看附近商家' }}</text>
        </view>
        <view v-else class="nearby-list">
          <view
            v-for="shop in nearbyShops"
            :key="shop.id"
            class="nearby-item"
            @tap="goStoreDetail(shop.id)"
          >
            <view class="nearby-main">
              <view class="nearby-name">{{ shop.name }}</view>
              <view class="nearby-addr">{{ shop.address }}</view>
            </view>
            <view class="nearby-distance">{{ shop.distanceText }}</view>
          </view>
        </view>
      </view>

      <view v-if="banners.length" class="banner-section">
        <swiper
          class="banner-swiper"
          circular
          autoplay
          indicator-dots
          indicator-color="rgba(255,255,255,0.4)"
          indicator-active-color="#fff"
        >
          <swiper-item v-for="item in banners" :key="item.id" @tap="goMenu">
            <view class="hero-banner">
              <view class="banner-content">
                <view class="banner-title">{{ item.title || '美味汉堡\n元气一整天' }}</view>
                <view class="banner-sub">精选食材 · 新鲜现做</view>
                <view class="banner-btn" @tap.stop="goMenu">
                  <text>立即点餐</text>
                  <text class="i-carbon-chevron-right btn-arrow" />
                </view>
              </view>
              <image class="banner-img" :src="resolveImageUrl(item.image)" mode="aspectFill" />
            </view>
          </swiper-item>
        </swiper>
      </view>

      <view v-if="categories.length" class="category-grid">
        <view
          v-for="cat in categories"
          :key="cat.id"
          class="category-item"
          @tap="goMenu(cat.id)"
        >
          <view class="category-icon-wrapper">
            <image
              class="category-icon-img"
              :src="resolveImageUrl(cat.icon)"
              mode="aspectFill"
            />
          </view>
          <text>{{ cat.name }}</text>
        </view>
      </view>

      <view class="recommend-section">
        <view class="section-header">
          <view class="section-title">猜你喜欢</view>
          <view class="section-more" @tap="goMenu">
            <text>查看更多</text>
            <text class="i-carbon-chevron-right more-arrow" />
          </view>
        </view>

        <view v-if="!recommendProducts.length" class="state-box empty">
          <text>暂无推荐商品</text>
        </view>

        <view v-else class="recommend-cards">
          <view
            v-for="product in recommendProducts"
            :key="product.id"
            class="recommend-card"
            @tap="goProduct(product.id)"
          >
            <image
              :src="getProductImage(product)"
              mode="aspectFill"
              @error="onProductImageError(product)"
            />
            <view class="title">{{ product.name }}</view>
            <view class="price-row">
              <text class="price">
                <text class="price-symbol">¥</text>{{ formatPrice(product.price) }}
              </text>
              <text class="sales-count">月售 {{ product.monthlySales }}</text>
            </view>
          </view>
        </view>
      </view>
    </template>

    <view class="food-tab-bar-space" />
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
  padding-bottom: 0;
}

.home-header {
  padding: 20rpx 32rpx 16rpx;
  background: #fff;
}

.header-pick-row {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.location-bar {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex: 1;
  min-width: 0;
  padding: 4rpx 0;
}

.location-pin {
  font-size: 36rpx;
  line-height: 1;
  flex-shrink: 0;
}

.location-text-wrap {
  flex: 1;
  min-width: 0;
}

.location-title {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: $text-main;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.location-meta {
  display: block;
  margin-top: 4rpx;
  font-size: 22rpx;
  color: $text-muted;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.locating-hint {
  color: $text-light;
}

.location-arrow {
  font-size: 36rpx;
  color: $text-light;
  flex-shrink: 0;
}

.store-pill {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 6rpx;
  flex-shrink: 0;
  max-width: 220rpx;
  padding: 16rpx 14rpx;
  background: #fff5f0;
  border-radius: 16rpx;
  border: 1rpx solid rgba(255, 87, 34, 0.25);
}

.store-label {
  font-size: 22rpx;
  color: $primary;
}

.store-name {
  font-size: 22rpx;
  color: $text-main;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.store-arrow {
  font-size: 20rpx;
  color: $primary;
}

.location-denied {
  margin: 16rpx 32rpx 0;
  padding: 16rpx 20rpx;
  background: #fff7ed;
  border-radius: 12rpx;
  font-size: 24rpx;
  color: #9a3412;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.reauth-link {
  color: $primary;
  font-weight: 600;
}

.nearby-section {
  margin: 24rpx 32rpx 0;
}

.nearby-list {
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.nearby-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 28rpx;
  border-bottom: 1rpx solid #f3f4f6;

  &:last-child {
    border-bottom: none;
  }
}

.nearby-name {
  font-size: 30rpx;
  font-weight: 600;
  color: $text-main;
}

.nearby-addr {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: $text-muted;
}

.nearby-distance {
  font-size: 26rpx;
  color: $primary;
  font-weight: 600;
  margin-left: 16rpx;
  flex-shrink: 0;
}

.state-box.mini {
  padding: 40rpx 0;
}

.location-pin {
  color: $primary;
  font-size: 30rpx;
}

.arrow-down {
  font-size: 22rpx;
  color: $text-light;
}

.header-actions {
  display: flex;
  gap: 32rpx;
  color: #4B5563;
}

.action-icon {
  font-size: 32rpx;
}

.search-box {
  background: #F3F4F6;
  border-radius: 999rpx;
  padding: 16rpx 32rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
  color: $text-light;
  font-size: 26rpx;
}

.search-icon {
  font-size: 26rpx;
}

.banner-section {
  padding: 24rpx 32rpx;
}

.banner-swiper {
  height: 280rpx;
  border-radius: 28rpx;
  overflow: hidden;
}

.banner-section :deep(uni-swiper),
.banner-section :deep(uni-swiper-item),
.banner-section :deep(.uni-swiper-wrapper),
.banner-section :deep(.uni-swiper-slide) {
  overflow: hidden;
  border-radius: 28rpx;
}

.hero-banner {
  background: linear-gradient(135deg, #FF9458 0%, #FF5722 100%);
  border-radius: 28rpx;
  padding-left: 32rpx;
  color: #fff;
  position: relative;
  overflow: hidden;
  height: 280rpx;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  box-shadow: 0 8rpx 28rpx rgba(255, 87, 34, 0.35);
}

.banner-content {
  position: relative;
  z-index: 2;
  flex: 1;
  min-width: 0;
  padding-right: 250rpx;
}

.banner-title {
  font-size: 38rpx;
  font-weight: 800;
  line-height: 1.25;
  margin-bottom: 8rpx;
  white-space: pre-line;
}

.banner-sub {
  font-size: 22rpx;
  opacity: 0.9;
  margin-bottom: 24rpx;
}

.banner-btn {
  background: #fff;
  color: $primary;
  font-size: 24rpx;
  font-weight: 700;
  padding: 12rpx 28rpx;
  border-radius: 999rpx;
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
}

.btn-arrow {
  font-size: 20rpx;
}

.banner-img {
  position: absolute;
  right: 0;
  top: 0;
  width: 240rpx;
  height: 280rpx;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;
  padding: 12rpx 32rpx 32rpx;
  background: #fff;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  font-size: 24rpx;
  color: $text-main;
  font-weight: 500;
}

.category-icon-wrapper {
  width: 104rpx;
  height: 104rpx;
  background: #FFF7ED;
  border-radius: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: 0 4rpx 12rpx rgba(255, 87, 34, 0.08);
}

.category-icon-img {
  width: 76rpx;
  height: 76rpx;
  border-radius: 20rpx;
}

.recommend-section {
  padding: 28rpx 32rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $text-main;
}

.section-more {
  font-size: 24rpx;
  color: $text-muted;
  display: flex;
  align-items: center;
  gap: 6rpx;
}

.more-arrow {
  font-size: 20rpx;
}

.recommend-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24rpx;
}

.recommend-card {
  background: #fff;
  border-radius: 28rpx;
  padding: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

  image {
    width: 100%;
    height: 196rpx;
    border-radius: 20rpx;
    margin-bottom: 16rpx;
  }

  .title {
    font-size: 26rpx;
    font-weight: 600;
    color: $text-main;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    margin-bottom: 8rpx;
  }

  .price-row {
    display: flex;
    align-items: baseline;
    gap: 12rpx;
  }

  .price {
    color: $primary;
    font-size: 30rpx;
    font-weight: 700;
  }

  .price-symbol {
    font-size: 22rpx;
  }

  .sales-count {
    font-size: 20rpx;
    color: $text-light;
  }
}

.state-box {
  padding: 80rpx 32rpx;
  text-align: center;
  color: $text-muted;
  font-size: 28rpx;

  &.empty {
    padding: 40rpx;
  }
}
</style>

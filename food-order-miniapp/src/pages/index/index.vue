<script lang="ts" setup>
import type { IBanner, ICategory, IProduct } from '@/types/food'
import { getBanners, getCategories, getProducts } from '@/api/food'
import { useAppStore } from '@/store/app'
import { ensureLogin } from '@/utils/auth'
import { formatPrice, resolveImageUrl } from '@/utils/food'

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

const loading = ref(true)
const banners = ref<IBanner[]>([])
const categories = ref<ICategory[]>([])
const recommendProducts = ref<IProduct[]>([])

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    await appStore.loadStores()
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
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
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
      <view class="home-top-nav">
        <view class="location-selector" @tap="onStoreTap">
          <text class="i-carbon-location-filled location-pin" />
          <text class="location-text">{{ appStore.getStoreLabel() }}</text>
          <text class="i-carbon-chevron-down arrow-down" />
        </view>
        <view class="header-actions">
          <text class="i-carbon-qr-code action-icon" />
          <text class="i-carbon-settings action-icon" />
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
            <image :src="resolveImageUrl(product.image)" mode="aspectFill" />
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

.home-top-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.location-selector {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: $text-main;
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
  height: 250rpx;
  border-radius: 28rpx;
  overflow: hidden;
}

.hero-banner {
  background: linear-gradient(135deg, #FF9458 0%, #FF5722 100%);
  border-radius: 28rpx;
  padding: 36rpx 32rpx;
  color: #fff;
  position: relative;
  overflow: hidden;
  min-height: 250rpx;
  box-shadow: 0 8rpx 28rpx rgba(255, 87, 34, 0.35);
}

.banner-content {
  position: relative;
  z-index: 2;
  max-width: 58%;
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
  right: -10rpx;
  bottom: -12rpx;
  width: 280rpx;
  height: 240rpx;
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

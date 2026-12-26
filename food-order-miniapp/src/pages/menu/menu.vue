<script lang="ts" setup>
import type { ICategory, IProduct } from '@/types/food'
import { getCategories, getProducts } from '@/api/food'
import { useAppStore } from '@/store/app'
import { useCartStore } from '@/store/cart'
import { ensureLogin } from '@/utils/auth'
import { formatPrice } from '@/utils/food'
import { useProductImage } from '@/utils/product-image'

defineOptions({
  name: 'Menu',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '点餐',
  },
})

const appStore = useAppStore()
const cartStore = useCartStore()
const { getProductImage, onProductImageError } = useProductImage()

const loading = ref(true)
const categories = ref<ICategory[]>([])
const products = ref<IProduct[]>([])
const activeCategoryId = ref<number | null>(null)

const filteredProducts = computed(() => {
  if (!activeCategoryId.value)
    return products.value
  return products.value.filter(p => p.categoryId === activeCategoryId.value)
})

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    await appStore.loadStores()
    const storeId = appStore.currentStore?.id
    const [categoryList, productList] = await Promise.all([
      getCategories(storeId),
      getProducts({ storeId }),
    ])
    categories.value = categoryList
    products.value = productList
    const pendingId = appStore.consumePendingMenuCategory()
    if (pendingId != null && categoryList.some(c => c.id === pendingId)) {
      activeCategoryId.value = pendingId
    }
    else if (categoryList.length && (activeCategoryId.value == null || !categoryList.some(c => c.id === activeCategoryId.value))) {
      activeCategoryId.value = categoryList[0].id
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

function selectCategory(id: number) {
  activeCategoryId.value = id
}

function goSearch() {
  uni.navigateTo({ url: '/pages/search/search' })
}

function goCart() {
  uni.navigateTo({ url: '/pages/cart/cart' })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}

function goProduct(id: number) {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

async function addToCart(product: IProduct) {
  try {
    await ensureLogin()
    await cartStore.addItem(product.id)
    uni.showToast({ title: `已添加「${product.name}」`, icon: 'none' })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '添加失败', icon: 'none' })
  }
}

onShow(async () => {
  await loadData()
  try {
    await ensureLogin()
    await cartStore.fetchCart()
  }
  catch {}
})
</script>

<template>
  <view class="page">
    <view class="page-nav-bar pt-safe">
      <view class="page-nav-left" @tap="goHome">
        <text class="i-carbon-chevron-left nav-icon" />
      </view>
      <view class="page-nav-title">点餐</view>
      <view class="page-nav-right" @tap="goCart">
        <text class="i-carbon-shopping-cart nav-icon" />
        <view v-if="cartStore.totalCount > 0" class="cart-badge">{{ cartStore.totalCount }}</view>
      </view>
    </view>

    <view class="order-search-bar">
      <view class="search-box" @tap="goSearch">
        <text class="i-carbon-search" />
        <text>搜索菜品</text>
      </view>
    </view>

    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>

    <view v-else class="menu-split-view">
      <scroll-view class="category-sidebar" scroll-y>
        <view
          v-for="cat in categories"
          :key="cat.id"
          class="side-cat-item"
          :class="{ active: activeCategoryId === cat.id }"
          @tap="selectCategory(cat.id)"
        >
          {{ cat.name }}
        </view>
      </scroll-view>

      <scroll-view class="menu-dish-list" scroll-y>
        <view v-if="!filteredProducts.length" class="state-box empty">
          <text>该分类暂无菜品</text>
        </view>
        <view
          v-for="dish in filteredProducts"
          :key="dish.id"
          class="dish-item-card"
        >
          <image
            class="dish-thumb"
            :src="getProductImage(dish)"
            mode="aspectFill"
            @tap="goProduct(dish.id)"
            @error="onProductImageError(dish)"
          />
          <view class="dish-info">
            <view>
              <view class="dish-name" @tap="goProduct(dish.id)">{{ dish.name }}</view>
              <view class="dish-sales">月售 {{ dish.monthlySales }}</view>
            </view>
            <view class="dish-bottom-row">
              <view class="price">
                <text class="price-symbol">¥</text>{{ formatPrice(dish.price) }}
              </view>
              <view class="add-btn" @tap="addToCart(dish)">
                <text class="i-carbon-add" />
              </view>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="food-tab-bar-space" />
  </view>
</template>

<style lang="scss" scoped>
$primary: #FF5722;
$text-main: #1F2937;
$text-muted: #6B7280;
$text-light: #9CA3AF;
$border-color: #F0F2F5;
$bg-app: #F6F7F9;

.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $bg-app;
}

.page-nav-bar {
  height: 88rpx;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32rpx;
  border-bottom: 1rpx solid $border-color;
  flex-shrink: 0;
}

.page-nav-left,
.page-nav-right {
  display: flex;
  align-items: center;
  min-width: 64rpx;
  position: relative;
}

.page-nav-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $text-main;
}

.nav-icon {
  font-size: 32rpx;
  color: $text-main;
}

.cart-badge {
  position: absolute;
  top: -12rpx;
  right: -8rpx;
  background: $primary;
  color: #fff;
  font-size: 18rpx;
  min-width: 30rpx;
  height: 30rpx;
  line-height: 30rpx;
  text-align: center;
  border-radius: 20rpx;
  padding: 0 8rpx;
}

.order-search-bar {
  padding: 16rpx 32rpx;
  background: #fff;
  border-bottom: 1rpx solid $border-color;
  flex-shrink: 0;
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

.menu-split-view {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.category-sidebar {
  width: 164rpx;
  background: #F3F4F6;
  flex-shrink: 0;
  height: 100%;
}

.side-cat-item {
  padding: 28rpx 16rpx;
  font-size: 24rpx;
  color: $text-muted;
  text-align: center;
  position: relative;

  &.active {
    background: #fff;
    color: $primary;
    font-weight: 700;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 24rpx;
      bottom: 24rpx;
      width: 7rpx;
      background: $primary;
      border-radius: 0 8rpx 8rpx 0;
    }
  }
}

.menu-dish-list {
  flex: 1;
  background: #fff;
  padding: 16rpx 24rpx 40rpx;
  height: 100%;
}

.dish-item-card {
  display: flex;
  gap: 20rpx;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #F3F4F6;
}

.dish-thumb {
  width: 152rpx;
  height: 152rpx;
  border-radius: 20rpx;
  flex-shrink: 0;
}

.dish-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.dish-name {
  font-size: 27rpx;
  font-weight: 600;
  color: $text-main;
  line-height: 1.3;
}

.dish-sales {
  font-size: 20rpx;
  color: $text-light;
  margin-top: 4rpx;
}

.dish-bottom-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
}

.price {
  color: $primary;
  font-size: 30rpx;
  font-weight: 700;
}

.price-symbol {
  font-size: 22rpx;
}

.add-btn {
  width: 48rpx;
  height: 48rpx;
  background: $primary;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  box-shadow: 0 4rpx 10rpx rgba(255, 87, 34, 0.4);
}

.state-box {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: $text-muted;
  font-size: 28rpx;

  &.empty {
    padding: 80rpx 0;
  }
}
</style>

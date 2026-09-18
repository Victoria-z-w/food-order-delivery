<script lang="ts" setup>
import type { IProductDetail, IProductSku } from '@/types/food'
import { addFavorite, getProductDetail, removeFavorite } from '@/api/food'
import { useCartStore } from '@/store/cart'
import { ensureLogin } from '@/utils/auth'
import { formatPrice, resolveImageUrl } from '@/utils/food'

defineOptions({
  name: 'ProductDetail',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '商品详情',
  },
})

const cartStore = useCartStore()

const loading = ref(true)
const productId = ref(0)
const product = ref<IProductDetail | null>(null)
const selectedSku = ref<IProductSku | null>(null)
const quantity = ref(1)
const isFavorite = ref(false)

const displayPrice = computed(() => {
  if (selectedSku.value)
    return selectedSku.value.price
  return product.value?.price ?? 0
})

async function loadDetail() {
  if (!productId.value)
    return
  loading.value = true
  try {
    const detail = await getProductDetail(productId.value)
    product.value = detail
    isFavorite.value = !!detail.favorited
    if (detail.skus?.length) {
      selectedSku.value = detail.skus[0]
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

function selectSku(sku: IProductSku) {
  selectedSku.value = sku
}

function updateQty(delta: number) {
  quantity.value = Math.max(1, quantity.value + delta)
}

async function toggleFavorite() {
  if (!product.value)
    return
  try {
    if (isFavorite.value) {
      await removeFavorite(product.value.id)
      isFavorite.value = false
      uni.showToast({ title: '已取消收藏', icon: 'none' })
    }
    else {
      await addFavorite(product.value.id)
      isFavorite.value = true
      uni.showToast({ title: '已加入收藏', icon: 'none' })
    }
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

async function addToCart() {
  if (!product.value)
    return
  try {
    await ensureLogin()
    await cartStore.addItem(product.value.id, selectedSku.value?.id, quantity.value)
    uni.showToast({ title: `已加入购物车 (${quantity.value}份)`, icon: 'success' })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '添加失败', icon: 'none' })
  }
}

async function buyNow() {
  if (!product.value)
    return
  try {
    await ensureLogin()
    await cartStore.buyNow(product.value.id, selectedSku.value?.id, quantity.value)
    uni.navigateTo({ url: '/pages/checkout/checkout' })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '下单失败', icon: 'none' })
  }
}

function goBack() {
  uni.navigateBack()
}

onLoad((options) => {
  productId.value = Number(options?.id || 0)
  loadDetail()
})
</script>

<template>
  <view class="page">
    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>

    <template v-else-if="product">
      <view class="detail-hero">
        <view class="detail-nav-floating pt-safe">
          <view class="float-circle-btn" @tap="goBack">
            <text class="i-carbon-chevron-left" />
          </view>
          <view class="float-actions">
            <view class="float-circle-btn">
              <text class="i-carbon-share" />
            </view>
            <view class="float-circle-btn">
              <text class="i-carbon-overflow-menu-horizontal" />
            </view>
          </view>
        </view>
        <image class="detail-hero-img" :src="resolveImageUrl(product.image)" mode="aspectFill" />
      </view>

      <view class="detail-body">
        <view class="detail-title">{{ product.name }}</view>
        <view class="detail-price-row">
          <text class="price">
            <text class="price-symbol">¥</text>{{ formatPrice(displayPrice) }}
          </text>
          <text class="sales-count">月售 {{ product.monthlySales }}</text>
        </view>
        <view v-if="product.description" class="detail-desc">{{ product.description }}</view>

        <view v-if="product.skus?.length" class="detail-section">
          <view class="detail-section-title">规格选择</view>
          <view class="spec-pills">
            <view
              v-for="sku in product.skus"
              :key="sku.id"
              class="spec-pill"
              :class="{ active: selectedSku?.id === sku.id }"
              @tap="selectSku(sku)"
            >
              {{ sku.skuName }}{{ sku.skuValues ? ` (${sku.skuValues})` : '' }}
            </view>
          </view>
        </view>

        <view class="spec-selector-row">
          <view class="detail-section-title">购买数量</view>
          <view class="quantity-stepper">
            <view class="stepper-btn" @tap="updateQty(-1)">
              <text class="i-carbon-subtract" />
            </view>
            <view class="stepper-count">{{ quantity }}</view>
            <view class="stepper-btn primary" @tap="updateQty(1)">
              <text class="i-carbon-add" />
            </view>
          </view>
        </view>
      </view>

      <view class="detail-bottom-bar pb-safe">
        <view class="favorite-btn" :class="{ active: isFavorite }" @tap="toggleFavorite">
          <text :class="isFavorite ? 'i-carbon-favorite-filled' : 'i-carbon-favorite'" />
          <text>{{ isFavorite ? '已收藏' : '收藏' }}</text>
        </view>
        <view class="add-cart-btn" @tap="addToCart">加入购物车</view>
        <view class="buy-now-btn" @tap="buyNow">立即下单</view>
      </view>
    </template>

    <view v-else class="state-box">
      <text>商品不存在</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
$primary: #FF5722;
$text-main: #1F2937;
$text-muted: #6B7280;
$text-light: #9CA3AF;
$border-color: #F0F2F5;

.page {
  min-height: 100vh;
  background: #F6F7F9;
  padding-bottom: 140rpx;
}

.detail-hero {
  position: relative;
  width: 100%;
  height: 460rpx;
  background: #FFE8DD;
  overflow: hidden;
}

.detail-hero-img {
  width: 100%;
  height: 100%;
}

.detail-nav-floating {
  position: absolute;
  top: 20rpx;
  left: 24rpx;
  right: 24rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 10;
}

.float-actions {
  display: flex;
  gap: 16rpx;
}

.float-circle-btn {
  width: 64rpx;
  height: 64rpx;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26rpx;
}

.detail-body {
  background: #fff;
  padding: 32rpx;
  margin-top: -24rpx;
  border-radius: 40rpx 40rpx 0 0;
  position: relative;
  z-index: 5;
}

.detail-title {
  font-size: 36rpx;
  font-weight: 700;
  color: $text-main;
  margin-bottom: 12rpx;
}

.detail-price-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 20rpx;
}

.price {
  color: $primary;
  font-size: 40rpx;
  font-weight: 700;
}

.price-symbol {
  font-size: 22rpx;
}

.sales-count {
  font-size: 22rpx;
  color: $text-light;
}

.detail-desc {
  font-size: 24rpx;
  color: $text-muted;
  line-height: 1.5;
  margin-bottom: 32rpx;
}

.detail-section {
  margin-bottom: 32rpx;
}

.detail-section-title {
  font-size: 26rpx;
  font-weight: 700;
  color: $text-main;
  margin-bottom: 16rpx;
}

.spec-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.spec-pill {
  padding: 10rpx 28rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  border: 1rpx solid #E5E7EB;
  background: #F9FAFB;
  color: $text-main;

  &.active {
    background: $primary;
    border-color: $primary;
    color: #fff;
    font-weight: 600;
  }
}

.spec-selector-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 28rpx;
}

.quantity-stepper {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.stepper-btn {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  border: 1rpx solid #D1D5DB;
  background: #fff;
  color: $text-main;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;

  &.primary {
    background: $primary;
    border-color: $primary;
    color: #fff;
  }
}

.stepper-count {
  font-size: 26rpx;
  font-weight: 600;
  min-width: 32rpx;
  text-align: center;
}

.detail-bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 120rpx;
  background: #fff;
  border-top: 1rpx solid $border-color;
  display: flex;
  align-items: center;
  padding: 0 32rpx;
  gap: 20rpx;
  z-index: 50;
}

.favorite-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
  color: $text-muted;
  font-size: 20rpx;

  text:first-child {
    font-size: 36rpx;
  }

  &.active {
    color: $primary;
  }
}

.add-cart-btn,
.buy-now-btn {
  flex: 1;
  height: 84rpx;
  border-radius: 999rpx;
  font-size: 28rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.add-cart-btn {
  background: #fff;
  color: $primary;
  border: 2rpx solid $primary;
}

.buy-now-btn {
  background: linear-gradient(135deg, #FF6F3C 0%, #FF4500 100%);
  color: #fff;
  box-shadow: 0 8rpx 28rpx rgba(255, 87, 34, 0.35);
}

.state-box {
  padding: 120rpx 32rpx;
  text-align: center;
  color: $text-muted;
  font-size: 28rpx;
}
</style>

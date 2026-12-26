<script lang="ts" setup>
import { getAddresses, getFavorites, getPointsSummary, getUserCoupons } from '@/api/food'
import { useTokenStore } from '@/store/token'
import { useUserStore } from '@/store/user'
import { ensureLogin, loginNow } from '@/utils/auth'
import { isManualLogout } from '@/utils/login-state'
import { getLevelLabel, resolveAvatarUrl } from '@/utils/food'

defineOptions({
  name: 'Me',
})

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '我的',
  },
})

const userStore = useUserStore()
const tokenStore = useTokenStore()
const loggedIn = computed(() => tokenStore.hasLogin && !isManualLogout())

const loading = ref(true)
const couponCount = ref(0)
const favoriteCount = ref(0)
const addressCount = ref(0)

const pointsBalance = ref(0)

const menuItems = [
  { icon: 'i-carbon-receipt', label: '我的订单', action: 'orders' },
  { icon: 'i-carbon-favorite', label: '我的收藏', action: 'favorites' },
  { icon: 'i-carbon-location', label: '收货地址', action: 'address' },
  { icon: 'i-carbon-gift', label: '积分中心', action: 'pointsCenter' },
  { icon: 'i-carbon-headset', label: '联系客服', action: 'service' },
  { icon: 'i-carbon-chat', label: '意见反馈', action: 'feedback' },
  { icon: 'i-carbon-settings', label: '设置', action: 'settings' },
]

function resetStats() {
  couponCount.value = 0
  favoriteCount.value = 0
  addressCount.value = 0
  pointsBalance.value = 0
}

async function onLogin() {
  try {
    await loginNow()
    await loadStats()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '登录失败', icon: 'none' })
  }
}

async function loadStats() {
  tokenStore.updateNowTime()
  if (!loggedIn.value) {
    resetStats()
    loading.value = false
    return
  }
  loading.value = true
  try {
    await ensureLogin()
    if (!tokenStore.hasLogin) {
      resetStats()
      return
    }
    await userStore.fetchUserInfo()
    const [coupons, favorites, addresses, pointsSummary] = await Promise.all([
      getUserCoupons('UNUSED').catch(() => []),
      getFavorites().catch(() => []),
      getAddresses().catch(() => []),
      getPointsSummary().catch(() => ({ currentPoints: userStore.userInfo.points || 0 })),
    ])
    couponCount.value = coupons.length
    favoriteCount.value = favorites.length
    addressCount.value = addresses.length
    pointsBalance.value = pointsSummary.currentPoints ?? userStore.userInfo.points ?? 0
  }
  catch (e) {
    console.error(e)
  }
  finally {
    loading.value = false
  }
}

const pageRoutes: Record<string, string> = {
  favorites: '/pages/me/favorites',
  address: '/pages/me/address-list',
  pointsCenter: '/pages/me/point-center',
  service: '/pages/me/service',
  feedback: '/pages/me/feedback',
  settings: '/pages/me/settings',
}

function onMenuTap(action: string) {
  if (action === 'orders') {
    uni.switchTab({ url: '/pages/orders/orders' })
    return
  }
  const url = pageRoutes[action]
  if (url)
    uni.navigateTo({ url })
}

function onStatTap(type: 'coupon' | 'points' | 'favorite' | 'address') {
  const map = {
    coupon: '/pages/me/coupons',
    points: '/pages/me/point-center',
    favorite: '/pages/me/favorites',
    address: '/pages/me/address-list',
  }
  uni.navigateTo({ url: map[type] })
}

function goSettings() {
  uni.navigateTo({ url: '/pages/me/settings' })
}

onShow(() => {
  loadStats()
})
</script>

<template>
  <view class="page food-page">
    <view class="profile-header-gradient pt-safe">
      <view class="profile-settings-btn" @tap="goSettings">
        <text class="i-carbon-settings settings-icon" />
      </view>
      <view class="profile-user-info">
        <image
          class="profile-avatar"
          :src="loggedIn ? resolveAvatarUrl(userStore.userInfo.avatar) : '/static/images/default-avatar.png'"
          mode="aspectFill"
          @tap="loggedIn ? undefined : onLogin()"
        />
        <view class="profile-name-box">
          <view class="profile-username">{{ loggedIn ? (userStore.userInfo.nickname || '微信用户') : '未登录' }}</view>
          <view v-if="loggedIn" class="profile-badge">
            <text class="i-carbon-trophy badge-icon" />
            {{ getLevelLabel(userStore.userInfo.level || 1) }}
          </view>
          <view v-else class="profile-badge login-badge" @tap="onLogin">点击登录</view>
        </view>
      </view>
    </view>

    <view class="profile-stats-card">
      <view class="stat-item" @tap="onStatTap('coupon')">
        <view class="stat-num">{{ couponCount }}</view>
        <view class="stat-label">优惠券</view>
      </view>
      <view class="stat-item" @tap="onStatTap('points')">
        <view class="stat-num">{{ pointsBalance }}</view>
        <view class="stat-label">积分</view>
      </view>
      <view class="stat-item" @tap="onStatTap('favorite')">
        <view class="stat-num">{{ favoriteCount }}</view>
        <view class="stat-label">收藏</view>
      </view>
      <view class="stat-item" @tap="onStatTap('address')">
        <view class="stat-num">{{ addressCount }}</view>
        <view class="stat-label">我的地址</view>
      </view>
    </view>

    <view class="profile-menu-card">
      <view
        v-for="item in menuItems"
        :key="item.action"
        class="profile-menu-item"
        @tap="onMenuTap(item.action)"
      >
        <view class="menu-item-left">
          <text :class="item.icon" />
          <text>{{ item.label }}</text>
          <text v-if="item.action === 'pointsCenter'" class="menu-extra">{{ pointsBalance }}积分</text>
        </view>
        <text class="i-carbon-chevron-right menu-item-arrow" />
      </view>
    </view>

    <view v-if="loading" class="loading-mask">
      <text>加载中...</text>
    </view>

    <view class="food-tab-bar-space" />
  </view>
</template>

<style lang="scss" scoped>
$primary: #FF5722;
$text-main: #1F2937;
$text-muted: #6B7280;
$bg-app: #F6F7F9;

.page {
  min-height: 100vh;
  background: $bg-app;
  padding-bottom: 0;
}

.profile-header-gradient {
  background: linear-gradient(135deg, #FF7B40 0%, #FF501A 100%);
  padding: 32rpx 32rpx 90rpx;
  color: #fff;
  position: relative;
}

.profile-settings-btn {
  position: absolute;
  top: calc(env(safe-area-inset-top) + 24rpx);
  right: 32rpx;
  padding: 8rpx;

  &:active {
    opacity: 0.7;
  }
}

.settings-icon {
  font-size: 34rpx;
}

.profile-user-info {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-top: 40rpx;
}

.profile-avatar {
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.8);
  background: #fff;
}

.profile-username {
  font-size: 32rpx;
  font-weight: 700;
}

.profile-badge {
  background: rgba(255, 255, 255, 0.25);
  padding: 4rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  display: inline-flex;
  align-items: center;
  gap: 4rpx;
  margin-top: 8rpx;
}

.login-badge {
  background: #fff;
  color: #ff5722;
}

.badge-icon {
  font-size: 20rpx;
  color: #FFD700;
}

.profile-stats-card {
  margin: -60rpx 28rpx 24rpx;
  background: #fff;
  border-radius: 28rpx;
  padding: 28rpx 0;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  position: relative;
  z-index: 10;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;

  &:active {
    opacity: 0.7;
  }
}

.stat-num {
  font-size: 34rpx;
  font-weight: 800;
  color: $text-main;
}

.stat-label {
  font-size: 22rpx;
  color: $text-muted;
}

.profile-menu-card {
  margin: 0 28rpx 32rpx;
  background: #fff;
  border-radius: 28rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.profile-menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 26rpx 32rpx;
  border-bottom: 1rpx solid #F3F4F6;

  &:last-child {
    border-bottom: none;
  }

  &:active {
    background: #F9FAFB;
  }
}

.menu-item-left {
  display: flex;
  align-items: center;
  gap: 24rpx;
  flex: 1;
  font-size: 27rpx;
  font-weight: 500;
  color: $text-main;

  text:first-child {
    font-size: 30rpx;
    color: $primary;
    width: 36rpx;
    text-align: center;
  }
}

.menu-extra {
  margin-left: auto;
  margin-right: 8rpx;
  font-size: 24rpx;
  color: #ff5722;
  font-weight: 600;
}

.menu-item-arrow {
  color: #D1D5DB;
  font-size: 24rpx;
}

.loading-mask {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.6);
  color: $text-muted;
  font-size: 28rpx;
  z-index: 100;
}
</style>

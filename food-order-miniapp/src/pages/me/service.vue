<script lang="ts" setup>
import { useAppStore } from '@/store/app'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '联系客服',
  },
})

const appStore = useAppStore()
const loading = ref(true)

const servicePhone = computed(() => appStore.currentStore?.phone || '0571-88880001')
const serviceHours = computed(() => appStore.currentStore?.businessHours || '09:00-22:00')
const storeName = computed(() => appStore.currentStore?.name || '绿城广场店')

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    await appStore.loadStores()
  }
  finally {
    loading.value = false
  }
}

function onCall() {
  uni.makePhoneCall({ phoneNumber: servicePhone.value.replace(/-/g, '') })
}

function copyPhone() {
  uni.setClipboardData({
    data: servicePhone.value,
    success: () => uni.showToast({ title: '已复制电话', icon: 'none' }),
  })
}

onShow(() => {
  loadData()
})
</script>

<template>
  <view class="page">
    <view class="card">
      <text class="i-carbon-headset hero-icon" />
      <view class="title">在线客服</view>
      <view class="desc">如有订单、配送或商品问题，欢迎联系我们</view>
    </view>

    <view class="info-card">
      <view class="row">
        <text class="label">服务门店</text>
        <text class="value">{{ storeName }}</text>
      </view>
      <view class="row">
        <text class="label">服务时间</text>
        <text class="value">{{ serviceHours }}</text>
      </view>
      <view class="row">
        <text class="label">客服电话</text>
        <text class="value phone" @tap="copyPhone">{{ servicePhone }}</text>
      </view>
    </view>

    <view class="actions">
      <view class="call-btn" @tap="onCall">
        <text class="i-carbon-phone" />
        拨打客服电话
      </view>
    </view>

    <view v-if="loading" class="loading-tip">加载中...</view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
  padding: 24rpx;
}

.card {
  background: linear-gradient(135deg, #ff7b40, #ff501a);
  border-radius: 24rpx;
  padding: 48rpx 32rpx;
  text-align: center;
  color: #fff;
  margin-bottom: 24rpx;
}

.hero-icon {
  font-size: 80rpx;
  opacity: 0.95;
}

.title {
  font-size: 36rpx;
  font-weight: 700;
  margin-top: 16rpx;
}

.desc {
  margin-top: 12rpx;
  font-size: 24rpx;
  opacity: 0.9;
  line-height: 1.5;
}

.info-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 8rpx 28rpx;
  margin-bottom: 32rpx;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 0;
  border-bottom: 1rpx solid #f3f4f6;
  font-size: 28rpx;

  &:last-child {
    border-bottom: none;
  }
}

.label {
  color: #6b7280;
}

.value {
  color: #1f2937;
  font-weight: 500;

  &.phone {
    color: #ff5722;
  }
}

.actions {
  padding: 0 8rpx;
}

.call-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  background: #ff5722;
  color: #fff;
  padding: 28rpx;
  border-radius: 999rpx;
  font-size: 30rpx;
  font-weight: 600;
}

.loading-tip {
  text-align: center;
  color: #9ca3af;
  font-size: 24rpx;
  margin-top: 24rpx;
}
</style>

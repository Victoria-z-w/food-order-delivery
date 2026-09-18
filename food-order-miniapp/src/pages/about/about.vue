<script lang="ts" setup>
definePage({
  style: {
    navigationBarTitleText: '关于我们',
  },
})
</script>

<template>
  <view class="page">
    <image class="logo" src="/static/logo.webp" mode="aspectFit" />
    <view class="name">餐饮点餐</view>
    <view class="version">版本 1.0.0</view>
    <view class="desc">
      专注美味汉堡与快餐点餐体验，支持在线下单、外卖配送与门店自取。
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
  padding: 80rpx 48rpx;
  text-align: center;
}

.logo {
  width: 120rpx;
  height: 120rpx;
  margin: 0 auto 24rpx;
}

.name {
  font-size: 36rpx;
  font-weight: 700;
  color: #1f2937;
}

.version {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
}

.desc {
  margin-top: 48rpx;
  font-size: 28rpx;
  color: #6b7280;
  line-height: 1.7;
}
</style>

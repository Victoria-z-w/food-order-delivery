<script lang="ts" setup>
import { useTokenStore } from '@/store/token'
import { useUserStore } from '@/store/user'
import { ensureLogin } from '@/utils/auth'
import { isManualLogout } from '@/utils/login-state'
import { resolveAvatarUrl } from '@/utils/food'

definePage({
  style: {
    navigationBarTitleText: '设置',
  },
})

const userStore = useUserStore()
const tokenStore = useTokenStore()

const version = '1.0.0'
const uploading = ref(false)
const avatarSrc = computed(() => resolveAvatarUrl(userStore.userInfo.avatar))

onShow(() => {
  if (isManualLogout())
    return
  ensureLogin()
    .then(() => userStore.fetchUserInfo())
    .catch(() => {})
})

function onChooseAvatar() {
  if (uploading.value)
    return
  uni.showActionSheet({
    itemList: ['从相册选择', '拍照'],
    success: (sheet) => {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: [sheet.tapIndex === 1 ? 'camera' : 'album'],
        success: (res) => {
          const path = res.tempFilePaths?.[0]
          if (path)
            uploadAvatar(path)
        },
      })
    },
  })
}

function uploadAvatar(filePath: string) {
  uploading.value = true
  uni.showLoading({ title: '上传中', mask: true })
  uni.uploadFile({
    url: '/api/user/avatar',
    filePath,
    name: 'file',
    success: (res) => {
      uni.hideLoading()
      let body: { code?: number, message?: string, data?: { avatar?: string } } = {}
      try {
        body = JSON.parse(res.data || '{}')
      }
      catch {
        uni.showToast({ title: '上传失败', icon: 'none' })
        return
      }
      if (body.code !== 200 || !body.data?.avatar) {
        uni.showToast({ title: body.message || '上传失败', icon: 'none' })
        return
      }
      userStore.setUserAvatar(resolveAvatarUrl(body.data.avatar))
      uni.showToast({ title: '头像已更新', icon: 'success' })
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '上传失败', icon: 'none' })
    },
    complete: () => {
      uploading.value = false
    },
  })
}

function goAbout() {
  uni.navigateTo({ url: '/pages/about/about' })
}

function onClearCache() {
  uni.showModal({
    title: '清除缓存',
    content: '将清除本地缓存数据（不会退出登录）',
    success: (res) => {
      if (!res.confirm)
        return
      try {
        const token = uni.getStorageSync('token')
        const user = uni.getStorageSync('user')
        uni.clearStorageSync()
        if (token)
          uni.setStorageSync('token', token)
        if (user)
          uni.setStorageSync('user', user)
        uni.showToast({ title: '缓存已清除', icon: 'success' })
      }
      catch {
        uni.showToast({ title: '清除失败', icon: 'none' })
      }
    },
  })
}

function onLogout() {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出当前账号吗？',
    success: async (res) => {
      if (!res.confirm)
        return
      await tokenStore.logout()
      uni.showToast({ title: '已退出登录', icon: 'none' })
      uni.switchTab({ url: '/pages/index/index' })
    },
  })
}
</script>

<template>
  <view class="page">
    <view class="card">
      <view class="row link" @tap="onChooseAvatar">
        <text class="label">头像</text>
        <view class="avatar-side">
          <image class="avatar" :src="avatarSrc" mode="aspectFill" />
          <text class="i-carbon-chevron-right arrow" />
        </view>
      </view>
      <view class="row">
        <text class="label">昵称</text>
        <text class="value">{{ userStore.userInfo.nickname || '未设置' }}</text>
      </view>
      <view class="row">
        <text class="label">手机号</text>
        <text class="value">{{ userStore.userInfo.phone || '未绑定' }}</text>
      </view>
      <view class="row">
        <text class="label">版本号</text>
        <text class="value">{{ version }}</text>
      </view>
    </view>

    <view class="card">
      <view class="row link" @tap="goAbout">
        <text class="label">关于我们</text>
        <text class="i-carbon-chevron-right arrow" />
      </view>
      <view class="row link" @tap="onClearCache">
        <text class="label">清除缓存</text>
        <text class="i-carbon-chevron-right arrow" />
      </view>
    </view>

    <view class="logout-wrap">
      <view class="logout-btn" @tap="onLogout">退出登录</view>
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
  margin-bottom: 24rpx;
  overflow: hidden;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid #f3f4f6;
  font-size: 28rpx;

  &:last-child {
    border-bottom: none;
  }

  &.link:active {
    background: #f9fafb;
  }
}

.label {
  color: #374151;
}

.value {
  color: #6b7280;
}

.arrow {
  color: #d1d5db;
  font-size: 24rpx;
}

.avatar-side {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #f3f4f6;
}

.logout-wrap {
  margin-top: 48rpx;
}

.logout-btn {
  background: #fff;
  color: #ef4444;
  text-align: center;
  padding: 28rpx;
  border-radius: 20rpx;
  font-size: 30rpx;
  font-weight: 500;
}
</style>

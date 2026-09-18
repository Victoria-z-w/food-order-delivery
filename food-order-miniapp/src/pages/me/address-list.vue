<script lang="ts" setup>
import type { IAddress } from '@/types/food'
import { deleteAddress, getAddresses } from '@/api/food'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '收货地址',
  },
})

const loading = ref(true)
const list = ref<IAddress[]>([])

function fullAddress(addr: IAddress) {
  return `${addr.province || ''}${addr.city || ''}${addr.district || ''}${addr.address}${addr.doorNo || ''}`
}

async function loadList() {
  loading.value = true
  try {
    await ensureLogin()
    list.value = await getAddresses()
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

function goCreate() {
  uni.navigateTo({ url: '/pages/me/address-edit' })
}

function goEdit(id: number) {
  uni.navigateTo({ url: `/pages/me/address-edit?id=${id}` })
}

function onDelete(addr: IAddress) {
  uni.showModal({
    title: '删除地址',
    content: '确定删除该收货地址吗？',
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        await deleteAddress(addr.id)
        list.value = list.value.filter(a => a.id !== addr.id)
        uni.showToast({ title: '已删除', icon: 'none' })
      }
      catch (e) {
        console.error(e)
        uni.showToast({ title: '删除失败', icon: 'none' })
      }
    },
  })
}

onShow(() => {
  loadList()
})
</script>

<template>
  <view class="page">
    <view v-if="loading" class="state-box">
      <text>加载中...</text>
    </view>
    <view v-else-if="!list.length" class="state-box empty">
      <text>暂无收货地址</text>
    </view>
    <view v-else class="list">
      <view v-for="addr in list" :key="addr.id" class="card">
        <view class="card-main" @tap="goEdit(addr.id)">
          <view class="row">
            <text class="name">{{ addr.name }}</text>
            <text class="phone">{{ addr.phone }}</text>
            <text v-if="addr.isDefault === 1" class="tag">默认</text>
          </view>
          <view class="detail">{{ fullAddress(addr) }}</view>
        </view>
        <view class="actions">
          <text @tap="goEdit(addr.id)">编辑</text>
          <text class="del" @tap="onDelete(addr)">删除</text>
        </view>
      </view>
    </view>
    <view class="footer">
      <view class="add-btn" @tap="goCreate">
        + 新增收货地址
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
  padding: 24rpx 24rpx 160rpx;
}

.state-box {
  padding: 120rpx 0;
  text-align: center;
  color: #6b7280;
  font-size: 28rpx;
}

.card {
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
}

.card-main {
  padding: 24rpx 28rpx;
}

.row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  flex-wrap: wrap;
}

.name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
}

.phone {
  font-size: 28rpx;
  color: #374151;
}

.tag {
  font-size: 20rpx;
  color: #ff5722;
  border: 1rpx solid #ff5722;
  padding: 2rpx 10rpx;
  border-radius: 6rpx;
}

.detail {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #6b7280;
  line-height: 1.5;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 32rpx;
  padding: 16rpx 28rpx;
  border-top: 1rpx solid #f3f4f6;
  font-size: 26rpx;
  color: #6b7280;

  .del {
    color: #ef4444;
  }
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 24rpx 32rpx calc(24rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.add-btn {
  background: #ff5722;
  color: #fff;
  text-align: center;
  padding: 24rpx;
  border-radius: 999rpx;
  font-size: 30rpx;
  font-weight: 600;
}
</style>

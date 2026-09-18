<script lang="ts" setup>
import type { IPointRecord } from '@/types/food'
import { getPointRecords } from '@/api/food'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '积分明细',
  },
})

const loading = ref(true)
const list = ref<IPointRecord[]>([])

const typeText: Record<string, string> = {
  EARN_ORDER: '订单消费获得积分',
  EARN_SIGN: '签到获得',
  EXCHANGE: '积分兑换',
  ADMIN_ADD: '管理员增加',
  ADMIN_DEDUCT: '管理员扣除',
}

function formatTime(t?: string) {
  if (!t)
    return ''
  return t.replace('T', ' ').slice(0, 16)
}

function recordTitle(r: IPointRecord) {
  return r.remark || typeText[r.type] || r.type
}

async function loadData() {
  loading.value = true
  try {
    await ensureLogin()
    list.value = await getPointRecords({ page: 1, size: 50 })
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

onShow(() => {
  loadData()
})
</script>

<template>
  <view class="page">
    <view v-if="loading" class="state-box">加载中...</view>
    <view v-else-if="!list.length" class="state-box">暂无积分记录</view>
    <view v-else class="list">
      <view v-for="item in list" :key="item.id" class="row">
        <view class="left">
          <view class="amount" :class="{ minus: item.points < 0 }">
            {{ item.points > 0 ? '+' : '' }}{{ item.points }}
          </view>
          <view class="title">{{ recordTitle(item) }}</view>
          <view class="time">{{ formatTime(item.createdAt) }}</view>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f6f7f9;
  padding: 24rpx;
}

.state-box {
  padding: 80rpx 0;
  text-align: center;
  color: #6b7280;
}

.row {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 16rpx;
}

.amount {
  font-size: 36rpx;
  font-weight: 700;
  color: #ff5722;

  &.minus {
    color: #374151;
  }
}

.title {
  margin-top: 8rpx;
  font-size: 28rpx;
  color: #1f2937;
}

.time {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #9ca3af;
}
</style>

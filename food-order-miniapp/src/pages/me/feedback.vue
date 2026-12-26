<script lang="ts" setup>
import { submitFeedback } from '@/api/food'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '意见反馈',
  },
})

const content = ref('')
const contact = ref('')
const submitting = ref(false)
const productId = ref<number | undefined>()
const productName = ref('')

onLoad((query) => {
  const id = Number(query?.productId || 0)
  productId.value = id > 0 ? id : undefined
  productName.value = query?.productName ? decodeURIComponent(String(query.productName)) : ''
})

onShow(() => {
  ensureLogin().catch(() => {})
})

async function onSubmit() {
  const text = content.value.trim()
  if (!text) {
    uni.showToast({ title: '请填写反馈内容', icon: 'none' })
    return
  }
  if (text.length < 5) {
    uni.showToast({ title: '反馈内容至少5个字', icon: 'none' })
    return
  }
  submitting.value = true
  try {
    await ensureLogin()
    await submitFeedback({
      content: text,
      contact: contact.value.trim() || undefined,
      productId: productId.value,
    })
    content.value = ''
    contact.value = ''
    uni.showToast({ title: '感谢您的反馈', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 800)
  }
  catch (e: any) {
    console.error(e)
    const msg = e?.message || e?.data?.message || '提交失败，请稍后重试'
    uni.showToast({ title: msg, icon: 'none' })
  }
  finally {
    submitting.value = false
  }
}
</script>

<template>
  <view class="page">
    <view class="form-card">
      <view v-if="productName" class="product-line">反馈商品：{{ productName }}</view>
      <view class="field">
        <view class="label">反馈内容</view>
        <textarea
          v-model="content"
          class="textarea"
          placeholder="请描述您遇到的问题或建议，我们会尽快处理"
          maxlength="500"
        />
        <view class="counter">{{ content.length }}/500</view>
      </view>
      <view class="field">
        <view class="label">联系方式（选填）</view>
        <input
          v-model="contact"
          class="input"
          placeholder="手机号或微信号，方便我们回复您"
        />
      </view>
    </view>

    <view class="tip">
      您的反馈将帮助我们改进产品和服务，感谢您的支持！
    </view>

    <view class="footer">
      <view class="submit-btn" :class="{ disabled: submitting }" @tap="onSubmit">
        {{ submitting ? '提交中...' : '提交反馈' }}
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

.form-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 24rpx 28rpx;
}

.product-line {
  margin-bottom: 20rpx;
  padding: 16rpx 20rpx;
  border-radius: 12rpx;
  background: #fff5f2;
  color: #ff5722;
  font-size: 26rpx;
}

.field {
  margin-bottom: 24rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.label {
  font-size: 28rpx;
  font-weight: 600;
  color: #374151;
  margin-bottom: 16rpx;
}

.textarea {
  width: 100%;
  min-height: 240rpx;
  font-size: 28rpx;
  color: #1f2937;
  line-height: 1.6;
}

.input {
  width: 100%;
  font-size: 28rpx;
  color: #1f2937;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f3f4f6;
}

.counter {
  text-align: right;
  font-size: 22rpx;
  color: #9ca3af;
  margin-top: 8rpx;
}

.tip {
  margin-top: 24rpx;
  padding: 0 8rpx;
  font-size: 24rpx;
  color: #9ca3af;
  line-height: 1.5;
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

.submit-btn {
  background: #ff5722;
  color: #fff;
  text-align: center;
  padding: 24rpx;
  border-radius: 999rpx;
  font-size: 30rpx;
  font-weight: 600;

  &.disabled {
    opacity: 0.6;
  }
}
</style>

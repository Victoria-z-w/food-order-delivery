<script lang="ts" setup>
import { createAddress, getAddresses, updateAddress } from '@/api/food'
import { ensureLogin } from '@/utils/auth'

definePage({
  style: {
    navigationBarTitleText: '编辑地址',
  },
})

const addressId = ref<number | null>(null)
const saving = ref(false)

const form = ref({
  name: '',
  phone: '',
  province: '山东省',
  city: '潍坊市',
  district: '',
  address: '',
  isDefault: false,
})

onLoad((query) => {
  if (query?.id)
    addressId.value = Number(query.id)
})

async function loadDetail() {
  if (!addressId.value)
    return
  await ensureLogin()
  const list = await getAddresses()
  const addr = list.find(a => a.id === addressId.value)
  if (!addr)
    return
  form.value = {
    name: addr.name,
    phone: addr.phone,
    province: !addr.province || addr.province.includes('浙江') ? '山东省' : addr.province,
    city: addr.city || '潍坊市',
    district: addr.district || '',
    address: addr.address,
    isDefault: addr.isDefault === 1,
  }
  uni.setNavigationBarTitle({ title: '编辑地址' })
}

onShow(() => {
  if (addressId.value)
    loadDetail()
  else
    uni.setNavigationBarTitle({ title: '新增地址' })
})

function onDefaultChange(e: { detail: { value: boolean } }) {
  form.value.isDefault = e.detail.value
}

async function onSave() {
  const { name, phone, district, address } = form.value
  if (!name.trim() || !phone.trim() || !district.trim() || !address.trim()) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }
  if (!/^1\d{10}$/.test(phone.trim())) {
    uni.showToast({ title: '手机号格式不正确', icon: 'none' })
    return
  }
  saving.value = true
  try {
    await ensureLogin()
    const payload = {
      name: name.trim(),
      phone: phone.trim(),
      province: form.value.province,
      city: form.value.city,
      district: district.trim(),
      address: address.trim(),
      isDefault: form.value.isDefault,
    }
    if (addressId.value)
      await updateAddress(addressId.value, payload)
    else
      await createAddress(payload)
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 500)
  }
  catch (e) {
    console.error(e)
    uni.showToast({ title: '保存失败', icon: 'none' })
  }
  finally {
    saving.value = false
  }
}
</script>

<template>
  <view class="page">
    <view class="form-card">
      <view class="field">
        <text class="label">联系人</text>
        <input v-model="form.name" class="input" placeholder="姓名" />
      </view>
      <view class="field">
        <text class="label">手机号</text>
        <input v-model="form.phone" class="input" type="number" maxlength="11" placeholder="11位手机号" />
      </view>
      <view class="field">
        <text class="label">所在地区</text>
        <input v-model="form.district" class="input" placeholder="区/县，如奎文区" />
      </view>
      <view class="field">
        <text class="label">详细地址</text>
        <textarea v-model="form.address" class="textarea" placeholder="街道、门牌号等" />
      </view>
      <view class="field row">
        <text class="label">设为默认地址</text>
        <switch :checked="form.isDefault" color="#FF5722" @change="onDefaultChange" />
      </view>
    </view>
    <view class="footer">
      <view class="save-btn" :class="{ disabled: saving }" @tap="onSave">
        {{ saving ? '保存中...' : '保存' }}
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
  padding: 8rpx 28rpx;
}

.field {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f3f4f6;

  &:last-child {
    border-bottom: none;
  }

  &.row {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}

.label {
  display: block;
  font-size: 26rpx;
  color: #6b7280;
  margin-bottom: 12rpx;
}

.row .label {
  margin-bottom: 0;
}

.input,
.textarea {
  width: 100%;
  font-size: 28rpx;
  color: #1f2937;
}

.textarea {
  min-height: 120rpx;
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 24rpx 32rpx calc(24rpx + env(safe-area-inset-bottom));
  background: #fff;
}

.save-btn {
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

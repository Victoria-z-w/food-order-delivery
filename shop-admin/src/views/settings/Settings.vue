<script setup lang="ts">
import { ref } from 'vue'
import { Form, FormInput, Button, Toast, Card, Switch } from '@kousum/semi-ui-vue'
import { useUserStore } from '@/stores/user'
import { isOrderNotifyEnabled, isSystemNotifyEnabled, setOrderNotifyEnabled, setSystemNotifyEnabled } from '@/utils/admin-notify'

const userStore = useUserStore()
const saving = ref(false)
const notifyOrder = ref(isOrderNotifyEnabled())
const notifySystem = ref(isSystemNotifyEnabled())

const initValues = {
  nickname: userStore.userInfo?.nickname || '',
  account: userStore.userInfo?.account || '',
  phone: userStore.userInfo?.phone || '',
}

function onOrderNotifyChange(value: boolean | string) {
  if (typeof value !== 'boolean')
    return
  notifyOrder.value = value
  setOrderNotifyEnabled(value)
}

function onSystemNotifyChange(value: boolean | string) {
  if (typeof value !== 'boolean')
    return
  notifySystem.value = value
  setSystemNotifyEnabled(value)
}

async function handleSubmit(values: Record<string, any>) {
  saving.value = true
  try {
    const updated = { ...userStore.userInfo, ...values }
    userStore.setLogin(userStore.token, updated)
    Toast.success('设置已保存')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="settings-page">
    <Card title="账号信息" :style="{ marginBottom: '16px' }">
      <Form :init-values="initValues" @submit="handleSubmit">
        <FormInput field="nickname" label="昵称" />
        <FormInput field="account" label="账号" disabled />
        <FormInput field="phone" label="手机号" placeholder="请输入手机号" />
        <Button
          html-type="submit"
          theme="solid"
          :loading="saving"
          style="background:#FF5722;border-color:#FF5722"
        >
          保存账号信息
        </Button>
      </Form>
    </Card>

    <Card title="通知设置">
      <div class="notify-row">
        <span>订单通知</span>
        <Switch :checked="notifyOrder" :onChange="onOrderNotifyChange" />
      </div>
      <div class="notify-row">
        <span>系统通知</span>
        <Switch :checked="notifySystem" :onChange="onSystemNotifyChange" />
      </div>
      <Button
        theme="solid"
        :loading="saving"
        style="background:#FF5722;border-color:#FF5722;margin-top:16px"
        @click="Toast.success('设置已保存')"
      >
        保存通知设置
      </Button>
    </Card>

    <Card title="系统信息" :style="{ marginTop: '16px' }">
      <div class="info-list">
        <div class="info-item"><span>系统版本</span><span>v1.0.0</span></div>
        <div class="info-item"><span>角色</span><span>{{ userStore.userInfo?.role || 'ADMIN' }}</span></div>
      </div>
    </Card>
  </div>
</template>

<style scoped lang="scss">
.settings-page {
  max-width: 640px;
}

.notify-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 280px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #1f2937;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #6b7280;
  padding: 8px 0;
  border-bottom: 1px solid #f3f4f6;

  span:last-child {
    color: #1f2937;
    font-weight: 500;
  }
}
</style>

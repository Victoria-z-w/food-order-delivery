<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { Button, Tag, Toast } from '@kousum/semi-ui-vue'
import { getRiderTasks, riderAccept, riderDeliver, riderPickup, updateRiderWorkStatus } from '@/api/index'
import { ORDER_STATUS } from '@/utils/constants'
import { useUserStore } from '@/stores/user'
import { useAdminStore } from '@/stores/admin'
import { onAdminRefresh } from '@/utils/admin-events'

const userStore = useUserStore()
const adminStore = useAdminStore()
const loading = ref(false)
const tasks = ref<any[]>([])
const online = ref(userStore.userInfo?.workStatus !== 'OFFLINE')

async function load(silent = false) {
  if (!silent)
    loading.value = true
  try {
    tasks.value = await getRiderTasks(adminStore.currentStoreId)
  } finally {
    if (!silent)
      loading.value = false
  }
}

async function act(fn: () => Promise<any>) {
  try {
    await fn()
    Toast.success('配送状态已更新')
    await load()
  } catch { /* interceptor */ }
}

async function toggleWork() {
  const next = online.value ? 'OFFLINE' : 'ONLINE'
  try {
    await updateRiderWorkStatus(next)
    online.value = next === 'ONLINE'
    Toast.success(online.value ? '已开始接单' : '已暂停接单')
  } catch { /* interceptor */ }
}

watch(() => adminStore.currentStoreId, () => {
  load()
})

let stopRefresh = () => {}

onMounted(() => {
  load()
  stopRefresh = onAdminRefresh(() => load(true))
})

onUnmounted(() => stopRefresh())
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>我的配送任务</h2>
        <p class="sub">只能处理分配给自己的订单。未取餐不能直接确认送达。</p>
      </div>
      <div class="ops">
        <Button @click="toggleWork">{{ online ? '暂停接单' : '开始接单' }}</Button>
        <Button theme="solid" style="background:#FF5722;border-color:#FF5722" :loading="loading" @click="load">刷新</Button>
      </div>
    </div>
    <div v-if="!tasks.length" class="empty">暂无配送任务</div>
    <div v-else class="list">
      <article v-for="task in tasks" :key="task.id" class="card">
        <div class="row">
          <strong>{{ task.orderNo }}</strong>
          <Tag :color="ORDER_STATUS[task.status]?.color as any">{{ ORDER_STATUS[task.status]?.label || task.status }}</Tag>
        </div>
        <div class="store">店铺：{{ task.storeName || '未知门店' }}</div>
        <div class="addr">{{ task.deliveryAddress || '未填写地址' }} · {{ task.contactName }} {{ task.contactPhone }}</div>
        <div class="remark">备注：{{ task.remark || '无' }}</div>
        <div v-for="item in task.items || []" :key="item.id" class="item">
          {{ item.productName }} {{ item.skuName || '' }} × {{ item.quantity }}
        </div>
        <div class="ops">
          <Button v-if="task.status === 'ASSIGNED'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="act(() => riderAccept(task.id))">接受任务</Button>
          <Button v-if="task.status === 'WAIT_PICKUP'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="act(() => riderPickup(task.id))">确认取餐</Button>
          <Button v-if="task.status === 'DELIVERING'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="act(() => riderDeliver(task.id))">确认送达</Button>
        </div>
      </article>
    </div>
  </div>
</template>

<style scoped lang="scss">
.page-header, .row, .ops { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
.sub, .addr, .remark, .empty { color: #6b7280; font-size: 13px; }
.store { margin-top: 8px; font-size: 14px; font-weight: 600; color: #1f2937; }
.list { display: grid; gap: 12px; }
.card { border: 1px solid #e5e7eb; border-radius: 12px; padding: 16px; }
.item { margin-top: 6px; }
.ops { margin-top: 12px; justify-content: flex-end; }
</style>

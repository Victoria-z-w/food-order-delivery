<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { Button, Tag, Toast } from '@kousum/semi-ui-vue'
import { finishCooking, getKitchenBoard, reportCookIssue, startCooking } from '@/api/index'
import { ORDER_STATUS } from '@/utils/constants'
import { useAdminStore } from '@/stores/admin'
import { onAdminRefresh } from '@/utils/admin-events'

const adminStore = useAdminStore()
const loading = ref(false)
const orders = ref<any[]>([])
const issueId = ref<number | null>(null)
const issueText = ref('')

const columns = [
  { status: 'ACCEPTED', title: '待制作' },
  { status: 'PREPARING', title: '制作中' },
  { status: 'READY', title: '待取餐' },
]

const grouped = computed(() => {
  const map: Record<string, any[]> = { ACCEPTED: [], PREPARING: [], READY: [] }
  for (const order of orders.value) {
    if (map[order.status]) map[order.status].push(order)
  }
  return map
})

async function load(silent = false) {
  if (!silent)
    loading.value = true
  try {
    orders.value = await getKitchenBoard(adminStore.currentStoreId)
  } finally {
    if (!silent)
      loading.value = false
  }
}

async function act(fn: () => Promise<any>) {
  try {
    await fn()
    Toast.success('出餐状态已更新')
    await load()
  } catch { /* interceptor */ }
}

async function submitIssue() {
  if (!issueId.value || !issueText.value.trim()) {
    Toast.warning('请填写原因')
    return
  }
  try {
    await reportCookIssue(issueId.value, issueText.value.trim())
    Toast.success('已通知商家，金额和退款仍由商家处理')
    issueId.value = null
    issueText.value = ''
    await load()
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
      <h2>后厨出餐看板</h2>
      <Button theme="solid" style="background:#FF5722;border-color:#FF5722" :loading="loading" @click="load">刷新</Button>
    </div>
    <div class="board">
      <section v-for="col in columns" :key="col.status" class="column">
        <header>
          <span>{{ col.title }}</span>
          <Tag>{{ grouped[col.status].length }}</Tag>
        </header>
        <article v-for="order in grouped[col.status]" :key="order.id" class="card">
          <div class="no">{{ order.orderNo }}</div>
          <div class="meta">{{ ORDER_STATUS[order.status]?.label }} · {{ order.createdAt }}</div>
          <div v-for="item in order.items || []" :key="item.id" class="item">
            {{ item.productName }} {{ item.skuName || '' }} × {{ item.quantity }}
          </div>
          <div class="remark">备注：{{ order.remark || '无' }}</div>
          <div v-if="order.kitchenIssue" class="issue">异常：{{ order.kitchenIssue }}</div>
          <div class="ops">
            <Button v-if="order.status === 'ACCEPTED'" size="small" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="act(() => startCooking(order.id))">开始制作</Button>
            <Button v-if="order.status === 'PREPARING'" size="small" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="act(() => finishCooking(order.id))">确认出餐</Button>
            <Button v-if="order.status !== 'READY'" size="small" @click="issueId = order.id">无法制作</Button>
          </div>
          <div v-if="issueId === order.id" class="issue-box">
            <textarea v-model="issueText" rows="2" placeholder="说明无法制作的原因" />
            <Button size="small" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="submitIssue">通知商家</Button>
          </div>
        </article>
        <div v-if="!grouped[col.status].length" class="empty">暂无订单</div>
      </section>
    </div>
  </div>
</template>

<style scoped lang="scss">
.page-header { display: flex; justify-content: space-between; align-items: center; }
.board { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.column { background: #f8fafc; border-radius: 12px; padding: 12px; min-height: 420px; }
.column header { display: flex; justify-content: space-between; font-weight: 700; margin-bottom: 12px; }
.card { background: #fff; border-radius: 10px; padding: 12px; margin-bottom: 12px; box-shadow: 0 1px 2px rgba(0,0,0,.04); }
.no { font-weight: 700; }
.meta, .remark, .empty { color: #6b7280; font-size: 12px; margin-top: 4px; }
.item { font-size: 14px; margin-top: 6px; }
.issue { color: #dc2626; font-size: 12px; margin-top: 6px; }
.ops, .issue-box { display: flex; gap: 8px; margin-top: 10px; align-items: center; }
textarea { flex: 1; border: 1px solid #e5e7eb; border-radius: 6px; padding: 6px; }
</style>

<script setup lang="ts">
import { h, onMounted, ref } from 'vue'
import { Button, Select, Table, Tag, Toast, Modal } from '@kousum/semi-ui-vue'
import { approveRefund, getRefunds, getStores, platformRefund, rejectRefund } from '@/api/index'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const rows = ref<any[]>([])
const stores = ref<any[]>([])
const status = ref<string | undefined>()
const visible = ref(false)
const opinion = ref('')
const current = ref<any>(null)
const action = ref<'approve' | 'reject' | 'platform-approve' | 'platform-reject'>('approve')

const reasonText: Record<string, string> = {
  MERCHANT_NOT_ACCEPT: '商家未接单',
  MISSING_ITEM: '商品缺失',
  QUALITY: '商品质量问题',
  DELIVERY: '配送异常',
  OTHER: '其他原因',
}
const statusText: Record<string, string> = {
  PENDING: '待商家处理',
  APPROVED: '已同意退款',
  MERCHANT_REJECTED: '商家已拒绝',
  PLATFORM: '平台介入中',
  REJECTED: '平台已驳回',
}

const isPlatform = () => userStore.userInfo?.role === 'SUPER_ADMIN' || userStore.userInfo?.role === 'ADMIN'

function storeName(storeId: number) {
  return stores.value.find(store => store.id === storeId)?.name || '未知门店'
}

const columns = [
  { title: '订单', dataIndex: 'orderId', width: 90 },
  { title: '门店', dataIndex: 'storeId', width: 140, render: (v: number) => storeName(v) },
  { title: '原因', dataIndex: 'reasonType', width: 120, render: (v: string) => reasonText[v] || v },
  { title: '金额', dataIndex: 'amount', width: 90, render: (v: number) => `¥${Number(v).toFixed(2)}` },
  { title: '说明', dataIndex: 'description' },
  { title: '状态', dataIndex: 'status', width: 120, render: (v: string) => h(Tag, {}, () => statusText[v] || v) },
  { title: '商家意见', dataIndex: 'merchantOpinion' },
  { title: '平台意见', dataIndex: 'adminOpinion' },
  {
    title: '操作',
    dataIndex: 'action',
    width: 220,
    render: (_: any, record: any) => h('div', { style: 'display:flex;gap:8px;flex-wrap:wrap' }, [
      record.status === 'PENDING' ? h(Button, { size: 'small', theme: 'solid', style: 'background:#FF5722;border-color:#FF5722', onClick: () => open(record, 'approve') }, () => '同意') : null,
      record.status === 'PENDING' ? h(Button, { size: 'small', type: 'danger', onClick: () => open(record, 'reject') }, () => '拒绝') : null,
      record.status === 'PLATFORM' && isPlatform() ? h(Button, { size: 'small', onClick: () => open(record, 'platform-approve') }, () => '平台同意') : null,
      record.status === 'PLATFORM' && isPlatform() ? h(Button, { size: 'small', type: 'danger', onClick: () => open(record, 'platform-reject') }, () => '平台驳回') : null,
    ]),
  },
]

function open(record: any, next: typeof action.value) {
  current.value = record
  action.value = next
  opinion.value = next === 'approve' ? '同意退款' : ''
  visible.value = true
}

async function load() {
  loading.value = true
  try {
    const list = await getRefunds({ status: status.value })
    rows.value = (list || []).map(item => ({ ...item, key: item.id }))
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!current.value) return
  if (!opinion.value.trim()) {
    Toast.warning('请填写处理意见')
    return
  }
  try {
    if (action.value === 'approve') await approveRefund(current.value.id, opinion.value.trim())
    if (action.value === 'reject') await rejectRefund(current.value.id, opinion.value.trim())
    if (action.value === 'platform-approve') await platformRefund(current.value.id, 'APPROVE', opinion.value.trim())
    if (action.value === 'platform-reject') await platformRefund(current.value.id, 'REJECT', opinion.value.trim())
    Toast.success('退款处理结果已登记')
    visible.value = false
    await load()
  } catch { /* interceptor */ }
}

onMounted(async () => {
  stores.value = await getStores()
  await load()
})
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>退款处理</h2>
      <div style="display:flex;gap:8px">
        <Select :value="status" placeholder="全部状态" :style="{ width: '160px' }" @change="(v: string) => { status = v || undefined; load() }">
          <Select.Option value="" label="全部状态" />
          <Select.Option v-for="(label, key) in statusText" :key="key" :value="key" :label="label" />
        </Select>
      </div>
    </div>
    <p class="tip">未接单的订单可直接同意。已进入制作或配送的订单需要填写意见。商家拒绝后，顾客可以申请平台介入。这里只登记退款结果。</p>
    <Table :columns="columns" :data-source="rows" :loading="loading" :pagination="false" />
    <Modal title="处理意见" :visible="visible" :footer="null" @cancel="visible = false">
      <textarea v-model="opinion" rows="4" class="reason-input" placeholder="填写同意、拒绝或平台决定" />
      <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px">
        <Button @click="visible = false">取消</Button>
        <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="submit">确认</Button>
      </div>
    </Modal>
  </div>
</template>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; }
.tip { color: #6b7280; font-size: 13px; margin: 0 0 16px; }
.reason-input { width: 100%; border: 1px solid #e5e7eb; border-radius: 8px; padding: 8px; box-sizing: border-box; }
</style>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Table, Tag, Button, Select } from '@kousum/semi-ui-vue'
import { IconEyeOpened } from '@kousum/semi-icons-vue'
import { getOrders, getStores } from '@/api/index'
import { useAdminStore } from '@/stores/admin'
import { ORDER_STATUS } from '@/utils/constants'
import { onAdminRefresh } from '@/utils/admin-events'

const router = useRouter()
const route = useRoute()
const PENDING_STATUSES = 'PAID,ACCEPTED,PREPARING'
const adminStore = useAdminStore()
const loading = ref(false)
const dataSource = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const activeTab = ref('ALL')
const storeId = ref<number | undefined>(undefined)
const stores = ref<any[]>([])

const statusTabs = [
  { key: 'ALL', label: '全部' },
  { key: 'PENDING', label: '待处理' },
  ...Object.entries(ORDER_STATUS).map(([key, val]) => ({ key, label: (val as { label: string }).label })),
]

const columns = [
  { title: '订单号', dataIndex: 'orderNo' },
  { title: '门店', dataIndex: 'storeName', width: 140 },
  {
    title: '金额',
    dataIndex: 'payAmount',
    width: 100,
    render: (val: number) => `¥${Number(val).toFixed(2)}`,
  },
  {
    title: '状态',
    dataIndex: 'status',
    width: 100,
    render: (val: string) => {
      const s = ORDER_STATUS[val]
      return h(Tag, { color: s?.color as any }, () => s?.label || val)
    },
  },
  { title: '下单时间', dataIndex: 'createdAt', width: 170 },
  {
    title: '操作',
    dataIndex: 'action',
    width: 100,
    render: (_: any, record: any) =>
      h(Button, {
        icon: IconEyeOpened,
        theme: 'borderless',
        type: 'primary',
        onClick: () => router.push(`/orders/${record.id}`),
      }, () => '详情'),
  },
]

async function loadStores() {
  stores.value = await getStores()
}

async function loadData(silent = false) {
  if (!silent)
    loading.value = true
  try {
    const res = await getOrders({
      page: page.value,
      size: pageSize.value,
      status: activeTab.value === 'ALL'
        ? undefined
        : activeTab.value === 'PENDING'
          ? PENDING_STATUSES
          : activeTab.value,
      storeId: storeId.value,
    })
    dataSource.value = (res.records || []).map((r: any) => ({ ...r, key: r.id }))
    total.value = res.total || 0
  } finally {
    if (!silent)
      loading.value = false
  }
}

function handleTabChange(key: string) {
  activeTab.value = key
  page.value = 1
  loadData()
}

function handlePageChange(currentPage: number) {
  page.value = currentPage
  loadData()
}

watch(() => adminStore.currentStoreId, (id) => {
  if (storeId.value === id)
    return
  storeId.value = id
  page.value = 1
  loadData()
})

function onStoreFilterChange(val: string | number | any[] | Record<string, any> | undefined) {
  const raw = val && typeof val === 'object' && 'value' in val ? (val as { value: unknown }).value : val
  const id = Number(raw)
  storeId.value = Number.isFinite(id) && id > 0 ? id : undefined
  adminStore.setCurrentStoreId(storeId.value)
  page.value = 1
  loadData()
}

let stopRefresh = () => {}

onMounted(async () => {
  if (route.query.status === 'PENDING')
    activeTab.value = 'PENDING'
  await loadStores()
  storeId.value = adminStore.currentStoreId
  loadData()
  stopRefresh = onAdminRefresh(() => loadData(true))
})

onUnmounted(() => stopRefresh())
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>

    <div class="filter-bar">
      <Select :value="storeId ?? 0" placeholder="全部门店" :style="{ width: '200px' }" @change="onStoreFilterChange">
        <Select.Option :value="0" label="全部门店" />
        <Select.Option v-for="s in stores" :key="s.id" :value="s.id" :label="s.name" />
      </Select>
    </div>

    <div class="order-tabs">
      <button
        v-for="tab in statusTabs"
        :key="tab.key"
        type="button"
        class="order-tab"
        :class="{ active: activeTab === tab.key }"
        @click="handleTabChange(tab.key)"
      >
        {{ tab.label }}
      </button>
    </div>

    <Table
      :columns="columns"
      :data-source="dataSource"
      :loading="loading"
      :pagination="{
        currentPage: page,
        pageSize,
        total,
        onPageChange: handlePageChange,
      }"
      style="margin-top:16px"
    />
  </div>
</template>

<style scoped>
.order-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 0 18px;
  border-bottom: 1px solid #e6e8ea;
}

.order-tab {
  appearance: none;
  background: transparent;
  border: none;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  padding: 8px 0 10px;
  color: #1c1f23;
  font-size: 14px;
  line-height: 20px;
  cursor: pointer;
}

.order-tab:hover {
  color: #0064fa;
}

.order-tab.active {
  color: #0064fa;
  border-bottom-color: #0064fa;
  font-weight: 600;
}
</style>

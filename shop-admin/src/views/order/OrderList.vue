<script setup lang="ts">
import { ref, onMounted, watch, h } from 'vue'
import { useRouter } from 'vue-router'
import { Table, Tabs, TabPane, Tag, Button, Select } from '@kousum/semi-ui-vue'
import { IconEyeOpened } from '@kousum/semi-icons-vue'
import { getOrders, getStores } from '@/api/index'
import { useAdminStore } from '@/stores/admin'
import { ORDER_STATUS } from '@/utils/constants'

const router = useRouter()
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

async function loadData() {
  loading.value = true
  try {
    const res = await getOrders({
      page: page.value,
      size: pageSize.value,
      status: activeTab.value === 'ALL' ? undefined : activeTab.value,
      storeId: storeId.value,
    })
    dataSource.value = (res.records || []).map((r: any) => ({ ...r, key: r.id }))
    total.value = res.total || 0
  } finally {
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
  storeId.value = typeof val === 'number' ? val : undefined
  adminStore.setCurrentStoreId(storeId.value)
  page.value = 1
  loadData()
}

onMounted(async () => {
  await loadStores()
  storeId.value = adminStore.currentStoreId
  loadData()
})
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>

    <div class="filter-bar">
      <Select :value="storeId" placeholder="门店" :style="{ width: '200px' }" clearable @change="onStoreFilterChange">
        <Select.Option v-for="s in stores" :key="s.id" :value="s.id" :label="s.name" />
      </Select>
    </div>

    <Tabs :active-key="activeTab" type="line" @change="handleTabChange">
      <TabPane v-for="tab in statusTabs" :key="tab.key" :tab="tab.label" :item-key="tab.key" />
    </Tabs>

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

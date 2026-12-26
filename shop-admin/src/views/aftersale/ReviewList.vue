<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Table } from '@kousum/semi-ui-vue'
import { getReviews, getUsers } from '@/api/index'

const loading = ref(false)
const rows = ref<any[]>([])
const users = ref<any[]>([])

function customerName(userId: number) {
  const user = users.value.find(item => item.id === userId)
  return user?.nickname || '未知顾客'
}

const columns = [
  { title: '订单', dataIndex: 'orderId', width: 90 },
  { title: '顾客', dataIndex: 'userId', width: 140, render: (v: number) => customerName(v) },
  { title: '商品评分', dataIndex: 'productScore', width: 100, render: (v: number) => `${v} 分` },
  { title: '商家评分', dataIndex: 'storeScore', width: 100, render: (v: number) => `${v} 分` },
  { title: '评价', dataIndex: 'content' },
  { title: '时间', dataIndex: 'createdAt', width: 180 },
]

onMounted(async () => {
  loading.value = true
  try {
    const [list, userPage] = await Promise.all([
      getReviews(),
      getUsers({ page: 1, size: 200 }),
    ])
    users.value = userPage?.records || []
    rows.value = (list || []).map(item => ({ ...item, key: item.id }))
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page-card">
    <div class="page-header"><h2>顾客评价</h2></div>
    <p class="tip">顾客确认收餐后才能评价，每笔订单只能评价一次。评分是 1 到 5 分。</p>
    <Table :columns="columns" :data-source="rows" :loading="loading" :pagination="false" />
  </div>
</template>

<style scoped>
.tip { color: #6b7280; font-size: 13px; margin: 0 0 16px; }
</style>

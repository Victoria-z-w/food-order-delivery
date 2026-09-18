<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { Table, Select, Input, Button, Tag } from '@kousum/semi-ui-vue'
import { getPointRecords } from '@/api/index'

const typeMap: Record<string, string> = {
  EARN_ORDER: '订单获得',
  EXCHANGE: '积分兑换',
  ADMIN_ADD: '管理员增加',
  ADMIN_DEDUCT: '管理员扣除',
}

const loading = ref(false)
const dataSource = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const type = ref<string | undefined>()

const columns = [
  { title: '用户', dataIndex: 'userNickname', width: 120, render: (_: any, r: any) => r.userNickname || `#${r.userId}` },
  { title: '手机号', dataIndex: 'userPhone', width: 120 },
  {
    title: '类型',
    dataIndex: 'type',
    width: 100,
    render: (val: string) => h(Tag, {}, () => typeMap[val] || val),
  },
  {
    title: '积分变化',
    dataIndex: 'points',
    width: 90,
    render: (val: number) => h('span', { style: val > 0 ? 'color:#FF5722' : '' }, val > 0 ? `+${val}` : String(val)),
  },
  { title: '变化前', dataIndex: 'beforePoints', width: 80 },
  { title: '变化后', dataIndex: 'afterPoints', width: 80 },
  { title: '原因', dataIndex: 'remark' },
  { title: '时间', dataIndex: 'createdAt', width: 170 },
]

async function loadData() {
  loading.value = true
  try {
    const res = await getPointRecords({
      page: page.value,
      size: pageSize.value,
      keyword: keyword.value || undefined,
      type: type.value || undefined,
    })
    dataSource.value = (res.records || []).map((r: any) => ({ ...r, key: r.id }))
    total.value = res.total || 0
  }
  finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  loadData()
}

function handlePageChange(p: number) {
  page.value = p
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header"><h2>积分流水</h2></div>
    <div class="filter-bar">
      <Select
        :value="type"
        placeholder="类型"
        :style="{ width: '140px' }"
        @change="(v: string) => { type = v || undefined; handleSearch() }"
      >
        <Select.Option value="" label="全部" />
        <Select.Option value="EARN_ORDER" label="订单获得" />
        <Select.Option value="EXCHANGE" label="兑换" />
        <Select.Option value="ADMIN_ADD" label="管理员增加" />
        <Select.Option value="ADMIN_DEDUCT" label="管理员扣除" />
      </Select>
      <Input :value="keyword" placeholder="用户/备注" :style="{ width: '200px' }" @change="(v: string) => { keyword = v }" />
      <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="handleSearch">查询</Button>
    </div>
    <Table
      :columns="columns"
      :data-source="dataSource"
      :loading="loading"
      :pagination="{ currentPage: page, pageSize, total, onPageChange: handlePageChange }"
    />
  </div>
</template>

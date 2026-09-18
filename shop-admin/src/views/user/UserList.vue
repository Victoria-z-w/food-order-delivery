<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { Table, Input, Button, Avatar } from '@kousum/semi-ui-vue'
import { getUsers } from '@/api/index'
import { resolveImage } from '@/utils/constants'

const loading = ref(false)
const dataSource = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')

const columns = [
  {
    title: '用户',
    dataIndex: 'nickname',
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;align-items:center;gap:8px' }, [
        h(Avatar, { src: resolveImage(record.avatar), size: 'small' }),
        h('span', record.nickname || '未设置昵称'),
      ]),
  },
  {
    title: '手机号',
    dataIndex: 'phone',
    width: 140,
    render: (val: string) => val || '未绑定',
  },
  { title: '积分', dataIndex: 'points', width: 80 },
  { title: '等级', dataIndex: 'level', width: 80 },
  { title: '注册时间', dataIndex: 'createdAt', width: 170 },
]

async function loadData() {
  loading.value = true
  try {
    const res = await getUsers({
      page: page.value,
      size: pageSize.value,
      keyword: keyword.value || undefined,
    })
    dataSource.value = (res.records || []).map((r: any) => ({ ...r, key: r.id }))
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  loadData()
}

function handlePageChange(currentPage: number) {
  page.value = currentPage
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>用户管理</h2>
    </div>

    <div class="filter-bar">
      <Input v-model="keyword" placeholder="搜索昵称/手机号" :style="{ width: '240px' }" />
      <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="handleSearch">查询</Button>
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
    />
  </div>
</template>

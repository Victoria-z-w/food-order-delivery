<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import { Table, Button, Modal, Form, FormInput, FormInputNumber, Toast } from '@kousum/semi-ui-vue'
import { getUsers, getAdminUserPoints, adminAddUserPoints, adminReduceUserPoints } from '@/api/index'

const loading = ref(false)
const dataSource = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')

const pointsVisible = ref(false)
const currentUser = ref<any>(null)
const pointsSummary = ref<any>(null)
const showAdjustForm = ref(false)
const adjustMode = ref<'add' | 'reduce'>('add')
const adjustInit = ref({ points: 100, remark: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', width: 70 },
  { title: '昵称', dataIndex: 'nickname' },
  {
    title: '手机号',
    dataIndex: 'phone',
    width: 130,
    render: (val: string) => val || '未绑定',
  },
  { title: '积分(缓存)', dataIndex: 'points', width: 100 },
  { title: '注册时间', dataIndex: 'createdAt', width: 170 },
  {
    title: '操作',
    width: 120,
    render: (_: any, record: any) =>
      h(Button, { theme: 'borderless', type: 'primary', onClick: () => openPoints(record) }, () => '积分管理'),
  },
]

async function loadData() {
  loading.value = true
  try {
    const res = await getUsers({ page: page.value, size: pageSize.value, keyword: keyword.value || undefined })
    dataSource.value = (res.records || []).map((r: any) => ({ ...r, key: r.id }))
    total.value = res.total || 0
  }
  finally {
    loading.value = false
  }
}

async function openPoints(user: any) {
  currentUser.value = user
  pointsSummary.value = await getAdminUserPoints(user.id)
  pointsVisible.value = true
}

function openAdjust(mode: 'add' | 'reduce') {
  adjustMode.value = mode
  adjustInit.value = { points: 100, remark: '' }
  showAdjustForm.value = true
}

async function submitAdjust(values: Record<string, any>) {
  if (!currentUser.value)
    return
  try {
    const payload = { points: Number(values.points), remark: values.remark }
    if (adjustMode.value === 'add')
      await adminAddUserPoints(currentUser.value.id, payload)
    else
      await adminReduceUserPoints(currentUser.value.id, payload)
    Toast.success('操作成功')
    pointsSummary.value = await getAdminUserPoints(currentUser.value.id)
    loadData()
  }
  catch { /* */ }
}

function handleSearch() {
  page.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header"><h2>用户积分</h2></div>
    <div class="filter-bar">
      <Input :value="keyword" placeholder="昵称/手机号" :style="{ width: '240px' }" @change="(v: string) => { keyword = v }" />
      <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="handleSearch">查询</Button>
    </div>
    <Table
      :columns="columns"
      :data-source="dataSource"
      :loading="loading"
      :pagination="{ currentPage: page, pageSize, total, onPageChange: (p: number) => { page = p; loadData() } }"
    />

    <Modal title="用户积分详情" :visible="pointsVisible" :footer="null" width="520" @cancel="pointsVisible = false">
      <template v-if="pointsSummary">
        <div class="summary-grid">
          <div><span>当前积分</span><b>{{ pointsSummary.currentPoints }}</b></div>
          <div><span>累计获得</span><b>{{ pointsSummary.totalPoints }}</b></div>
          <div><span>已使用</span><b>{{ pointsSummary.usedPoints }}</b></div>
          <div><span>兑换次数</span><b>{{ pointsSummary.exchangeCount }}</b></div>
        </div>
        <div class="actions">
          <Button @click="openAdjust('add')">增加积分</Button>
          <Button type="danger" theme="light" @click="openAdjust('reduce')">扣除积分</Button>
        </div>
        <Form v-if="showAdjustForm" :key="adjustMode" :init-values="adjustInit" @submit="submitAdjust">
          <FormInputNumber field="points" label="积分数量" :min="1" />
          <FormInput field="remark" label="备注" />
          <Button theme="solid" html-type="submit" style="background:#FF5722;border-color:#FF5722;margin-top:12px">确认</Button>
        </Form>
      </template>
    </Modal>
  </div>
</template>

<style scoped>
.summary-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 16px;
}
.summary-grid div {
  background: #f9fafb;
  padding: 12px;
  border-radius: 8px;
}
.summary-grid span { display: block; font-size: 12px; color: #6b7280; }
.summary-grid b { font-size: 20px; color: #ff5722; }
.actions { display: flex; gap: 8px; margin-bottom: 16px; }
</style>

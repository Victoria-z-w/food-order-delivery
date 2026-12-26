<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  Table, Button, Select, Input, Tag, Modal, Form, FormSelect, FormTextArea, Toast, Popconfirm,
} from '@kousum/semi-ui-vue'
import { IconDelete } from '@kousum/semi-icons-vue'
import { deleteFeedback, getFeedbacks, processFeedback } from '@/api/index'

const loading = ref(false)
const dataSource = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const status = ref<string | undefined>()
const keyword = ref('')

const processVisible = ref(false)
const processingId = ref<number | null>(null)
const processInit = ref({ status: 'PROCESSED', adminReply: '' })

const statusOptions = [
  { value: '', label: '全部状态' },
  { value: 'PENDING', label: '待处理' },
  { value: 'PROCESSED', label: '已处理' },
]

const columns = [
  { title: 'ID', dataIndex: 'id', width: 70 },
  {
    title: '用户',
    dataIndex: 'userNickname',
    width: 140,
    render: (_: any, record: any) => record.userNickname || `用户#${record.userId}`,
  },
  { title: '手机号', dataIndex: 'userPhone', width: 120 },
  {
    title: '相关商品',
    dataIndex: 'productName',
    width: 160,
    render: (val: string) => val || '未关联商品',
  },
  {
    title: '反馈内容',
    dataIndex: 'content',
    render: (val: string) => h('span', { style: 'white-space:pre-wrap' }, val),
  },
  { title: '联系方式', dataIndex: 'contact', width: 120 },
  {
    title: '状态',
    dataIndex: 'status',
    width: 90,
    render: (val: string) =>
      h(Tag, { color: val === 'PENDING' ? 'orange' : 'green' }, () => (val === 'PENDING' ? '待处理' : '已处理')),
  },
  { title: '提交时间', dataIndex: 'createdAt', width: 170 },
  {
    title: '操作',
    dataIndex: 'action',
    width: 160,
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;gap:8px' }, [
        h(Button, {
          theme: 'borderless',
          type: 'primary',
          onClick: () => openProcess(record),
        }, () => (record.status === 'PENDING' ? '处理' : '备注')),
        h(Popconfirm, {
          title: '确定删除该反馈？',
          onConfirm: () => handleDelete(record.id),
        }, {
          default: () => h(Button, { icon: IconDelete, theme: 'borderless', type: 'danger' }, () => '删除'),
        }),
      ]),
  },
]

async function loadData() {
  loading.value = true
  try {
    const res = await getFeedbacks({
      page: page.value,
      size: pageSize.value,
      status: status.value || undefined,
      keyword: keyword.value || undefined,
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

function handlePageChange(currentPage: number) {
  page.value = currentPage
  loadData()
}

function openProcess(record: any) {
  processingId.value = record.id
  processInit.value = {
    status: record.status === 'PENDING' ? 'PROCESSED' : record.status,
    adminReply: record.adminReply || '',
  }
  processVisible.value = true
}

async function handleProcessSubmit(values: Record<string, string>) {
  if (!processingId.value)
    return
  try {
    await processFeedback(processingId.value, {
      status: values.status || 'PROCESSED',
      adminReply: values.adminReply,
    })
    Toast.success('已保存')
    processVisible.value = false
    loadData()
  }
  catch {
    /* interceptor */
  }
}

async function handleDelete(id: number) {
  try {
    await deleteFeedback(id)
    Toast.success('已删除')
    loadData()
  }
  catch {
    /* interceptor */
  }
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>意见反馈</h2>
    </div>

    <div class="filter-bar">
      <Select
        :value="status"
        placeholder="状态"
        :style="{ width: '140px' }"
        @change="(v: string) => { status = v || undefined; handleSearch() }"
      >
        <Select.Option v-for="opt in statusOptions" :key="opt.value" :value="opt.value" :label="opt.label" />
      </Select>
      <Input
        :value="keyword"
        placeholder="搜索反馈内容"
        :style="{ width: '240px' }"
        @change="(v: string) => { keyword = v }"
      />
      <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="handleSearch">
        查询
      </Button>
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

    <Modal
      title="处理反馈"
      :visible="processVisible"
      :footer="null"
      @cancel="processVisible = false"
    >
      <Form :init-values="processInit" @submit="handleProcessSubmit">
        <FormSelect field="status" label="状态" :style="{ width: '100%' }">
          <FormSelect.Option value="PENDING" label="待处理" />
          <FormSelect.Option value="PROCESSED" label="已处理" />
        </FormSelect>
        <FormTextArea field="adminReply" label="处理备注" placeholder="可选，记录处理说明" />
        <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px">
          <Button @click="processVisible = false">取消</Button>
          <Button theme="solid" html-type="submit" style="background:#FF5722;border-color:#FF5722">
            保存
          </Button>
        </div>
      </Form>
    </Modal>
  </div>
</template>

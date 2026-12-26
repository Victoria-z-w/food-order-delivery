<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  Table, Button, SideSheet, Form, FormInput, FormInputNumber,
  FormSelect, FormDatePicker, Tag, Toast, Popconfirm,
} from '@kousum/semi-ui-vue'
import { IconPlus, IconEdit, IconDelete } from '@kousum/semi-icons-vue'
import { getCoupons, createCoupon, updateCoupon, deleteCoupon } from '@/api/index'

const loading = ref(false)
const dataSource = ref<any[]>([])
const drawerVisible = ref(false)
const editingId = ref<number | null>(null)
const formInitValues = ref<Record<string, any>>({})

const columns = [
  { title: '优惠券名称', dataIndex: 'name' },
  {
    title: '优惠金额',
    dataIndex: 'discountAmount',
    width: 100,
    render: (val: number) => `¥${Number(val).toFixed(2)}`,
  },
  {
    title: '门槛',
    dataIndex: 'minimumAmount',
    width: 100,
    render: (val: number) => `满¥${Number(val).toFixed(2)}`,
  },
  { title: '总量', dataIndex: 'totalCount', width: 80 },
  { title: '已领取', dataIndex: 'receivedCount', width: 80 },
  {
    title: '有效期',
    dataIndex: 'period',
    width: 200,
    render: (_: any, record: any) => `${formatDateTime(record.startTime) || '-'} ~ ${formatDateTime(record.endTime) || '-'}`,
  },
  {
    title: '状态',
    dataIndex: 'status',
    width: 80,
    render: (val: number) =>
      h(Tag, { color: val === 1 ? 'green' : 'grey' }, () => val === 1 ? '启用' : '禁用'),
  },
  {
    title: '操作',
    dataIndex: 'action',
    width: 160,
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;gap:8px' }, [
        h(Button, {
          icon: IconEdit,
          theme: 'borderless',
          type: 'primary',
          onClick: () => openEdit(record),
        }, () => '编辑'),
        h(Popconfirm, {
          title: '确定删除该优惠券？',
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
    const list = await getCoupons()
    dataSource.value = (list || []).map((r: any) => ({ ...r, key: r.id }))
  } finally {
    loading.value = false
  }
}

function parseDateTime(value: unknown) {
  if (!value) return undefined
  if (value instanceof Date) return value
  const date = new Date(String(value).replace(' ', 'T'))
  return Number.isNaN(date.getTime()) ? undefined : date
}

function formatDateTime(value: unknown) {
  const date = parseDateTime(value)
  if (!date) return ''
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

function toApiDateTime(value: unknown) {
  const text = formatDateTime(value)
  return text ? text.replace(' ', 'T') : null
}

function openCreate() {
  editingId.value = null
  formInitValues.value = {
    name: '',
    discountAmount: 0,
    minimumAmount: 0,
    totalCount: 100,
    status: 1,
    startTime: undefined,
    endTime: undefined,
  }
  drawerVisible.value = true
}

function openEdit(record: any) {
  editingId.value = record.id
  formInitValues.value = {
    name: record.name,
    discountAmount: Number(record.discountAmount),
    minimumAmount: Number(record.minimumAmount),
    totalCount: record.totalCount,
    status: record.status ?? 1,
    startTime: parseDateTime(record.startTime),
    endTime: parseDateTime(record.endTime),
  }
  drawerVisible.value = true
}

async function handleSubmit(values: Record<string, any>) {
  const startTime = toApiDateTime(values.startTime)
  const endTime = toApiDateTime(values.endTime)
  if (startTime && endTime && startTime > endTime) {
    Toast.warning('结束时间要晚于开始时间')
    return
  }
  const payload = { ...values, startTime, endTime }
  if (editingId.value) {
    await updateCoupon(editingId.value, payload)
    Toast.success('更新成功')
  } else {
    await createCoupon(payload)
    Toast.success('创建成功')
  }
  drawerVisible.value = false
  loadData()
}

async function handleDelete(id: number) {
  await deleteCoupon(id)
  Toast.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>优惠券营销</h2>
      <Button :icon="IconPlus" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="openCreate">
        新增优惠券
      </Button>
    </div>

    <Table :columns="columns" :data-source="dataSource" :loading="loading" :pagination="false" />

    <SideSheet
      :visible="drawerVisible"
      :title="editingId ? '编辑优惠券' : '新增优惠券'"
      :width="420"
      @cancel="drawerVisible = false"
    >
      <Form :key="`${editingId ?? 'new'}-${drawerVisible}`" :init-values="formInitValues" @submit="handleSubmit">
        <FormInput field="name" label="优惠券名称" :rules="[{ required: true, message: '请输入名称' }]" />
        <FormInputNumber field="discountAmount" label="优惠金额" :min="0" />
        <FormInputNumber field="minimumAmount" label="使用门槛" :min="0" />
        <FormInputNumber field="totalCount" label="发放总量" :min="1" />
        <FormDatePicker field="startTime" label="开始时间" type="dateTime" placeholder="选择开始时间" :style="{ width: '100%' }" :zIndex="1200" />
        <FormDatePicker field="endTime" label="结束时间" type="dateTime" placeholder="选择结束时间" :style="{ width: '100%' }" :zIndex="1200" />
        <FormSelect field="status" label="状态">
          <FormSelect.Option :value="1" label="启用" />
          <FormSelect.Option :value="0" label="禁用" />
        </FormSelect>
        <Button html-type="submit" theme="solid" style="background:#FF5722;border-color:#FF5722;margin-top:16px">
          保存
        </Button>
      </Form>
    </SideSheet>
  </div>
</template>

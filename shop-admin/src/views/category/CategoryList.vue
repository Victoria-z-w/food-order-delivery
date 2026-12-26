<script setup lang="ts">
import { ref, onMounted, watch, h } from 'vue'
import {
  Table, Button, Select, Switch, SideSheet, Form, FormInput,
  FormInputNumber, FormSelect, Toast, Popconfirm,
} from '@kousum/semi-ui-vue'
import { IconPlus, IconEdit, IconDelete } from '@kousum/semi-icons-vue'
import { getCategories, createCategory, updateCategory, deleteCategory, getStores } from '@/api/index'
import { useAdminStore } from '@/stores/admin'

const adminStore = useAdminStore()
const loading = ref(false)
const dataSource = ref<any[]>([])
const stores = ref<any[]>([])
const storeId = ref<number | undefined>(undefined)
const drawerVisible = ref(false)
const editingId = ref<number | null>(null)
const formInitValues = ref<Record<string, any>>({})

const editingIds = ref<number[]>([])

const columns = [
  { title: '分类名称', dataIndex: 'name' },
  { title: '图标', dataIndex: 'icon', width: 80 },
  { title: '排序', dataIndex: 'sort', width: 80 },
  {
    title: '状态',
    dataIndex: 'status',
    width: 100,
    render: (_: any, record: any) =>
      h(Switch, {
        checked: record.status === 1,
        onChange: (checked: boolean) => handleStatusChange(record, checked),
      }),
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
          title: '确定删除该分类？',
          onConfirm: () => handleDelete(record.ids || [record.id]),
        }, {
          default: () => h(Button, { icon: IconDelete, theme: 'borderless', type: 'danger' }, () => '删除'),
        }),
      ]),
  },
]

async function loadStores() {
  stores.value = await getStores()
}

function mergeCategories(list: any[]) {
  if (storeId.value)
    return list.map((item) => ({ ...item, key: item.id, ids: [item.id] }))
  const grouped = new Map<string, any>()
  for (const item of list) {
    const prev = grouped.get(item.name)
    if (!prev) {
      grouped.set(item.name, { ...item, key: item.name, ids: [item.id] })
      continue
    }
    prev.ids.push(item.id)
  }
  return [...grouped.values()].sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0))
}

async function loadData() {
  loading.value = true
  try {
    const list = await getCategories(storeId.value)
    dataSource.value = mergeCategories(list || [])
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  editingIds.value = []
  formInitValues.value = { name: '', icon: '', sort: 0, status: 1, storeId: storeId.value }
  drawerVisible.value = true
}

function openEdit(record: any) {
  editingId.value = record.id
  editingIds.value = record.ids || [record.id]
  formInitValues.value = {
    name: record.name,
    icon: record.icon || '',
    sort: record.sort || 0,
    status: record.status ?? 1,
    storeId: record.storeId,
  }
  drawerVisible.value = true
}

async function handleSubmit(values: Record<string, any>) {
  if (editingIds.value.length) {
    await Promise.all(editingIds.value.map((id) => updateCategory(id, {
      name: values.name,
      icon: values.icon,
      sort: values.sort,
      status: values.status,
    })))
    Toast.success('更新成功')
  } else if (storeId.value) {
    await createCategory({ ...values, storeId: storeId.value })
    Toast.success('创建成功')
  } else {
    await Promise.all(stores.value.map((store) => createCategory({ ...values, storeId: store.id })))
    Toast.success('已为两家门店创建该分类')
  }
  drawerVisible.value = false
  loadData()
}

async function handleStatusChange(record: any, checked: boolean) {
  const ids: number[] = record.ids || [record.id]
  await Promise.all(ids.map((id) => updateCategory(id, {
    name: record.name,
    icon: record.icon,
    sort: record.sort,
    status: checked ? 1 : 0,
  })))
  Toast.success('状态已更新')
  loadData()
}

async function handleDelete(ids: number[]) {
  await Promise.all(ids.map((id) => deleteCategory(id)))
  Toast.success('删除成功')
  loadData()
}

watch(() => adminStore.currentStoreId, (id) => {
  if (storeId.value === id)
    return
  storeId.value = id
  loadData()
})

function onStoreFilterChange(val: string | number | any[] | Record<string, any> | undefined) {
  const raw = val && typeof val === 'object' && 'value' in val ? (val as { value: unknown }).value : val
  const id = Number(raw)
  storeId.value = Number.isFinite(id) && id > 0 ? id : undefined
  adminStore.setCurrentStoreId(storeId.value)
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
      <h2>分类管理</h2>
      <Button :icon="IconPlus" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="openCreate">
        新增分类
      </Button>
    </div>

    <div class="filter-bar">
      <Select :value="storeId ?? 0" placeholder="全部门店" :style="{ width: '200px' }" :onChange="onStoreFilterChange">
        <Select.Option :value="0" label="全部门店" />
        <Select.Option v-for="s in stores" :key="s.id" :value="s.id" :label="s.name" />
      </Select>
      <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="loadData">查询</Button>
    </div>

    <Table :columns="columns" :data-source="dataSource" :loading="loading" :pagination="false" />

    <SideSheet
      :visible="drawerVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      :width="400"
      @cancel="drawerVisible = false"
    >
      <Form :init-values="formInitValues" @submit="handleSubmit">
        <FormSelect v-if="storeId" field="storeId" label="门店" :rules="[{ required: true, message: '请选择门店' }]">
          <FormSelect.Option v-for="s in stores" :key="s.id" :value="s.id" :label="s.name" />
        </FormSelect>
        <FormInput field="name" label="分类名称" :rules="[{ required: true, message: '请输入分类名称' }]" />
        <FormInput field="icon" label="图标" placeholder="图标名称或URL" />
        <FormInputNumber field="sort" label="排序" :min="0" />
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

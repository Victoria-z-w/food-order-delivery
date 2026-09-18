<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  Table, Button, SideSheet, Form, FormInput, FormInputNumber,
  FormSelect, Tag, Toast, Popconfirm,
} from '@kousum/semi-ui-vue'
import { IconPlus, IconEdit, IconDelete } from '@kousum/semi-icons-vue'
import { getBanners, createBanner, updateBanner, deleteBanner } from '@/api/index'
import { resolveImage } from '@/utils/constants'

const loading = ref(false)
const dataSource = ref<any[]>([])
const drawerVisible = ref(false)
const editingId = ref<number | null>(null)
const formInitValues = ref<Record<string, any>>({})

const linkTypeMap: Record<string, string> = {
  product: '商品',
  activity: '活动',
  menu: '菜单',
}

const columns = [
  {
    title: '图片',
    dataIndex: 'image',
    width: 100,
    render: (val: string) =>
      h('img', { src: resolveImage(val), style: 'width:80px;height:40px;border-radius:4px;object-fit:cover' }),
  },
  { title: '标题', dataIndex: 'title' },
  {
    title: '链接类型',
    dataIndex: 'linkType',
    width: 100,
    render: (val: string) => linkTypeMap[val] || val,
  },
  { title: '链接ID', dataIndex: 'linkId', width: 80 },
  { title: '排序', dataIndex: 'sort', width: 60 },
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
          title: '确定删除该 Banner？',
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
    const list = await getBanners()
    dataSource.value = (list || []).map((r: any) => ({ ...r, key: r.id }))
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  formInitValues.value = {
    title: '',
    image: '',
    linkType: 'activity',
    linkId: 0,
    sort: 0,
    status: 1,
  }
  drawerVisible.value = true
}

function openEdit(record: any) {
  editingId.value = record.id
  formInitValues.value = {
    title: record.title || '',
    image: record.image || '',
    linkType: record.linkType || 'activity',
    linkId: record.linkId || 0,
    sort: record.sort || 0,
    status: record.status ?? 1,
  }
  drawerVisible.value = true
}

async function handleSubmit(values: Record<string, any>) {
  if (editingId.value) {
    await updateBanner(editingId.value, values)
    Toast.success('更新成功')
  } else {
    await createBanner(values)
    Toast.success('创建成功')
  }
  drawerVisible.value = false
  loadData()
}

async function handleDelete(id: number) {
  await deleteBanner(id)
  Toast.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>Banner 管理</h2>
      <Button :icon="IconPlus" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="openCreate">
        新增 Banner
      </Button>
    </div>

    <Table :columns="columns" :data-source="dataSource" :loading="loading" :pagination="false" />

    <SideSheet
      :visible="drawerVisible"
      :title="editingId ? '编辑 Banner' : '新增 Banner'"
      :width="420"
      @cancel="drawerVisible = false"
    >
      <Form :init-values="formInitValues" @submit="handleSubmit">
        <FormInput field="title" label="标题" :rules="[{ required: true, message: '请输入标题' }]" />
        <FormInput field="image" label="图片URL" placeholder="Banner 图片地址" />
        <FormSelect field="linkType" label="链接类型">
          <FormSelect.Option value="product" label="商品" />
          <FormSelect.Option value="activity" label="活动" />
          <FormSelect.Option value="menu" label="菜单" />
        </FormSelect>
        <FormInputNumber field="linkId" label="链接ID" :min="0" />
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

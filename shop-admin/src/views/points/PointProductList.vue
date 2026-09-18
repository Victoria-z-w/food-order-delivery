<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  Table, Button, SideSheet, Form, FormInput, FormInputNumber,
  FormSelect, Tag, Toast, Popconfirm,
} from '@kousum/semi-ui-vue'
import { IconPlus, IconEdit, IconDelete } from '@kousum/semi-icons-vue'
import { getCoupons, getPointProducts, createPointProduct, updatePointProduct, deletePointProduct } from '@/api/index'
import { resolveImage } from '@/utils/constants'

const loading = ref(false)
const dataSource = ref<any[]>([])
const coupons = ref<any[]>([])
const drawerVisible = ref(false)
const editingId = ref<number | null>(null)
const formInitValues = ref<Record<string, any>>({})

const columns = [
  {
    title: '商品',
    dataIndex: 'name',
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;align-items:center;gap:8px' }, [
        h('img', { src: resolveImage(record.image), style: 'width:40px;height:40px;border-radius:6px;object-fit:cover' }),
        h('span', record.name),
      ]),
  },
  { title: '兑换积分', dataIndex: 'needPoints', width: 100 },
  { title: '库存', dataIndex: 'stock', width: 80 },
  {
    title: '状态',
    dataIndex: 'status',
    width: 80,
    render: (val: number) => h(Tag, { color: val === 1 ? 'green' : 'grey' }, () => val === 1 ? '上架' : '下架'),
  },
  { title: '创建时间', dataIndex: 'createdAt', width: 170 },
  {
    title: '操作',
    width: 160,
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;gap:8px' }, [
        h(Button, { icon: IconEdit, theme: 'borderless', type: 'primary', onClick: () => openEdit(record) }, () => '编辑'),
        h(Popconfirm, { title: '确定删除？', onConfirm: () => handleDelete(record.id) }, {
          default: () => h(Button, { icon: IconDelete, theme: 'borderless', type: 'danger' }, () => '删除'),
        }),
      ]),
  },
]

async function loadData() {
  loading.value = true
  try {
    const [list, couponList] = await Promise.all([getPointProducts(), getCoupons()])
    dataSource.value = (list || []).map((r: any) => ({ ...r, key: r.id }))
    coupons.value = couponList || []
  }
  finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  formInitValues.value = { name: '', image: '', type: 'COUPON', needPoints: 500, couponId: coupons.value[0]?.id, stock: 999, status: 1 }
  drawerVisible.value = true
}

function openEdit(record: any) {
  editingId.value = record.id
  formInitValues.value = { ...record }
  drawerVisible.value = true
}

async function handleSubmit(values: Record<string, any>) {
  try {
    if (editingId.value)
      await updatePointProduct(editingId.value, values)
    else
      await createPointProduct(values)
    Toast.success('保存成功')
    drawerVisible.value = false
    loadData()
  }
  catch { /* */ }
}

async function handleDelete(id: number) {
  await deletePointProduct(id)
  Toast.success('已删除')
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>积分商品</h2>
      <Button :icon="IconPlus" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="openCreate">
        新增
      </Button>
    </div>
    <Table :columns="columns" :data-source="dataSource" :loading="loading" :pagination="false" />
    <SideSheet title="积分商品" :visible="drawerVisible" @cancel="drawerVisible = false">
      <Form :key="editingId ?? 'new'" :init-values="formInitValues" @submit="handleSubmit">
        <FormInput field="name" label="名称" :rules="[{ required: true, message: '必填' }]" />
        <FormInput field="image" label="图片URL" />
        <FormInputNumber field="needPoints" label="兑换积分" :min="1" />
        <FormSelect field="couponId" label="关联优惠券">
          <FormSelect.Option v-for="c in coupons" :key="c.id" :value="c.id" :label="c.name" />
        </FormSelect>
        <FormInputNumber field="stock" label="库存" :min="0" />
        <FormSelect field="status" label="状态">
          <FormSelect.Option :value="1" label="上架" />
          <FormSelect.Option :value="0" label="下架" />
        </FormSelect>
        <Button theme="solid" html-type="submit" style="background:#FF5722;border-color:#FF5722;margin-top:16px">保存</Button>
      </Form>
    </SideSheet>
  </div>
</template>

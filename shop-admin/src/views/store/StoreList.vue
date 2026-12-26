<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  Table, Button, SideSheet, Form, FormInput, FormInputNumber,
  FormSelect, Tag, Toast, Popconfirm,
} from '@kousum/semi-ui-vue'
import { IconPlus, IconEdit, IconDelete } from '@kousum/semi-icons-vue'
import { getStores, createStore, updateStore, deleteStore } from '@/api/index'
import StoreLocationPicker from '@/components/StoreLocationPicker.vue'

const loading = ref(false)
const dataSource = ref<any[]>([])
const drawerVisible = ref(false)
const editingId = ref<number | null>(null)
const formInitValues = ref<Record<string, any>>({})
const locationDraft = ref({
  latitude: 0,
  longitude: 0,
  address: '',
  province: '',
  city: '',
  district: '',
})

const columns = [
  { title: '门店名称', dataIndex: 'name' },
  { title: '城市', dataIndex: 'city', width: 100 },
  { title: '地址', dataIndex: 'address' },
  { title: '电话', dataIndex: 'phone', width: 130 },
  { title: '营业时间', dataIndex: 'businessHours', width: 140 },
  {
    title: '状态',
    dataIndex: 'status',
    width: 80,
    render: (val: number) =>
      h(Tag, { color: val === 1 ? 'green' : 'grey' }, () => val === 1 ? '营业中' : '休息中'),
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
          title: '确定删除该门店？',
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
    const list = await getStores()
    dataSource.value = (list || []).map((r: any) => ({ ...r, key: r.id }))
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  formInitValues.value = {
    name: '',
    city: '',
    province: '',
    district: '',
    address: '',
    phone: '',
    businessHours: '09:00-22:00',
    status: 1,
    latitude: 0,
    longitude: 0,
  }
  locationDraft.value = {
    latitude: 0,
    longitude: 0,
    address: '',
    province: '',
    city: '',
    district: '',
  }
  drawerVisible.value = true
}

function openEdit(record: any) {
  editingId.value = record.id
  formInitValues.value = {
    name: record.name,
    city: record.city || '',
    province: record.province || '',
    district: record.district || '',
    address: record.address || '',
    phone: record.phone || '',
    businessHours: record.businessHours || '',
    status: record.status ?? 1,
    latitude: Number(record.latitude || 0),
    longitude: Number(record.longitude || 0),
  }
  locationDraft.value = {
    latitude: Number(record.latitude || 0),
    longitude: Number(record.longitude || 0),
    address: record.address || '',
    province: record.province || '',
    city: record.city || '',
    district: record.district || '',
  }
  drawerVisible.value = true
}

function onLocationChange(payload: {
  latitude: number
  longitude: number
  address: string
  province?: string
  city?: string
  district?: string
}) {
  locationDraft.value = {
    latitude: payload.latitude,
    longitude: payload.longitude,
    address: payload.address,
    province: payload.province || '',
    city: payload.city || locationDraft.value.city,
    district: payload.district || '',
  }
  formInitValues.value = {
    ...formInitValues.value,
    latitude: payload.latitude,
    longitude: payload.longitude,
    address: payload.address,
    province: payload.province || formInitValues.value.province,
    city: payload.city || formInitValues.value.city,
    district: payload.district || formInitValues.value.district,
  }
}

async function handleSubmit(values: Record<string, any>) {
  const payload = {
    ...values,
    latitude: locationDraft.value.latitude || values.latitude,
    longitude: locationDraft.value.longitude || values.longitude,
    address: locationDraft.value.address || values.address,
    province: locationDraft.value.province || values.province,
    city: locationDraft.value.city || values.city,
    district: locationDraft.value.district || values.district,
  }
  if (editingId.value) {
    await updateStore(editingId.value, payload)
    Toast.success('更新成功')
  } else {
    await createStore(payload)
    Toast.success('创建成功')
  }
  drawerVisible.value = false
  loadData()
}

async function handleDelete(id: number) {
  await deleteStore(id)
  Toast.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>门店管理</h2>
      <Button :icon="IconPlus" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="openCreate">
        新增门店
      </Button>
    </div>

    <Table :columns="columns" :data-source="dataSource" :loading="loading" :pagination="false" />

    <SideSheet
      :visible="drawerVisible"
      :title="editingId ? '编辑门店' : '新增门店'"
      :width="560"
      @cancel="drawerVisible = false"
    >
      <Form :init-values="formInitValues" @submit="handleSubmit">
        <FormInput field="name" label="门店名称" :rules="[{ required: true, message: '请输入门店名称' }]" />
        <FormInput field="phone" label="联系电话" />
        <FormInput field="province" label="省" />
        <FormInput field="city" label="城市" />
        <FormInput field="district" label="区/县" />
        <FormInput field="address" label="详细地址" />
        <StoreLocationPicker
          :latitude="locationDraft.latitude"
          :longitude="locationDraft.longitude"
          :address="locationDraft.address"
          :province="locationDraft.province"
          :city="locationDraft.city"
          :district="locationDraft.district"
          @change="onLocationChange"
        />
        <FormInputNumber field="latitude" label="纬度" />
        <FormInputNumber field="longitude" label="经度" />
        <FormInput field="businessHours" label="营业时间" placeholder="如 09:00-22:00" />
        <FormSelect field="status" label="状态">
          <FormSelect.Option :value="1" label="营业中" />
          <FormSelect.Option :value="0" label="休息中" />
        </FormSelect>
        <Button html-type="submit" theme="solid" style="background:#FF5722;border-color:#FF5722;margin-top:16px">
          保存
        </Button>
      </Form>
    </SideSheet>
  </div>
</template>

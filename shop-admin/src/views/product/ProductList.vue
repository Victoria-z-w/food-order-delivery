<script setup lang="ts">
import { ref, computed, onMounted, watch, h } from 'vue'
import { useRouter } from 'vue-router'
import { Table, Button, Select, Input, Switch, Popconfirm, Toast } from '@kousum/semi-ui-vue'
import { IconPlus, IconEdit, IconDelete } from '@kousum/semi-icons-vue'
import { getProducts, updateProduct, deleteProduct, getCategories, getStores } from '@/api/index'
import { useAdminStore } from '@/stores/admin'
import { DEFAULT_FOOD_IMG, resolveImage } from '@/utils/constants'

const router = useRouter()
const adminStore = useAdminStore()
const loading = ref(false)
const dataSource = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const stores = ref<any[]>([])
const categories = ref<any[]>([])

const storeId = ref<number | undefined>()
const categoryName = ref<string | undefined>()
const status = ref<number | undefined>()
const keyword = ref('')

/** 两家门店各有一套同名分类，下拉只保留一个名称 */
const categoryOptions = computed(() => {
  const seen = new Set<string>()
  return categories.value.filter((c) => {
    if (!c.name || seen.has(c.name))
      return false
    seen.add(c.name)
    return true
  })
})

const columns = [
  {
    title: '商品',
    dataIndex: 'name',
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;align-items:center;gap:8px' }, [
        h('img', {
          key: record.id,
          src: resolveImage(record.image),
          referrerPolicy: 'no-referrer',
          style: 'width:40px;height:40px;border-radius:6px;object-fit:cover',
          onError: (e: Event) => {
            const el = e.target as HTMLImageElement
            if (el.dataset.fallback !== '1') {
              el.dataset.fallback = '1'
              el.src = DEFAULT_FOOD_IMG
            }
          },
        }),
        h('span', record.name),
      ]),
  },
  {
    title: '分类',
    dataIndex: 'categoryId',
    width: 100,
    render: (val: number) => categories.value.find(c => Number(c.id) === Number(val))?.name || val,
  },
  {
    title: '价格',
    dataIndex: 'price',
    width: 100,
    render: (val: number) => `¥${Number(val).toFixed(2)}`,
  },
  { title: '库存', dataIndex: 'stock', width: 80 },
  { title: '月销量', dataIndex: 'monthlySales', width: 80 },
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
          onClick: () => router.push(`/products/${record.id}/edit`),
        }, () => '编辑'),
        h(Popconfirm, {
          title: '确定删除该商品？',
          onConfirm: () => handleDelete(record.id),
        }, {
          default: () => h(Button, { icon: IconDelete, theme: 'borderless', type: 'danger' }, () => '删除'),
        }),
      ]),
  },
]

async function loadStores() {
  stores.value = await getStores()
}

async function loadCategories() {
  categories.value = await getCategories(storeId.value)
}

function asId(val: unknown): number | undefined {
  const raw = val && typeof val === 'object' && 'value' in val ? (val as { value: unknown }).value : val
  if (raw == null || raw === '')
    return undefined
  const id = Number(raw)
  return Number.isFinite(id) ? id : undefined
}

function onStoreChange(val: string | number | any[] | Record<string, any> | undefined) {
  storeId.value = asId(val)
  adminStore.setCurrentStoreId(storeId.value)
  categoryName.value = undefined
  page.value = 1
  loadCategories()
  loadData()
}

function syncStoreFromAdmin() {
  storeId.value = adminStore.currentStoreId
  categoryName.value = undefined
  page.value = 1
  loadCategories()
  loadData()
}

function asText(val: unknown): string | undefined {
  const raw = val && typeof val === 'object' && 'value' in val ? (val as { value: unknown }).value : val
  if (raw == null || raw === '')
    return undefined
  return String(raw)
}

function onCategoryChange(val: string | number | any[] | Record<string, any> | undefined) {
  categoryName.value = asText(val)
  page.value = 1
  loadData()
}

function onStatusChange(val: string | number | any[] | Record<string, any> | undefined) {
  status.value = asId(val)
  page.value = 1
  loadData()
}

function onKeywordChange(val: string) {
  keyword.value = val
}

async function loadData() {
  loading.value = true
  try {
    const name = categoryName.value
    const matchedIds = name
      ? new Set(categories.value.filter(c => c.name === name).map(c => Number(c.id)))
      : null
    const res = await getProducts({
      page: name ? 1 : page.value,
      size: name ? 200 : pageSize.value,
      storeId: storeId.value,
      categoryName: name,
      status: status.value,
      keyword: keyword.value.trim() || undefined,
    })
    let records = res.records || []
    if (matchedIds) {
      records = records.filter((r: any) => matchedIds.has(Number(r.categoryId)))
      total.value = records.length
      const start = (page.value - 1) * pageSize.value
      records = records.slice(start, start + pageSize.value)
    }
    else {
      total.value = res.total || 0
    }
    dataSource.value = records.map((r: any) => ({ ...r, key: r.id }))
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

async function handleStatusChange(record: any, checked: boolean) {
  try {
    await updateProduct(record.id, { ...record, status: checked ? 1 : 0 })
    Toast.success('状态已更新')
    loadData()
  } catch {
    /* handled */
  }
}

async function handleDelete(id: number) {
  await deleteProduct(id)
  Toast.success('删除成功')
  loadData()
}

watch(() => adminStore.currentStoreId, (id) => {
  if (storeId.value === id)
    return
  syncStoreFromAdmin()
})

onMounted(async () => {
  await loadStores()
  storeId.value = adminStore.currentStoreId
  await loadCategories()
  loadData()
})
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <h2>商品管理</h2>
      <Button :icon="IconPlus" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="router.push('/products/create')">
        新增商品
      </Button>
    </div>

    <div class="filter-bar">
      <Select
        :value="storeId"
        placeholder="门店"
        :style="{ width: '160px' }"
        clearable
        @change="onStoreChange"
      >
        <Select.Option v-for="s in stores" :key="s.id" :value="s.id" :label="s.name" />
      </Select>
      <Select
        :value="categoryName"
        placeholder="分类"
        :style="{ width: '140px' }"
        clearable
        @change="onCategoryChange"
      >
        <Select.Option v-for="c in categoryOptions" :key="c.name" :value="c.name" :label="c.name" />
      </Select>
      <Select
        :value="status"
        placeholder="状态"
        :style="{ width: '120px' }"
        clearable
        @change="onStatusChange"
      >
        <Select.Option :value="1" label="上架" />
        <Select.Option :value="0" label="下架" />
      </Select>
      <Input
        :value="keyword"
        placeholder="搜索商品名称"
        :style="{ width: '200px' }"
        @change="onKeywordChange"
      />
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

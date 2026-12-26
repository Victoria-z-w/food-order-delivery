<script setup lang="ts">
import { ref, computed, h, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Form, FormInput, FormInputNumber, FormSelect, FormTextArea,
  Button, Table, Spin, Toast, Popconfirm, Input, InputNumber,
} from '@kousum/semi-ui-vue'
import { IconPlus, IconDelete, IconArrowLeft } from '@kousum/semi-icons-vue'
import {
  getProduct, createProduct, updateProduct,
  getProductSkus, createSku, deleteSku,
  getCategories, getStores,
} from '@/api/index'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const productId = computed(() => Number(route.params.id))
const loading = ref(false)
const saving = ref(false)
/** Semi Form 仅在挂载时读取 init-values，需等编辑数据加载后再渲染 */
const formReady = ref(false)
const formKey = ref('create')
const stores = ref<any[]>([])
const categories = ref<any[]>([])
const skus = ref<any[]>([])
const initValues = ref<Record<string, any>>({
  name: '',
  description: '',
  image: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  status: 1,
  categoryId: undefined,
  storeId: undefined,
  tags: '',
})

const skuColumns = [
  { title: '规格名称', dataIndex: 'skuName' },
  { title: '规格值', dataIndex: 'skuValues' },
  { title: '加价', dataIndex: 'priceDelta', width: 90, render: (val: number) => `${Number(val || 0) >= 0 ? '+' : ''}¥${Number(val || 0).toFixed(2)}` },
  { title: '实际单价', dataIndex: 'price', width: 100, render: (val: number) => `¥${Number(val).toFixed(2)}` },
  { title: '默认', dataIndex: 'isDefault', width: 70, render: (val: number) => val === 1 ? '是' : '' },
  { title: '库存', dataIndex: 'stock' },
  {
    title: '操作',
    dataIndex: 'action',
    width: 80,
    render: (_: any, record: any) =>
      h(Popconfirm, {
        title: '确定删除该规格？',
        onConfirm: () => handleDeleteSku(record.id),
      }, {
        default: () => h(Button, { icon: IconDelete, theme: 'borderless', type: 'danger', size: 'small' }),
      }),
  },
]

const newSku = ref({ skuName: '', skuValues: '', priceDelta: 0, stock: 999, isDefault: 0 })

async function loadStores() {
  stores.value = await getStores()
}

async function loadCategories(storeId?: number) {
  categories.value = await getCategories(storeId)
}

async function loadProduct() {
  if (!isEdit.value) return
  formReady.value = false
  loading.value = true
  try {
    const product = await getProduct(productId.value) as any
    initValues.value = {
      name: product.name ?? '',
      description: product.description || '',
      image: product.image || '',
      price: Number(product.price ?? 0),
      originalPrice: Number(product.originalPrice ?? 0),
      stock: product.stock ?? 0,
      status: product.status ?? 1,
      categoryId: product.categoryId,
      storeId: product.storeId,
      tags: product.tags || '',
    }
    await loadCategories(product.storeId)
    const skuList = (product.skus ?? await getProductSkus(productId.value)) as any[]
    skus.value = (skuList || []).map((s) => ({ ...s, key: s.id }))
    formKey.value = `edit-${productId.value}`
    formReady.value = true
  } finally {
    loading.value = false
  }
}

async function initCreateForm() {
  formReady.value = false
  initValues.value = {
    name: '',
    description: '',
    image: '',
    price: 0,
    originalPrice: 0,
    stock: 0,
    status: 1,
    categoryId: undefined,
    storeId: undefined,
    tags: '',
  }
  skus.value = []
  await loadCategories()
  formKey.value = 'create'
  formReady.value = true
}

async function handleSubmit(values: Record<string, any>) {
  saving.value = true
  try {
    if (isEdit.value) {
      await updateProduct(productId.value, values)
      Toast.success('更新成功')
    } else {
      await createProduct(values)
      Toast.success('创建成功')
    }
    router.push('/products')
  } finally {
    saving.value = false
  }
}

async function handleAddSku() {
  if (!newSku.value.skuName) {
    Toast.warning('请输入规格名称')
    return
  }
  if (!isEdit.value) {
    Toast.warning('请先保存商品后再添加规格')
    return
  }
  await createSku(productId.value, { ...newSku.value })
  Toast.success('规格已添加，实际单价已按基础价加调整金额计算')
  newSku.value = { skuName: '', skuValues: '', priceDelta: 0, stock: 999, isDefault: 0 }
  const skuList = await getProductSkus(productId.value) as any[]
  skus.value = (skuList || []).map((s) => ({ ...s, key: s.id }))
}

async function handleDeleteSku(skuId: number) {
  await deleteSku(skuId)
  Toast.success('规格已删除')
  const skuList = await getProductSkus(productId.value) as any[]
  skus.value = (skuList || []).map((s) => ({ ...s, key: s.id }))
}

async function initPage() {
  await loadStores()
  if (isEdit.value) {
    await loadProduct()
  } else {
    await initCreateForm()
  }
}

watch(() => route.fullPath, initPage, { immediate: true })
</script>

<template>
  <Spin :spinning="loading">
    <div class="page-card">
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:12px">
          <Button :icon="IconArrowLeft" theme="borderless" @click="router.back()" />
          <h2>{{ isEdit ? '编辑商品' : '新增商品' }}</h2>
        </div>
      </div>

      <Form
        v-if="formReady"
        :key="formKey"
        :init-values="initValues"
        @submit="handleSubmit"
      >
        <div class="form-grid">
          <FormInput field="name" label="商品名称" :rules="[{ required: true, message: '请输入商品名称' }]" />
          <FormSelect field="storeId" label="所属门店" :rules="[{ required: true, message: '请选择门店' }]">
            <FormSelect.Option v-for="s in stores" :key="s.id" :value="s.id" :label="s.name" />
          </FormSelect>
          <FormSelect field="categoryId" label="分类" :rules="[{ required: true, message: '请选择分类' }]">
            <FormSelect.Option v-for="c in categories" :key="c.id" :value="c.id" :label="c.name" />
          </FormSelect>
          <FormInput field="image" label="图片URL" placeholder="商品图片地址" />
          <FormInputNumber field="price" label="售价" :min="0" :rules="[{ required: true, message: '请输入售价' }]" />
          <FormInputNumber field="originalPrice" label="原价" :min="0" />
          <FormInputNumber field="stock" label="库存" :min="0" />
          <FormSelect field="status" label="状态">
            <FormSelect.Option :value="1" label="上架" />
            <FormSelect.Option :value="0" label="下架" />
          </FormSelect>
          <FormInput field="tags" label="标签" placeholder="多个标签用逗号分隔" />
        </div>
        <FormTextArea field="description" label="商品描述" :rows="4" />
        <Button
          html-type="submit"
          theme="solid"
          :loading="saving"
          style="background:#FF5722;border-color:#FF5722;margin-top:16px"
        >
          {{ isEdit ? '保存修改' : '创建商品' }}
        </Button>
      </Form>

      <div v-if="isEdit" class="sku-section">
        <h3>SKU 规格管理</h3>
        <div class="sku-form">
          <Input v-model="newSku.skuName" placeholder="规格名称，如：杯型" />
          <Input v-model="newSku.skuValues" placeholder="规格值，如：大杯" />
          <InputNumber v-model="newSku.priceDelta" placeholder="加价金额" />
          <InputNumber v-model="newSku.stock" placeholder="库存" :min="0" />
          <InputNumber v-model="newSku.isDefault" placeholder="默认填1" :min="0" :max="1" />
          <Button :icon="IconPlus" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="handleAddSku">
            添加规格
          </Button>
        </div>
        <Table :columns="skuColumns" :data-source="skus" :pagination="false" size="small" />
      </div>
    </div>
  </Spin>
</template>

<style scoped lang="scss">
.form-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0 24px;
}

.sku-section {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #e5e7eb;

  h3 {
    font-size: 15px;
    font-weight: 600;
    margin-bottom: 16px;
  }
}

.sku-form {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
  align-items: center;
}
</style>

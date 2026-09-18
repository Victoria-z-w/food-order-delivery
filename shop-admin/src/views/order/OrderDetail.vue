<script setup lang="ts">
import { ref, onMounted, computed, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Button, Table, Tag, Spin, Toast, Descriptions } from '@kousum/semi-ui-vue'
import { IconArrowLeft } from '@kousum/semi-icons-vue'
import { getOrder, updateOrderStatus } from '@/api/index'
import { ORDER_STATUS, resolveImage } from '@/utils/constants'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const order = ref<any>(null)

const statusActions: Record<string, { label: string; next: string }[]> = {
  PENDING_PAYMENT: [{ label: '取消订单', next: 'CANCELLED' }],
  PAID: [{ label: '接单', next: 'ACCEPTED' }, { label: '取消订单', next: 'CANCELLED' }],
  ACCEPTED: [{ label: '开始制作', next: 'PREPARING' }],
  PREPARING: [{ label: '开始配送', next: 'DELIVERING' }],
  DELIVERING: [{ label: '完成订单', next: 'COMPLETED' }],
  COMPLETED: [],
  CANCELLED: [{ label: '退款', next: 'REFUNDED' }],
  REFUNDED: [],
}

const availableActions = computed(() => {
  if (!order.value) return []
  return statusActions[order.value.status] || []
})

const itemColumns = [
  {
    title: '商品',
    dataIndex: 'productName',
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;align-items:center;gap:8px' }, [
        h('img', { src: resolveImage(record.productImage), style: 'width:40px;height:40px;border-radius:6px;object-fit:cover' }),
        h('div', [
          h('div', record.productName),
          h('div', { style: 'font-size:12px;color:#9ca3af' }, record.skuName || ''),
        ]),
      ]),
  },
  {
    title: '单价',
    dataIndex: 'price',
    width: 100,
    render: (val: number) => `¥${Number(val).toFixed(2)}`,
  },
  { title: '数量', dataIndex: 'quantity', width: 80 },
  {
    title: '小计',
    dataIndex: 'subtotal',
    width: 100,
    render: (_: any, record: any) => `¥${(Number(record.price) * record.quantity).toFixed(2)}`,
  },
]

async function loadOrder() {
  loading.value = true
  try {
    order.value = await getOrder(Number(route.params.id))
  } finally {
    loading.value = false
  }
}

async function handleStatusUpdate(nextStatus: string) {
  await updateOrderStatus(order.value.id, nextStatus)
  Toast.success('订单状态已更新')
  loadOrder()
}

onMounted(loadOrder)
</script>

<template>
  <Spin :spinning="loading">
    <div v-if="order" class="page-card">
      <div class="page-header">
        <div style="display:flex;align-items:center;gap:12px">
          <Button :icon="IconArrowLeft" theme="borderless" @click="router.back()" />
          <h2>订单详情</h2>
          <Tag :color="ORDER_STATUS[order.status]?.color as any">
            {{ ORDER_STATUS[order.status]?.label || order.status }}
          </Tag>
        </div>
        <div class="action-btns">
          <Button
            v-for="action in availableActions"
            :key="action.next"
            theme="solid"
            style="background:#FF5722;border-color:#FF5722"
            @click="handleStatusUpdate(action.next)"
          >
            {{ action.label }}
          </Button>
        </div>
      </div>

      <Descriptions :data="[
        { key: '订单号', value: order.orderNo },
        { key: '门店', value: order.storeName },
        { key: '配送方式', value: order.deliveryType === 'DELIVERY' ? '外卖配送' : '到店自取' },
        { key: '下单时间', value: order.createdAt },
        { key: '支付时间', value: order.paidAt || '-' },
        { key: '备注', value: order.remark || '-' },
      ]" />

      <div class="amount-summary">
        <div class="amount-row"><span>商品总额</span><span>¥{{ Number(order.totalAmount).toFixed(2) }}</span></div>
        <div class="amount-row"><span>优惠</span><span>-¥{{ Number(order.discountAmount || 0).toFixed(2) }}</span></div>
        <div class="amount-row"><span>配送费</span><span>¥{{ Number(order.deliveryFee || 0).toFixed(2) }}</span></div>
        <div class="amount-row"><span>打包费</span><span>¥{{ Number(order.packingFee || 0).toFixed(2) }}</span></div>
        <div class="amount-row total"><span>实付金额</span><span>¥{{ Number(order.payAmount).toFixed(2) }}</span></div>
      </div>

      <h3 class="section-title">商品明细</h3>
      <Table
        :columns="itemColumns"
        :data-source="(order.items || []).map((i: any) => ({ ...i, key: i.id }))"
        :pagination="false"
      />
    </div>
  </Spin>
</template>

<style scoped lang="scss">
.action-btns {
  display: flex;
  gap: 8px;
}

.amount-summary {
  margin: 24px 0;
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  max-width: 360px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 14px;
  color: #6b7280;

  &.total {
    border-top: 1px solid #e5e7eb;
    margin-top: 8px;
    padding-top: 12px;
    font-weight: 700;
    font-size: 16px;
    color: #ff5722;
  }
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 12px;
}
</style>

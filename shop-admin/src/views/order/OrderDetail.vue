<script setup lang="ts">
import { ref, onMounted, computed, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Button, Table, Tag, Spin, Toast, Descriptions, Modal, Select } from '@kousum/semi-ui-vue'
import { IconArrowLeft } from '@kousum/semi-icons-vue'
import {
  acceptOrder, assignRider, finishCooking, getOrder, getRiders,
  rejectOrder, reportCookIssue, riderAccept, riderDeliver, riderPickup, startCooking,
} from '@/api/index'
import { ORDER_STATUS, resolveImage } from '@/utils/constants'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const order = ref<any>(null)
const riders = ref<any[]>([])
const selectedRider = ref<number>()
const reasonVisible = ref(false)
const reasonMode = ref<'reject' | 'issue'>('reject')
const reasonText = ref('')

const role = computed(() => userStore.userInfo?.role || '')
const isPlatform = computed(() => role.value === 'SUPER_ADMIN' || role.value === 'ADMIN')
const isMerchant = computed(() => isPlatform.value || role.value === 'MERCHANT' || role.value === 'STORE_MANAGER')
const isKitchen = computed(() => isMerchant.value || role.value === 'KITCHEN' || role.value === 'STAFF')
const isRider = computed(() => isPlatform.value || role.value === 'RIDER')

const itemColumns = [
  {
    title: '商品',
    dataIndex: 'productName',
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;align-items:center;gap:8px' }, [
        h('img', { src: resolveImage(record.productImage), style: 'width:40px;height:40px;border-radius:6px;object-fit:cover' }),
        h('div', [
          h('div', record.productName),
          h('div', { style: 'font-size:12px;color:#9ca3af' }, record.skuName || '默认规格'),
        ]),
      ]),
  },
  { title: '成交单价', dataIndex: 'price', width: 110, render: (val: number) => `¥${Number(val).toFixed(2)}` },
  { title: '数量', dataIndex: 'quantity', width: 80 },
  {
    title: '小计',
    dataIndex: 'subtotal',
    width: 100,
    render: (_: any, record: any) => `¥${(Number(record.price) * record.quantity).toFixed(2)}`,
  },
]

const detailData = computed(() => {
  const o = order.value
  if (!o) return []
  return [
    { key: '订单号', value: o.orderNo },
    { key: '门店', value: o.storeName },
    { key: '配送方式', value: o.deliveryType === 'DELIVERY' ? '外卖配送' : '到店自取' },
    { key: '联系人', value: o.contactName || '-' },
    { key: '联系电话', value: o.contactPhone || '-' },
    { key: '配送地址', value: o.deliveryAddress || '-' },
    { key: '支付状态', value: o.payStatus || '-' },
    { key: '下单时间', value: o.createdAt || '-' },
    { key: '支付时间', value: o.paidAt || '-' },
    { key: '开始制作', value: o.cookStartAt || '-' },
    { key: '出餐时间', value: o.cookFinishAt || '-' },
    { key: '骑手', value: o.riderName || '-' },
    { key: '取餐时间', value: o.pickupTime || '-' },
    { key: '送达时间', value: o.deliverTime || '-' },
    { key: '顾客备注', value: o.remark || '-' },
    { key: '拒单原因', value: o.rejectReason || '-' },
    { key: '后厨异常', value: o.kitchenIssue || '-' },
  ]
})

async function loadOrder() {
  loading.value = true
  try {
    order.value = await getOrder(Number(route.params.id))
    if (order.value?.status === 'READY') {
      riders.value = await getRiders(true)
    }
  } finally {
    loading.value = false
  }
}

async function run(action: () => Promise<any>) {
  try {
    await action()
    Toast.success('订单已更新')
    await loadOrder()
  } catch {
    /* interceptor */
  }
}

function openReason(mode: 'reject' | 'issue') {
  reasonMode.value = mode
  reasonText.value = ''
  reasonVisible.value = true
}

async function submitReason() {
  if (!reasonText.value.trim()) {
    Toast.warning('请填写原因')
    return
  }
  const text = reasonText.value.trim()
  reasonVisible.value = false
  if (reasonMode.value === 'reject') {
    await run(() => rejectOrder(order.value.id, text))
  } else {
    await run(() => reportCookIssue(order.value.id, text))
  }
}

async function handleAssign() {
  if (!selectedRider.value) {
    Toast.warning('请选择骑手')
    return
  }
  await run(() => assignRider(order.value.id, selectedRider.value!))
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
          <Button v-if="isMerchant && order.status === 'PAID'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="run(() => acceptOrder(order.id))">接单</Button>
          <Button v-if="isMerchant && order.status === 'PAID'" type="danger" @click="openReason('reject')">拒绝</Button>
          <Button v-if="isKitchen && order.status === 'ACCEPTED'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="run(() => startCooking(order.id))">开始制作</Button>
          <Button v-if="isKitchen && order.status === 'PREPARING'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="run(() => finishCooking(order.id))">确认出餐</Button>
          <Button v-if="isKitchen && (order.status === 'ACCEPTED' || order.status === 'PREPARING')" @click="openReason('issue')">无法制作</Button>
          <Button v-if="isRider && order.status === 'ASSIGNED'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="run(() => riderAccept(order.id))">接受配送</Button>
          <Button v-if="isRider && order.status === 'WAIT_PICKUP'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="run(() => riderPickup(order.id))">确认取餐</Button>
          <Button v-if="isRider && order.status === 'DELIVERING'" theme="solid" style="background:#FF5722;border-color:#FF5722" @click="run(() => riderDeliver(order.id))">确认送达</Button>
        </div>
      </div>

      <div v-if="isMerchant && order.status === 'READY' && order.deliveryType !== 'PICKUP'" class="assign-row">
        <Select :value="selectedRider" placeholder="选择在线骑手" :style="{ width: '240px' }" @change="(v: number) => selectedRider = v">
          <Select.Option v-for="rider in riders" :key="rider.id" :value="rider.id" :label="`${rider.nickname} ${rider.phone || ''}`" />
        </Select>
        <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="handleAssign">分配骑手</Button>
      </div>

      <Descriptions :data="detailData" />

      <div class="amount-summary">
        <div class="amount-row"><span>商品总额</span><span>¥{{ Number(order.totalAmount).toFixed(2) }}</span></div>
        <div class="amount-row"><span>优惠</span><span>-¥{{ Number(order.discountAmount || 0).toFixed(2) }}</span></div>
        <div class="amount-row"><span>配送费</span><span>¥{{ Number(order.deliveryFee || 0).toFixed(2) }}</span></div>
        <div class="amount-row"><span>打包费</span><span>¥{{ Number(order.packingFee || 0).toFixed(2) }}</span></div>
        <div class="amount-row total"><span>实付金额</span><span>¥{{ Number(order.payAmount).toFixed(2) }}</span></div>
      </div>

      <h3 class="section-title">商品明细（下单快照）</h3>
      <Table :columns="itemColumns" :data-source="(order.items || []).map((i: any) => ({ ...i, key: i.id }))" :pagination="false" />
    </div>

    <Modal :title="reasonMode === 'reject' ? '拒绝订单' : '上报无法制作'" :visible="reasonVisible" :footer="null" @cancel="reasonVisible = false">
      <textarea v-model="reasonText" rows="4" class="reason-input" placeholder="请填写原因，后厨不能直接改金额或退款" />
      <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px">
        <Button @click="reasonVisible = false">取消</Button>
        <Button theme="solid" style="background:#FF5722;border-color:#FF5722" @click="submitReason">提交</Button>
      </div>
    </Modal>
  </Spin>
</template>

<style scoped lang="scss">
.action-btns, .assign-row { display: flex; gap: 8px; align-items: center; }
.assign-row { margin: 12px 0 20px; }
.amount-summary { margin: 24px 0; padding: 16px; background: #f9fafb; border-radius: 8px; max-width: 360px; }
.amount-row { display: flex; justify-content: space-between; padding: 6px 0; font-size: 14px; color: #6b7280; }
.amount-row.total { border-top: 1px solid #e5e7eb; margin-top: 8px; padding-top: 12px; font-weight: 700; font-size: 16px; color: #ff5722; }
.section-title { font-size: 15px; font-weight: 600; margin-bottom: 12px; }
.reason-input { width: 100%; border: 1px solid #e5e7eb; border-radius: 8px; padding: 8px; box-sizing: border-box; }
</style>

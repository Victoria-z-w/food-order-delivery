<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { Popover, Button, Badge } from '@kousum/semi-ui-vue'
import { IconBell } from '@kousum/semi-icons-vue'
import { getDashboardStats } from '@/api/index'
import { emitAdminRefresh } from '@/utils/admin-events'
import { isOrderNotifyEnabled, onAdminNotifyChange } from '@/utils/admin-notify'
import { ORDER_STATUS } from '@/utils/constants'

interface NotificationItem {
  id: number
  key: string
  title: string
  desc: string
  time: string
  route?: string
  customerName?: string
  amount?: string
}

interface StatsSnapshot {
  pendingOrders: number
  todayUsers: number
  todayOrders: number
  todayRevenue: number
}

const SEEN_NOTICE_KEY = 'admin_order_notice_keys'

const STATUS_TITLE: Record<string, string> = {
  PENDING_PAYMENT: '下单未付款',
  PAID: '已付款，待接单',
  REJECTED: '订单被拒',
  ACCEPTED: '商家已接单',
  PREPARING: '订单制作中',
  READY: '制作完成，待分配',
  ASSIGNED: '已分配骑手',
  WAIT_PICKUP: '骑手待取餐',
  DELIVERING: '订单配送中',
  DELIVERED: '订单已送达',
  COMPLETED: '订单已完成',
  CANCELLED: '订单已取消',
  REFUNDING: '申请退款',
  REFUNDED: '退款已完成',
}

const POLL_MS = 1000

const router = useRouter()
const notifications = ref<NotificationItem[]>([])
const statsSnapshot = ref<StatsSnapshot | null>(null)
const visible = ref(false)
const readState = ref(0)
const popups = ref<NotificationItem[]>([])
const orderNotifyOn = ref(isOrderNotifyEnabled())
let pollTimer = 0
let stopNotifyWatch = () => {}
let lastKey = ''
let primed = false
const knownNoticeKeys = new Set<string>()

function seenNoticeKeys() {
  void readState.value
  try {
    const raw = localStorage.getItem(SEEN_NOTICE_KEY)
    return new Set<string>(raw ? JSON.parse(raw) : [])
  }
  catch {
    return new Set<string>()
  }
}

const count = computed(() => {
  if (!orderNotifyOn.value)
    return 0
  const seen = seenNoticeKeys()
  return notifications.value.filter(item => !seen.has(item.key)).length
})

function renderPanel() {
  void readState.value
  const seen = seenNoticeKeys()
  const showMarkAll = notifications.value.some(item => !seen.has(item.key))

  return h('div', { class: 'notification-panel' }, [
    h('div', { class: 'notification-header' }, [
      h('span', '消息通知'),
      showMarkAll
        ? h('button', {
          type: 'button',
          class: 'mark-all-read',
          onClick: (e: MouseEvent) => {
            e.stopPropagation()
            markAllRead()
          },
        }, '全部已读')
        : null,
    ]),
    notifications.value.length
      ? h(
          'div',
          { class: 'notification-list' },
          notifications.value.map(item =>
            h(
              'div',
              {
                key: item.key,
                class: 'notification-item',
                onClick: () => handleItemClick(item),
              },
              [
                h('div', { class: 'notification-title' }, item.title),
                h('div', { class: 'notification-desc' }, item.desc),
                h('div', { class: 'notification-time' }, item.time),
              ],
            ),
          ),
        )
      : h('div', { class: 'notification-empty' }, '暂无新消息'),
  ])
}

function snapshotKey(stats: StatsSnapshot) {
  return [
    stats.pendingOrders,
    stats.todayUsers,
    stats.todayOrders,
    Number(stats.todayRevenue).toFixed(2),
  ].join('|')
}

async function loadNotifications(notify = false) {
  try {
    const stats = await getDashboardStats()
    const next: StatsSnapshot = {
      pendingOrders: Number(stats.pendingOrders) || 0,
      todayUsers: Number(stats.todayUsers) || 0,
      todayOrders: Number(stats.todayOrders) || 0,
      todayRevenue: Number(stats.todayRevenue) || 0,
    }
    const key = snapshotKey(next)
    const changed = lastKey !== '' && key !== lastKey
    statsSnapshot.value = next
    lastKey = key
    const orders = stats.recentOrders || []
    const items: NotificationItem[] = orders.map(order => {
      const name = order.customerName || '顾客'
      const statusLabel = ORDER_STATUS[order.status]?.label || order.status || '状态更新'
      const action = STATUS_TITLE[order.status] || statusLabel
      const amount = `¥${Number(order.payAmount || 0).toFixed(2)}`
      const time = order.updatedAt || order.createdAt || ''
      return {
        id: order.id,
        key: `${order.id}:${order.status}`,
        customerName: name,
        amount,
        title: `${name} ${action}`,
        desc: `${time} · ${amount} · ${statusLabel}`,
        time,
        route: `/orders/${order.id}`,
      }
    })
    const fresh = items.filter(item => !knownNoticeKeys.has(item.key))
    items.forEach(item => knownNoticeKeys.add(item.key))
    notifications.value = items
    if (notify && orderNotifyOn.value && primed && fresh.length) {
      fresh.filter(item => placedJustNow(item.time)).slice(0, 3).forEach(showPopup)
    }
    primed = true
    if (notify && (changed || fresh.length)) {
      emitAdminRefresh()
    }
  }
  catch {
    notifications.value = []
    statsSnapshot.value = null
  }
}

function onVisibleChange(show: boolean) {
  if (show && !orderNotifyOn.value) {
    visible.value = false
    return
  }
  visible.value = show
  if (show)
    loadNotifications()
}

function placedJustNow(time: string) {
  const match = /^(\d{2})-(\d{2}) (\d{2}):(\d{2})$/.exec(time)
  if (!match)
    return false
  const now = new Date()
  const created = new Date(now.getFullYear(), Number(match[1]) - 1, Number(match[2]), Number(match[3]), Number(match[4]))
  const diff = now.getTime() - created.getTime()
  return diff >= -60_000 && diff <= 10 * 60_000
}

function showPopup(item: NotificationItem) {
  popups.value = [item, ...popups.value.filter(popup => popup.key !== item.key)].slice(0, 3)
  window.setTimeout(() => {
    popups.value = popups.value.filter(popup => popup.key !== item.key)
  }, 8000)
}

function markAllRead() {
  const seen = seenNoticeKeys()
  notifications.value.forEach(item => seen.add(item.key))
  localStorage.setItem(SEEN_NOTICE_KEY, JSON.stringify([...seen]))
  readState.value++
  visible.value = false
}

function handleItemClick(item: NotificationItem) {
  visible.value = false
  if (item.route)
    router.push(item.route)
}

function syncOrderNotify() {
  orderNotifyOn.value = isOrderNotifyEnabled()
  if (!orderNotifyOn.value) {
    popups.value = []
    visible.value = false
  }
}

onMounted(() => {
  syncOrderNotify()
  stopNotifyWatch = onAdminNotifyChange(syncOrderNotify)
  loadNotifications(false)
  pollTimer = window.setInterval(() => loadNotifications(true), POLL_MS)
})

onUnmounted(() => {
  window.clearInterval(pollTimer)
  stopNotifyWatch()
})
</script>

<template>
  <div class="order-notice-anchor">
    <div class="order-popup-stack">
      <button
        v-for="item in popups"
        :key="item.key"
        type="button"
        class="order-popup"
        @click="handleItemClick(item)"
      >
        <div class="order-popup-title">{{ item.title }}</div>
        <div class="order-popup-desc">{{ item.time }} · {{ item.amount }}</div>
      </button>
    </div>
  <Popover
    trigger="click"
    position="bottomRight"
    :show-arrow="true"
    :visible="visible"
    :content="renderPanel"
    @visible-change="onVisibleChange"
  >
    <span class="notification-bell-trigger">
      <Badge v-if="count > 0" :count="count" type="danger">
        <Button :icon="IconBell" theme="borderless" />
      </Badge>
      <Button v-else :icon="IconBell" theme="borderless" />
    </span>
  </Popover>
  </div>
</template>

<style lang="scss">
.order-notice-anchor {
  position: relative;
  display: inline-flex;
  align-items: center;
}

.order-popup-stack {
  position: absolute;
  top: 46px;
  right: 0;
  z-index: 20;
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 240px;
}

.order-popup {
  border: none;
  text-align: left;
  background: #fff;
  border-radius: 10px;
  padding: 12px 14px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.16);
  cursor: pointer;
}

.order-popup-title {
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
}

.order-popup-desc {
  margin-top: 4px;
  font-size: 13px;
  color: #ff5722;
}

.notification-bell-trigger {
  display: inline-flex;
  align-items: center;
}

.notification-panel {
  width: 320px;
  padding: 4px 0;
}

.notification-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px 12px;
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  border-bottom: 1px solid #f3f4f6;
}

.mark-all-read {
  border: none;
  background: none;
  padding: 0;
  font-size: 13px;
  font-weight: 500;
  color: #ff5722;
  cursor: pointer;

  &:hover {
    text-decoration: underline;
  }
}

.notification-list {
  max-height: 360px;
  overflow-y: auto;
}

.notification-item {
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s;

  &:hover {
    background: #fff5f2;
  }

  & + & {
    border-top: 1px solid #f3f4f6;
  }
}

.notification-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 4px;
}

.notification-desc {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
}

.notification-time {
  margin-top: 6px;
  font-size: 12px;
  color: #9ca3af;
}

.notification-empty {
  padding: 32px 16px;
  text-align: center;
  font-size: 13px;
  color: #9ca3af;
}
</style>

<script setup lang="ts">
import { ref, computed, onMounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { Popover, Button, Badge } from '@kousum/semi-ui-vue'
import { IconBell } from '@kousum/semi-icons-vue'
import { getDashboardStats } from '@/api/index'

interface NotificationItem {
  id: number
  title: string
  desc: string
  time: string
  route?: string
}

interface StatsSnapshot {
  pendingOrders: number
  todayUsers: number
  todayOrders: number
  todayRevenue: number
}

interface ReadSnapshot extends StatsSnapshot {
  date: string
}

const READ_KEY = 'admin_notification_read'

const router = useRouter()
const notifications = ref<NotificationItem[]>([])
const statsSnapshot = ref<StatsSnapshot | null>(null)
const visible = ref(false)
const readState = ref(0)

function getReadSnapshot(): ReadSnapshot | null {
  try {
    const raw = localStorage.getItem(READ_KEY)
    return raw ? JSON.parse(raw) as ReadSnapshot : null
  }
  catch {
    return null
  }
}

function isAllRead(stats: StatsSnapshot | null): boolean {
  if (!stats)
    return true
  const read = getReadSnapshot()
  if (!read)
    return false
  const today = new Date().toISOString().slice(0, 10)
  if (read.date !== today)
    return false
  return read.pendingOrders === stats.pendingOrders
    && read.todayUsers === stats.todayUsers
    && read.todayOrders === stats.todayOrders
    && Number(read.todayRevenue) === Number(stats.todayRevenue)
}

const hasUnread = computed(() => {
  void readState.value
  return notifications.value.length > 0 && !isAllRead(statsSnapshot.value)
})

const count = computed(() => (hasUnread.value ? notifications.value.length : 0))

function renderPanel() {
  void readState.value
  const showMarkAll = notifications.value.length > 0 && !isAllRead(statsSnapshot.value)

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
                key: item.id,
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

async function loadNotifications() {
  try {
    const stats = await getDashboardStats()
    statsSnapshot.value = {
      pendingOrders: stats.pendingOrders,
      todayUsers: stats.todayUsers,
      todayOrders: stats.todayOrders,
      todayRevenue: stats.todayRevenue,
    }
    const items: NotificationItem[] = []

    if (stats.pendingOrders > 0) {
      items.push({
        id: 1,
        title: '待处理订单',
        desc: `有 ${stats.pendingOrders} 笔订单等待处理`,
        time: '刚刚',
        route: '/orders',
      })
    }
    if (stats.todayUsers > 0) {
      items.push({
        id: 2,
        title: '新用户注册',
        desc: `今日新增 ${stats.todayUsers} 位用户`,
        time: '今日',
        route: '/users',
      })
    }
    if (stats.todayOrders > 0) {
      items.push({
        id: 3,
        title: '今日营业',
        desc: `${stats.todayOrders} 笔订单，营业额 ¥${Number(stats.todayRevenue).toFixed(2)}`,
        time: '今日',
        route: '/dashboard',
      })
    }

    notifications.value = items
  }
  catch {
    notifications.value = []
    statsSnapshot.value = null
  }
}

function onVisibleChange(show: boolean) {
  visible.value = show
  if (show)
    loadNotifications()
}

function markAllRead() {
  if (!statsSnapshot.value)
    return
  const snapshot: ReadSnapshot = {
    date: new Date().toISOString().slice(0, 10),
    ...statsSnapshot.value,
  }
  localStorage.setItem(READ_KEY, JSON.stringify(snapshot))
  readState.value++
}

function handleItemClick(item: NotificationItem) {
  visible.value = false
  if (item.route)
    router.push(item.route)
}

onMounted(loadNotifications)
</script>

<template>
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
</template>

<style lang="scss">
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

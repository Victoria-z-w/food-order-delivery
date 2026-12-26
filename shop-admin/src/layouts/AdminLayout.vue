<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Nav, NavItem, Select, Avatar, Button, Toast } from '@kousum/semi-ui-vue'
import { IconExit } from '@kousum/semi-icons-vue'
import NotificationBell from '@/components/NotificationBell.vue'
import { getStores } from '@/api/index'
import { useAdminStore } from '@/stores/admin'
import { useUserStore } from '@/stores/user'
import { canAccess, KITCHEN_ROLES, MERCHANT_ROLES, PLATFORM_ROLES, RIDER_ROLES } from '@/utils/roles'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const adminStore = useAdminStore()

const stores = ref<any[]>([])

const allNavItems = [
  { key: '/dashboard', text: '数据概览', roles: MERCHANT_ROLES },
  { key: '/kitchen', text: '出餐看板', roles: KITCHEN_ROLES },
  { key: '/rider', text: '配送任务', roles: RIDER_ROLES },
  { key: '/orders', text: '订单管理', roles: [...KITCHEN_ROLES, ...RIDER_ROLES] },
  { key: '/products', text: '商品管理', roles: MERCHANT_ROLES },
  { key: '/categories', text: '分类管理', roles: MERCHANT_ROLES },
  { key: '/refunds', text: '退款处理', roles: MERCHANT_ROLES },
  { key: '/reviews', text: '顾客评价', roles: MERCHANT_ROLES },
  { key: '/stores', text: '门店管理', roles: MERCHANT_ROLES },
  { key: '/users', text: '用户管理', roles: PLATFORM_ROLES },
  { key: '/coupons', text: '优惠券营销', roles: PLATFORM_ROLES },
  { key: '/points/rules', text: '积分规则', roles: PLATFORM_ROLES },
  { key: '/points/products', text: '积分商品', roles: PLATFORM_ROLES },
  { key: '/points/records', text: '积分流水', roles: PLATFORM_ROLES },
  { key: '/points/users', text: '用户积分', roles: PLATFORM_ROLES },
  { key: '/banners', text: 'Banner管理', roles: PLATFORM_ROLES },
  { key: '/feedbacks', text: '意见反馈', roles: PLATFORM_ROLES },
  { key: '/settings', text: '系统设置', roles: PLATFORM_ROLES },
]

const navItems = computed(() =>
  allNavItems.filter(item => canAccess(userStore.userInfo?.role, item.roles)),
)

const showStoreSwitch = computed(() => {
  const role = userStore.userInfo?.role
  return role === 'SUPER_ADMIN' || role === 'ADMIN'
})

const selectedKeys = computed(() => {
  const path = route.path
  if (path.startsWith('/products')) return ['/products']
  if (path.startsWith('/orders')) return ['/orders']
  if (path.startsWith('/points')) return [path]
  return [path]
})

const nickname = computed(() => userStore.userInfo?.nickname || userStore.userInfo?.account || '管理员')

async function loadStores() {
  try {
    stores.value = await getStores()
    adminStore.initFromStores(stores.value)
  } catch {
    /* handled by interceptor */
  }
}

function onStoreChange(val: string | number | any[] | Record<string, any> | undefined) {
  const raw = val && typeof val === 'object' && 'value' in val ? (val as { value: unknown }).value : val
  if (raw == null || raw === '' || raw === 0 || raw === '0') {
    adminStore.setCurrentStoreId(undefined)
    return
  }
  const id = Number(raw)
  adminStore.setCurrentStoreId(Number.isFinite(id) && id > 0 ? id : undefined)
}

function onNavSelect(data: { itemKey: string | number }) {
  router.push(String(data.itemKey))
}

function handleLogout() {
  userStore.logout()
  Toast.success('已退出登录')
  router.push('/login')
}

onMounted(loadStores)
</script>

<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="logo">
        <img class="logo-icon" src="/sidebar-logo.webp" alt="点餐管理" />
        <span class="logo-text">点餐管理</span>
      </div>
      <Nav
        :selected-keys="selectedKeys"
        :style="{ background: 'transparent', border: 'none' }"
        @select="onNavSelect"
      >
        <NavItem
          v-for="item in navItems"
          :key="item.key"
          :item-key="item.key"
          :text="item.text"
        />
      </Nav>
    </aside>
    <div class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <Select
            v-if="showStoreSwitch"
            :value="adminStore.currentStoreId ?? 0"
            placeholder="全部门店"
            :style="{ width: '240px' }"
            @change="onStoreChange"
          >
            <Select.Option :value="0" label="全部门店" />
            <Select.Option
              v-for="store in stores"
              :key="store.id"
              :value="store.id"
              :label="`${store.city || ''} · ${store.name}`"
            />
          </Select>
        </div>
        <div class="topbar-right">
          <NotificationBell />
          <div class="user-info">
            <Avatar size="small" color="orange">{{ nickname.charAt(0) }}</Avatar>
            <span class="nickname">{{ nickname }}</span>
          </div>
          <Button :icon="IconExit" theme="borderless" @click="handleLogout">退出</Button>
        </div>
      </header>
      <main class="content">
        <router-view :key="route.path" />
      </main>
    </div>
  </div>
</template>

<style scoped lang="scss">
.admin-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: var(--sidebar-width);
  background: var(--sidebar-bg);
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  overflow-y: auto;

  :deep(.semi-navigation-item-selected) {
    background: rgba(255, 87, 34, 0.15) !important;
    color: #ff5722 !important;
    border-right: 3px solid #ff5722;
  }

  :deep(.semi-navigation-item) {
    color: #cbd5e1;
    margin: 2px 8px;
    border-radius: 6px;

    &:hover {
      background: rgba(255, 255, 255, 0.08);
      color: #fff;
    }
  }
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);

  .logo-icon {
    width: 36px;
    height: 36px;
    object-fit: contain;
    flex-shrink: 0;
  }

  .logo-text {
    color: #fff;
    font-size: 16px;
    font-weight: 600;
  }
}

.main-area {
  flex: 1;
  margin-left: var(--sidebar-width);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.topbar {
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 50;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;

  .nickname {
    font-size: 14px;
    color: #374151;
  }
}

.content {
  flex: 1;
  padding: 20px 24px;
}
</style>

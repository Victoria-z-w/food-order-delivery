import type { IStore } from '@/types/food'
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getStores } from '@/api/food'

export const useAppStore = defineStore('app', () => {
  const currentStore = ref<IStore | null>(null)
  const stores = ref<IStore[]>([])
  const packingFee = ref(2)
  const deliveryFee = ref(5)
  /** 从首页等入口跳转到点餐页时要选中的分类 ID（switchTab 无法带参数） */
  const pendingMenuCategoryId = ref<number | null>(null)

  async function loadStores() {
    const list = await getStores()
    stores.value = list
    if (!currentStore.value && list.length > 0) {
      currentStore.value = list[0]
    }
    return list
  }

  function setStore(store: IStore) {
    currentStore.value = store
  }

  function getStoreLabel() {
    if (!currentStore.value)
      return '选择门店'
    const city = currentStore.value.city || '杭州市'
    return `${city} · ${currentStore.value.name}`
  }

  function setPendingMenuCategory(categoryId: number) {
    pendingMenuCategoryId.value = categoryId
  }

  function consumePendingMenuCategory(): number | null {
    const id = pendingMenuCategoryId.value
    pendingMenuCategoryId.value = null
    return id
  }

  return {
    currentStore,
    stores,
    packingFee,
    deliveryFee,
    pendingMenuCategoryId,
    loadStores,
    setStore,
    getStoreLabel,
    setPendingMenuCategory,
    consumePendingMenuCategory,
  }
}, {
  persist: {
    pick: ['currentStore', 'stores', 'packingFee', 'deliveryFee'],
  },
})

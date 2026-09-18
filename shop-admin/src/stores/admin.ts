import { defineStore } from 'pinia'
import { ref } from 'vue'

const STORAGE_KEY = 'admin_store_id'

export const useAdminStore = defineStore('admin', () => {
  const currentStoreId = ref<number | undefined>(
    localStorage.getItem(STORAGE_KEY) ? Number(localStorage.getItem(STORAGE_KEY)) : undefined,
  )

  function setCurrentStoreId(id: number | undefined) {
    currentStoreId.value = id
    if (id != null)
      localStorage.setItem(STORAGE_KEY, String(id))
    else
      localStorage.removeItem(STORAGE_KEY)
  }

  function initFromStores(stores: { id: number }[]) {
    const exists = stores.some(s => s.id === currentStoreId.value)
    if (!exists && stores.length)
      setCurrentStoreId(stores[0].id)
  }

  return {
    currentStoreId,
    setCurrentStoreId,
    initFromStores,
  }
})

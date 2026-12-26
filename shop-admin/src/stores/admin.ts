import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAdminStore = defineStore('admin', () => {
  const currentStoreId = ref<number | undefined>(undefined)

  function setCurrentStoreId(id: number | undefined) {
    currentStoreId.value = id
  }

  function initFromStores(_stores: { id: number }[]) {
    // 平台管理员默认看全部门店，避免新订单被旧的门店筛选挡住
  }

  return {
    currentStoreId,
    setCurrentStoreId,
    initFromStores,
  }
})

import type { ICartItem } from '@/types/food'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import {
  addToCart,
  clearCart as clearCartApi,
  getCart,
  removeCartItem,
  updateCartItem,
} from '@/api/food'
import { useAppStore } from './app'

export interface SelectedCoupon {
  userCouponId: number
  name: string
  discountAmount: number
  minimumAmount: number
}

export const useCartStore = defineStore('cart', () => {
  const items = ref<ICartItem[]>([])
  const couponDiscount = ref(0)
  const selectedCoupon = ref<SelectedCoupon | null>(null)
  const loading = ref(false)

  const totalCount = computed(() => items.value.reduce((s, i) => s + i.quantity, 0))
  const itemsPrice = computed(() =>
    items.value.reduce((s, i) => s + Number(i.price) * i.quantity, 0),
  )
  const packingFee = computed(() => (items.value.length > 0 ? useAppStore().packingFee : 0))
  const totalAmount = computed(() =>
    Math.max(0, itemsPrice.value + packingFee.value - couponDiscount.value),
  )

  function syncCoupon() {
    const coupon = selectedCoupon.value
    if (!coupon || itemsPrice.value < Number(coupon.minimumAmount)) {
      couponDiscount.value = 0
      return
    }
    couponDiscount.value = Number(coupon.discountAmount)
  }

  function selectCoupon(coupon: SelectedCoupon | null) {
    selectedCoupon.value = coupon
    syncCoupon()
  }

  async function fetchCart() {
    loading.value = true
    try {
      items.value = await getCart()
      syncCoupon()
    }
    finally {
      loading.value = false
    }
  }

  async function addItem(productId: number, skuId?: number, quantity = 1) {
    await addToCart({ productId, skuId, quantity })
    await fetchCart()
  }

  /** 立即购买：清空购物车后仅保留当前商品 */
  async function buyNow(productId: number, skuId?: number, quantity = 1) {
    await clearCartApi()
    items.value = []
    await addToCart({ productId, skuId, quantity })
    await fetchCart()
  }

  async function changeQty(id: number, quantity: number) {
    if (quantity <= 0) {
      await removeCartItem(id)
    }
    else {
      await updateCartItem(id, quantity)
    }
    await fetchCart()
  }

  async function removeItem(id: number) {
    await removeCartItem(id)
    await fetchCart()
  }

  async function clear() {
    await clearCartApi()
    items.value = []
    selectCoupon(null)
  }

  return {
    items,
    couponDiscount,
    selectedCoupon,
    loading,
    totalCount,
    itemsPrice,
    packingFee,
    totalAmount,
    fetchCart,
    addItem,
    buyNow,
    changeQty,
    removeItem,
    clear,
    selectCoupon,
  }
})

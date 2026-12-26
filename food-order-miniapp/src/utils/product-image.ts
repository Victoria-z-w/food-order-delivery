import { ref } from 'vue'
import { resolveImageFallback, resolveImageUrl } from '@/utils/food'

/** 商品列表图：支持加载失败时按名称换兜底图 */
export function useProductImage() {
  const overrideMap = ref<Record<number, string>>({})

  function getProductImage(product: { id: number, image?: string | null, name?: string | null }) {
    if (overrideMap.value[product.id])
      return overrideMap.value[product.id]
    return resolveImageUrl(product.image, product.name)
  }

  function onProductImageError(product: { id: number, name?: string | null }) {
    const fallback = resolveImageFallback(product.name)
    if (overrideMap.value[product.id] !== fallback)
      overrideMap.value[product.id] = fallback
  }

  return {
    getProductImage,
    onProductImageError,
  }
}

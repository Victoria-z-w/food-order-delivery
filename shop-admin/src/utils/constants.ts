export const ORDER_STATUS: Record<string, { label: string; color: string }> = {
  PENDING_PAYMENT: { label: '待付款', color: 'orange' },
  PAID: { label: '待接单', color: 'blue' },
  REJECTED: { label: '商家拒单', color: 'red' },
  ACCEPTED: { label: '待制作', color: 'cyan' },
  PREPARING: { label: '制作中', color: 'purple' },
  READY: { label: '待分配', color: 'amber' },
  ASSIGNED: { label: '待骑手接单', color: 'indigo' },
  WAIT_PICKUP: { label: '待取餐', color: 'violet' },
  DELIVERING: { label: '配送中', color: 'light-blue' },
  DELIVERED: { label: '已送达', color: 'teal' },
  COMPLETED: { label: '已完成', color: 'green' },
  CANCELLED: { label: '已取消', color: 'grey' },
  REFUNDING: { label: '退款处理中', color: 'orange' },
  REFUNDED: { label: '已退款', color: 'red' },
}

export const DEFAULT_FOOD_IMG =
  'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=100&auto=format&fit=crop&q=80'

function getServerBaseUrl() {
  const base = import.meta.env.VITE_SERVER_BASEURL || 'http://localhost:8080'
  return base.replace(/\/$/, '')
}

/** 按文件名关键字映射占位图（与小程序 resolveImageUrl 一致） */
function mapImageByKeyword(path: string): string | null {
  const lower = path.toLowerCase()
  if (lower.includes('banner'))
    return 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80'
  if (lower.includes('icon') || lower.includes('recommend'))
    return 'https://images.unsplash.com/photo-1594212699903-ec8a3eca50f5?w=100&auto=format&fit=crop&q=80'
  if (lower.includes('combo') || lower.includes('burger') || lower.includes('beef') || lower.includes('teriyaki') || lower.includes('truffle'))
    return 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('salad') || lower.includes('caesar') || lower.includes('fruit'))
    return 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('chicken') || lower.includes('鸡腿'))
    return 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('fries') || lower.includes('snack') || lower.includes('popcorn') || lower.includes('nugget') || lower.includes('wing') || lower.includes('onion'))
    return 'https://images.unsplash.com/photo-1576107232684-1279f3908594?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('cola'))
    return `${getServerBaseUrl()}/products/drink-cola.svg`
  if (lower.includes('sprite'))
    return `${getServerBaseUrl()}/products/drink-sprite.svg`
  if (lower.includes('orange'))
    return `${getServerBaseUrl()}/products/drink-orange.svg`
  if (lower.includes('milktea'))
    return `${getServerBaseUrl()}/products/drink-milktea.svg`
  if (lower.includes('lemontea'))
    return `${getServerBaseUrl()}/products/drink-lemontea.svg`
  if (lower.includes('drink') || lower.includes('tea') || lower.includes('milk'))
    return 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('dessert') || lower.includes('tart') || lower.includes('sundae') || lower.includes('pie'))
    return 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('egg'))
    return 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300&auto=format&fit=crop&q=80'
  return null
}

/** 将数据库图片路径转为可访问的网络图片 */
export function resolveImage(url?: string | null) {
  if (!url?.trim())
    return DEFAULT_FOOD_IMG

  let raw = url.trim()

  if (raw.startsWith('http://') || raw.startsWith('https://')) {
    const staticIdx = raw.toLowerCase().indexOf('/static/products/')
    if (staticIdx >= 0)
      raw = raw.slice(staticIdx)
    else
      return raw
  }

  if (raw.startsWith('/products/') || raw.startsWith('/uploads/'))
    return `${getServerBaseUrl()}${raw}`

  if (raw.startsWith('/static/')) {
    const mapped = mapImageByKeyword(raw)
    return mapped || DEFAULT_FOOD_IMG
  }

  const mapped = mapImageByKeyword(raw)
  if (mapped)
    return mapped

  return DEFAULT_FOOD_IMG
}

const DEFAULT_FOOD_IMG = 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&auto=format&fit=crop&q=80'

/** 小程序 static 目录下的商品图（避免外链 404） */
function localProductSvg(filename: string) {
  return `/static/products/${filename}`
}

function getServerBaseUrl() {
  const base = import.meta.env.VITE_SERVER_BASEURL || 'http://localhost:8080'
  return base.replace(/\/$/, '')
}

/** 将数据库中的 /static/ 路径转为可访问的网络图片 */
export function resolveImageUrl(url?: string | null): string {
  if (!url)
    return DEFAULT_FOOD_IMG
  if (url.startsWith('http://') || url.startsWith('https://')) {
    const staticIdx = url.toLowerCase().indexOf('/static/products/')
    if (staticIdx < 0)
      return url
    url = url.slice(staticIdx)
  }
  if (url.startsWith('/products/'))
    return `${getServerBaseUrl()}${url}`
  const lower = url.toLowerCase()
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
    return localProductSvg('drink-cola.svg')
  if (lower.includes('sprite'))
    return localProductSvg('drink-sprite.svg')
  if (lower.includes('orange'))
    return localProductSvg('drink-orange.svg')
  if (lower.includes('milktea'))
    return localProductSvg('drink-milktea.svg')
  if (lower.includes('lemontea'))
    return localProductSvg('drink-lemontea.svg')
  if (lower.includes('drink') || lower.includes('tea'))
    return 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('egg'))
    return 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('dessert') || lower.includes('tart') || lower.includes('sundae') || lower.includes('pie'))
    return 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=300&auto=format&fit=crop&q=80'
  return DEFAULT_FOOD_IMG
}

/** 价格格式化为 1 位小数 */
export function formatPrice(price: number | string | undefined | null): string {
  const n = Number(price ?? 0)
  return Number.isFinite(n) ? n.toFixed(1) : '0.0'
}

/** 订单状态中文文案 */
export const ORDER_STATUS_TEXT: Record<string, string> = {
  PENDING_PAYMENT: '待付款',
  PAID: '已付款',
  ACCEPTED: '商家接单',
  PREPARING: '制作中',
  DELIVERING: '配送中',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  REFUNDED: '已退款',
}

export function getOrderStatusText(status: string): string {
  return ORDER_STATUS_TEXT[status] || status
}

/** 订单状态样式类名 */
export function getOrderStatusClass(status: string): string {
  if (status === 'PENDING_PAYMENT')
    return 'status-pending'
  if (status === 'DELIVERING' || status === 'PAID' || status === 'ACCEPTED' || status === 'PREPARING')
    return 'status-delivering'
  if (status === 'COMPLETED')
    return 'status-completed'
  return 'status-default'
}

/** 用户等级文案 */
export function getLevelLabel(level: number): string {
  const labels = ['美食新手', '美食爱好者', '美食达人', '美食专家', '美食大师']
  const idx = Math.min(Math.max(level - 1, 0), labels.length - 1)
  return `Lv.${level} ${labels[idx]}`
}

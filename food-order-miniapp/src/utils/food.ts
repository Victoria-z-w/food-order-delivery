const DEFAULT_FOOD_IMG = 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&auto=format&fit=crop&q=80'

const DRINK_IMG = {
  cola: 'https://images.unsplash.com/photo-1554866585-cd94860890b7?w=300&auto=format&fit=crop&q=80',
  sprite: 'https://images.unsplash.com/photo-1625772299848-391b6a87d7b3?w=300&auto=format&fit=crop&q=80',
  milktea: 'https://images.unsplash.com/photo-1525385133512-879f3b890ee4?w=300&auto=format&fit=crop&q=80',
  lemontea: 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=300&auto=format&fit=crop&q=80',
  orange: 'https://images.unsplash.com/photo-1621501677873-3412b08bb0b8?w=300&auto=format&fit=crop&q=80',
  generic: 'https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=300&auto=format&fit=crop&q=80',
}

function getServerBaseUrl() {
  const base = import.meta.env.VITE_SERVER_BASEURL || 'http://localhost:8080'
  return base.replace(/\/$/, '')
}

/** 拼接收货地址。详细地址里已经写过的省、市不再重复，潍坊地址不用浙江省。 */
export function formatAddress(addr: {
  province?: string
  city?: string
  district?: string
  address?: string
  doorNo?: string
}) {
  const city = addr.city || ''
  const detail = `${addr.address || ''}${addr.doorNo || ''}`
  let province = addr.province || ''
  if (province.includes('浙江') && (`${city}${detail}`).includes('潍坊'))
    province = '山东省'
  let text = detail
  const district = addr.district || ''
  if (district && !text.includes(district))
    text = district + text
  if (city && !text.includes(city))
    text = city + text
  if (province && !text.includes(province))
    text = province + text
  return text
}

/** 把头像地址转成页面能直接显示的路径 */
export function resolveAvatarUrl(avatar?: string | null) {
  const fallback = '/static/images/default-avatar.png'
  if (!avatar?.trim())
    return fallback
  const raw = avatar.trim()
  if (
    raw.startsWith('http://')
    || raw.startsWith('https://')
    || raw.startsWith('/static')
    || raw.startsWith('blob:')
    || raw.startsWith('data:')
    || raw.startsWith('wxfile:')
    || raw.startsWith('http://tmp')
  ) {
    return raw
  }
  if (raw.startsWith('/'))
    return `${getServerBaseUrl()}${raw}`
  return raw
}

/** 小程序仅信任 Unsplash 与本服务静态资源，其余外链一律不用（防盗链） */
function isAllowedExternal(url: string) {
  const lower = url.toLowerCase()
  if (lower.includes('images.unsplash.com'))
    return true
  if (url.startsWith(getServerBaseUrl()))
    return true
  return false
}

function resolveDrinkByKeywords(lower: string): string | null {
  if (lower.includes('可乐') || lower.includes('cola'))
    return DRINK_IMG.cola
  if (lower.includes('雪碧') || lower.includes('sprite'))
    return DRINK_IMG.sprite
  if (lower.includes('奶茶') || lower.includes('milktea'))
    return DRINK_IMG.milktea
  if (lower.includes('柠檬茶') || lower.includes('lemontea') || (lower.includes('柠檬') && lower.includes('茶')))
    return DRINK_IMG.lemontea
  if (lower.includes('橙汁') || lower.includes('orange') || lower.includes('橙'))
    return DRINK_IMG.orange
  if (lower.includes('drink') || lower.includes('饮') || lower.includes('tea'))
    return DRINK_IMG.generic
  return null
}

/** 根据商品名/路径关键词匹配稳定图片 */
export function resolveByKeywords(lower: string): string | null {
  const drink = resolveDrinkByKeywords(lower)
  if (drink)
    return drink

  if (lower.includes('banner'))
    return 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80'
  if (lower.includes('icon') || lower.includes('recommend'))
    return 'https://images.unsplash.com/photo-1594212699903-ec8a3eca50f5?w=100&auto=format&fit=crop&q=80'
  if (lower.includes('鱼排') || lower.includes('fish'))
    return 'https://images.unsplash.com/photo-1551782450-a2132b4ba21d?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('麦辣') || lower.includes('板烧') || lower.includes('鸡腿') || lower.includes('chicken'))
    return 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('combo') || lower.includes('burger') || lower.includes('beef') || lower.includes('牛肉') || lower.includes('培根') || lower.includes('芝士') || lower.includes('teriyaki') || lower.includes('truffle') || lower.includes('照烧') || lower.includes('堡'))
    return 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('salad') || lower.includes('caesar') || lower.includes('fruit') || lower.includes('沙拉'))
    return 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('fries') || lower.includes('snack') || lower.includes('popcorn') || lower.includes('nugget') || lower.includes('wing') || lower.includes('onion') || lower.includes('薯条') || lower.includes('鸡块') || lower.includes('鸡翅'))
    return 'https://images.unsplash.com/photo-1576107232684-1279f3908594?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('egg') || lower.includes('蛋'))
    return 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300&auto=format&fit=crop&q=80'
  if (lower.includes('dessert') || lower.includes('tart') || lower.includes('sundae') || lower.includes('pie') || lower.includes('甜品'))
    return 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=300&auto=format&fit=crop&q=80'
  return null
}

function resolveServerProductPath(path: string, keywordSource: string) {
  const lower = path.toLowerCase()
  if (lower.endsWith('.svg'))
    return resolveByKeywords(keywordSource) || DRINK_IMG.generic
  return `${getServerBaseUrl()}${path}`
}

/**
 * 小程序商品图：优先按商品名匹配；仅使用 Unsplash / 本服务地址。
 * 后台浏览器可直接打开昵图/Bing，小程序会显示防盗链图，故不能照搬外链。
 */
export function resolveImageUrl(url?: string | null, nameHint?: string | null): string {
  const nameLower = (nameHint || '').toLowerCase()
  const keywordSource = `${nameLower} ${url || ''}`.toLowerCase()
  const byName = nameHint ? resolveByKeywords(nameLower) : null

  if (!url?.trim())
    return byName || DEFAULT_FOOD_IMG

  let raw = url.trim()

  if (raw.startsWith('http://') || raw.startsWith('https://')) {
    const staticIdx = raw.toLowerCase().indexOf('/static/products/')
    if (staticIdx >= 0)
      raw = raw.slice(staticIdx)
    else if (isAllowedExternal(raw))
      return raw
    else
      return byName || resolveByKeywords(keywordSource) || DEFAULT_FOOD_IMG
  }

  if (raw.startsWith('/products/'))
    return resolveServerProductPath(raw, keywordSource)

  if (raw.startsWith('/static/products/')) {
    if (byName)
      return byName
    const mapped = resolveByKeywords(keywordSource)
    if (mapped)
      return mapped
    return resolveServerProductPath(raw.replace('/static', ''), keywordSource)
  }

  return byName || resolveByKeywords(keywordSource) || DEFAULT_FOOD_IMG
}

/** 图片加载失败时的兜底（按商品名） */
export function resolveImageFallback(nameHint?: string | null): string {
  if (nameHint) {
    const byName = resolveByKeywords(nameHint.toLowerCase())
    if (byName)
      return byName
  }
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
  PAID: '待商家接单',
  REJECTED: '商家已拒单',
  ACCEPTED: '待制作',
  PREPARING: '制作中',
  READY: '待取餐',
  ASSIGNED: '待骑手接单',
  WAIT_PICKUP: '骑手取餐中',
  DELIVERING: '配送中',
  DELIVERED: '已送达',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  REFUNDING: '退款处理中',
  REFUNDED: '已退款',
}

export function getOrderStatusText(status: string): string {
  return ORDER_STATUS_TEXT[status] || status
}

/** 订单状态样式类名 */
export function getOrderStatusClass(status: string): string {
  if (status === 'PENDING_PAYMENT')
    return 'status-pending'
  if (status === 'DELIVERING' || status === 'DELIVERED' || status === 'PAID' || status === 'ACCEPTED' || status === 'PREPARING' || status === 'READY' || status === 'ASSIGNED' || status === 'WAIT_PICKUP' || status === 'REFUNDING')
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

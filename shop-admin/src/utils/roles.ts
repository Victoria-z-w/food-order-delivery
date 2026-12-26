export const PLATFORM_ROLES = ['SUPER_ADMIN', 'ADMIN']
export const MERCHANT_ROLES = [...PLATFORM_ROLES, 'MERCHANT', 'STORE_MANAGER']
export const KITCHEN_ROLES = [...MERCHANT_ROLES, 'KITCHEN', 'STAFF']
export const RIDER_ROLES = [...PLATFORM_ROLES, 'RIDER']

export function homeOf(role?: string) {
  if (role === 'KITCHEN' || role === 'STAFF') return '/kitchen'
  if (role === 'RIDER') return '/rider'
  if (role === 'MERCHANT' || role === 'STORE_MANAGER') return '/orders'
  return '/dashboard'
}

export function canAccess(role: string | undefined, roles?: string[]) {
  if (!roles || roles.length === 0) return true
  return !!role && roles.includes(role)
}

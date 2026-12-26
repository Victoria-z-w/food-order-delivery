const MANUAL_LOGOUT_KEY = 'food_order_manual_logout'

/** 用户主动退出后，不要再用本地 code 自动登回同一个账号 */
export function markLoggedOut() {
  uni.setStorageSync(MANUAL_LOGOUT_KEY, '1')
}

export function clearLoggedOut() {
  uni.removeStorageSync(MANUAL_LOGOUT_KEY)
}

export function isManualLogout() {
  return uni.getStorageSync(MANUAL_LOGOUT_KEY) === '1'
}

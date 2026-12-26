import { wxLoginApi } from '@/api/food'
import { useTokenStore } from '@/store/token'
import { useUserStore } from '@/store/user'
import { clearLoggedOut, isManualLogout } from '@/utils/login-state'

let loginPromise: Promise<void> | null = null

/** 开发环境后端用 code 映射 openid，需在本机持久化，避免每次登录变成新用户 */
const STABLE_LOGIN_CODE_KEY = 'food_order_stable_login_code'

function getOrCreateStableLoginCode(prefix: string) {
  const cached = uni.getStorageSync(STABLE_LOGIN_CODE_KEY) as string
  if (cached)
    return cached
  const code = `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`
  uni.setStorageSync(STABLE_LOGIN_CODE_KEY, code)
  return code
}

async function doLogin() {
  const tokenStore = useTokenStore()
  tokenStore.updateNowTime()
  if (tokenStore.hasLogin)
    return

  // #ifdef MP-WEIXIN
  await new Promise<UniApp.LoginRes>((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: resolve,
      fail: err => reject(err),
    })
  })
  const loginCode = getOrCreateStableLoginCode('mp_dev')
  const res = await wxLoginApi({ code: loginCode, nickname: '微信用户' })
  tokenStore.setTokenInfo({ token: res.token, expiresIn: 86400 })
  await useUserStore().fetchUserInfo()
  // #endif

  // #ifndef MP-WEIXIN
  const loginCode = getOrCreateStableLoginCode('h5_dev')
  const res = await wxLoginApi({ code: loginCode, nickname: '吃货小丸子' })
  tokenStore.setTokenInfo({ token: res.token, expiresIn: 86400 })
  await useUserStore().fetchUserInfo()
  // #endif
}

/** 确保用户已登录（全局单例，避免重复请求）。主动退出后不再自动登录。 */
export function ensureLogin(): Promise<void> {
  const tokenStore = useTokenStore()
  tokenStore.updateNowTime()
  if (!tokenStore.hasLogin && isManualLogout())
    return Promise.resolve()
  if (!loginPromise) {
    loginPromise = doLogin().catch((e) => {
      loginPromise = null
      console.error('自动登录失败', e)
      throw e
    })
  }
  return loginPromise
}

/** 用户点击登录，允许重新建立会话 */
export function loginNow() {
  clearLoggedOut()
  resetLogin()
  return ensureLogin()
}

/** 登录失效后重新登录 */
export function resetLogin() {
  loginPromise = null
}

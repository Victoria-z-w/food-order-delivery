import { wxLoginApi } from '@/api/food'
import { useTokenStore } from '@/store/token'
import { useUserStore } from '@/store/user'

let loginPromise: Promise<void> | null = null

async function doLogin() {
  const tokenStore = useTokenStore()
  tokenStore.updateNowTime()
  if (tokenStore.hasLogin)
    return

  // #ifdef MP-WEIXIN
  const loginRes = await new Promise<UniApp.LoginRes>((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: resolve,
      fail: err => reject(err),
    })
  })
  const res = await wxLoginApi({ code: loginRes.code, nickname: '微信用户' })
  tokenStore.setTokenInfo({ token: res.token, expiresIn: 86400 })
  await useUserStore().fetchUserInfo()
  // #endif

  // #ifndef MP-WEIXIN
  const res = await wxLoginApi({ code: `h5_dev_${Date.now()}`, nickname: '吃货小丸子' })
  tokenStore.setTokenInfo({ token: res.token, expiresIn: 86400 })
  await useUserStore().fetchUserInfo()
  // #endif
}

/** 确保用户已登录（全局单例，避免重复请求） */
export function ensureLogin(): Promise<void> {
  if (!loginPromise) {
    loginPromise = doLogin().catch((e) => {
      loginPromise = null
      console.error('自动登录失败', e)
      throw e
    })
  }
  return loginPromise
}

/** 登录失效后重新登录 */
export function resetLogin() {
  loginPromise = null
}

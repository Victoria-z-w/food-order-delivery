import { ensureLogin } from '@/utils/auth'
import { debounce } from '@/utils/debounce'

interface ToLoginPageOptions {
  mode?: 'navigateTo' | 'reLaunch'
  queryString?: string
}

/**
 * 未登录时自动触发微信登录（本项目无独立登录页）
 */
export const toLoginPage = debounce(async (_options: ToLoginPageOptions = {}) => {
  try {
    await ensureLogin()
  }
  catch {
    uni.showToast({ title: '请先登录', icon: 'none' })
  }
}, 500)

import type { IAuthLoginRes, ICaptcha, IDoubleTokenRes, IUpdateInfo, IUpdatePassword, IUserInfoRes } from './types/login'
import { http } from '@/http/http'
import { resolveAvatarUrl } from '@/utils/food'

/**
 * 登录表单
 */
export interface ILoginForm {
  username: string
  password: string
}

/**
 * 获取验证码
 * @returns ICaptcha 验证码
 */
export function getCode() {
  return http.get<ICaptcha>('/user/getCode')
}

/**
 * 用户登录
 * @param loginForm 登录表单
 */
export function login(loginForm: ILoginForm) {
  return http.post<IAuthLoginRes>('/auth/login', loginForm)
}

/**
 * 刷新token
 * @param refreshToken 刷新token
 */
export function refreshToken(refreshToken: string) {
  return http.post<IDoubleTokenRes>('/auth/refreshToken', { refreshToken })
}

/**
 * 获取用户信息 - 对接餐饮点餐后端
 */
export async function getUserInfo() {
  const profile = await http.get<{
    id: number
    nickname: string
    avatar?: string
    phone?: string
    points: number
    level: number
  }>('/api/user/profile')
  return {
    userId: profile.id,
    username: profile.nickname,
    nickname: profile.nickname,
    avatar: resolveAvatarUrl(profile.avatar),
    phone: profile.phone,
    points: profile.points,
    level: profile.level,
  } as IUserInfoRes
}

/**
 * 退出登录（本地清理，后端无状态 JWT）
 */
export function logout() {
  return Promise.resolve()
}

/**
 * 修改用户信息
 */
export function updateInfo(data: IUpdateInfo) {
  return http.post('/user/updateInfo', data)
}

/**
 * 修改用户密码
 */
export function updateUserPassword(data: IUpdatePassword) {
  return http.post('/user/updatePassword', data)
}

/**
 * 获取微信登录凭证
 * @returns Promise 包含微信登录凭证(code)
 */
export function getWxCode() {
  return new Promise<UniApp.LoginRes>((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: res => resolve(res),
      fail: err => reject(new Error(err)),
    })
  })
}

/**
 * 微信登录 - 对接餐饮点餐后端
 * @param data 微信登录参数
 * @returns Promise 包含 token 信息
 */
export async function wxLogin(data: { code: string; nickname?: string; avatar?: string }) {
  const res = await http.post<{ token: string; userInfo: unknown }>('/api/auth/wx-login', data)
  return { token: res.token, expiresIn: 86400 } as IAuthLoginRes
}

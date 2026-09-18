import axios from 'axios'
import { Toast } from '@kousum/semi-ui-vue'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('admin_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (res) => {
    const data = res.data
    if (data.code === 200) {
      return data.data
    }
    Toast.error(data.message || '请求失败')
    return Promise.reject(new Error(data.message))
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
      window.location.href = '/login'
    }
    Toast.error(err.response?.data?.message || err.message || '网络错误')
    return Promise.reject(err)
  },
)

export default request

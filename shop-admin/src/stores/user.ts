import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('adminUser', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const userInfo = ref<Record<string, any>>(JSON.parse(localStorage.getItem('admin_user') || '{}'))

  function setLogin(t: string, info: Record<string, any>) {
    token.value = t
    userInfo.value = info
    localStorage.setItem('admin_token', t)
    localStorage.setItem('admin_user', JSON.stringify(info))
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_user')
  }

  const isLoggedIn = () => !!token.value

  return { token, userInfo, setLogin, logout, isLoggedIn }
})

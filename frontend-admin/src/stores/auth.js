import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../utils/request'

export const useAuthStore = defineStore('adminAuth', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('admin_info') || 'null'))

  async function login(form) {
    const data = await request.post('/admin/auth/login', form)
    token.value = data.token
    userInfo.value = { id: data.id, name: data.name, role: data.role }
    localStorage.setItem('admin_token', data.token)
    localStorage.setItem('admin_info', JSON.stringify(userInfo.value))
    return data
  }

  async function logout() {
    try {
      await request.post('/admin/auth/logout')
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_info')
    }
  }

  return { token, userInfo, login, logout }
})

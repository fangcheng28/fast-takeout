import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../utils/request'

export const useUserAuthStore = defineStore('userAuth', () => {
  const token = ref(localStorage.getItem('user_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('user_info') || 'null'))

  async function sendCode(phone) {
    return await request.post('/user/auth/send-code', { phone })
  }

  async function login(phone, code) {
    const data = await request.post('/user/auth/login', { phone, code })
    token.value = data.token
    userInfo.value = { id: data.id, name: data.name, role: data.role }
    localStorage.setItem('user_token', data.token)
    localStorage.setItem('user_info', JSON.stringify(userInfo.value))
    return data
  }

  async function logout() {
    try {
      await request.post('/user/auth/logout')
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('user_token')
      localStorage.removeItem('user_info')
    }
  }

  return { token, userInfo, sendCode, login, logout }
})

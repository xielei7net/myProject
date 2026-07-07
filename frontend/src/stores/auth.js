import { defineStore } from 'pinia'
import { login as loginApi } from '@/api/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || null,
    username: localStorage.getItem('username') || null
  }),
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  actions: {
    async login(username, password) {
      const res = await loginApi({ username, password })
      if (res.code === 200) {
        this.token = res.data.token
        this.username = res.data.username
        localStorage.setItem('token', res.data.token)
        localStorage.setItem('username', res.data.username)
        return res
      }
      throw new Error(res.message || '登录失败')
    },
    logout() {
      this.token = null
      this.username = null
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      router.push('/login')
    }
  }
})

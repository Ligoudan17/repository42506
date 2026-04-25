import { defineStore } from 'pinia'
import { login, getCurrentUser } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.username || '',
    role: (state) => state.userInfo?.role || ''
  },

  actions: {
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        const { token, user } = res.data
        this.token = token
        this.userInfo = user
        localStorage.setItem('token', token)
        return true
      } catch (error) {
        throw error
      }
    },

    async fetchCurrentUser() {
      if (!this.token) return
      try {
        const res = await getCurrentUser()
        this.userInfo = res.data
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    },

    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
    }
  }
})

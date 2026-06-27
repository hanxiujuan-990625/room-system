import { defineStore } from 'pinia'
import request from '@/utils/request'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null,
    permissions: [],
    roles: []
  }),
  getters: {
    isLoggedIn: state => !!state.user,
    username: state => state.user?.username || '',
    displayName: state => state.user?.display_name || ''
  },
  actions: {
    async login(username, password) {
      const res = await request.post('/auth/login', { username, password })
      const { access_token, refresh_token, user } = res.data || res
      localStorage.setItem('access_token', access_token)
      localStorage.setItem('refresh_token', refresh_token)
      this.user = user
      return res
    },
    async logout() {
      try {
        await request.post('/auth/logout')
      } catch (e) {
        // ignore
      }
      localStorage.removeItem('access_token')
      localStorage.removeItem('refresh_token')
      this.user = null
      this.permissions = []
      this.roles = []
    },
    async fetchUserInfo() {
      const res = await request.get('/auth/me')
      const data = res.data || res
      this.user = data.user || data
      this.permissions = data.permissions || []
      this.roles = data.roles || []
      return data
    },
    async changePassword(oldPassword, newPassword) {
      return request.put('/auth/password', { old_password: oldPassword, new_password: newPassword })
    }
  }
})

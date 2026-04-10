import { defineStore } from 'pinia'
import { adminLogin, getUserInfo, logout as logoutApi } from '@/api/auth'

export const UserRole = {
  USER: 0,
  ADMIN: 1,
  SUPER_ADMIN: 2
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('admin_token') || '',
    userInfo: JSON.parse(localStorage.getItem('admin_user') || '{}')
  }),
  
  getters: {
    isLogin: (state) => !!state.token,
    username: (state) => state.userInfo.username || '',
    nickname: (state) => state.userInfo.nickname || state.userInfo.username || '',
    role: (state) => state.userInfo.role ?? UserRole.ADMIN,
    isSuperAdmin: (state) => (state.userInfo.role ?? UserRole.ADMIN) >= UserRole.SUPER_ADMIN
  },
  
  actions: {
    async login(loginForm) {
      const res = await adminLogin(loginForm)
      this.token = res.data.token
      this.userInfo = res.data.user
      localStorage.setItem('admin_token', res.data.token)
      localStorage.setItem('admin_user', JSON.stringify(res.data.user))
      return res
    },
    
    async fetchUserInfo() {
      const res = await getUserInfo()
      this.userInfo = res.data
      localStorage.setItem('admin_user', JSON.stringify(res.data))
      return res.data
    },
    
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        console.log('logout error', e)
      }
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
    }
  }
})

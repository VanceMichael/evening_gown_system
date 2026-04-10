import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo, logout as logoutApi } from '@/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('user_token') || '',
    userInfo: JSON.parse(localStorage.getItem('user_info') || '{}')
  }),
  
  getters: {
    isLogin: (state) => !!state.token,
    nickname: (state) => state.userInfo.nickname || state.userInfo.username || ''
  },
  
  actions: {
    async login(form) {
      const res = await loginApi(form)
      this.token = res.data.token
      this.userInfo = res.data.user
      localStorage.setItem('user_token', res.data.token)
      localStorage.setItem('user_info', JSON.stringify(res.data.user))
      return res
    },
    
    async fetchUserInfo() {
      const res = await getUserInfo()
      this.userInfo = res.data
      localStorage.setItem('user_info', JSON.stringify(res.data))
      return res.data
    },
    
    async logout() {
      try {
        await logoutApi()
      } catch (e) {}
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('user_token')
      localStorage.removeItem('user_info')
    }
  }
})

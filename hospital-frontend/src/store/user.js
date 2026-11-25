import { defineStore } from 'pinia'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    menuList: JSON.parse(localStorage.getItem('menuList') || '[]')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    getRoleKey: (state) => state.userInfo?.roleKey || ''
  },

  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    setUserInfo(userInfo) {
      this.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },

    setMenuList(menuList) {
      this.menuList = menuList
      localStorage.setItem('menuList', JSON.stringify(menuList))
    },

    logout() {
      this.token = ''
      this.userInfo = {}
      this.menuList = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('menuList')
      router.push('/login')
    }
  }
})

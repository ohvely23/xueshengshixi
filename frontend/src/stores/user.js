import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  // 登录
  const login = async (loginForm) => {
    try {
      const res = await loginApi(loginForm)
      const { token: newToken, tokenHead, ...info } = res.data
      
      // tokenHead已经包含 "Bearer "，newToken是实际的token值
      const fullToken = tokenHead + newToken
      token.value = fullToken
      userInfo.value = info
      
      localStorage.setItem('token', fullToken)
      localStorage.setItem('userInfo', JSON.stringify(info))
      
      return info
    } catch (error) {
      throw error
    }
  }

  // 登出
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }

  // 更新用户信息
  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  return {
    token,
    userInfo,
    login,
    logout,
    updateUserInfo
  }
})


import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)

  // 登录
  async function login(data) {
    const res = await authApi.login(data)
    token.value = res.token
    user.value = res.user
    localStorage.setItem('token', res.token)
    localStorage.setItem('user', JSON.stringify(res.user))
    return res
  }

  // 注册
  async function register(data) {
    await authApi.register(data)
    // 注册成功后自动登录
    return login({ username: data.username, password: data.password })
  }

  // 登出
  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  // 更新用户资料
  async function updateProfile(data) {
    const res = await authApi.updateProfile(data)
    // 更新本地用户信息
    user.value = { ...user.value, ...res }
    localStorage.setItem('user', JSON.stringify(user.value))
    return res
  }

  // 修改密码
  async function changePassword(data) {
    await authApi.changePassword(data)
  }

  // 刷新用户信息
  async function refreshUserInfo() {
    const res = await authApi.getUserInfo()
    user.value = res
    localStorage.setItem('user', JSON.stringify(res))
    return res
  }

  return { 
    token, 
    user, 
    isLoggedIn, 
    login, 
    register, 
    logout, 
    updateProfile, 
    changePassword,
    refreshUserInfo
  }
})

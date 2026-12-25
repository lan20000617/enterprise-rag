import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import * as authApi from '../api/auth'
import type { AuthUser, LoginRequest, RegisterRequest } from '../api/auth'
import {
  clearAuthStorage,
  getStoredUser,
  getToken,
  isTokenExpired,
  setStoredUser,
  setToken
} from '../utils/authStorage'

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const user = ref<AuthUser | null>(null)

  const isAuthenticated = computed(() => Boolean(token.value) && Boolean(user.value))
  const displayName = computed(() => user.value?.nickname || user.value?.username || '用户')
  const roleLabel = computed(() => {
    const roles = user.value?.roles ?? []
    if (roles.includes('ADMIN')) {
      return '管理员'
    }
    if (roles.includes('USER')) {
      return '普通用户'
    }
    return '系统用户'
  })

  function restore(): void {
    const storedToken = getToken()
    const storedUser = getStoredUser()
    if (!storedToken || !storedUser || isTokenExpired(storedToken)) {
      clearAuth()
      return
    }
    token.value = storedToken
    user.value = storedUser
  }

  function clearAuth(): void {
    token.value = ''
    user.value = null
    clearAuthStorage()
  }

  async function login(data: LoginRequest): Promise<AuthUser> {
    const { data: payload } = await authApi.login(data)
    token.value = payload.token
    user.value = payload.user
    setToken(payload.token)
    setStoredUser(payload.user)
    return payload.user
  }

  async function register(data: RegisterRequest): Promise<AuthUser> {
    const { data: created } = await authApi.register(data)
    return created
  }

  async function fetchCurrentUser(): Promise<AuthUser> {
    const { data } = await authApi.getCurrentUser()
    user.value = data
    setStoredUser(data)
    return data
  }

  async function logout(): Promise<void> {
    try {
      await authApi.logout()
    } catch {
      // 无状态 JWT：服务端退出失败时仍清除本地认证信息
    } finally {
      clearAuth()
    }
  }

  restore()

  return {
    token,
    user,
    isAuthenticated,
    displayName,
    roleLabel,
    restore,
    clearAuth,
    login,
    register,
    fetchCurrentUser,
    logout
  }
})

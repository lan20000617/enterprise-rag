export interface StoredAuthUser {
  id: number
  username: string
  nickname: string | null
  email: string | null
  status: number
  createdAt: string | null
  roles: string[]
}

export const TOKEN_KEY = 'rag_auth_token'
export const USER_KEY = 'rag_auth_user'

export function getToken(): string {
  return localStorage.getItem(TOKEN_KEY) ?? ''
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

export function getStoredUser(): StoredAuthUser | null {
  const raw = localStorage.getItem(USER_KEY)
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw) as StoredAuthUser
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export function setStoredUser(user: StoredAuthUser): void {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearAuthStorage(): void {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function isTokenExpired(token: string): boolean {
  if (!token) {
    return true
  }
  try {
    const segment = token.split('.')[1]
    if (!segment) {
      return true
    }
    const normalized = segment.replace(/-/g, '+').replace(/_/g, '/')
    const padded = normalized.padEnd(normalized.length + ((4 - (normalized.length % 4)) % 4), '=')
    const payload = JSON.parse(atob(padded)) as { exp?: number }
    if (typeof payload.exp !== 'number') {
      return true
    }
    return payload.exp * 1000 <= Date.now()
  } catch {
    return true
  }
}

export function handleUnauthorized(): void {
  clearAuthStorage()
  if (typeof window === 'undefined') {
    return
  }
  const { pathname, search } = window.location
  if (pathname === '/login' || pathname === '/register') {
    return
  }
  const redirect = encodeURIComponent(pathname + search)
  window.location.assign(`/login?redirect=${redirect}`)
}

import request from './request'
import type { ApiResponse } from '../types/response'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  confirmPassword: string
}

export interface AuthUser {
  id: number
  username: string
  nickname: string | null
  email: string | null
  status: number
  createdAt: string | null
  roles: string[]
}

export interface LoginResponse {
  token: string
  tokenType: string
  expiresIn: number
  user: AuthUser
}

export function login(data: LoginRequest): Promise<ApiResponse<LoginResponse>> {
  return request.post<LoginResponse>('/api/auth/login', data)
}

export function register(data: RegisterRequest): Promise<ApiResponse<AuthUser>> {
  return request.post<AuthUser>('/api/auth/register', data)
}

export function getCurrentUser(): Promise<ApiResponse<AuthUser>> {
  return request.get<AuthUser>('/api/auth/me')
}

export function logout(): Promise<ApiResponse<null>> {
  return request.post<null>('/api/auth/logout')
}

import request from './request'
import type { ApiResponse } from '../types/response'

export interface SysUserVO {
  id: number
  username: string
  nickname: string | null
  email: string | null
  status: number
  createdAt: string | null
}

export interface SysUserCreateDTO {
  username: string
  password: string
  nickname?: string
  email?: string
  status?: number
}

export interface SysUserUpdateDTO {
  username?: string | null
  password?: string | null
  nickname?: string | null
  email?: string | null
  status?: number | null
}

export function getUserList(): Promise<ApiResponse<SysUserVO[]>> {
  return request.get<SysUserVO[]>('/api/users')
}

export function getUserById(id: number): Promise<ApiResponse<SysUserVO>> {
  return request.get<SysUserVO>(`/api/users/${id}`)
}

export function getUserByUsername(username: string): Promise<ApiResponse<SysUserVO>> {
  return request.get<SysUserVO>(`/api/users/username/${encodeURIComponent(username)}`)
}

export function createUser(data: SysUserCreateDTO): Promise<ApiResponse<SysUserVO>> {
  return request.post<SysUserVO>('/api/users', data)
}

/**
 * 修改用户
 * 请尽量传递完整的 nickname、email，避免后端将未传字段更新为 NULL。
 */
export function updateUser(id: number, data: SysUserUpdateDTO): Promise<ApiResponse<SysUserVO>> {
  return request.put<SysUserVO>(`/api/users/${id}`, data)
}

export function deleteUser(id: number): Promise<ApiResponse<null>> {
  return request.delete<null>(`/api/users/${id}`)
}

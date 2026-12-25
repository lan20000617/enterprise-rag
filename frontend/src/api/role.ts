import request from './request'
import type { ApiResponse } from '../types/response'

export interface SysRoleVO {
  id: number
  roleCode: string
  roleName: string
  createdAt: string
}

export interface SysRoleCreateDTO {
  roleCode: string
  roleName: string
}

export interface SysRoleUpdateDTO {
  roleCode?: string
  roleName?: string
}

export function getRoleList(): Promise<ApiResponse<SysRoleVO[]>> {
  return request.get<SysRoleVO[]>('/api/roles')
}

export function getRoleById(id: number): Promise<ApiResponse<SysRoleVO>> {
  return request.get<SysRoleVO>(`/api/roles/${id}`)
}

export function createRole(data: SysRoleCreateDTO): Promise<ApiResponse<SysRoleVO>> {
  return request.post<SysRoleVO>('/api/roles', data)
}

export function updateRole(id: number, data: SysRoleUpdateDTO): Promise<ApiResponse<SysRoleVO>> {
  return request.put<SysRoleVO>(`/api/roles/${id}`, data)
}

export function deleteRole(id: number): Promise<ApiResponse<null>> {
  return request.delete<null>(`/api/roles/${id}`)
}

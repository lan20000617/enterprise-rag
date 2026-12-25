import request from './request'
import type { ApiResponse } from '../types/response'

export interface UserRoleVO {
  id: number
  userId: number
  roleId: number
}

export interface UserRoleAssignDTO {
  userId: number
  roleId: number
}

export function assignUserRole(data: UserRoleAssignDTO): Promise<ApiResponse<UserRoleVO>> {
  return request.post<UserRoleVO>('/api/user-roles', data)
}

export function getUserRoles(userId: number): Promise<ApiResponse<UserRoleVO[]>> {
  return request.get<UserRoleVO[]>(`/api/users/${userId}/roles`)
}

export function getRoleUsers(roleId: number): Promise<ApiResponse<UserRoleVO[]>> {
  return request.get<UserRoleVO[]>(`/api/roles/${roleId}/users`)
}

export function removeUserRole(userId: number, roleId: number): Promise<ApiResponse<null>> {
  return request.delete<null>(`/api/users/${userId}/roles/${roleId}`)
}

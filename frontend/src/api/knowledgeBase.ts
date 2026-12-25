import request from './request'
import type { ApiResponse } from '../types/response'

export interface KnowledgeBaseVO {
  id: number
  name: string
  description: string | null
  createdBy: number | null
  createdAt: string | null
  updatedAt: string | null
}

export interface KnowledgeBaseCreateDTO {
  name: string
  description?: string
  createdBy?: number
}

export interface KnowledgeBaseUpdateDTO {
  name?: string
  description?: string
  createdBy?: number
}

export function getKnowledgeBaseList(): Promise<ApiResponse<KnowledgeBaseVO[]>> {
  return request.get<KnowledgeBaseVO[]>('/api/knowledge-bases')
}

export function getKnowledgeBaseById(id: number): Promise<ApiResponse<KnowledgeBaseVO>> {
  return request.get<KnowledgeBaseVO>(`/api/knowledge-bases/${id}`)
}

export function createKnowledgeBase(
  data: KnowledgeBaseCreateDTO
): Promise<ApiResponse<KnowledgeBaseVO>> {
  return request.post<KnowledgeBaseVO>('/api/knowledge-bases', data)
}

export function updateKnowledgeBase(
  id: number,
  data: KnowledgeBaseUpdateDTO
): Promise<ApiResponse<KnowledgeBaseVO>> {
  return request.put<KnowledgeBaseVO>(`/api/knowledge-bases/${id}`, data)
}

export function deleteKnowledgeBase(id: number): Promise<ApiResponse<null>> {
  return request.delete<null>(`/api/knowledge-bases/${id}`)
}

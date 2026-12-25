import request from './request'
import type { ApiResponse } from '../types/response'

export interface KnowledgeDocumentVO {
  id: number
  knowledgeBaseId: number
  fileName: string
  filePath: string
  fileSize: number
  fileType: string | null
  fileHash: string
  chunkCount: number | null
  status: string | null
  errorMessage: string | null
  createdBy: number | null
  createdAt: string | null
  updatedAt: string | null
}

export interface KnowledgeDocumentStatusVO {
  id: number
  status: string | null
  errorMessage: string | null
}

export interface KnowledgeDocumentCreateDTO {
  knowledgeBaseId: number
  fileName: string
  filePath: string
  fileSize: number
  fileType?: string
  fileHash: string
  chunkCount?: number
  status?: string
  errorMessage?: string
  createdBy?: number
}

export interface KnowledgeDocumentUpdateDTO {
  knowledgeBaseId?: number
  fileName?: string
  filePath?: string
  fileSize?: number
  fileType?: string
  fileHash?: string
  chunkCount?: number
  status?: string
  errorMessage?: string
  createdBy?: number
}

export function getDocumentList(
  knowledgeBaseId: number
): Promise<ApiResponse<KnowledgeDocumentVO[]>> {
  return request.get<KnowledgeDocumentVO[]>('/api/knowledge-documents', {
    params: { knowledgeBaseId }
  })
}

export function getDocumentById(id: number): Promise<ApiResponse<KnowledgeDocumentVO>> {
  return request.get<KnowledgeDocumentVO>(`/api/knowledge-documents/${id}`)
}

export function createDocument(
  data: KnowledgeDocumentCreateDTO
): Promise<ApiResponse<KnowledgeDocumentVO>> {
  return request.post<KnowledgeDocumentVO>('/api/knowledge-documents', data)
}

export function updateDocument(
  id: number,
  data: KnowledgeDocumentUpdateDTO
): Promise<ApiResponse<KnowledgeDocumentVO>> {
  return request.put<KnowledgeDocumentVO>(`/api/knowledge-documents/${id}`, data)
}

export function deleteDocument(id: number): Promise<ApiResponse<null>> {
  return request.delete<null>(`/api/knowledge-documents/${id}`)
}

export function uploadDocument(
  knowledgeBaseId: number,
  file: File,
  createdBy?: number
): Promise<ApiResponse<KnowledgeDocumentVO>> {
  const formData = new FormData()
  formData.append('knowledgeBaseId', String(knowledgeBaseId))
  formData.append('file', file)
  if (createdBy !== undefined) {
    formData.append('createdBy', String(createdBy))
  }
  return request.post<KnowledgeDocumentVO>('/api/knowledge-documents/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getDocumentStatus(id: number): Promise<ApiResponse<KnowledgeDocumentStatusVO>> {
  return request.get<KnowledgeDocumentStatusVO>(`/api/knowledge-documents/${id}/status`)
}

export function getDocumentByFileHash(
  knowledgeBaseId: number,
  fileHash: string
): Promise<ApiResponse<KnowledgeDocumentVO>> {
  return request.get<KnowledgeDocumentVO>('/api/knowledge-documents/by-hash', {
    params: { knowledgeBaseId, fileHash }
  })
}

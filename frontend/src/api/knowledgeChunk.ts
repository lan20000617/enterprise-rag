import request from './request'
import type { ApiResponse } from '../types/response'

export interface KnowledgeChunkVO {
  id: number
  documentId: number
  chunkIndex: number
  content: string
  tokenCount: number | null
  embedding: string | null
  createdAt: string | null
}

export interface KnowledgeChunkCreateDTO {
  documentId: number
  chunkIndex: number
  content: string
  tokenCount?: number
  embedding?: string
}

export interface KnowledgeChunkUpdateDTO {
  chunkIndex?: number
  content?: string
  tokenCount?: number
  embedding?: string
}

export function getChunkList(documentId: number): Promise<ApiResponse<KnowledgeChunkVO[]>> {
  return request.get<KnowledgeChunkVO[]>('/api/knowledge-chunks', {
    params: { documentId }
  })
}

export function getChunkById(id: number): Promise<ApiResponse<KnowledgeChunkVO>> {
  return request.get<KnowledgeChunkVO>(`/api/knowledge-chunks/${id}`)
}

export function createChunk(
  data: KnowledgeChunkCreateDTO
): Promise<ApiResponse<KnowledgeChunkVO>> {
  return request.post<KnowledgeChunkVO>('/api/knowledge-chunks', data)
}

export function updateChunk(
  id: number,
  data: KnowledgeChunkUpdateDTO
): Promise<ApiResponse<KnowledgeChunkVO>> {
  return request.put<KnowledgeChunkVO>(`/api/knowledge-chunks/${id}`, data)
}

export function deleteChunk(id: number): Promise<ApiResponse<null>> {
  return request.delete<null>(`/api/knowledge-chunks/${id}`)
}

export function getChunksByDocumentId(
  documentId: number
): Promise<ApiResponse<KnowledgeChunkVO[]>> {
  return request.get<KnowledgeChunkVO[]>(`/api/knowledge-documents/${documentId}/chunks`)
}

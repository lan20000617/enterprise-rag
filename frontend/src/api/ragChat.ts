import request from './request'
import type { ApiResponse } from '../types/response'
import { getToken, handleUnauthorized } from '../utils/authStorage'

export interface RagChatRequest {
  knowledgeBaseId: number
  question: string
}

export interface RagChatStreamOptions {
  signal?: AbortSignal
  onToken?: (token: string) => void
}

export class RagChatHttpError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'RagChatHttpError'
    this.status = status
  }
}

export function isAbortError(error: unknown): boolean {
  return error instanceof Error && error.name === 'AbortError'
}

export function ragChat(data: RagChatRequest): Promise<ApiResponse<string>> {
  return request.post<string>('/api/rag/chat', data, {
    timeout: 120000
  })
}

function getStreamUrl(): string {
  const baseUrl = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/$/, '')
  return `${baseUrl}/api/rag/chat/stream`
}

function createAbortError(): Error {
  const error = new Error('已停止生成')
  error.name = 'AbortError'
  return error
}

async function extractHttpErrorMessage(response: Response): Promise<string> {
  try {
    const text = await response.text()
    if (text) {
      try {
        const body = JSON.parse(text) as { message?: unknown }
        if (typeof body.message === 'string' && body.message.trim()) {
          return body.message
        }
      } catch {
        // 非 JSON 错误响应，忽略
      }
    }
  } catch {
    // 读取错误响应失败，忽略
  }
  return `问答请求失败（HTTP ${response.status}）`
}

function splitEventLines(rawEvent: string): string[] {
  return rawEvent.split(/\r\n|\r|\n/)
}

export async function ragChatStream(
  data: RagChatRequest,
  options: RagChatStreamOptions = {}
): Promise<void> {
  const { signal, onToken } = options
  if (signal?.aborted) {
    throw createAbortError()
  }

  let response: Response
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    Accept: 'text/event-stream'
  }
  const token = getToken()
  if (token) {
    headers.Authorization = `Bearer ${token}`
  }
  try {
    response = await fetch(getStreamUrl(), {
      method: 'POST',
      headers,
      body: JSON.stringify(data),
      signal
    })
  } catch (error) {
    if (signal?.aborted) {
      throw createAbortError()
    }
    throw error
  }

  if (!response.ok) {
    const message = await extractHttpErrorMessage(response)
    if (response.status === 401) {
      handleUnauthorized()
    }
    throw new RagChatHttpError(response.status, message)
  }

  if (!response.body) {
    throw new Error('当前浏览器不支持流式响应')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''
  let finished = false

  const handleEvent = (rawEvent: string) => {
    if (finished || !rawEvent) {
      return
    }

    let eventName = ''
    const dataLines: string[] = []

    for (const line of splitEventLines(rawEvent)) {
      if (!line || line.startsWith(':')) {
        continue
      }
      const colonIndex = line.indexOf(':')
      const field = colonIndex === -1 ? line : line.slice(0, colonIndex)
      let value = colonIndex === -1 ? '' : line.slice(colonIndex + 1)
      if (value.startsWith(' ')) {
        value = value.slice(1)
      }
      if (field === 'event') {
        eventName = value.trim()
      } else if (field === 'data') {
        dataLines.push(value)
      }
    }

    const payload = dataLines.join('\n')
    const trimmed = payload.trim()

    if (eventName === 'done' || eventName === 'end' || eventName === 'complete') {
      finished = true
      return
    }
    if (eventName === 'error') {
      throw new Error(trimmed || '流式问答发生错误')
    }
    if (trimmed === '[DONE]' || trimmed === 'done') {
      finished = true
      return
    }
    if (payload.length > 0) {
      onToken?.(payload)
    }
  }

  const processBuffer = (flush: boolean) => {
    while (!finished) {
      const match = /\r\n\r\n|\n\n|\r\r/.exec(buffer)
      if (!match) {
        break
      }
      const rawEvent = buffer.slice(0, match.index)
      buffer = buffer.slice(match.index + match[0].length)
      handleEvent(rawEvent)
    }
    if (flush && !finished && buffer.length > 0) {
      handleEvent(buffer)
      buffer = ''
    }
  }

  try {
    while (!finished) {
      const { done, value } = await reader.read()
      if (done) {
        buffer += decoder.decode()
        processBuffer(true)
        break
      }
      buffer += decoder.decode(value, { stream: true })
      processBuffer(false)
    }
  } catch (error) {
    try {
      await reader.cancel()
    } catch {
      // 忽略取消读取时的错误
    }
    if (signal?.aborted || isAbortError(error)) {
      throw createAbortError()
    }
    throw error
  } finally {
    if (finished) {
      try {
        await reader.cancel()
      } catch {
        // 忽略取消读取时的错误
      }
    }
    reader.releaseLock()
  }
}

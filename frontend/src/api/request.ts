import axios from 'axios'
import type {
  AxiosError,
  AxiosInstance,
  AxiosRequestConfig,
  AxiosResponse,
  InternalAxiosRequestConfig
} from 'axios'
import type { ApiErrorResponse, ApiResponse } from '../types/response'
import { getToken, handleUnauthorized } from '../utils/authStorage'

const SUCCESS_CODE = 200
const ANONYMOUS_AUTH_PATHS = ['/api/auth/login', '/api/auth/register']

export class ApiError extends Error {
  readonly code: number

  constructor(code: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.code = code
  }
}

const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error: unknown) => {
    return Promise.reject(error)
  }
)

// 响应拦截器：成功时解包为业务响应体，业务错误与 HTTP 错误统一转为 ApiError
service.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const body = response.data
    if (body && typeof body === 'object' && typeof body.code === 'number') {
      if (body.code === SUCCESS_CODE) {
        return body as unknown as AxiosResponse
      }
      return Promise.reject(new ApiError(body.code, body.message || '请求失败'))
    }
    return Promise.reject(new ApiError(response.status, '响应格式异常'))
  },
  (error: AxiosError<ApiErrorResponse>) => {
    const body = error.response?.data
    const status = error.response?.status
    const url = error.config?.url ?? ''
    if (status === 401 && !ANONYMOUS_AUTH_PATHS.some((path) => url.includes(path))) {
      handleUnauthorized()
    }
    const code = typeof body?.code === 'number' ? body.code : (status ?? -1)
    const message = body?.message || error.message || '网络异常，请稍后重试'
    console.error('接口请求失败：', { code, message, url })
    return Promise.reject(new ApiError(code, message))
  }
)

export interface TypedRequest {
  get<T = unknown>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>>
  delete<T = unknown>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>>
  post<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<ApiResponse<T>>
  put<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<ApiResponse<T>>
  patch<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<ApiResponse<T>>
}

const request: TypedRequest = service as unknown as TypedRequest

export default request

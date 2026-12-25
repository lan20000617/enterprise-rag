export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
}

export interface ApiErrorResponse {
  code: number
  message: string
  data: null
}

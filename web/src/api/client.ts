import axios from 'axios'
import type { ApiResponse } from './types'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? ''

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000
})

apiClient.interceptors.request.use((config) => {
  const authorization = authHeaderValue()
  if (authorization) {
    config.headers.Authorization = authorization
  }
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const message = error.response?.data?.message ?? '请求失败，请检查后端服务是否启动'
    return Promise.reject(new Error(message))
  }
)

export async function unwrap<T>(request: Promise<{ data: ApiResponse<T> }>): Promise<T> {
  const response = await request
  if (!response.data.success) {
    throw new Error(response.data.message ?? '请求失败')
  }
  return response.data.data
}

export function authHeaderValue(): string | undefined {
  const token = window.localStorage.getItem('tastenote_token')
  return token ? `Bearer ${token}` : undefined
}

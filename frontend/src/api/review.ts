import axios from 'axios'
import { getCurrentSession } from '../lib/supabase'

const api = axios.create({
  baseURL: '/api',
  timeout: 300000, // 5分钟超时，与后端Ollama调用超时时间一致（本地模型可能需要更长时间）
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器：添加 Supabase token
api.interceptors.request.use(async (config) => {
  const session = await getCurrentSession()
  if (session?.access_token) {
    config.headers.Authorization = `Bearer ${session.access_token}`
  }
  return config
})

export interface ReviewIssue {
  lineStart: number
  lineEnd: number
  severity: 'critical' | 'high' | 'medium' | 'low' | 'info'
  category: string
  message: string
  suggestion: string
  fixCode: string
}

export interface ReviewResponse {
  id: number
  language: string
  code: string
  score: number
  summary: string
  issues: ReviewIssue[]
  optimizedCode: string
  status: string
  createdAt: string
  completedAt: string
}

export interface ReviewRequest {
  code: string
  language: string
  provider?: string  // AI Provider: 'qwen' 或 'ollama'，可选
}

export const reviewApi = {
  quickReview: async (request: ReviewRequest): Promise<ReviewResponse> => {
    const response = await api.post<ReviewResponse>('/review/quick', request)
    return response.data
  },
  
  getReview: async (id: number): Promise<ReviewResponse> => {
    const response = await api.get<ReviewResponse>(`/review/${id}`)
    return response.data
  }
}

export default api

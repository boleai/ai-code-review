import { createClient } from '@supabase/supabase-js'

// Supabase 配置
// 优先使用环境变量，如果没有则使用默认值（与后端配置保持一致）
const supabaseUrl = import.meta.env.VITE_SUPABASE_URL || 'https://vtgqjatpavbanfyolxki.supabase.co'
const supabaseAnonKey = import.meta.env.VITE_SUPABASE_ANON_KEY || 'sb_publishable_h0MFOMNQXBHPXyv-GdJAZg_MbXg8sJW'

export const supabase = createClient(supabaseUrl, supabaseAnonKey)

// 获取当前用户
export const getCurrentUser = async () => {
  const { data: { user } } = await supabase.auth.getUser()
  return user
}

// 获取当前 session（包含 access_token）
export const getCurrentSession = async () => {
  const { data: { session } } = await supabase.auth.getSession()
  return session
}


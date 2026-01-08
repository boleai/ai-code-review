import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { supabase } from './lib/supabase'
import './assets/style.css'

// 处理 OAuth 回调（GitHub 登录后 Supabase 会通过 URL hash 返回 token）
const handleAuthCallback = async () => {
  // 检查 URL hash 中是否有 OAuth 回调参数
  if (window.location.hash) {
    const hashParams = new URLSearchParams(window.location.hash.substring(1))
    const accessToken = hashParams.get('access_token')
    const refreshToken = hashParams.get('refresh_token')
    const error = hashParams.get('error')
    const errorDescription = hashParams.get('error_description')
    
    if (error) {
      // OAuth 登录失败
      console.error('OAuth error:', error, errorDescription)
      // 清除 URL hash 并跳转到登录页
      window.history.replaceState(null, '', window.location.pathname)
      router.push('/login?error=oauth_failed')
      return
    }
    
    if (accessToken || refreshToken) {
      // Supabase 客户端会自动处理这些 token
      // 等待一下让 Supabase 处理 token
      await new Promise(resolve => setTimeout(resolve, 500))
      
      // 获取 session
      const { data: { session }, error: sessionError } = await supabase.auth.getSession()
      
      if (sessionError) {
        console.error('Session error:', sessionError)
        window.history.replaceState(null, '', window.location.pathname)
        router.push('/login?error=session_failed')
        return
      }
      
      if (session) {
        // 清除 URL hash
        window.history.replaceState(null, '', window.location.pathname)
        // 跳转到首页
        router.push('/')
      }
    }
  }
}

// 在应用启动时处理 OAuth 回调
handleAuthCallback()

createApp(App).use(router).mount('#app')

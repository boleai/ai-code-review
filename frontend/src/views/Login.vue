<template>
  <div class="login-page">
    <!-- 背景流光 -->
    <div class="background-effects">
      <div class="gradient-blob blob-1"></div>
      <div class="gradient-blob blob-2"></div>
    </div>

    <div class="login-card">
      <div class="login-header">
        <div class="logo-badge">
          <span class="logo-text">AI</span>
        </div>
        <h2 class="login-title">欢迎回来</h2>
        <p class="login-subtitle">登录以管理您的代码仓库</p>
      </div>

      <div v-if="successMessage" class="alert alert-success">
        <svg class="alert-icon" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd"/>
        </svg>
        <span>{{ successMessage }}</span>
      </div>

      <div v-if="error" class="alert alert-error">
        <svg class="alert-icon" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd"/>
        </svg>
        <span>{{ error }}</span>
      </div>

      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label class="form-label">邮箱</label>
          <input
            v-model="email"
            type="email"
            required
            placeholder="demo@example.com"
            class="form-input"
            :class="{ 'input-error': error && !email }"
          />
        </div>
        <div class="form-group">
          <label class="form-label">密码</label>
          <input
            v-model="password"
            type="password"
            required
            placeholder="请输入密码"
            class="form-input"
            :class="{ 'input-error': error && !password }"
          />
        </div>
        <button type="submit" class="btn btn-primary" :disabled="loading">
          <span v-if="loading" class="btn-loading">
            <svg class="spinner" viewBox="0 0 24 24">
              <circle class="spinner-circle" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none"/>
            </svg>
            登录中...
          </span>
          <span v-else>立即登录</span>
        </button>
      </form>

      <div class="divider">
        <button @click="handleGitHubLogin" class="btn btn-github" :disabled="loading">
          <svg class="github-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
          </svg>
          使用 GitHub 继续
        </button>
      </div>

      <div class="login-footer">
        <p>还没有账号？ <router-link to="/register" class="link">立即注册</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { supabase } from '../lib/supabase'

const router = useRouter()
const route = useRoute()
const email = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const successMessage = ref('')

onMounted(() => {
  if (route.query.registered === 'true') {
    if (route.query.verify === 'true') {
      successMessage.value = '注册成功！请检查邮箱并验证账户后登录'
    } else {
      successMessage.value = '注册成功！请登录'
    }
    setTimeout(() => {
      successMessage.value = ''
    }, 8000)
  }
  
  // 检查 OAuth 错误
  if (route.query.error === 'oauth_failed') {
    error.value = 'GitHub 登录失败，请重试'
    setTimeout(() => {
      error.value = ''
    }, 5000)
  }
  
  if (route.query.error === 'session_failed') {
    error.value = '登录会话创建失败，请重试'
    setTimeout(() => {
      error.value = ''
    }, 5000)
  }
})

const handleLogin = async () => {
  if (!email.value || !password.value) {
    error.value = '请填写邮箱和密码'
    return
  }
  
  loading.value = true
  error.value = ''
  successMessage.value = ''
  
  try {
    const { data, error: authError } = await supabase.auth.signInWithPassword({
      email: email.value,
      password: password.value
    })
    
    if (authError) throw authError
    
    if (data.user) {
      router.push('/')
    }
  } catch (err: any) {
    error.value = err.message || '登录失败，请检查邮箱和密码'
    console.error('Login error:', err)
  } finally {
    loading.value = false
  }
}

const handleGitHubLogin = async () => {
  loading.value = true
  error.value = ''
  successMessage.value = ''
  
  try {
    const { data, error: authError } = await supabase.auth.signInWithOAuth({
      provider: 'github',
      options: {
        redirectTo: `${window.location.origin}/`,
        queryParams: {
          access_type: 'offline',
          prompt: 'consent',
        }
      }
    })
    
    if (authError) throw authError
    
    // OAuth 登录会跳转到 GitHub，所以这里不需要处理成功情况
    // GitHub 授权后会重定向回应用，由 main.ts 中的 handleAuthCallback 处理
  } catch (err: any) {
    error.value = err.message || 'GitHub 登录失败，请检查是否已在 Supabase 中配置 GitHub OAuth'
    console.error('GitHub login error:', err)
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
  overflow: hidden;
  background-color: #0b0f19;
  color: white;
}

.background-effects {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
}

.gradient-blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.3;
}

.blob-1 {
  width: 384px;
  height: 384px;
  background: #9333ea;
  top: 25%;
  left: 25%;
}

.blob-2 {
  width: 384px;
  height: 384px;
  background: #4f46e5;
  bottom: 25%;
  right: 25%;
}

.login-card {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 448px;
  background: rgba(17, 24, 39, 0.6);
  backdrop-filter: blur(24px);
  border: 1px solid rgba(31, 41, 55, 0.8);
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-badge {
  width: 48px;
  height: 48px;
  margin: 0 auto 16px;
  border-radius: 8px;
  background: linear-gradient(to bottom right, #6366f1, #9333ea);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
}

.login-title {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 8px;
}

.login-subtitle {
  color: #9ca3af;
  font-size: 14px;
  margin: 0;
}

.login-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 16px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #9ca3af;
  margin-bottom: 4px;
}

.form-input {
  width: 100%;
  background: rgba(31, 41, 55, 0.5);
  border: 1px solid rgba(55, 65, 81, 0.7);
  border-radius: 8px;
  padding: 12px 16px;
  color: white;
  font-size: 14px;
  transition: all 0.3s ease;
}

.form-input::placeholder {
  color: #6b7280;
}

.form-input:focus {
  outline: none;
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.form-input.input-error {
  border-color: #ef4444;
}

.btn {
  width: 100%;
  padding: 12px;
  border-radius: 8px;
  font-weight: 500;
  font-size: 14px;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn-primary {
  background: #4f46e5;
  color: white;
  box-shadow: 0 10px 15px -3px rgba(79, 70, 229, 0.25);
}

.btn-primary:hover:not(:disabled) {
  background: #4338ca;
  transform: translateY(-1px);
  box-shadow: 0 20px 25px -5px rgba(79, 70, 229, 0.3);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-github {
  background: rgba(31, 41, 55, 0.8);
  color: white;
  border: 1px solid rgba(55, 65, 81, 0.7);
}

.btn-github:hover:not(:disabled) {
  background: rgba(31, 41, 55, 1);
  border-color: rgba(75, 85, 99, 1);
}

.btn-loading {
  display: flex;
  align-items: center;
  gap: 8px;
}

.spinner {
  width: 16px;
  height: 16px;
  animation: spin 1s linear infinite;
}

.spinner-circle {
  stroke-dasharray: 31.416;
  stroke-dashoffset: 31.416;
  animation: dash 1.5s ease-in-out infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes dash {
  0% { stroke-dashoffset: 31.416; }
  50% { stroke-dashoffset: 0; }
  100% { stroke-dashoffset: -31.416; }
}

.github-icon {
  width: 20px;
  height: 20px;
}

.divider {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid rgba(31, 41, 55, 0.8);
}

.alert {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 16px;
  font-size: 14px;
  animation: slideDown 0.3s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.alert-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.alert-success {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.alert-error {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.login-footer {
  margin-top: 24px;
  text-align: center;
  color: #9ca3af;
  font-size: 14px;
}

.link {
  color: #6366f1;
  text-decoration: none;
  font-weight: 500;
}

.link:hover {
  text-decoration: underline;
}
</style>

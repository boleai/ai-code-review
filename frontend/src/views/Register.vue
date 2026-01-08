<template>
  <div class="register-page">
    <!-- Left Side: Form -->
    <div class="register-form-section">
      <router-link to="/" class="back-link">
        <svg class="back-icon" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M9.707 16.707a1 1 0 01-1.414 0l-6-6a1 1 0 010-1.414l6-6a1 1 0 011.414 1.414L5.414 9H17a1 1 0 110 2H5.414l4.293 4.293a1 1 0 010 1.414z" clip-rule="evenodd"/>
        </svg>
        返回首页
      </router-link>

      <div class="form-header">
        <h1 class="form-title">创建新账号</h1>
        <p class="form-subtitle">开启您的 AI 智能代码审计之旅，14天免费试用。</p>
      </div>

      <div v-if="error" class="alert alert-error">
        <svg class="alert-icon" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd"/>
        </svg>
        <span>{{ error }}</span>
      </div>

      <form @submit.prevent="handleRegister" class="register-form">
        <div class="name-row">
          <div class="form-group">
            <label class="form-label">姓氏</label>
            <input
              v-model="lastName"
              type="text"
              placeholder="Wang"
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label class="form-label">名字</label>
            <input
              v-model="firstName"
              type="text"
              placeholder="Xiaoming"
              class="form-input"
            />
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">工作邮箱</label>
          <input
            v-model="email"
            type="email"
            required
            placeholder="name@company.com"
            class="form-input"
            :class="{ 'input-error': error && !email }"
          />
        </div>

        <div class="form-group">
          <label class="form-label">设置密码</label>
          <input
            v-model="password"
            type="password"
            required
            placeholder="••••••••"
            class="form-input"
            :class="{ 'input-error': error && password.length < 8 }"
            minlength="8"
          />
          <p class="password-hint">密码长度至少 8 位，包含字母和数字。</p>
        </div>

        <div class="form-group">
          <label class="form-label">确认密码</label>
          <input
            v-model="confirmPassword"
            type="password"
            required
            placeholder="••••••••"
            class="form-input"
            :class="{ 'input-error': error && password !== confirmPassword && confirmPassword.length > 0 }"
            minlength="8"
          />
        </div>

        <div class="checkbox-group">
          <input
            id="terms"
            v-model="agreeTerms"
            type="checkbox"
            required
            class="checkbox"
          />
          <label for="terms" class="checkbox-label">
            我已阅读并同意
            <a href="#" class="link">服务条款</a>
            和
            <a href="#" class="link">隐私政策</a>。
          </label>
        </div>

        <button type="submit" class="btn btn-primary" :disabled="loading || !agreeTerms">
          <span v-if="loading" class="btn-loading">
            <svg class="spinner" viewBox="0 0 24 24">
              <circle class="spinner-circle" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none"/>
            </svg>
            注册中...
          </span>
          <span v-else>注册账号</span>
        </button>
      </form>

      <div class="divider">
        <button @click="handleGitHubLogin" class="btn btn-github" :disabled="loading">
          <svg class="github-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
          </svg>
          使用 GitHub 注册
        </button>
      </div>

      <p class="form-footer">
        已有账号?
        <router-link to="/login" class="link">直接登录</router-link>
      </p>
    </div>

    <!-- Right Side: Branding -->
    <div class="register-branding">
      <div class="branding-background">
        <div class="branding-gradient"></div>
        <div class="branding-blob"></div>
        <div class="branding-overlay"></div>
      </div>
      
      <div class="branding-content">
        <div class="quote-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M14.017 21v-7.391c0-5.704 3.731-9.57 8.983-10.609l.996 2.151c-2.432.917-3.995 3.638-3.995 5.849h4v10h-9.984zm-14.017 0v-7.391c0-5.704 3.748-9.57 9-10.609l.996 2.151c-2.433.917-3.996 3.638-3.996 5.849h3.983v10h-9.983z"/>
          </svg>
        </div>
        <h2 class="quote-text">
          "CodeGuardian 帮助我们的团队在两周内减少了 40% 的技术债务，这简直是代码审查的神器。"
        </h2>
        <div class="quote-author">
          <div class="author-avatar">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
            </svg>
          </div>
          <div class="author-info">
            <p class="author-name">David Chen</p>
            <p class="author-title">CTO at TechFlow</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { supabase } from '../lib/supabase'

const router = useRouter()
const firstName = ref('')
const lastName = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const agreeTerms = ref(false)
const loading = ref(false)
const error = ref('')

const handleGitHubLogin = async () => {
  loading.value = true
  error.value = ''
  
  try {
    const { error: authError } = await supabase.auth.signInWithOAuth({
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

const handleRegister = async () => {
  // 验证输入
  if (!email.value || !password.value) {
    error.value = '请填写所有必填项'
    return
  }
  
  if (password.value.length < 8) {
    error.value = '密码长度至少8位'
    return
  }
  
  if (password.value !== confirmPassword.value) {
    error.value = '两次输入的密码不一致'
    return
  }
  
  if (!agreeTerms.value) {
    error.value = '请同意服务条款和隐私政策'
    return
  }
  
  loading.value = true
  error.value = ''
  
  try {
    const { data: authData, error: authError } = await supabase.auth.signUp({
      email: email.value,
      password: password.value,
      options: {
        data: {
          first_name: firstName.value,
          last_name: lastName.value,
          full_name: `${firstName.value} ${lastName.value}`.trim() || email.value.split('@')[0]
        }
      }
    })
    
    if (authError) throw authError
    
    if (authData.user) {
      // 检查是否需要邮箱验证
      if (authData.user.email_confirmed_at) {
        // 邮箱已验证，直接跳转到登录页
        router.push('/login?registered=true')
      } else {
        // 需要邮箱验证，显示提示信息
        router.push('/login?registered=true&verify=true')
      }
    }
  } catch (err: any) {
    error.value = err.message || '注册失败，请重试'
    console.error('Register error:', err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  background: #111827;
  color: white;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  overflow-x: hidden;
}

.register-form-section {
  width: 100%;
  flex: 0 0 50%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 32px 96px;
  background: #0b0f19;
  position: relative;
  z-index: 10;
}

.back-link {
  position: absolute;
  top: 32px;
  left: 32px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #9ca3af;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s ease;
}

.back-link:hover {
  color: white;
}

.back-icon {
  width: 20px;
  height: 20px;
}

.form-header {
  margin-bottom: 32px;
}

.form-title {
  font-size: 30px;
  font-weight: 700;
  margin-bottom: 8px;
}

.form-subtitle {
  color: #9ca3af;
  font-size: 16px;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.name-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #d1d5db;
  margin-bottom: 4px;
}

.form-input {
  width: 100%;
  background: #111827;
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
  box-shadow: 0 0 0 1px rgba(99, 102, 241, 0.5);
}

.form-input.input-error {
  border-color: #ef4444;
}

.password-hint {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

.checkbox-group {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.checkbox {
  width: 16px;
  height: 16px;
  margin-top: 2px;
  border: 1px solid #4b5563;
  border-radius: 4px;
  background: #1f2937;
  cursor: pointer;
  accent-color: #6366f1;
}

.checkbox-label {
  font-size: 14px;
  color: #9ca3af;
  line-height: 1.5;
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
  box-shadow: 0 10px 15px -3px rgba(79, 70, 229, 0.3);
}

.btn-primary:hover:not(:disabled) {
  background: #4338ca;
  transform: scale(1.02);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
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

.divider {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid rgba(31, 41, 55, 0.8);
}

.btn-github {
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
  background: rgba(31, 41, 55, 0.8);
  color: white;
  border: 1px solid rgba(55, 65, 81, 0.7);
}

.btn-github:hover:not(:disabled) {
  background: rgba(31, 41, 55, 1);
  border-color: rgba(75, 85, 99, 1);
}

.btn-github:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.github-icon {
  width: 20px;
  height: 20px;
}

.form-footer {
  margin-top: 32px;
  text-align: center;
  font-size: 14px;
  color: #6b7280;
}

.link {
  color: #818cf8;
  text-decoration: none;
  font-weight: 500;
}

.link:hover {
  text-decoration: underline;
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

.alert-error {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.register-branding {
  width: 50%;
  background: #111827;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.branding-background {
  position: absolute;
  inset: 0;
}

.branding-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom right, rgba(79, 70, 229, 0.4), #111827);
  z-index: 0;
}

.branding-blob {
  position: absolute;
  top: -80px;
  right: -80px;
  width: 384px;
  height: 384px;
  background: rgba(147, 51, 234, 0.3);
  border-radius: 50%;
  filter: blur(96px);
  z-index: 0;
}

.branding-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 50%;
  background: linear-gradient(to top, #111827, transparent);
  z-index: 10;
}

.branding-content {
  position: relative;
  z-index: 20;
  max-width: 512px;
  padding: 32px;
}

.quote-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: #1f2937;
  border: 1px solid rgba(55, 65, 81, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #818cf8;
  margin-bottom: 24px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.3);
}

.quote-icon svg {
  width: 24px;
  height: 24px;
}

.quote-text {
  font-size: 30px;
  font-weight: 700;
  line-height: 1.5;
  margin-bottom: 32px;
}

.quote-author {
  display: flex;
  align-items: center;
  gap: 16px;
}

.author-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  border: 2px solid rgba(99, 102, 241, 0.5);
  background: #1f2937;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #818cf8;
}

.author-avatar svg {
  width: 24px;
  height: 24px;
}

.author-name {
  font-weight: 700;
  color: white;
  margin-bottom: 4px;
}

.author-title {
  font-size: 14px;
  color: #9ca3af;
}

@media (max-width: 1024px) {
  .register-page {
    flex-direction: column;
  }
  
  .register-form-section {
    flex: 1;
    padding: 32px 24px;
  }
  
  .register-branding {
    display: none;
  }
  
  .name-row {
    grid-template-columns: 1fr;
  }
}
</style>

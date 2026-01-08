<template>
  <div class="app">
    <!-- Header only for review page - 与首页导航栏保持一致 -->
    <nav v-if="showHeader" class="navbar">
      <div class="navbar-container">
        <router-link to="/" class="navbar-brand">
          <div class="brand-logo">AI</div>
          <span class="brand-text">CodeGuardian</span>
        </router-link>
        
        <div class="navbar-actions">
          <template v-if="user">
            <span class="user-info-nav">{{ user.email }}</span>
            <button @click="handleLogout" class="btn btn-secondary-small">退出</button>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-link">登录</router-link>
            <router-link to="/register" class="btn btn-primary-small">注册</router-link>
          </template>
        </div>
      </div>
    </nav>
    
    <main>
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { supabase, getCurrentUser } from './lib/supabase'
import type { User } from '@supabase/supabase-js'

const router = useRouter()
const route = useRoute()
const user = ref<User | null>(null)

// 只在review页面显示header（Dashboard 有自己的布局，不显示这个 header）
const showHeader = computed(() => {
  return route.path === '/review'
})

onMounted(async () => {
  // 检查当前用户
  user.value = await getCurrentUser()
  
  // 监听认证状态变化（包括 OAuth 回调）
  supabase.auth.onAuthStateChange(async (event, session) => {
    user.value = session?.user ?? null
    
    // 处理 OAuth 登录成功后的跳转
    if (event === 'SIGNED_IN' && session) {
      // 如果当前在登录页，跳转到首页
      if (route.path === '/login') {
        router.push('/')
      }
    }
    
    // 处理退出登录
    if (event === 'SIGNED_OUT') {
      user.value = null
    }
  })
  
  // 处理 URL hash 中的 OAuth 回调 token
  if (window.location.hash.includes('access_token')) {
    // 等待 Supabase 处理 token
    const { data: { session } } = await supabase.auth.getSession()
    if (session) {
      // 清除 URL hash
      window.history.replaceState(null, '', window.location.pathname)
    }
  }
})

const handleLogout = async () => {
  await supabase.auth.signOut()
  user.value = null
  router.push('/login')
}
</script>

<style scoped>
/* 导航栏样式 - 与首页保持一致 */
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 50;
  border-bottom: 1px solid rgba(31, 41, 55, 0.8);
  background: rgba(11, 15, 25, 0.8);
  backdrop-filter: blur(12px);
}

.navbar-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 16px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  color: white;
}

.brand-logo {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(to bottom right, #6366f1, #9333ea);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 16px;
  color: white;
}

.brand-text {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.navbar-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.nav-link {
  color: #d1d5db;
  font-weight: 500;
  font-size: 14px;
  padding: 8px 16px;
  text-decoration: none;
  transition: color 0.3s ease;
}

.nav-link:hover {
  color: white;
}

.user-info-nav {
  color: #d1d5db;
  font-weight: 500;
  font-size: 14px;
  padding: 8px 16px;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 8px 20px;
  border-radius: 8px;
  font-weight: 500;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.3s ease;
  border: none;
  cursor: pointer;
}

.btn-primary-small {
  background: #4f46e5;
  color: white;
  box-shadow: 0 0 15px rgba(79, 70, 229, 0.4);
}

.btn-primary-small:hover {
  background: #4338ca;
}

.btn-secondary-small {
  background: rgba(31, 41, 55, 0.8);
  color: white;
  border: 1px solid rgba(55, 65, 81, 0.7);
}

.btn-secondary-small:hover {
  background: rgba(31, 41, 55, 1);
  border-color: rgba(75, 85, 99, 1);
}

@media (max-width: 768px) {
  .navbar-container {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .navbar-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .user-info-nav {
    display: none;
  }
}
</style>

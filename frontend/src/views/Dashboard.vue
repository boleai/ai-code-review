<template>
  <div class="dashboard-page">
    <!-- 左侧菜单栏 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="sidebar-logo">
          <div class="logo-icon">AI</div>
          <span class="logo-text">CodeGuardian</span>
        </div>
      </div>
      
      <nav class="sidebar-nav">
        <!-- 代码评审 -->
        <div 
          :class="['nav-item', { active: activeMenu === 'review' }]"
          @click="activeMenu = 'review'"
        >
          <svg class="nav-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M9 2a1 1 0 000 2h2a1 1 0 100-2H9z M4 5a2 2 0 012-2 3 3 0 003 3h2a3 3 0 003-3 2 2 0 012 2v11a2 2 0 01-2 2H6a2 2 0 01-2-2V5zm9.707 5.707a1 1 0 00-1.414-1.414L9 12.586l-1.293-1.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z"/>
          </svg>
          <span class="nav-label">代码评审</span>
        </div>
        
        <!-- 项目概览 -->
        <div 
          :class="['nav-item', { active: activeMenu === 'overview' }]"
          @click="activeMenu = 'overview'"
        >
          <svg class="nav-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z"/>
          </svg>
          <span class="nav-label">项目概览</span>
        </div>
        
        <!-- 质量报告 -->
        <div 
          :class="['nav-item', { active: activeMenu === 'quality' }]"
          @click="activeMenu = 'quality'"
        >
          <svg class="nav-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
          </svg>
          <span class="nav-label">质量报告</span>
        </div>
        
        <!-- 历史记录 -->
        <div 
          :class="['nav-item', { active: activeMenu === 'history' }]"
          @click="activeMenu = 'history'"
        >
          <svg class="nav-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z"/>
          </svg>
          <span class="nav-label">历史记录</span>
        </div>
        
        <!-- 团队协作 -->
        <div 
          :class="['nav-item', { active: activeMenu === 'team' }]"
          @click="activeMenu = 'team'"
        >
          <svg class="nav-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/>
          </svg>
          <span class="nav-label">团队协作</span>
        </div>
        
        <!-- 系统设置 -->
        <div 
          :class="['nav-item', { active: activeMenu === 'settings' }]"
          @click="activeMenu = 'settings'"
        >
          <svg class="nav-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 15.5A3.5 3.5 0 0 1 8.5 12A3.5 3.5 0 0 1 12 8.5a3.5 3.5 0 0 1 3.5 3.5a3.5 3.5 0 0 1-3.5 3.5m7.43-2.53c.04-.32.07-.64.07-.97c0-.33-.03-.66-.07-1l2.11-1.63c.19-.15.24-.42.12-.64l-2-3.46c-.12-.22-.39-.31-.61-.22l-2.49 1c-.52-.4-1.06-.73-1.69-.98l-.37-2.65A.506.506 0 0 0 14 2h-4c-.25 0-.46.18-.5.42l-.37 2.65c-.63.25-1.17.59-1.69.98l-2.49-1c-.22-.09-.49 0-.61.22l-2 3.46c-.13.22-.07.49.12.64L4.57 11c-.04.34-.07.67-.07 1c0 .33.03.65.07.97l-2.11 1.66c-.19.15-.25.42-.12.64l2 3.46c.12.22.39.3.61.22l2.49-1.01c.52.4 1.06.74 1.69.99l.37 2.65c.04.24.25.42.5.42h4c.25 0 .46-.18.5-.42l.37-2.65c.63-.26 1.17-.59 1.69-.99l2.49 1.01c.22.08.49 0 .61-.22l2-3.46c.12-.22.07-.49-.12-.64l-2.11-1.66Z"/>
          </svg>
          <span class="nav-label">系统设置</span>
        </div>
      </nav>
      
      <div class="sidebar-footer">
        <!-- 退出登录 -->
        <div 
          class="nav-item logout-item"
          @click="handleLogout"
        >
          <svg class="nav-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.59L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z"/>
          </svg>
          <span class="nav-label">退出登录</span>
        </div>
      </div>
    </aside>

    <!-- 右侧内容区 -->
    <main class="main-content">
      <!-- 顶部工具栏 - 只在其他页面显示（排除代码评审、项目概览、质量报告、历史记录、团队协作） -->
      <header v-if="activeMenu !== 'review' && activeMenu !== 'overview' && activeMenu !== 'quality' && activeMenu !== 'history' && activeMenu !== 'team'" class="content-header">
        <div class="header-left">
          <div class="file-info">
            <span class="file-path">项目 / payment_processor.py</span>
            <span class="file-lang">Python 3.10</span>
          </div>
        </div>
        <div class="header-right">
          <button class="btn-review" @click="handleReview">
            <svg class="btn-icon" viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
            开始 AI 评审
          </button>
          <div class="user-avatar">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
            </svg>
          </div>
        </div>
      </header>

      <!-- 内容区域 -->
      <div class="content-body">
        <!-- 代码评审页面 -->
        <div v-if="activeMenu === 'review'" class="review-container">
          <Home />
        </div>
        
        <!-- 项目概览页面 -->
        <div v-else-if="activeMenu === 'overview'" class="overview-container">
          <Overview />
        </div>
        
        <!-- 质量报告页面 -->
        <div v-else-if="activeMenu === 'quality'" class="quality-container">
          <QualityReport />
        </div>
        
        <!-- 历史记录页面 -->
        <div v-else-if="activeMenu === 'history'" class="history-container">
          <History />
        </div>
        
        <!-- 团队协作页面 -->
        <div v-else-if="activeMenu === 'team'" class="team-container">
          <Team />
        </div>
        
        <!-- 其他菜单项占位 -->
        <div v-else class="placeholder-content">
          <div class="placeholder-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
          </div>
          <h3>{{ getMenuLabel(activeMenu) }}</h3>
          <p>功能开发中，敬请期待...</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Home from './Home.vue'
import Overview from './Overview.vue'
import QualityReport from './QualityReport.vue'
import History from './History.vue'
import Team from './Team.vue'
import { useRoute, useRouter } from 'vue-router'
import { supabase } from '../lib/supabase'

const route = useRoute()
const router = useRouter()
const activeMenu = ref('review')

onMounted(() => {
  // 从 URL 参数中读取菜单项
  const menu = route.query.menu as string
  if (menu && ['review', 'overview', 'quality', 'history', 'team', 'settings'].includes(menu)) {
    activeMenu.value = menu
  }
})

const getMenuLabel = (id: string): string => {
  const labels: Record<string, string> = {
    review: '代码评审',
    overview: '项目概览',
    quality: '质量报告',
    history: '历史记录',
    team: '团队协作',
    settings: '系统设置'
  }
  return labels[id] || '未知'
}

const handleReview = () => {
  // 触发代码评审功能
  activeMenu.value = 'review'
}

const handleLogout = async () => {
  try {
    await supabase.auth.signOut()
    router.push('/')
  } catch (error) {
    console.error('退出登录失败:', error)
  }
}
</script>

<style scoped>
.dashboard-page {
  display: flex;
  height: 100vh; /* 固定高度，防止页面拉长 */
  overflow: hidden; /* 防止整个页面滚动 */
  background: #0b0f19;
  color: white;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

/* 左侧菜单栏 */
.sidebar {
  width: 240px;
  background: #111827;
  border-right: 1px solid rgba(31, 41, 55, 0.8);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-header {
  padding: 20px 16px;
  border-bottom: 1px solid rgba(31, 41, 55, 0.8);
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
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

.logo-text {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 0;
  overflow-y: auto;
  min-height: 0; /* 允许 flex 子元素缩小 */
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  margin: 4px 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #9ca3af;
}

.nav-item:hover {
  background: rgba(31, 41, 55, 0.6);
  color: #d1d5db;
}

.nav-item.active {
  background: rgba(99, 102, 241, 0.15);
  color: #818cf8;
  border-left: 3px solid #6366f1;
}

.nav-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.nav-label {
  font-size: 14px;
  font-weight: 500;
}

.sidebar-footer {
  padding: 16px 0;
  margin-top: auto; /* 推到底部，但保持一定间距 */
  margin-bottom: 16px; /* 距离底部保持间距 */
  border-top: 1px solid rgba(31, 41, 55, 0.8);
  flex-shrink: 0; /* 防止被压缩 */
}

.logout-item {
  color: #f87171;
}

.logout-item:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #fca5a5;
}

/* 右侧内容区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.content-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: rgba(17, 24, 39, 0.8);
  border-bottom: 1px solid rgba(31, 41, 55, 0.8);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.file-path {
  color: #d1d5db;
}

.file-lang {
  color: #9ca3af;
  padding: 4px 8px;
  background: rgba(31, 41, 55, 0.6);
  border-radius: 4px;
  font-size: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.btn-review {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #6366f1 0%, #9333ea 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
}

.btn-review:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(99, 102, 241, 0.5);
}

.btn-icon {
  width: 18px;
  height: 18px;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(31, 41, 55, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.user-avatar:hover {
  background: rgba(31, 41, 55, 1);
}

.user-avatar svg {
  width: 20px;
  height: 20px;
  color: #9ca3af;
}

.content-body {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  background: #0b0f19;
  min-height: 0; /* 允许 flex 子元素缩小 */
}

.review-container {
  height: 100%;
}

.overview-container {
  height: 100%;
  overflow-y: auto;
}

.quality-container {
  height: 100%;
  overflow: hidden;
}

.history-container,
.team-container {
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
}

.placeholder-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 400px;
  color: #9ca3af;
}

.placeholder-icon {
  width: 80px;
  height: 80px;
  margin-bottom: 24px;
  opacity: 0.5;
}

.placeholder-icon svg {
  width: 100%;
  height: 100%;
}

.placeholder-content h3 {
  font-size: 20px;
  font-weight: 600;
  color: #d1d5db;
  margin-bottom: 8px;
}

.placeholder-content p {
  font-size: 14px;
  color: #6b7280;
}

/* 滚动条样式 */
.sidebar-nav::-webkit-scrollbar,
.content-body::-webkit-scrollbar {
  width: 6px;
}

.sidebar-nav::-webkit-scrollbar-track,
.content-body::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar-nav::-webkit-scrollbar-thumb,
.content-body::-webkit-scrollbar-thumb {
  background: rgba(55, 65, 81, 0.6);
  border-radius: 3px;
}

.sidebar-nav::-webkit-scrollbar-thumb:hover,
.content-body::-webkit-scrollbar-thumb:hover {
  background: rgba(75, 85, 99, 0.8);
}
</style>

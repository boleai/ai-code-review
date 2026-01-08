<template>
  <div class="index-page">
    <!-- 导航栏 -->
    <nav class="navbar">
      <div class="navbar-container">
        <router-link to="/" class="navbar-brand">
          <div class="brand-logo">AI</div>
          <span class="brand-text">CodeGuardian</span>
        </router-link>
       
        <div class="navbar-menu">
          <a href="#features" class="nav-menu-item active">首页</a>
          <a href="#features" class="nav-menu-item">功能</a>
          <a href="#integrations" class="nav-menu-item">集成</a>
          <a href="#pricing" class="nav-menu-item">价格</a>
        </div>

        <div class="navbar-actions">
          <router-link v-if="!user" to="/login" class="nav-link">登录</router-link>
          <router-link v-if="!user" to="/register" class="btn btn-primary-small">免费试用</router-link>
          <template v-else>
            <span class="user-info">{{ user.email }}</span>
            <button @click="handleLogout" class="btn btn-secondary-small">退出</button>
          </template>
        </div>
      </div>
    </nav>

    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-background">
        <div class="hero-blob blob-1"></div>
        <div class="hero-blob blob-2"></div>
      </div>
      
      <div class="hero-container">
        <div class="hero-badge">
          <span class="badge-dot"></span>
          全新 GPT-4 引擎已上线
        </div>
        <h1 class="hero-title">
          让 AI 成为您的 <br>
          <span class="hero-title-gradient">顶级代码审查专家</span>
        </h1>
        <p class="hero-description">
          自动检测 Bug、优化算法复杂度、修复安全漏洞。无缝集成 GitHub 与 GitLab，提升团队 50% 开发效率。
        </p>
        <div class="hero-actions">
          <router-link v-if="!user" to="/register" class="btn btn-primary-large">
            立即开始
            <svg class="btn-icon" viewBox="0 0 14 10" fill="none">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 5h12m0 0L9 1m4 4L9 9"/>
            </svg>
          </router-link>
          <router-link v-else to="/dashboard" class="btn btn-primary-large">
            开始审查代码
            <svg class="btn-icon" viewBox="0 0 14 10" fill="none">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 5h12m0 0L9 1m4 4L9 9"/>
            </svg>
          </router-link>
          <a href="#features" class="btn btn-secondary-large">
            <svg class="play-icon" viewBox="0 0 24 24" fill="currentColor">
              <path d="M8 5v14l11-7z"/>
            </svg>
            了解更多
          </a>
        </div>
        
        <!-- IDE 演示窗口 -->
        <div class="ide-demo">
          <div class="ide-window">
            <div class="ide-header">
              <div class="ide-dots">
                <span class="dot dot-red"></span>
                <span class="dot dot-yellow"></span>
                <span class="dot dot-green"></span>
              </div>
              <div class="ide-title">Main.java — AI Review</div>
            </div>
            <div class="ide-content">
              <div class="code-line">
                <span class="code-keyword">public</span> <span class="code-type">List&lt;Integer&gt;</span> <span class="code-function">processData</span><span class="code-bracket">(</span><span class="code-type">List&lt;Integer&gt;</span> <span class="code-variable">data</span><span class="code-bracket">)</span> <span class="code-bracket">{</span>
              </div>
              <div class="code-line code-strikethrough code-indent">
                <span class="code-comment">// List&lt;Integer&gt; res = new ArrayList&lt;&gt;();</span>
              </div>
              <div class="code-line code-strikethrough code-indent">
                <span class="code-comment">// for (Integer i : data) res.add(i * 2);</span>
              </div>
              <div class="code-line code-suggestion code-indent">
                <span class="code-keyword">return</span> <span class="code-variable">data</span><span class="code-operator">.</span><span class="code-function">stream</span><span class="code-bracket">()</span><span class="code-operator">.</span><span class="code-function">map</span><span class="code-bracket">(</span><span class="code-variable">i</span> <span class="code-operator">-&gt;</span> <span class="code-variable">i</span> <span class="code-operator">*</span> <span class="code-number">2</span><span class="code-bracket">)</span><span class="code-operator">.</span><span class="code-function">toList</span><span class="code-bracket">()</span><span class="code-comment">; // Stream API (Cleaner)</span>
              </div>
              <div class="code-line">
                <span class="code-bracket">}</span>
              </div>
              
              <!-- AI Popup -->
              <div class="ai-popup">
                <div class="popup-header">
                  <svg class="popup-icon" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
                  </svg>
                  <span class="popup-title">现代化建议</span>
                </div>
                <p class="popup-text">检测到传统循环。建议使用 Java Stream API，提升代码可读性并支持并行处理。</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Features Grid -->
    <section id="features" class="features-section">
      <div class="features-container">
        <div class="features-header">
          <h2 class="features-title">全方位代码守护</h2>
          <p class="features-subtitle">不仅是简单的语法检查，更是深度的逻辑分析</p>
        </div>
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon feature-icon-blue">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
              </svg>
            </div>
            <h3 class="feature-title">安全漏洞扫描</h3>
            <p class="feature-description">自动识别 SQL 注入、XSS 攻击等常见 Web 安全隐患，并在合并前拦截。</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon feature-icon-purple">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M13 3L4 14h7v8l9-11h-7V3z"/>
              </svg>
            </div>
            <h3 class="feature-title">性能瓶颈分析</h3>
            <p class="feature-description">定位 N+1 查询、内存泄漏风险及高复杂度算法，保持应用如丝般顺滑。</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon feature-icon-indigo">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M7 7h10v2H7V7zm0 4h10v2H7v-2zm0 4h7v2H7v-2z"/>
              </svg>
            </div>
            <h3 class="feature-title">自动 CI/CD 集成</h3>
            <p class="feature-description">无缝接入 GitHub Actions 与 GitLab CI，代码提交即刻触发 AI 评审。</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Footer -->
    <footer class="footer">
      <div class="footer-container">
        <p>&copy; 2025 AI Code Guardian. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { supabase, getCurrentUser } from '../lib/supabase'
import type { User } from '@supabase/supabase-js'

const router = useRouter()
const user = ref<User | null>(null)

onMounted(async () => {
  user.value = await getCurrentUser()
  
  supabase.auth.onAuthStateChange((_event, session) => {
    user.value = session?.user ?? null
  })
})

const handleLogout = async () => {
  await supabase.auth.signOut()
  user.value = null
  router.push('/login')
}
</script>

<style scoped>
.index-page {
  min-height: 100vh;
  background: #0b0f19;
  color: white;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  overflow-x: hidden;
}

/* Navbar */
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
}

.user-info {
  color: #d1d5db;
  font-size: 14px;
  margin-right: 8px;
}

.navbar-menu {
  display: none;
}

.nav-menu-item {
  color: #9ca3af;
  padding: 8px 12px;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s ease;
}

.nav-menu-item:hover,
.nav-menu-item.active {
  color: white;
}

/* Hero Section */
.hero-section {
  position: relative;
  padding-top: 128px;
  padding-bottom: 80px;
  overflow: hidden;
}

.hero-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
}

.hero-blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
}

.blob-1 {
  width: 800px;
  height: 500px;
  background: rgba(79, 70, 229, 0.2);
  top: 0;
  left: 50%;
  transform: translateX(-50%);
}

.blob-2 {
  width: 600px;
  height: 400px;
  background: rgba(147, 51, 234, 0.1);
  bottom: 0;
  right: 0;
}

.hero-container {
  position: relative;
  z-index: 10;
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 16px;
  text-align: center;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  border-radius: 9999px;
  background: rgba(79, 70, 229, 0.3);
  border: 1px solid rgba(99, 102, 241, 0.3);
  color: #c7d2fe;
  font-size: 12px;
  font-weight: 500;
  margin-bottom: 24px;
}

.badge-dot {
  position: relative;
  width: 8px;
  height: 8px;
}

.badge-dot::before {
  content: '';
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: #818cf8;
  animation: ping 2s cubic-bezier(0, 0, 0.2, 1) infinite;
}

.badge-dot::after {
  content: '';
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: #6366f1;
}

@keyframes ping {
  75%, 100% {
    transform: scale(2);
    opacity: 0;
  }
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  line-height: 1.1;
  margin-bottom: 24px;
  letter-spacing: -0.02em;
}

.hero-title-gradient {
  background: linear-gradient(to right, #818cf8, #a78bfa);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-description {
  font-size: 18px;
  color: #9ca3af;
  margin-bottom: 32px;
  max-width: 768px;
  margin-left: auto;
  margin-right: auto;
  line-height: 1.6;
}

.hero-actions {
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: center;
  justify-content: center;
  margin-bottom: 64px;
}

.btn-primary-large {
  background: #4f46e5;
  color: white;
  padding: 12px 24px;
  font-size: 16px;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.3);
}

.btn-primary-large:hover {
  background: #4338ca;
  transform: scale(1.05);
}

.btn-secondary-large {
  color: #d1d5db;
  border: 1px solid rgba(55, 65, 81, 0.7);
  padding: 12px 24px;
  font-size: 16px;
  border-radius: 8px;
}

.btn-secondary-large:hover {
  color: white;
  background: rgba(31, 41, 55, 0.8);
}

.btn-icon {
  width: 14px;
  height: 14px;
}

.play-icon {
  width: 20px;
  height: 20px;
}

/* IDE Demo */
.ide-demo {
  margin-top: 64px;
  position: relative;
  max-width: 1024px;
  margin-left: auto;
  margin-right: auto;
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-20px);
  }
}

.ide-window {
  border-radius: 12px;
  background: #0d1117;
  border: 1px solid rgba(55, 65, 81, 0.7);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  overflow: hidden;
}

.ide-header {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  border-bottom: 1px solid rgba(31, 41, 55, 0.8);
  background: #111827;
}

.ide-dots {
  display: flex;
  gap: 8px;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.dot-red {
  background: #ef4444;
}

.dot-yellow {
  background: #f59e0b;
}

.dot-green {
  background: #10b981;
}

.ide-title {
  margin: 0 auto;
  font-size: 12px;
  color: #6b7280;
  font-family: 'JetBrains Mono', monospace;
}

.ide-content {
  padding: 20px 24px 10px 5px; /* 减少左边距，让代码更靠左 */
  font-family: 'JetBrains Mono', monospace;
  font-size: 14px;
  line-height: 1.7;
  position: relative;
}

.code-line {
  margin-bottom: 3px; /* 稍微减少行间距，使代码更紧凑 */
  white-space: pre;
  word-spacing: normal;
  line-height: 1.6; /* 稍微减少行高 */
  margin-left: 0; /* 确保第一行代码没有额外的左边距 */
}

.code-line span {
  display: inline;
}

.code-indent {
  padding-left: 20px; /* Java 标准缩进：4个空格或一个 tab */
}

.code-strikethrough {
  opacity: 0.5;
  text-decoration: line-through;
  text-decoration-color: #ef4444;
  text-decoration-thickness: 2px;
}

.code-suggestion {
  background: rgba(16, 185, 129, 0.18); /* 增加透明度，使绿色背景更明显 */
  display: block;
  padding-left: 20px;
  padding-right: 16px;
  padding-top: 2px;
  padding-bottom: 2px;
  margin-left: 0;
  margin-right: 0;
  margin-top: 2px;
  margin-bottom: 2px;
  border-left: 3px solid #10b981; /* 增加边框宽度 */
  box-sizing: border-box;
  position: relative;
  border-radius: 2px; /* 添加轻微圆角 */
}

.code-keyword { 
  color: #c792ea; 
}
.code-type { 
  color: #82aaff; 
}
.code-function { 
  color: #7fdbca; 
}
.code-variable { 
  color: #eeffff; 
}
.code-bracket { 
  color: #eeffff; 
}
.code-operator { 
  color: #89ddff; 
}
.code-number { 
  color: #f78c6c; 
}
.code-comment { 
  color: #546e7a; 
  font-style: italic; 
}

.ai-popup {
  position: absolute;
  right: 16px;
  bottom: 24px; /* 改为底部对齐，更符合图片效果 */
  background: rgba(15, 23, 42, 0.98); /* 更深的背景色，增强对比度 */
  backdrop-filter: blur(16px);
  border: 1.5px solid rgba(99, 102, 241, 0.5); /* 增强边框 */
  padding: 14px 16px;
  border-radius: 8px;
  box-shadow: 0 12px 30px -8px rgba(0, 0, 0, 0.6), 0 0 0 1px rgba(99, 102, 241, 0.1);
  max-width: 280px;
  z-index: 10;
  animation: slideInRight 0.5s ease-out;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.popup-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.popup-icon {
  width: 18px;
  height: 18px;
  color: #818cf8;
  flex-shrink: 0;
}

.popup-title {
  font-size: 12px;
  font-weight: 700;
  color: white;
}

.popup-text {
  font-size: 12px;
  color: #9ca3af;
  line-height: 1.5;
}

/* Features Section */
.features-section {
  padding: 80px 0;
  background: #111827;
  border-top: 1px solid rgba(31, 41, 55, 0.8);
}

.features-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 16px;
}

.features-header {
  text-align: center;
  margin-bottom: 64px;
}

.features-title {
  font-size: 30px;
  font-weight: 700;
  color: white;
  margin-bottom: 16px;
}

.features-subtitle {
  color: #9ca3af;
  font-size: 16px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 32px;
}

.feature-card {
  padding: 24px;
  background: rgba(31, 41, 55, 0.5);
  border-radius: 12px;
  border: 1px solid rgba(55, 65, 81, 0.7);
  transition: all 0.3s ease;
}

.feature-card:hover {
  border-color: rgba(99, 102, 241, 0.5);
  transform: translateY(-4px);
}

.feature-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  font-size: 24px;
}

.feature-icon svg {
  width: 24px;
  height: 24px;
}

.feature-icon-blue {
  background: rgba(79, 70, 229, 0.5);
  color: #818cf8;
}

.feature-icon-purple {
  background: rgba(147, 51, 234, 0.5);
  color: #a78bfa;
}

.feature-icon-indigo {
  background: rgba(99, 102, 241, 0.5);
  color: #818cf8;
}

.feature-title {
  font-size: 20px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
}

.feature-description {
  font-size: 14px;
  color: #9ca3af;
  line-height: 1.6;
}

/* Footer */
.footer {
  background: #0b0f19;
  padding: 32px 0;
  border-top: 1px solid rgba(31, 41, 55, 0.8);
}

.footer-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 16px;
  text-align: center;
  color: #6b7280;
  font-size: 14px;
}

@media (min-width: 768px) {
  .hero-title {
    font-size: 60px;
  }
  
  .hero-actions {
    flex-direction: row;
  }
  
  .navbar-menu {
    display: flex;
    gap: 32px;
  }
}

@media (min-width: 1024px) {
  .hero-title {
    font-size: 72px;
  }
}
</style>

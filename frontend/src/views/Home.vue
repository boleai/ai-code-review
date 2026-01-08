<template>
  <div class="home review-page">
    <div class="main-layout">
      <!-- 左侧：代码输入区（Tab 切换） -->
      <div class="input-section">
        <div class="card">
          <!-- AI Provider 选择 -->
          <div class="form-group">
            <label class="form-label">
              <svg class="label-icon" viewBox="0 0 20 20" fill="currentColor">
                <path d="M9 2a1 1 0 000 2h2a1 1 0 100-2H9z"/>
                <path fill-rule="evenodd" d="M4 5a2 2 0 012-2 3 3 0 003 3h2a3 3 0 003-3 2 2 0 012 2v11a2 2 0 01-2 2H6a2 2 0 01-2-2V5zm9.707 5.707a1 1 0 00-1.414-1.414L9 12.586l-1.293-1.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd"/>
              </svg>
              选择 AI 模型
            </label>
            <div class="provider-selector">
              <div 
                v-for="option in providerOptions" 
                :key="option.value"
                :class="['provider-option', { active: selectedProvider === option.value }]"
                @click="selectedProvider = option.value"
              >
                <div class="provider-radio">
                  <input 
                    type="radio" 
                    :value="option.value" 
                    v-model="selectedProvider"
                    :id="'provider-' + option.value"
                  />
                  <label :for="'provider-' + option.value">{{ option.label }}</label>
                </div>
                <p class="provider-description">{{ option.description }}</p>
              </div>
            </div>
          </div>

          <!-- Tab 切换 -->
          <div class="code-tabs">
            <div class="tab-header">
              <button
                :class="['tab-button', { active: activeTab === 'input' }]"
                @click="activeTab = 'input'"
              >
                <svg class="tab-icon" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M4 4a2 2 0 012-2h4.586A2 2 0 0112 2.586L15.414 6A2 2 0 0116 7.414V16a2 2 0 01-2 2H6a2 2 0 01-2-2V4z" clip-rule="evenodd"/>
                </svg>
                代码内容
              </button>
              <button
                :class="['tab-button', { active: activeTab === 'optimized', 'has-content': result && result.optimizedCode }]"
                @click="activeTab = 'optimized'"
              >
                <svg class="tab-icon" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M11.49 3.17c-.38-1.56-2.6-1.56-2.98 0a1.532 1.532 0 01-2.286.948c-1.372-.836-2.942.734-2.106 2.106.54.886.061 2.042-.947 2.287-1.561.379-1.561 2.6 0 2.978a1.532 1.532 0 01.947 2.287c-.836 1.372.734 2.942 2.106 2.106a1.532 1.532 0 012.287.947c.379 1.561 2.6 1.561 2.978 0a1.533 1.533 0 012.287-.947c1.372.836 2.942-.734 2.106-2.106a1.533 1.533 0 01.947-2.287c1.561-.379 1.561-2.6 0-2.978a1.532 1.532 0 01-.947-2.287c.836-1.372-.734-2.942-2.106-2.106a1.532 1.532 0 01-2.287-.947zM10 13a3 3 0 100-6 3 3 0 000 6z" clip-rule="evenodd"/>
                </svg>
                优化后的代码
                <span v-if="!result || !result.optimizedCode" class="tab-badge">待生成</span>
              </button>
            </div>

            <div class="tab-content">
              <!-- 代码输入 Tab -->
              <div v-if="activeTab === 'input'" class="tab-panel">
                <div class="card-header-row">
                  <h2 class="card-title">
                    <svg class="title-icon" viewBox="0 0 20 20" fill="currentColor">
                      <path fill-rule="evenodd" d="M12.316 3.051a1 1 0 01.633 1.265l-4 12a1 1 0 11-1.898-.632l4-12a1 1 0 011.265-.633zM5.707 6.293a1 1 0 010 1.414L3.414 10l2.293 2.293a1 1 0 11-1.414 1.414l-3-3a1 1 0 010-1.414l3-3a1 1 0 011.414 0zm8.586 0a1 1 0 011.414 0l3 3a1 1 0 010 1.414l-3 3a1 1 0 11-1.414-1.414L16.586 10l-2.293-2.293a1 1 0 010-1.414z" clip-rule="evenodd"/>
                    </svg>
                    输入代码
                  </h2>

                  <button
                      @click="submitReview"
                      class="btn btn-primary btn-lg submit-review-btn"
                      :disabled="loading || !code.trim()"
                      type="button"
                  >
                    <svg v-if="!loading" class="btn-icon" viewBox="0 0 20 20" fill="currentColor">
                      <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-8.707l-3-3a1 1 0 00-1.414 0l-3 3a1 1 0 001.414 1.414L9 9.414V13a1 1 0 102 0V9.414l1.293 1.293a1 1 0 001.414-1.414z" clip-rule="evenodd"/>
                    </svg>
                    <svg v-else class="btn-icon spinner-icon" viewBox="0 0 24 24" fill="none">
                      <circle class="spinner-circle" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                    </svg>
                    <span>{{ loading ? 'AI 审查中...' : '开始审查' }}</span>
                  </button>
                </div>
                
                <div class="form-group">
                  <textarea
                    v-model="code"
                    class="code-editor"
                    placeholder="在此粘贴你的代码...&#10;&#10;支持 Java、Python、JavaScript 等多种编程语言"
                    spellcheck="false"
                  ></textarea>
                </div>
              </div>

              <!-- 优化后的代码 Tab -->
              <div v-if="activeTab === 'optimized'" class="tab-panel">
                <div v-if="!result" class="empty-state no-issues">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4"/>
                  </svg>
                  <p>审查完成后，将在此展示优化后的完整代码</p>
                </div>
                <div v-else-if="result && !result.optimizedCode" class="empty-state no-issues">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                  </svg>
                  <p>当前没有可用的优化代码</p>
                </div>
                <pre v-else class="optimized-code">{{ result.optimizedCode }}</pre>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧：审查结果区 -->
      <div class="result-section">
        <div class="card">
          <h2 class="card-title">
            <svg class="title-icon" viewBox="0 0 20 20" fill="currentColor">
              <path d="M2 11a1 1 0 011-1h2a1 1 0 011 1v5a1 1 0 01-1 1H3a1 1 0 01-1-1v-5zM8 7a1 1 0 011-1h2a1 1 0 011 1v9a1 1 0 01-1 1H9a1 1 0 01-1-1V7zM14 4a1 1 0 011-1h2a1 1 0 011 1v12a1 1 0 01-1 1h-2a1 1 0 01-1-1V4z"/>
            </svg>
            审查结果
          </h2>
          
          <!-- Error Message -->
          <div v-if="error" class="error-message">
            <svg viewBox="0 0 20 20" fill="currentColor">
              <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd"/>
            </svg>
            <span>{{ error }}</span>
          </div>
          
          <!-- Loading State -->
          <div v-else-if="loading" class="loading">
            <div class="spinner"></div>
            <p>AI 正在分析你的代码</p>
            <p class="loading-hint">本地模型可能需要 10-30 秒，请耐心等待</p>
          </div>
          
          <!-- Empty State -->
          <div v-else-if="!result" class="empty-state">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
            </svg>
            <h3>等待审查</h3>
            <p>在左侧输入代码，点击"开始审查"按钮</p>
          </div>
          
          <!-- Result -->
          <div v-else class="result-content">
            <!-- Score -->
            <div class="score-display">
              <div :class="['score-circle', getScoreClass(result.score)]">
                {{ result.score }}
              </div>
              <div class="score-info">
                <h3>代码质量评分</h3>
                <p>{{ getScoreText(result.score) }}</p>
              </div>
            </div>
            
            <!-- Summary -->
            <div class="summary-box">
              <p>{{ result.summary }}</p>
            </div>
            
            <!-- Stats -->
            <div class="stats-row" v-if="result.issues.length > 0">
              <div class="stat-item" v-for="(count, severity) in issueStats" :key="severity">
                <span :class="['stat-dot', severity]"></span>
                <span>{{ getSeverityLabel(severity as string) }}: {{ count }}</span>
              </div>
            </div>
            
            <!-- Issues List -->
            <div v-if="result.issues.length > 0" class="issues-section">
              <h3 class="card-title">
                <svg class="title-icon" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd"/>
                </svg>
                发现的问题 ({{ result.issues.length }})
              </h3>
              <div class="issues-list">
                <div 
                  v-for="(issue, index) in result.issues" 
                  :key="index"
                  :class="['issue-item', issue.severity]"
                >
                  <div class="issue-header">
                    <span :class="['issue-badge', issue.severity]">
                      {{ getSeverityLabel(issue.severity) }}
                    </span>
                    <span class="issue-line">行 {{ issue.lineStart }}-{{ issue.lineEnd }}</span>
                    <span class="issue-category">{{ getCategoryLabel(issue.category) }}</span>
                  </div>
                  <p class="issue-message">{{ issue.message }}</p>
                  <div class="issue-suggestion" v-if="issue.suggestion">
                    <svg class="suggestion-icon" viewBox="0 0 20 20" fill="currentColor">
                      <path d="M11 3a1 1 0 100 2h2.586l-6.293 6.293a1 1 0 101.414 1.414L15 6.414V9a1 1 0 102 0V4a1 1 0 00-1-1h-5z"/>
                      <path d="M5 5a2 2 0 00-2 2v8a2 2 0 002 2h8a2 2 0 002-2v-3a1 1 0 10-2 0v3H5V7h3a1 1 0 000-2H5z"/>
                    </svg>
                    {{ issue.suggestion }}
                  </div>
                  <pre class="issue-fix-code" v-if="issue.fixCode">{{ issue.fixCode }}</pre>
                </div>
              </div>
            </div>
            
            <div v-else class="empty-state no-issues">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
              </svg>
              <h3>太棒了！</h3>
              <p>没有发现任何问题，代码质量很好！</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { reviewApi, type ReviewResponse, type ReviewIssue } from '../api/review'

const code = ref('')
const loading = ref(false)
const result = ref<ReviewResponse | null>(null)
const error = ref('')
const selectedProvider = ref('qwen')  // 默认使用通义千问
const activeTab = ref<'input' | 'optimized'>('input')  // Tab 切换状态

// AI Provider 选项
const providerOptions = [
  { value: 'qwen', label: '通义千问 API', description: '稳定快速，2-5秒响应' },
  { value: 'ollama', label: 'Ollama 本地模型', description: '免费离线，10-30秒响应' }
]

const issueStats = computed(() => {
  if (!result.value) return {}
  const stats: Record<string, number> = {}
  result.value.issues.forEach((issue: ReviewIssue) => {
    stats[issue.severity] = (stats[issue.severity] || 0) + 1
  })
  return stats
})

const submitReview = async () => {
  if (!code.value.trim()) return
  
  loading.value = true
  error.value = ''
  result.value = null
  
  try {
    // 固定使用 Java 语言，传递选择的 AI Provider
    result.value = await reviewApi.quickReview({
      code: code.value,
      language: 'Java',
      provider: selectedProvider.value
    })
    // 审查完成后，如果有优化代码，自动切换到优化代码 Tab
    if (result.value?.optimizedCode) {
      activeTab.value = 'optimized'
    }
  } catch (err: any) {
    error.value = err.response?.data?.message || '审查失败，请重试'
    console.error('Review failed:', err)
  } finally {
    loading.value = false
  }
}

const getScoreClass = (score: number): string => {
  if (score >= 90) return 'excellent'
  if (score >= 75) return 'good'
  if (score >= 60) return 'medium'
  return 'poor'
}

const getScoreText = (score: number): string => {
  if (score >= 90) return '优秀 - 代码质量很高'
  if (score >= 75) return '良好 - 代码质量不错'
  if (score >= 60) return '中等 - 有改进空间'
  return '需改进 - 存在较多问题'
}

const getSeverityLabel = (severity: string): string => {
  const labels: Record<string, string> = {
    critical: '严重',
    high: '高',
    medium: '中',
    low: '低',
    info: '建议'
  }
  return labels[severity] || severity
}

const getCategoryLabel = (category: string): string => {
  const labels: Record<string, string> = {
    bug: 'Bug',
    security: '安全',
    performance: '性能',
    style: '风格',
    best_practice: '最佳实践'
  }
  return labels[category] || category
}
</script>

<style scoped>
.review-page {
  min-height: 100vh;
  background: #0b0f19;
  color: white;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  padding-top: 0; /* 在 Dashboard 中不需要顶部 padding */
}

.review-page .container {
  background: transparent;
}

.review-page .main-layout {
  padding-top: 32px; /* 额外的顶部间距，确保内容不被遮挡 */
}

.review-page .card {
  background: rgba(31, 41, 55, 0.6);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(55, 65, 81, 0.7);
  color: white;
}

.review-page .card-title {
  color: white;
}

.review-page .form-label {
  color: #d1d5db;
}

.review-page .form-input {
  background: rgba(17, 24, 39, 0.5);
  color: white;
  border-color: rgba(55, 65, 81, 0.7);
}

.review-page .form-input:focus {
  background: rgba(17, 24, 39, 0.7);
  border-color: #6366f1;
}

.review-page .form-input::placeholder {
  color: #6b7280;
}

.review-page .issue-suggestion {
  background: rgba(31, 41, 55, 0.5);
  color: #d1d5db;
  border-left-color: #3b82f6;
}

.review-page .issue-category {
  background: rgba(31, 41, 55, 0.6);
  color: #9ca3af;
}

.review-page .empty-state {
  color: #9ca3af;
}

.review-page .empty-state h3 {
  color: white;
}

.review-page .empty-state p {
  color: #9ca3af;
}

.review-page .loading {
  color: #9ca3af;
}

.review-page .loading p {
  color: white;
}

.review-page .loading-hint {
  color: #9ca3af;
}

.review-page .provider-description {
  color: #9ca3af;
}
.label-icon,
.title-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.label-icon {
  color: var(--primary-color);
}

.title-icon {
  color: var(--text-primary);
}

.btn-icon {
  width: 20px;
  height: 20px;
}

.spinner-icon {
  width: 20px;
  height: 20px;
  animation: spin 1s linear infinite;
}

.spinner-circle {
  stroke-dasharray: 31.416;
  stroke-dashoffset: 31.416;
  animation: dash 1.5s ease-in-out infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@keyframes dash {
  0% {
    stroke-dashoffset: 31.416;
  }
  50% {
    stroke-dashoffset: 0;
  }
  100% {
    stroke-dashoffset: -31.416;
  }
}

.suggestion-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  color: var(--info-color);
}

.issue-suggestion {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-sm);
}

/* Tab 切换样式 */
.code-tabs {
  margin-top: 24px;
}

.tab-header {
  display: flex;
  gap: 8px;
  border-bottom: 1px solid rgba(55, 65, 81, 0.7);
  margin-bottom: 20px;
}

.tab-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: transparent;
  border: none;
  border-bottom: 2px solid transparent;
  color: #9ca3af;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  margin-bottom: -1px;
}

.tab-button:hover:not(:disabled) {
  color: #d1d5db;
  background: rgba(31, 41, 55, 0.4);
}

.tab-button.active {
  color: #818cf8;
  border-bottom-color: #6366f1;
}

.tab-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  pointer-events: none;
}

.tab-button.has-content {
  position: relative;
}

.tab-badge {
  margin-left: 6px;
  padding: 2px 6px;
  background: rgba(99, 102, 241, 0.2);
  border-radius: 4px;
  font-size: 11px;
  color: #818cf8;
}

.tab-icon {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.tab-content {
  min-height: 500px;
  position: relative;
}

.tab-panel {
  animation: fadeIn 0.3s ease-in;
  height: 100%;
  position: relative;
  z-index: 0;
}

.tab-panel .card-header-row {
  position: relative;
  z-index: 10;
  pointer-events: auto;
}

.tab-panel .btn,
.tab-panel .submit-review-btn {
  position: relative !important;
  z-index: 9999 !important;
  pointer-events: auto !important;
  user-select: none;
  isolation: isolate;
}

/* 未禁用状态的按钮样式 */
.tab-panel .btn:not(:disabled),
.tab-panel .submit-review-btn:not(:disabled) {
  cursor: pointer !important;
  pointer-events: auto !important;
}

.tab-panel .btn:not(:disabled):hover,
.tab-panel .submit-review-btn:not(:disabled):hover {
  pointer-events: auto !important;
  z-index: 9999 !important;
  cursor: pointer !important;
}

.tab-panel .btn:not(:disabled):active,
.tab-panel .submit-review-btn:not(:disabled):active {
  pointer-events: auto !important;
  z-index: 9999 !important;
  cursor: pointer !important;
}

/* 禁用状态的按钮样式 */
.tab-panel .btn:disabled,
.tab-panel .submit-review-btn:disabled {
  cursor: not-allowed !important;
  opacity: 0.6;
  /* 注意：不需要设置 pointer-events: none，浏览器会自动处理 disabled 按钮的事件 */
}

/* 确保没有任何元素遮挡按钮 */
.tab-panel .card-header-row {
  pointer-events: auto;
}

.tab-panel .card-header-row * {
  pointer-events: auto;
}

.tab-panel .card-header-row .btn:not(:disabled) {
  pointer-events: auto !important;
  cursor: pointer !important;
}

.tab-panel .code-editor {
  min-height: 500px;
  height: 100%;
}

.tab-panel .optimized-code {
  min-height: 500px;
  max-height: calc(100vh - 300px);
  overflow-y: auto;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>

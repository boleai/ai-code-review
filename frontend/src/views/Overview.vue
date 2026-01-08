<template>
  <div class="overview-page">
    <!-- 欢迎栏 & 搜索 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="welcome-title">项目概览</h1>
        <p class="welcome-subtitle">您有 {{ projectCount }} 个项目需要关注，整体健康度良好。</p>
      </div>
      <div class="welcome-actions">
        <div class="search-box">
          <svg class="search-icon" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M8 4a4 4 0 100 8 4 4 0 000-8zM2 8a6 6 0 1110.89 3.476l4.817 4.817a1 1 0 01-1.414 1.414l-4.816-4.816A6 6 0 012 8z" clip-rule="evenodd"/>
          </svg>
          <input 
            type="text" 
            placeholder="搜索仓库..." 
            v-model="searchQuery"
            class="search-input"
          />
        </div>
        <button class="btn-new-project" @click="handleNewProject">
          <svg class="btn-icon" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clip-rule="evenodd"/>
          </svg>
          新建项目
        </button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <p class="stat-label">总漏洞数</p>
            <h3 class="stat-value">{{ stats.totalIssues }}</h3>
            <span class="stat-change positive">
              <svg class="change-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M5.293 7.707a1 1 0 010-1.414l4-4a1 1 0 011.414 0l4 4a1 1 0 01-1.414 1.414L11 5.414V17a1 1 0 11-2 0V5.414L6.707 7.707a1 1 0 01-1.414 0z" clip-rule="evenodd"/>
              </svg>
              较上周 -12%
            </span>
          </div>
          <div class="stat-icon bug-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M20 8h-2.81c-.45-.78-1.07-1.45-1.82-1.96L17 4.41 15.59 3l-2.17 2.17C12.96 5.06 12.49 5 12 5s-.96.06-1.42.17L8.41 3 7 4.41l1.62 1.63C7.88 6.55 7.26 7.22 6.81 8H4v2h2.09c-.05.33-.09.66-.09 1v1H4v2h2v1c0 .34.04.67.09 1H4v2h2.81c1.04 1.79 2.97 3 5.19 3s4.15-1.21 5.19-3H20v-2h-2.09c.05-.33.09-.66.09-1v-1h2v-2h-2v-1c0-.34-.04-.67-.09-1H20V8zm-6 8h-4v-2h4v2zm0-4h-4v-2h4v2z"/>
            </svg>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <p class="stat-label">待修复 (High)</p>
            <h3 class="stat-value">{{ stats.pendingHigh }}</h3>
            <span class="stat-change negative">
              <svg class="change-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M14.707 12.293a1 1 0 010 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 111.414-1.414L9 14.586V3a1 1 0 112 0v11.586l2.293-2.293a1 1 0 011.414 0z" clip-rule="evenodd"/>
              </svg>
              新增 2 个
            </span>
          </div>
          <div class="stat-icon warning-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z"/>
            </svg>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <p class="stat-label">今日扫描次数</p>
            <h3 class="stat-value">{{ stats.todayScans }}</h3>
          </div>
          <div class="stat-icon scan-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-info">
            <p class="stat-label">平均健康分</p>
            <h3 class="stat-value">{{ stats.avgHealth }}</h3>
          </div>
          <div class="stat-icon health-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/>
            </svg>
          </div>
        </div>
      </div>
    </div>

    <!-- 项目列表 -->
    <h2 class="section-title">活跃仓库</h2>
    <div class="projects-grid">
      <div 
        v-for="project in filteredProjects" 
        :key="project.id"
        class="project-card"
        :class="{ 'low-score': project.score < 60 }"
        @click="handleProjectClick(project)"
      >
        <div class="project-content">
          <div class="project-header">
            <div class="project-info">
              <div class="project-icon" :class="project.iconClass">
                <svg viewBox="0 0 24 24" fill="currentColor">
                  <path :d="project.iconPath"/>
                </svg>
              </div>
              <div>
                <h3 class="project-name">{{ project.name }}</h3>
                <p class="project-meta">{{ project.language }} • Updated {{ project.updatedAt }}</p>
              </div>
            </div>
            <div class="project-score">
              <span class="score-grade" :class="getScoreClass(project.score)">{{ project.grade }}</span>
              <span class="score-value">Score: {{ project.score }}</span>
            </div>
          </div>

          <!-- Progress Bars -->
          <div v-if="project.issues && project.issues.length > 0" class="project-progress">
            <div 
              v-for="issue in project.issues" 
              :key="issue.type"
              class="progress-item"
            >
              <div class="progress-header">
                <span class="progress-label">{{ issue.label }}</span>
                <span class="progress-status" :class="issue.statusClass">{{ issue.status }}</span>
              </div>
              <div class="progress-bar">
                <div 
                  class="progress-fill" 
                  :class="issue.fillClass"
                  :style="{ width: issue.percentage + '%' }"
                ></div>
              </div>
            </div>
          </div>

          <!-- Status Message -->
          <div v-if="project.statusMessage" class="project-status" :class="project.statusClass">
            <svg class="status-icon" viewBox="0 0 24 24" fill="currentColor">
              <path :d="project.statusIcon"/>
            </svg>
            {{ project.statusMessage }}
          </div>

          <!-- Issues List -->
          <div v-if="project.issueList && project.issueList.length > 0" class="project-issues">
            <div 
              v-for="issue in project.issueList" 
              :key="issue.text"
              class="issue-item"
              :class="issue.class"
            >
              <svg class="issue-icon" viewBox="0 0 24 24" fill="currentColor">
                <path :d="issue.icon"/>
              </svg>
              {{ issue.text }}
            </div>
          </div>

          <!-- Actions -->
          <div class="project-actions">
            <button 
              class="btn-action primary"
              @click.stop="handleReview(project)"
            >
              进入评审
            </button>
            <button 
              class="btn-action secondary"
              @click.stop="handleSettings(project)"
            >
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94L14.4 2.81c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const searchQuery = ref('')
const projectCount = ref(3)

const stats = ref({
  totalIssues: 24,
  pendingHigh: 5,
  todayScans: 158,
  avgHealth: 86
})

const projects = ref([
  {
    id: 1,
    name: 'backend-payment-api',
    language: 'Python',
    updatedAt: '2h ago',
    score: 78,
    grade: 'B+',
    iconClass: 'icon-blue',
    iconPath: 'M5 3a2 2 0 00-2 2v2a2 2 0 002 2h2a2 2 0 002-2V5a2 2 0 00-2-2H5zM5 11a2 2 0 00-2 2v2a2 2 0 002 2h2a2 2 0 002-2v-2a2 2 0 00-2-2H5zM11 5a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V5zM11 13a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z',
    issues: [
      { type: 'security', label: 'Security', status: '2 Critical', statusClass: 'text-red', percentage: 30, fillClass: 'fill-red' },
      { type: 'performance', label: 'Performance', status: 'Good', statusClass: 'text-green', percentage: 85, fillClass: 'fill-green' }
    ]
  },
  {
    id: 2,
    name: 'frontend-dashboard',
    language: 'TypeScript',
    updatedAt: '5m ago',
    score: 95,
    grade: 'A',
    iconClass: 'icon-purple',
    iconPath: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z',
    statusMessage: '代码质量优秀，无严重问题',
    statusClass: 'status-good',
    statusIcon: 'M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z',
    meta: '上次扫描: 10分钟前 by CI/CD'
  },
  {
    id: 3,
    name: 'legacy-auth-service',
    language: 'Java',
    updatedAt: '3d ago',
    score: 45,
    grade: 'D',
    iconClass: 'icon-orange',
    iconPath: 'M4 6h16v2H4zm0 5h16v2H4zm0 5h16v2H4z',
    issueList: [
      { text: '5 Critical Vulnerabilities', class: 'issue-critical', icon: 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z' },
      { text: '12 Code Smells', class: 'issue-warning', icon: 'M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z' },
      { text: '需要立即重构', class: 'issue-info', icon: 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z' }
    ]
  }
])

const filteredProjects = computed(() => {
  if (!searchQuery.value.trim()) {
    return projects.value
  }
  const query = searchQuery.value.toLowerCase()
  return projects.value.filter(project => 
    project.name.toLowerCase().includes(query) ||
    project.language.toLowerCase().includes(query)
  )
})

const getScoreClass = (score: number): string => {
  if (score >= 90) return 'grade-a'
  if (score >= 80) return 'grade-b'
  if (score >= 70) return 'grade-c'
  if (score >= 60) return 'grade-d'
  return 'grade-f'
}

const handleNewProject = () => {
  console.log('新建项目')
  // TODO: 实现新建项目功能
}

const handleProjectClick = (project: any) => {
  console.log('点击项目:', project.name)
  // TODO: 导航到项目详情页
}

const handleReview = (project: any) => {
  console.log('进入评审:', project.name)
  router.push('/dashboard?menu=review')
}

const handleSettings = (project: any) => {
  console.log('项目设置:', project.name)
  // TODO: 实现项目设置功能
}
</script>

<style scoped>
.overview-page {
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
  color: #e5e7eb;
}

/* 欢迎栏 */
.welcome-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 32px;
}

@media (min-width: 768px) {
  .welcome-section {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }
}

.welcome-content h1 {
  font-size: 24px;
  font-weight: 700;
  color: white;
  margin-bottom: 4px;
}

.welcome-subtitle {
  font-size: 14px;
  color: #9ca3af;
}

.welcome-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 12px;
  width: 18px;
  height: 18px;
  color: #6b7280;
  pointer-events: none;
}

.search-input {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 8px;
  padding: 10px 16px 10px 40px;
  color: white;
  font-size: 14px;
  width: 256px;
  transition: all 0.2s;
}

.search-input:focus {
  outline: none;
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

.btn-new-project {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #6366f1;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-new-project:hover {
  background: #5856eb;
}

.btn-icon {
  width: 18px;
  height: 18px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 12px;
  padding: 20px;
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.stat-label {
  font-size: 12px;
  text-transform: uppercase;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
}

.stat-change {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 500;
}

.stat-change.positive {
  color: #34d399;
}

.stat-change.negative {
  color: #f87171;
}

.change-icon {
  width: 14px;
  height: 14px;
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px;
}

.stat-icon svg {
  width: 24px;
  height: 24px;
}

.bug-icon {
  background: rgba(99, 102, 241, 0.1);
  color: #818cf8;
}

.warning-icon {
  background: rgba(239, 68, 68, 0.1);
  color: #f87171;
}

.scan-icon {
  background: rgba(34, 197, 94, 0.1);
  color: #34d399;
}

.health-icon {
  background: rgba(234, 179, 8, 0.1);
  color: #eab308;
}

/* 项目列表 */
.section-title {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 16px;
}

.projects-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.project-card {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s;
}

.project-card:hover {
  border-color: rgba(99, 102, 241, 0.5);
  box-shadow: 0 10px 25px rgba(99, 102, 241, 0.1);
}

.project-card.low-score {
  opacity: 0.8;
}

.project-card.low-score:hover {
  opacity: 1;
}

.project-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.project-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.project-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.project-icon svg {
  width: 24px;
  height: 24px;
}

.icon-blue {
  background: rgba(59, 130, 246, 0.2);
  color: #60a5fa;
}

.icon-purple {
  background: rgba(168, 85, 247, 0.2);
  color: #a78bfa;
}

.icon-orange {
  background: rgba(249, 115, 22, 0.2);
  color: #fb923c;
}

.project-name {
  font-size: 16px;
  font-weight: 500;
  color: white;
  margin-bottom: 4px;
  transition: color 0.2s;
}

.project-card:hover .project-name {
  color: #818cf8;
}

.project-meta {
  font-size: 12px;
  color: #6b7280;
}

.project-score {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.score-grade {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 4px;
}

.grade-a {
  color: #34d399;
}

.grade-b {
  color: #eab308;
}

.grade-c {
  color: #f59e0b;
}

.grade-d,
.grade-f {
  color: #ef4444;
}

.score-value {
  font-size: 12px;
  color: #6b7280;
}

/* Progress Bars */
.project-progress {
  margin-bottom: 20px;
}

.progress-item {
  margin-bottom: 12px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  margin-bottom: 4px;
}

.progress-label {
  color: #9ca3af;
}

.progress-status {
  font-weight: 500;
}

.text-red {
  color: #f87171;
}

.text-green {
  color: #34d399;
}

.progress-bar {
  width: 100%;
  height: 6px;
  background: #1f2937;
  border-radius: 9999px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 9999px;
  transition: width 0.3s;
}

.fill-red {
  background: #ef4444;
}

.fill-green {
  background: #22c55e;
}

/* Status Message */
.project-status {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  border-radius: 6px;
  font-size: 12px;
  margin-bottom: 16px;
}

.status-good {
  background: rgba(34, 197, 94, 0.05);
  border: 1px solid rgba(34, 197, 94, 0.1);
  color: #34d399;
}

.status-icon {
  width: 16px;
  height: 16px;
}

/* Issues List */
.project-issues {
  margin-bottom: 16px;
}

.issue-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  margin-bottom: 8px;
}

.issue-critical {
  color: #f87171;
}

.issue-warning {
  color: #eab308;
}

.issue-info {
  color: #6b7280;
}

.issue-icon {
  width: 16px;
  height: 16px;
}

/* Actions */
.project-actions {
  display: flex;
  gap: 8px;
}

.btn-action {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.btn-action.primary {
  flex: 1;
  background: #1f2937;
  color: white;
}

.btn-action.primary:hover {
  background: #374151;
}

.btn-action.secondary {
  padding: 8px 12px;
  background: #1f2937;
  color: #9ca3af;
}

.btn-action.secondary:hover {
  background: #374151;
  color: white;
}

.btn-action.secondary svg {
  width: 18px;
  height: 18px;
}

.btn-action.danger {
  flex: 1;
  background: rgba(239, 68, 68, 0.1);
  color: #f87171;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.btn-action.danger:hover {
  background: rgba(239, 68, 68, 0.2);
}
</style>

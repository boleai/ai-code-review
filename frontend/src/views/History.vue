<template>
  <div class="history-page">
    <div class="history-header">
      <h1 class="page-title">历史记录</h1>
      <div class="header-actions">
        <div class="filter-group">
          <select v-model="selectedFilter" class="filter-select">
            <option value="all">全部</option>
            <option value="today">今天</option>
            <option value="week">本周</option>
            <option value="month">本月</option>
          </select>
        </div>
        <button class="btn-refresh" @click="refreshHistory">
          <svg class="btn-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z"/>
          </svg>
          刷新
        </button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon scan-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">总扫描次数</p>
          <h3 class="stat-value">{{ stats.totalScans }}</h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon issue-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">发现问题</p>
          <h3 class="stat-value">{{ stats.totalIssues }}</h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon project-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M10 4H4c-1.11 0-2 .89-2 2v12c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2h-8l-2-2z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">扫描项目</p>
          <h3 class="stat-value">{{ stats.totalProjects }}</h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon avg-score-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">平均评分</p>
          <h3 class="stat-value">{{ stats.avgScore }}</h3>
        </div>
      </div>
    </div>

    <!-- 历史记录列表 -->
    <div class="history-list">
      <div 
        v-for="record in filteredRecords" 
        :key="record.id"
        class="history-item"
        @click="viewDetails(record)"
      >
        <div class="item-icon" :class="getItemIconClass(record.status)">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path :d="getItemIconPath(record.status)"/>
          </svg>
        </div>
        <div class="item-content">
          <div class="item-header">
            <h3 class="item-title">{{ record.projectName }}</h3>
            <span class="item-badge" :class="getScoreBadgeClass(record.score)">
              {{ record.score }} ({{ record.grade }})
            </span>
          </div>
          <p class="item-description">{{ record.description }}</p>
          <div class="item-meta">
            <span class="meta-item">
              <svg class="meta-icon" viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
              </svg>
              {{ record.scanTime }}
            </span>
            <span class="meta-item">
              <svg class="meta-icon" viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
              </svg>
              {{ record.duration }}
            </span>
            <span class="meta-item">
              <svg class="meta-icon" viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
              </svg>
              {{ record.issues }} 个问题
            </span>
          </div>
        </div>
        <div class="item-actions">
          <button class="action-btn" @click.stop="viewReport(record)">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z"/>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="filteredRecords.length === 0" class="empty-state">
      <svg class="empty-icon" viewBox="0 0 24 24" fill="currentColor">
        <path d="M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z"/>
      </svg>
      <p>暂无历史记录</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const selectedFilter = ref('all')

const stats = ref({
  totalScans: 158,
  totalIssues: 342,
  totalProjects: 12,
  avgScore: 82
})

const records = ref([
  {
    id: 1,
    projectName: 'backend-payment-api',
    description: '代码质量扫描完成',
    scanTime: '2025年12月20日 14:30',
    duration: '4.2s',
    score: 78,
    grade: 'B+',
    status: 'completed',
    issues: 16
  },
  {
    id: 2,
    projectName: 'frontend-dashboard',
    description: 'CI/CD 自动扫描',
    scanTime: '2025年12月20日 10:15',
    duration: '3.8s',
    score: 95,
    grade: 'A',
    status: 'completed',
    issues: 3
  },
  {
    id: 3,
    projectName: 'legacy-auth-service',
    description: '手动触发扫描',
    scanTime: '2025年11月19日 18:00',
    duration: '5.1s',
    score: 45,
    grade: 'D',
    status: 'completed',
    issues: 28
  },
  {
    id: 4,
    projectName: 'api-gateway',
    description: '代码质量扫描完成',
    scanTime: '2025年11月19日 09:30',
    duration: '3.5s',
    score: 88,
    grade: 'B+',
    status: 'completed',
    issues: 8
  },
  {
    id: 5,
    projectName: 'user-service',
    description: 'CI/CD 自动扫描',
    scanTime: '2025年11月18日 16:45',
    duration: '4.0s',
    score: 92,
    grade: 'A',
    status: 'completed',
    issues: 5
  }
])

const filteredRecords = computed(() => {
  if (selectedFilter.value === 'all') {
    return records.value
  }
  // 这里可以根据时间过滤，简化处理直接返回全部
  return records.value
})

const getItemIconClass = (status: string): string => {
  return `icon-${status}`
}

const getItemIconPath = (status: string): string => {
  return 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z'
}

const getScoreBadgeClass = (score: number): string => {
  if (score >= 90) return 'badge-excellent'
  if (score >= 80) return 'badge-good'
  if (score >= 70) return 'badge-warning'
  return 'badge-poor'
}

const refreshHistory = () => {
  console.log('刷新历史记录')
  // TODO: 实现刷新功能
}

const viewDetails = (record: any) => {
  console.log('查看详情:', record)
  router.push(`/dashboard?menu=quality`)
}

const viewReport = (record: any) => {
  console.log('查看报告:', record)
  router.push(`/dashboard?menu=quality`)
}
</script>

<style scoped>
.history-page {
  padding: 32px;
  color: #e5e7eb;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: white;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.filter-group {
  position: relative;
}

.filter-select {
  padding: 8px 32px 8px 12px;
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 6px;
  color: white;
  font-size: 14px;
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%239ca3af' d='M6 9L1 4h10z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 8px center;
}

.filter-select:focus {
  outline: none;
  border-color: #6366f1;
}

.btn-refresh {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 6px;
  color: #9ca3af;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-refresh:hover {
  background: #1f2937;
  color: white;
}

.btn-icon {
  width: 18px;
  height: 18px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 24px;
  height: 24px;
}

.scan-icon {
  background: rgba(99, 102, 241, 0.1);
  color: #818cf8;
}

.issue-icon {
  background: rgba(239, 68, 68, 0.1);
  color: #f87171;
}

.project-icon {
  background: rgba(34, 197, 94, 0.1);
  color: #34d399;
}

.avg-score-icon {
  background: rgba(234, 179, 8, 0.1);
  color: #eab308;
}

.stat-label {
  font-size: 12px;
  color: #9ca3af;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: white;
}

/* 历史记录列表 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.history-item {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  gap: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.history-item:hover {
  border-color: rgba(99, 102, 241, 0.5);
  background: rgba(31, 41, 55, 0.5);
}

.item-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.item-icon svg {
  width: 20px;
  height: 20px;
}

.icon-completed {
  background: rgba(34, 197, 94, 0.1);
  color: #34d399;
}

.item-content {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.item-title {
  font-size: 16px;
  font-weight: 500;
  color: white;
  margin: 0;
}

.item-badge {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}

.badge-excellent {
  background: rgba(34, 197, 94, 0.1);
  color: #34d399;
}

.badge-good {
  background: rgba(234, 179, 8, 0.1);
  color: #eab308;
}

.badge-warning {
  background: rgba(234, 179, 8, 0.1);
  color: #eab308;
}

.badge-poor {
  background: rgba(239, 68, 68, 0.1);
  color: #f87171;
}

.item-description {
  font-size: 14px;
  color: #9ca3af;
  margin-bottom: 12px;
}

.item-meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #6b7280;
}

.meta-icon {
  width: 14px;
  height: 14px;
}

.item-actions {
  display: flex;
  align-items: center;
}

.action-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #1f2937;
  border: 1px solid #374151;
  border-radius: 6px;
  color: #9ca3af;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #374151;
  color: white;
}

.action-btn svg {
  width: 18px;
  height: 18px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #6b7280;
}

.empty-icon {
  width: 64px;
  height: 64px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 14px;
}
</style>

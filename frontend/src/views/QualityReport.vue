<template>
  <div class="quality-report-page">
    <!-- 面包屑导航 -->
    <header class="report-header">
      <div class="breadcrumb">
        <button @click="goHome" class="breadcrumb-item">
          <svg class="breadcrumb-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/>
          </svg>
        </button>
        <span class="breadcrumb-separator">/</span>
        <button @click="goToProject" class="breadcrumb-item">{{ projectName }}</button>
        <span class="breadcrumb-separator">/</span>
        <span class="breadcrumb-current">Report #{{ reportId }}</span>
      </div>
      <div class="header-actions">
        <button class="action-btn" @click="exportPDF">
          <svg class="action-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/>
          </svg>
          导出 PDF
        </button>
        <button class="action-btn" @click="shareReport">
          <svg class="action-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92 1.61 0 2.92-1.31 2.92-2.92s-1.31-2.92-2.92-2.92z"/>
          </svg>
          分享
        </button>
      </div>
    </header>

    <div class="report-content">
      <!-- 左侧：报告详情 -->
      <main class="report-main">
        <div class="report-container">
          <!-- 报告标题 -->
          <div class="report-title-section">
            <div>
              <h1 class="report-title">代码质量审计报告</h1>
              <p class="report-meta">
                扫描时间: {{ scanTime }} • 耗时 {{ duration }} • 分支: {{ branch }}
              </p>
            </div>
            <div class="report-badge" :class="getBadgeClass(score)">
              {{ scoreGrade }} {{ getBadgeText(score) }}
            </div>
          </div>

          <!-- 核心指标区 -->
          <div class="metrics-grid">
            <!-- 问题分布图表 -->
            <div class="metric-card">
              <h3 class="metric-title">问题分布</h3>
              <div class="donut-chart-container">
                <div class="donut-chart">
                  <div class="donut-inner">
                    <span class="donut-value">{{ totalIssues }}</span>
                    <span class="donut-label">Issues</span>
                  </div>
                </div>
                <div class="donut-legend">
                  <div class="legend-item">
                    <span class="legend-dot critical"></span>
                    严重 ({{ issueStats.critical }})
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot warning"></span>
                    警告 ({{ issueStats.warning }})
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot info"></span>
                    建议 ({{ issueStats.info }})
                  </div>
                </div>
              </div>
            </div>

            <!-- 测试覆盖率 -->
            <div class="metric-card">
              <h3 class="metric-title">测试覆盖率</h3>
              <div class="coverage-content">
                <div class="coverage-header">
                  <span class="coverage-value">{{ coverage }}%</span>
                  <span class="coverage-change negative">-5% since last run</span>
                </div>
                <div class="coverage-bar">
                  <div class="coverage-fill" :style="{ width: coverage + '%' }"></div>
                </div>
                <p class="coverage-suggestion">
                  建议补充单元测试模块: <span class="coverage-file">{{ coverageSuggestion }}</span>
                </p>
              </div>
            </div>

            <!-- AI 综合点评 -->
            <div class="metric-card ai-summary">
              <div class="ai-header">
                <svg class="ai-icon" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                </svg>
                <h3 class="ai-title">AI 综合点评</h3>
              </div>
              <p class="ai-text" v-html="aiSummary"></p>
            </div>
          </div>

          <!-- 详细问题列表 -->
          <h3 class="section-title">详细发现</h3>
          <div class="issues-list">
            <div 
              v-for="issue in issues" 
              :key="issue.id"
              class="issue-card"
              :class="{ expanded: expandedIssues.includes(issue.id) }"
            >
              <div 
                class="issue-header"
                @click="toggleIssue(issue.id)"
              >
                <div class="issue-icon" :class="getIssueIconClass(issue.severity)">
                  <svg viewBox="0 0 24 24" fill="currentColor">
                    <path :d="getIssueIconPath(issue.severity)"/>
                  </svg>
                </div>
                <div class="issue-content">
                  <div class="issue-title-row">
                    <h4 class="issue-title">{{ issue.title }}</h4>
                    <span class="issue-badge" :class="getSeverityClass(issue.severity)">
                      {{ getSeverityLabel(issue.severity) }}
                    </span>
                  </div>
                  <p class="issue-description">{{ issue.description }}</p>
                  <div class="issue-meta">
                    <span class="meta-item">File: {{ issue.file }}</span>
                    <span class="meta-item">Line: {{ issue.line }}</span>
                  </div>
                </div>
              </div>
              <!-- 代码对比 -->
              <div v-if="issue.codeDiff && expandedIssues.includes(issue.id)" class="issue-code-diff">
                <div class="code-line negative">
                  <span class="code-prefix">-</span>
                  <span class="code-content">{{ issue.codeDiff.before }}</span>
                </div>
                <div class="code-line positive">
                  <span class="code-prefix">+</span>
                  <span class="code-content">{{ issue.codeDiff.after }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </main>

      <!-- 右侧：扫描历史 -->
      <aside class="report-sidebar">
        <h3 class="sidebar-title">扫描历史</h3>
        <div class="timeline">
          <div 
            v-for="(scan, index) in scanHistory" 
            :key="index"
            class="timeline-item"
            :class="{ active: index === 0 }"
          >
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <p class="timeline-time">{{ scan.time }}</p>
              <h4 class="timeline-title">{{ scan.title }}</h4>
              <p class="timeline-score">
                Score: {{ scan.score }} ({{ scan.grade }})
                <span v-if="scan.alert" class="timeline-alert">{{ scan.alert }}</span>
              </p>
            </div>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const projectName = ref('backend-payment-api')
const reportId = ref('20251220-01')
const scanTime = ref('2025年12月20日 14:30')
const duration = ref('4.2s')
const branch = ref('main')
const score = ref(78)
const scoreGrade = ref('B+')
const coverage = ref(72.4)
const coverageSuggestion = ref('payment_gateway.py')

const totalIssues = ref(16)
const issueStats = ref({
  critical: 3,
  warning: 5,
  info: 8
})

const aiSummary = ref('代码逻辑整体清晰，但在数据库交互层存在明显的 <b class="highlight">SQL 注入风险</b>。建议立即使用参数化查询替换拼接字符串。此外，部分 I/O 操作建议改为异步模式以提升吞吐量。')

const expandedIssues = ref<number[]>([])

const issues = ref([
  {
    id: 1,
    title: 'SQL Injection Vulnerability',
    description: 'Detected raw string concatenation in SQL query construction.',
    severity: 'critical',
    file: 'src/payment.py',
    line: 42,
    codeDiff: {
      before: 'query = "SELECT * FROM users WHERE id = " + user_input',
      after: 'query = "SELECT * FROM users WHERE id = ?", (user_input,)'
    }
  },
  {
    id: 2,
    title: 'Blocking I/O Operation',
    description: 'Usage of `time.sleep()` in main thread will block execution.',
    severity: 'warning',
    file: 'src/utils/email.py',
    line: 15
  },
  {
    id: 3,
    title: 'Unused Import',
    description: 'Import statement is not used anywhere in the code.',
    severity: 'info',
    file: 'src/models/user.py',
    line: 3
  }
])

const scanHistory = ref([
  {
    time: 'Current (Now)',
    title: 'Manual Trigger',
    score: 78,
    grade: 'B+'
  },
  {
    time: 'Yesterday, 18:00',
    title: 'CI/CD Pipeline #1024',
    score: 75,
    grade: 'B'
  },
  {
    time: 'May 18, 09:30',
    title: 'Commit: fix-bug-123',
    score: 60,
    grade: 'C',
    alert: 'Alert'
  }
])

const toggleIssue = (id: number) => {
  const index = expandedIssues.value.indexOf(id)
  if (index > -1) {
    expandedIssues.value.splice(index, 1)
  } else {
    expandedIssues.value.push(id)
  }
}

const getBadgeClass = (score: number): string => {
  if (score >= 90) return 'badge-excellent'
  if (score >= 80) return 'badge-good'
  if (score >= 70) return 'badge-warning'
  return 'badge-poor'
}

const getBadgeText = (score: number): string => {
  if (score >= 90) return '优秀'
  if (score >= 80) return '良好'
  if (score >= 70) return '需改进'
  return '需修复'
}

const getSeverityClass = (severity: string): string => {
  return `severity-${severity}`
}

const getSeverityLabel = (severity: string): string => {
  const labels: Record<string, string> = {
    critical: 'Critical',
    warning: 'Major',
    info: 'Suggestion'
  }
  return labels[severity] || severity
}

const getIssueIconClass = (severity: string): string => {
  return `icon-${severity}`
}

const getIssueIconPath = (severity: string): string => {
  const paths: Record<string, string> = {
    critical: 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z',
    warning: 'M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z',
    info: 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z'
  }
  return paths[severity] || paths.info
}

const goHome = () => {
  router.push('/dashboard?menu=overview')
}

const goToProject = () => {
  router.push('/dashboard?menu=overview')
}

const exportPDF = () => {
  console.log('导出 PDF')
  // TODO: 实现 PDF 导出功能
}

const shareReport = () => {
  console.log('分享报告')
  // TODO: 实现分享功能
}
</script>

<style scoped>
.quality-report-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #0b0f19;
  color: #e5e7eb;
}

/* 面包屑导航 */
.report-header {
  height: 56px;
  background: #111827;
  border-bottom: 1px solid #1f2937;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.breadcrumb-item {
  color: #6b7280;
  background: none;
  border: none;
  cursor: pointer;
  transition: color 0.2s;
  display: flex;
  align-items: center;
}

.breadcrumb-item:hover {
  color: white;
}

.breadcrumb-icon {
  width: 18px;
  height: 18px;
}

.breadcrumb-separator {
  color: #374151;
  margin: 0 4px;
}

.breadcrumb-current {
  color: white;
  font-weight: 500;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: none;
  border: none;
  color: #9ca3af;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s;
}

.action-btn:hover {
  color: white;
}

.action-icon {
  width: 18px;
  height: 18px;
}

/* 内容区域 */
.report-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.report-main {
  flex: 1;
  overflow-y: auto;
  padding: 32px;
}

.report-container {
  max-width: 900px;
  margin: 0 auto;
}

/* 报告标题 */
.report-title-section {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 32px;
}

.report-title {
  font-size: 30px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
}

.report-meta {
  font-size: 14px;
  color: #6b7280;
}

.report-badge {
  padding: 6px 12px;
  border-radius: 9999px;
  font-size: 14px;
  font-weight: 500;
  border: 1px solid;
}

.badge-excellent {
  background: rgba(34, 197, 94, 0.1);
  color: #34d399;
  border-color: rgba(34, 197, 94, 0.2);
}

.badge-good {
  background: rgba(234, 179, 8, 0.1);
  color: #eab308;
  border-color: rgba(234, 179, 8, 0.2);
}

.badge-warning {
  background: rgba(234, 179, 8, 0.1);
  color: #eab308;
  border-color: rgba(234, 179, 8, 0.2);
}

.badge-poor {
  background: rgba(239, 68, 68, 0.1);
  color: #f87171;
  border-color: rgba(239, 68, 68, 0.2);
}

/* 核心指标区 */
.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.metric-card {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 12px;
  padding: 24px;
}

.metric-title {
  font-size: 14px;
  font-weight: 500;
  color: #9ca3af;
  margin-bottom: 16px;
}

/* 问题分布图表 */
.donut-chart-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.donut-chart {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: conic-gradient(
    #ef4444 0% 18.75%,
    #f59e0b 18.75% 50%,
    #3b82f6 50% 81.25%,
    #1f2937 81.25% 100%
  );
  position: relative;
  flex-shrink: 0;
}

.donut-inner {
  width: 90px;
  height: 90px;
  background: #111827;
  border-radius: 50%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.donut-value {
  font-size: 24px;
  font-weight: 700;
  color: white;
}

.donut-label {
  font-size: 10px;
  text-transform: uppercase;
  color: #6b7280;
}

.donut-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #9ca3af;
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-dot.critical {
  background: #ef4444;
}

.legend-dot.warning {
  background: #f59e0b;
}

.legend-dot.info {
  background: #3b82f6;
}

/* 测试覆盖率 */
.coverage-content {
  margin-top: 16px;
}

.coverage-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 8px;
}

.coverage-value {
  font-size: 32px;
  font-weight: 700;
  color: white;
}

.coverage-change {
  font-size: 12px;
  margin-bottom: 4px;
}

.coverage-change.negative {
  color: #f87171;
}

.coverage-bar {
  width: 100%;
  height: 8px;
  background: #1f2937;
  border-radius: 9999px;
  overflow: hidden;
  margin-bottom: 12px;
}

.coverage-fill {
  height: 100%;
  background: #6366f1;
  transition: width 0.3s;
}

.coverage-suggestion {
  font-size: 12px;
  color: #6b7280;
}

.coverage-file {
  color: #818cf8;
  font-family: 'JetBrains Mono', monospace;
}

/* AI 综合点评 */
.metric-card.ai-summary {
  background: linear-gradient(to bottom right, rgba(99, 102, 241, 0.1), rgba(168, 85, 247, 0.1));
  border-color: rgba(99, 102, 241, 0.2);
}

.ai-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.ai-icon {
  width: 20px;
  height: 20px;
  color: #818cf8;
}

.ai-title {
  font-size: 14px;
  font-weight: 500;
  color: #c7d2fe;
  margin: 0;
}

.ai-text {
  font-size: 14px;
  color: rgba(199, 210, 254, 0.8);
  line-height: 1.6;
}

.ai-text :deep(.highlight) {
  color: white;
  font-weight: 600;
}

/* 详细问题列表 */
.section-title {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 16px;
}

.issues-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.issue-card {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 8px;
  overflow: hidden;
}

.issue-header {
  padding: 16px;
  display: flex;
  gap: 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.issue-header:hover {
  background: rgba(31, 41, 55, 0.5);
}

.issue-icon {
  width: 24px;
  height: 24px;
  flex-shrink: 0;
  margin-top: 2px;
}

.issue-icon svg {
  width: 100%;
  height: 100%;
}

.icon-critical {
  color: #ef4444;
}

.icon-warning {
  color: #f59e0b;
}

.icon-info {
  color: #3b82f6;
}

.issue-content {
  flex: 1;
}

.issue-title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.issue-title {
  font-size: 16px;
  font-weight: 500;
  color: white;
  margin: 0;
}

.issue-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  border: 1px solid;
}

.severity-critical {
  background: rgba(239, 68, 68, 0.1);
  color: #f87171;
  border-color: rgba(239, 68, 68, 0.2);
}

.severity-warning {
  background: rgba(234, 179, 8, 0.1);
  color: #eab308;
  border-color: rgba(234, 179, 8, 0.2);
}

.severity-info {
  background: rgba(59, 130, 246, 0.1);
  color: #60a5fa;
  border-color: rgba(59, 130, 246, 0.2);
}

.issue-description {
  font-size: 14px;
  color: #9ca3af;
  margin-bottom: 8px;
}

.issue-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  font-family: 'JetBrains Mono', monospace;
  color: #6b7280;
}

.meta-item {
  display: inline-block;
}

/* 代码对比 */
.issue-code-diff {
  background: rgba(0, 0, 0, 0.3);
  padding: 16px;
  border-top: 1px solid #1f2937;
  font-family: 'JetBrains Mono', monospace;
  font-size: 12px;
}

.code-line {
  display: flex;
  gap: 8px;
  margin-bottom: 4px;
}

.code-line:last-child {
  margin-bottom: 0;
}

.code-prefix {
  flex-shrink: 0;
  width: 20px;
  text-align: center;
  font-weight: 600;
}

.code-line.negative .code-prefix {
  color: #f87171;
}

.code-line.positive .code-prefix {
  color: #34d399;
}

.code-content {
  flex: 1;
  color: #e5e7eb;
}

.code-line.negative .code-content {
  color: rgba(248, 113, 113, 0.7);
}

.code-line.positive .code-content {
  color: #34d399;
}

/* 右侧边栏 */
.report-sidebar {
  width: 320px;
  background: #111827;
  border-left: 1px solid #1f2937;
  padding: 24px;
  overflow-y: auto;
  flex-shrink: 0;
}

.sidebar-title {
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #9ca3af;
  margin-bottom: 24px;
}

.timeline {
  position: relative;
  padding-left: 12px;
  border-left: 2px solid #1f2937;
}

.timeline-item {
  position: relative;
  padding-left: 24px;
  margin-bottom: 32px;
}

.timeline-item:last-child {
  margin-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -9px;
  top: 4px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #374151;
  border: 4px solid #111827;
}

.timeline-item.active .timeline-dot {
  background: #6366f1;
}

.timeline-time {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 4px;
}

.timeline-item.active .timeline-time {
  color: #818cf8;
  font-weight: 700;
}

.timeline-title {
  font-size: 14px;
  font-weight: 500;
  color: #d1d5db;
  margin-bottom: 4px;
}

.timeline-item.active .timeline-title {
  color: white;
}

.timeline-score {
  font-size: 12px;
  color: #6b7280;
}

.timeline-alert {
  color: #f87171;
  font-size: 10px;
  margin-left: 4px;
}

/* 滚动条样式 */
.report-main::-webkit-scrollbar,
.report-sidebar::-webkit-scrollbar {
  width: 6px;
}

.report-main::-webkit-scrollbar-track,
.report-sidebar::-webkit-scrollbar-track {
  background: transparent;
}

.report-main::-webkit-scrollbar-thumb,
.report-sidebar::-webkit-scrollbar-thumb {
  background: rgba(55, 65, 81, 0.6);
  border-radius: 3px;
}

.report-main::-webkit-scrollbar-thumb:hover,
.report-sidebar::-webkit-scrollbar-thumb:hover {
  background: rgba(75, 85, 99, 0.8);
}

@media (max-width: 1024px) {
  .report-sidebar {
    display: none;
  }
}
</style>

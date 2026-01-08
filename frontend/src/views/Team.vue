<template>
  <div class="team-page">
    <div class="team-header">
      <div>
        <h1 class="page-title">团队协作</h1>
        <p class="page-subtitle">管理团队成员和协作项目</p>
      </div>
      <button class="btn-invite" @click="inviteMember">
        <svg class="btn-icon" viewBox="0 0 24 24" fill="currentColor">
          <path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
        </svg>
        邀请成员
      </button>
    </div>

    <!-- 团队统计 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">团队成员</p>
          <h3 class="stat-value">{{ stats.totalMembers }}</h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M10 4H4c-1.11 0-2 .89-2 2v12c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2h-8l-2-2z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">协作项目</p>
          <h3 class="stat-value">{{ stats.totalProjects }}</h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">本周活动</p>
          <h3 class="stat-value">{{ stats.weeklyActivity }}</h3>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">待处理任务</p>
          <h3 class="stat-value">{{ stats.pendingTasks }}</h3>
        </div>
      </div>
    </div>

    <!-- 团队成员列表 -->
    <div class="section">
      <h2 class="section-title">团队成员</h2>
      <div class="members-grid">
        <div 
          v-for="member in members" 
          :key="member.id"
          class="member-card"
        >
          <div class="member-avatar">
            <img v-if="member.avatar" :src="member.avatar" :alt="member.name" />
            <div v-else class="avatar-placeholder">
              {{ member.name.charAt(0).toUpperCase() }}
            </div>
          </div>
          <div class="member-info">
            <h3 class="member-name">{{ member.name }}</h3>
            <p class="member-role">{{ member.role }}</p>
            <div class="member-stats">
              <span class="stat-item">
                <svg class="stat-icon" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                </svg>
                {{ member.reviews }} 次评审
              </span>
              <span class="stat-item">
                <svg class="stat-icon" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                </svg>
                {{ member.projects }} 个项目
              </span>
            </div>
          </div>
          <div class="member-actions">
            <button class="action-btn" @click="viewMember(member)">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/>
              </svg>
            </button>
            <button class="action-btn" @click="messageMember(member)">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 协作项目 -->
    <div class="section">
      <h2 class="section-title">协作项目</h2>
      <div class="projects-list">
        <div 
          v-for="project in collaborativeProjects" 
          :key="project.id"
          class="project-item"
        >
          <div class="project-icon" :class="project.iconClass">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path :d="project.iconPath"/>
            </svg>
          </div>
          <div class="project-info">
            <h3 class="project-name">{{ project.name }}</h3>
            <p class="project-description">{{ project.description }}</p>
            <div class="project-members">
              <div class="member-avatars">
                <div 
                  v-for="(avatar, index) in project.memberAvatars" 
                  :key="index"
                  class="mini-avatar"
                  :style="{ backgroundImage: avatar ? `url(${avatar})` : 'none' }"
                >
                  {{ !avatar ? project.memberNames[index]?.charAt(0).toUpperCase() : '' }}
                </div>
              </div>
              <span class="member-count">+{{ project.totalMembers }} 成员</span>
            </div>
          </div>
          <div class="project-status">
            <span class="status-badge" :class="project.statusClass">
              {{ project.status }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const stats = ref({
  totalMembers: 8,
  totalProjects: 12,
  weeklyActivity: 156,
  pendingTasks: 5
})

const members = ref([
  {
    id: 1,
    name: '张三',
    role: '前端开发',
    reviews: 24,
    projects: 5,
    avatar: null
  },
  {
    id: 2,
    name: '李四',
    role: '后端开发',
    reviews: 32,
    projects: 8,
    avatar: null
  },
  {
    id: 3,
    name: '王五',
    role: '全栈开发',
    reviews: 18,
    projects: 4,
    avatar: null
  },
  {
    id: 4,
    name: '赵六',
    role: '测试工程师',
    reviews: 45,
    projects: 6,
    avatar: null
  },
  {
    id: 5,
    name: '钱七',
    role: 'DevOps',
    reviews: 12,
    projects: 3,
    avatar: null
  },
  {
    id: 6,
    name: '孙八',
    role: '产品经理',
    reviews: 8,
    projects: 10,
    avatar: null
  }
])

const collaborativeProjects = ref([
  {
    id: 1,
    name: 'backend-payment-api',
    description: '支付处理服务 API',
    iconClass: 'icon-blue',
    iconPath: 'M5 3a2 2 0 00-2 2v2a2 2 0 002 2h2a2 2 0 002-2V5a2 2 0 00-2-2H5zM5 11a2 2 0 00-2 2v2a2 2 0 002 2h2a2 2 0 002-2v-2a2 2 0 00-2-2H5zM11 5a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V5zM11 13a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z',
    memberAvatars: [null, null, null],
    memberNames: ['张三', '李四', '王五'],
    totalMembers: 5,
    status: '进行中',
    statusClass: 'status-active'
  },
  {
    id: 2,
    name: 'frontend-dashboard',
    description: '管理后台前端项目',
    iconClass: 'icon-purple',
    iconPath: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z',
    memberAvatars: [null, null],
    memberNames: ['张三', '赵六'],
    totalMembers: 3,
    status: '已完成',
    statusClass: 'status-completed'
  },
  {
    id: 3,
    name: 'mobile-app',
    description: '移动端应用开发',
    iconClass: 'icon-green',
    iconPath: 'M17 1.01L7 1c-1.1 0-2 .9-2 2v18c0 1.1.9 2 2 2h10c1.1 0 2-.9 2-2V3c0-1.1-.9-1.99-2-1.99zM17 19H7V5h10v14z',
    memberAvatars: [null, null, null, null],
    memberNames: ['王五', '钱七', '孙八', '李四'],
    totalMembers: 6,
    status: '进行中',
    statusClass: 'status-active'
  }
])

const inviteMember = () => {
  console.log('邀请成员')
  // TODO: 实现邀请功能
}

const viewMember = (member: any) => {
  console.log('查看成员:', member.name)
  // TODO: 实现查看成员详情
}

const messageMember = (member: any) => {
  console.log('发送消息:', member.name)
  // TODO: 实现消息功能
}
</script>

<style scoped>
.team-page {
  padding: 32px;
  color: #e5e7eb;
}

.team-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: white;
  margin-bottom: 4px;
}

.page-subtitle {
  font-size: 14px;
  color: #9ca3af;
}

.btn-invite {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: #6366f1;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-invite:hover {
  background: #5856eb;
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
  margin-bottom: 48px;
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
  background: rgba(99, 102, 241, 0.1);
  color: #818cf8;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 24px;
  height: 24px;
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

/* 区块 */
.section {
  margin-bottom: 48px;
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 20px;
}

/* 成员列表 */
.members-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.member-card {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  gap: 16px;
  transition: all 0.2s;
}

.member-card:hover {
  border-color: rgba(99, 102, 241, 0.5);
}

.member-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
}

.member-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #6366f1, #9333ea);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  color: white;
}

.member-info {
  flex: 1;
  min-width: 0;
}

.member-name {
  font-size: 16px;
  font-weight: 500;
  color: white;
  margin-bottom: 4px;
}

.member-role {
  font-size: 14px;
  color: #9ca3af;
  margin-bottom: 12px;
}

.member-stats {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #6b7280;
}

.stat-icon {
  width: 14px;
  height: 14px;
}

.member-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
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

/* 协作项目 */
.projects-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.project-item {
  background: #111827;
  border: 1px solid #1f2937;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  gap: 16px;
  align-items: center;
  transition: all 0.2s;
}

.project-item:hover {
  border-color: rgba(99, 102, 241, 0.5);
}

.project-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.project-icon svg {
  width: 24px;
  height: 24px;
}

.icon-blue {
  background: rgba(59, 130, 246, 0.1);
  color: #60a5fa;
}

.icon-purple {
  background: rgba(168, 85, 247, 0.1);
  color: #a78bfa;
}

.icon-green {
  background: rgba(34, 197, 94, 0.1);
  color: #34d399;
}

.project-info {
  flex: 1;
  min-width: 0;
}

.project-name {
  font-size: 16px;
  font-weight: 500;
  color: white;
  margin-bottom: 4px;
}

.project-description {
  font-size: 14px;
  color: #9ca3af;
  margin-bottom: 12px;
}

.project-members {
  display: flex;
  align-items: center;
  gap: 12px;
}

.member-avatars {
  display: flex;
  gap: -8px;
}

.mini-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: 2px solid #111827;
  background: linear-gradient(135deg, #6366f1, #9333ea);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 600;
  color: white;
  margin-left: -8px;
}

.mini-avatar:first-child {
  margin-left: 0;
}

.member-count {
  font-size: 12px;
  color: #6b7280;
}

.project-status {
  flex-shrink: 0;
}

.status-badge {
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.status-active {
  background: rgba(34, 197, 94, 0.1);
  color: #34d399;
}

.status-completed {
  background: rgba(99, 102, 241, 0.1);
  color: #818cf8;
}
</style>

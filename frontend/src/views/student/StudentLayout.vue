<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="logo">
        <span class="logo-icon">📝</span>
        在线考试系统
      </div>
      <div class="nav-label">学生端</div>
      <router-link to="/student"><el-icon><Reading /></el-icon>考试中心</router-link>
      <router-link to="/student/records"><el-icon><TrendCharts /></el-icon>成绩记录</router-link>
      <router-link to="/student/messages"><el-icon><Bell /></el-icon>站内信</router-link>
      <div class="sidebar-footer">
        <div class="user-info">
          <el-avatar :size="28" style="background: var(--success);">{{ auth.user?.realName?.charAt(0) }}</el-avatar>
          <span>{{ auth.user?.realName }}</span>
        </div>
        <el-button text size="small" style="color:#94a3b8" @click="auth.logout">退出</el-button>
      </div>
    </aside>
    <main class="main-panel">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { Bell, Reading, TrendCharts } from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
</script>

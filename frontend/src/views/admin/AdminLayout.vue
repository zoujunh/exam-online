<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="logo">
        <span class="logo-icon">📚</span>
        考试管理系统
      </div>
      <div class="nav-label">导航菜单</div>
      <router-link to="/admin"><el-icon><Files /></el-icon>考试管理</router-link>
      <router-link to="/admin/questions"><el-icon><Collection /></el-icon>题库管理</router-link>
      <router-link to="/admin/reviews"><el-icon><Checked /></el-icon>人工阅卷</router-link>
      <router-link to="/admin/users"><el-icon><UserFilled /></el-icon>考生管理</router-link>
      <div class="sidebar-footer">
        <div class="user-info">
          <el-avatar :size="28" style="background: var(--primary);">{{ auth.user?.realName?.charAt(0) }}</el-avatar>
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
import { Checked, Collection, Files, UserFilled } from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
</script>

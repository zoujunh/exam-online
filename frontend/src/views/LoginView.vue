<template>
  <main class="login-page">
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
    <div class="orb orb-3"></div>
    <section class="login-panel">
      <div class="brand-block">
        <h1>在线考试系统</h1>
        <p class="brand-sub">学生注册、在线答题、自动判分，一站式考试管理平台。</p>
        <div class="brand-features">
          <span><span class="feat-icon">✓</span> 题库分类管理，按需组卷</span>
          <span><span class="feat-icon">✓</span> 客观题自动判分，主观题人工阅卷</span>
          <span><span class="feat-icon">✓</span> 自动生成补考，站内信通知</span>
        </div>
      </div>
      <div class="login-form">
        <el-tabs v-model="activeTab" stretch>
          <el-tab-pane label="登录" name="login">
            <el-form :model="loginForm" @keyup.enter="handleLogin">
              <el-form-item>
                <el-input v-model="loginForm.username" size="large" prefix-icon="User" placeholder="手机号 / 管理员账号" maxlength="11" />
              </el-form-item>
              <el-form-item>
                <el-input v-model="loginForm.password" size="large" prefix-icon="Lock" type="password" show-password placeholder="密码" />
              </el-form-item>
              <el-form-item style="margin-bottom:0;">
                <el-button type="primary" size="large" :loading="loading" @click="handleLogin">登录</el-button>
              </el-form-item>
              <div class="demo-users">学生请使用 11 位手机号注册<br>管理员账号由系统维护人员分配</div>
            </el-form>
          </el-tab-pane>
          <el-tab-pane label="学生注册" name="register">
            <el-form :model="registerForm" @keyup.enter="handleRegister">
              <el-form-item>
                <el-input v-model="registerForm.realName" size="large" prefix-icon="Avatar" placeholder="姓名" />
              </el-form-item>
              <el-form-item>
                <el-input v-model="registerForm.username" size="large" prefix-icon="Iphone" placeholder="11 位手机号（登录账号）" maxlength="11" />
              </el-form-item>
              <el-form-item>
                <el-input v-model="registerForm.email" size="large" prefix-icon="Message" placeholder="邮箱（选填）" />
              </el-form-item>
              <el-form-item>
                <el-input v-model="registerForm.password" size="large" prefix-icon="Lock" type="password" show-password placeholder="密码，至少 6 位" />
              </el-form-item>
              <el-form-item style="margin-bottom:0;">
                <el-button type="primary" size="large" :loading="loading" @click="handleRegister">注册并登录</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const loading = ref(false)
const activeTab = ref('login')
const phonePattern = /^1\d{10}$/

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  realName: '',
  email: ''
})

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  if (loginForm.username !== 'admin' && !phonePattern.test(loginForm.username)) {
    ElMessage.warning('学生登录账号必须是 11 位手机号')
    return
  }
  loading.value = true
  try {
    await auth.login(loginForm)
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!phonePattern.test(registerForm.username)) {
    ElMessage.warning('请输入 11 位手机号')
    return
  }
  if (!registerForm.password || registerForm.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  loading.value = true
  try {
    registerForm.phone = registerForm.username
    await auth.register(registerForm)
    ElMessage.success('注册成功')
  } finally {
    loading.value = false
  }
}
</script>

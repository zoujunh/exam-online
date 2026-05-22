import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi } from '../api/exam'
import router from '../router'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('exam_token') || '',
    user: JSON.parse(localStorage.getItem('exam_user') || 'null')
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => ['ADMIN', 'TEACHER'].includes(state.user?.role)
  },
  actions: {
    async login(form) {
      const res = await loginApi(form)
      this.token = res.data.token
      this.user = res.data.user
      localStorage.setItem('exam_token', this.token)
      localStorage.setItem('exam_user', JSON.stringify(this.user))
      router.push(this.isAdmin ? '/admin' : '/student')
    },
    async register(form) {
      await registerApi(form)
      await this.login({ username: form.username, password: form.password })
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('exam_token')
      localStorage.removeItem('exam_user')
      router.push('/login')
    }
  }
})

import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LoginView from '../views/LoginView.vue'
import StudentLayout from '../views/student/StudentLayout.vue'
import StudentHome from '../views/student/StudentHome.vue'
import ExamRoom from '../views/student/ExamRoom.vue'
import RecordsView from '../views/student/RecordsView.vue'
import RecordDetail from '../views/student/RecordDetail.vue'
import MessageCenter from '../views/student/MessageCenter.vue'
import AdminLayout from '../views/admin/AdminLayout.vue'
import QuestionBank from '../views/admin/QuestionBank.vue'
import ExamManage from '../views/admin/ExamManage.vue'
import UserManage from '../views/admin/UserManage.vue'
import ReviewManage from '../views/admin/ReviewManage.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: LoginView },
  {
    path: '/student',
    component: StudentLayout,
    meta: { requiresAuth: true },
    children: [
      { path: '', component: StudentHome },
      { path: 'exam/:id', component: ExamRoom },
      { path: 'records', component: RecordsView },
      { path: 'records/:id', component: RecordDetail },
      { path: 'messages', component: MessageCenter }
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, adminOnly: true },
    children: [
      { path: '', component: ExamManage },
      { path: 'questions', component: QuestionBank },
      { path: 'users', component: UserManage },
      { path: 'reviews', component: ReviewManage }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return '/login'
  }
  if (to.meta.adminOnly && !auth.isAdmin) {
    return '/student'
  }
})

export default router

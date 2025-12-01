import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    redirect: '/dashboard',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人信息', requiresAuth: true }
      },
      // 学生模块
      {
        path: 'student/positions',
        name: 'StudentPositions',
        component: () => import('@/views/student/PositionList.vue'),
        meta: { title: '岗位列表', requiresAuth: true, role: 'STUDENT' }
      },
      {
        path: 'student/applications',
        name: 'StudentApplications',
        component: () => import('@/views/student/ApplicationList.vue'),
        meta: { title: '我的申请', requiresAuth: true, role: 'STUDENT' }
      },
      {
        path: 'student/reports',
        name: 'StudentReports',
        component: () => import('@/views/student/ReportList.vue'),
        meta: { title: '实习周报', requiresAuth: true, role: 'STUDENT' }
      },
      {
        path: 'student/news',
        name: 'StudentNews',
        component: () => import('@/views/student/NewsList.vue'),
        meta: { title: '招聘资讯', requiresAuth: true, role: 'STUDENT' }
      },
      {
        path: 'student/evaluations',
        name: 'StudentEvaluations',
        component: () => import('@/views/student/EvaluationManage.vue'),
        meta: { title: '评价导师', requiresAuth: true, role: 'STUDENT' }
      },
      // 导师模块
      {
        path: 'teacher/students',
        name: 'TeacherStudents',
        component: () => import('@/views/teacher/StudentManage.vue'),
        meta: { title: '学生管理', requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'teacher/plans',
        name: 'TeacherPlans',
        component: () => import('@/views/teacher/PlanManage.vue'),
        meta: { title: '实习计划', requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'teacher/news',
        name: 'TeacherNews',
        component: () => import('@/views/teacher/NewsManage.vue'),
        meta: { title: '新闻管理', requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'teacher/internship-confirm',
        name: 'TeacherInternshipConfirm',
        component: () => import('@/views/teacher/InternshipConfirm.vue'),
        meta: { title: '实习结束确认', requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'teacher/applications',
        name: 'TeacherApplications',
        component: () => import('@/views/teacher/ApplicationManage.vue'),
        meta: { title: '学生申请', requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'teacher/evaluations',
        name: 'TeacherEvaluations',
        component: () => import('@/views/teacher/EvaluationManage.vue'),
        meta: { title: '学生评价', requiresAuth: true, role: 'TEACHER' }
      },
      // 企业模块
      {
        path: 'company/info',
        name: 'CompanyInfo',
        component: () => import('@/views/company/CompanyInfo.vue'),
        meta: { title: '企业信息', requiresAuth: true, role: 'COMPANY' }
      },
      {
        path: 'company/positions',
        name: 'CompanyPositions',
        component: () => import('@/views/company/PositionManage.vue'),
        meta: { title: '岗位管理', requiresAuth: true, role: 'COMPANY' }
      },
      {
        path: 'company/applications',
        name: 'CompanyApplications',
        component: () => import('@/views/company/ApplicationManage.vue'),
        meta: { title: '求职申请', requiresAuth: true, role: 'COMPANY' }
      },
      {
        path: 'company/reports',
        name: 'CompanyReports',
        component: () => import('@/views/company/ReportManage.vue'),
        meta: { title: '学生周报', requiresAuth: true, role: 'COMPANY' }
      },
      // 管理员模块
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', requiresAuth: true, role: 'ADMIN' }
      },
      {
        path: 'admin/students',
        name: 'AdminStudents',
        component: () => import('@/views/admin/StudentManage.vue'),
        meta: { title: '学生管理', requiresAuth: true, role: 'ADMIN' }
      },
      {
        path: 'admin/companies',
        name: 'AdminCompanies',
        component: () => import('@/views/admin/CompanyManage.vue'),
        meta: { title: '企业管理', requiresAuth: true, role: 'ADMIN' }
      },
      {
        path: 'admin/positions',
        name: 'AdminPositions',
        component: () => import('@/views/admin/PositionManage.vue'),
        meta: { title: '岗位管理', requiresAuth: true, role: 'ADMIN' }
      },
      {
        path: 'admin/evaluations',
        name: 'AdminEvaluations',
        component: () => import('@/views/admin/EvaluationManage.vue'),
        meta: { title: '评价管理', requiresAuth: true, role: 'ADMIN' }
      },
      {
        path: 'admin/logs',
        name: 'AdminLogs',
        component: () => import('@/views/admin/LogManage.vue'),
        meta: { title: '操作日志', requiresAuth: true, role: 'ADMIN' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 白名单路由（不需要登录）
  const whiteList = ['/login']
  
  if (whiteList.includes(to.path)) {
    // 已登录用户访问登录页，跳转到首页
    if (userStore.token) {
      next('/dashboard')
      return
    }
    next()
    return
  }
  
  // 其他所有路由都需要登录
  if (!userStore.token) {
    next('/login')
    return
  }
  
  // 检查角色权限
  if (to.meta.role && userStore.userInfo?.roleCode !== to.meta.role) {
    next('/dashboard')
    return
  }
  
  next()
})

export default router


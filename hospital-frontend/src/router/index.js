/**
 * 路由配置文件
 * 定义所有页面路由，包括登录、注册和后台管理各功能页面
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '首页' }
      },
      /* 系统管理 */
      {
        path: 'system/user',
        name: 'UserManage',
        component: () => import('@/views/system/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('@/views/system/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/menu',
        name: 'MenuManage',
        component: () => import('@/views/system/MenuManage.vue'),
        meta: { title: '菜单管理' }
      },
      /* 科室管理 */
      {
        path: 'department',
        name: 'DepartmentManage',
        component: () => import('@/views/department/DepartmentManage.vue'),
        meta: { title: '科室管理' }
      },
      /* 医生管理 */
      {
        path: 'doctor',
        name: 'DoctorManage',
        component: () => import('@/views/doctor/DoctorManage.vue'),
        meta: { title: '医生管理' }
      },
      /* 排班管理 */
      {
        path: 'schedule',
        name: 'ScheduleManage',
        component: () => import('@/views/schedule/ScheduleManage.vue'),
        meta: { title: '排班管理' }
      },
      /* 预约挂号 */
      {
        path: 'appointment/online',
        name: 'AppointmentManage',
        component: () => import('@/views/appointment/AppointmentManage.vue'),
        meta: { title: '在线预约' }
      },
      {
        path: 'appointment/record',
        name: 'AppointmentList',
        component: () => import('@/views/appointment/AppointmentList.vue'),
        meta: { title: '挂号记录' }
      },
      /* 就诊管理 */
      {
        path: 'visit/waiting',
        name: 'WaitingManage',
        component: () => import('@/views/waiting/WaitingManage.vue'),
        meta: { title: '候诊管理' }
      },
      {
        path: 'visit/record',
        name: 'MedicalRecordManage',
        component: () => import('@/views/medical/MedicalRecordManage.vue'),
        meta: { title: '就诊记录' }
      },
      /* 处方管理 */
      {
        path: 'prescription',
        name: 'PrescriptionManage',
        component: () => import('@/views/prescription/PrescriptionManage.vue'),
        meta: { title: '处方管理' }
      },
      /* 药品管理 */
      {
        path: 'medicine',
        name: 'MedicineManage',
        component: () => import('@/views/medicine/MedicineManage.vue'),
        meta: { title: '药品管理' }
      },
      /* 收费管理 */
      {
        path: 'charge',
        name: 'ChargeManage',
        component: () => import('@/views/charge/ChargeManage.vue'),
        meta: { title: '收费管理' }
      },
      /* 个人中心 */
      {
        path: 'profile',
        name: 'ProfileManage',
        component: () => import('@/views/profile/ProfileManage.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 路由守卫：检查用户是否已登录
 * 未登录用户访问非公开页面时自动跳转到登录页
 */
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router

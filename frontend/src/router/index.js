import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'patents',
        name: 'Patents',
        component: () => import('@/views/patents/PatentList.vue'),
        meta: { title: '专利列表' }
      },
      {
        path: 'patents/:id',
        name: 'PatentDetail',
        component: () => import('@/views/patents/PatentDetail.vue'),
        meta: { title: '专利详情' }
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/Search.vue'),
        meta: { title: '高级检索' }
      },
      {
        path: 'review-tasks',
        name: 'ReviewTasks',
        component: () => import('@/views/review/ReviewTaskList.vue'),
        meta: { title: '审查任务' }
      },
      {
        path: 'review-tasks/:id',
        name: 'ReviewTaskDetail',
        component: () => import('@/views/review/ReviewTaskDetail.vue'),
        meta: { title: '任务详情' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 专利审查平台` : '专利审查资源信息共享平台'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router

import { createRouter, createWebHistory } from 'vue-router'

const Layout = () => import('@/layout/index.vue')

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' },
      },
      {
        path: 'platform',
        name: 'platform',
        component: () => import('@/views/platform/index.vue'),
        meta: { title: '平台接入', icon: 'Connection' },
      },
      {
        path: 'tasks',
        name: 'tasks',
        component: () => import('@/views/tasks/index.vue'),
        meta: { title: '学习任务', icon: 'List' },
      },
      {
        path: 'grades',
        name: 'grades',
        component: () => import('@/views/grades/index.vue'),
        meta: { title: '成绩与学习', icon: 'DataAnalysis' },
      },
      {
        path: 'analysis',
        name: 'analysis',
        component: () => import('@/views/analysis/index.vue'),
        meta: { title: 'AI 智能分析', icon: 'MagicStick' },
      },
      {
        path: 'awards',
        name: 'awards',
        component: () => import('@/views/awards/index.vue'),
        meta: { title: '电子奖状', icon: 'Trophy' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', public: true },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 登录守卫
router.beforeEach((to) => {
  const token = localStorage.getItem('token')

  if (!to.meta.public && !token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && token) {
    return { name: 'dashboard' }
  }

  document.title = '成长记 · 家庭学习管家'
})

export default router

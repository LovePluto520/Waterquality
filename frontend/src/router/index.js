import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/RegisterNew.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/data-query',
    name: 'DataQuery',
    component: () => import('../views/DataQuery.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/test',
    name: 'TestPage',
    component: () => import('../views/TestPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/visualization',
    name: 'Visualization',
    component: () => import('../views/Visualization.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/batch-download',
    name: 'BatchDownload',
    component: () => import('../views/BatchDownload.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/system-management',
    name: 'SystemManagement',
    component: () => import('../views/SystemManagement.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userStr = localStorage.getItem('user')
  let user = null
  if (userStr) {
    user = JSON.parse(userStr)
  }

  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.meta.requiresAdmin && (!user || user.role !== 'ADMIN')) {
    next('/home')
  } else {
    next()
  }
})

export default router
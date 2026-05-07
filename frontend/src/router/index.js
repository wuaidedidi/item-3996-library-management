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
    component: () => import('../views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'books',
        name: 'BookList',
        component: () => import('../views/BookList.vue'),
        meta: { title: '图书检索' }
      },
      {
        path: 'admin/books',
        name: 'BookManagement',
        component: () => import('../views/BookManagement.vue'),
        meta: { title: '图书管理', requiresAdmin: true }
      },
      {
        path: 'admin/users',
        name: 'UserManagement',
        component: () => import('../views/UserManagement.vue'),
        meta: { title: '用户管理', requiresAdmin: true }
      },
      {
        path: 'admin/borrows',
        name: 'BorrowManagement',
        component: () => import('../views/BorrowManagement.vue'),
        meta: { title: '借阅管理', requiresAdmin: true }
      },
      {
        path: 'my/borrows',
        name: 'BorrowHistory',
        component: () => import('../views/BorrowHistory.vue'),
        meta: { title: '我的借阅' }
      },
      {
        path: 'my/profile',
        name: 'PersonalCenter',
        component: () => import('../views/PersonalCenter.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')

  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && user?.role !== 'ADMIN') {
    next('/dashboard')
    return
  }

  if ((to.path === '/login' || to.path === '/register') && token) {
    next('/dashboard')
    return
  }

  next()
})

export default router

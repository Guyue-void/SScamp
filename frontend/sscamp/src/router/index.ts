import { createRouter, createWebHistory } from 'vue-router'
import PaymentSuccess from '../views/PaymentSuccess.vue';
const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/market',
    name: 'Market',
    component: () => import('../views/Market.vue')
  },
  {
    path: '/account/:id',
    name: 'AccountDetail',
    component: () => import('../views/AccountDetail.vue'),
    props: true
  },
  {
    path: '/publish',
    name: 'Publish',
    component: () => import('../views/PublishAccount.vue')
  },
  {
    path: '/payment-success',
    name: 'PaymentSuccess',
    component: PaymentSuccess // 确保组件被正确引入
  },
  {
    path: '/personal',
    name: 'Personal',
    component: () => import('../views/PersonalCenter.vue'),  // 使用相对路径
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const publicPages = ['/', '/login', '/register']
  const authRequired = !publicPages.includes(to.path)
  const token = localStorage.getItem('token')

  if (authRequired && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
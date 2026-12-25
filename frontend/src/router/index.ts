import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '../layout/AppLayout.vue'
import { clearAuthStorage, getToken, isTokenExpired } from '../utils/authStorage'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/LoginView.vue'),
      meta: {
        title: '登录',
        public: true
      }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/RegisterView.vue'),
      meta: {
        title: '注册',
        public: true
      }
    },
    {
      path: '/',
      component: AppLayout,
      redirect: '/dashboard',
      meta: {
        requiresAuth: true
      },
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('../views/DashboardView.vue'),
          meta: {
            title: '系统首页'
          }
        },
        {
          path: 'users',
          name: 'Users',
          component: () => import('../views/UserView.vue'),
          meta: {
            title: '用户管理'
          }
        },
        {
          path: 'knowledge-bases',
          name: 'KnowledgeBases',
          component: () => import('../views/KnowledgeBaseView.vue'),
          meta: {
            title: '知识库管理'
          }
        },
        {
          path: 'documents',
          name: 'Documents',
          component: () => import('../views/DocumentView.vue'),
          meta: {
            title: '文档管理'
          }
        },
        {
          path: 'chat',
          name: 'RagChat',
          component: () => import('../views/RagChatView.vue'),
          meta: {
            title: '智能问答RAG'
          }
        }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const token = getToken()
  const hasValidToken = Boolean(token) && !isTokenExpired(token)
  if (token && !hasValidToken) {
    clearAuthStorage()
  }

  if (to.meta.public) {
    if (hasValidToken) {
      return { path: '/dashboard' }
    }
    return true
  }

  if (!hasValidToken) {
    return {
      path: '/login',
      query: to.fullPath && to.fullPath !== '/' ? { redirect: to.fullPath } : {}
    }
  }
  return true
})

export default router

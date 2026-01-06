import { createRouter, createWebHistory } from 'vue-router'
import { parseJwt } from '../utils/jwt'
import request from '../utils/request'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
        path: '/',
        name: 'login',
        component: () => import('../views/LoginView.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/register',
        name: 'register',
        component: () => import('../views/RegisterView.vue'),
        meta: { requiresAuth: false }
    },
    {
          path: '/admin',
          name: 'admin',
          component: () => import('../views/AdminView.vue'),
          meta: { requiresAuth: true, requiresAdmin: true }
    },
      {
          path: '/MyInfoView',
          name: 'MyInfo',
          component: () => import('../views/MyInfoView.vue'),
          props: true,
          meta: { requiresAuth: true }

      },
      {
          path: '/post-page',
          name: 'postPage',
          component: () => import('../views/PostPage.vue'),
          meta: { requiresAuth: true }
      },
      {
          path: '/post/:id',
          name: 'PostDetail',
          component: () => import('@/views/PostDetailPage.vue'),
          meta: { requiresAuth: true }
      },
      {
          path: '/my-posts',
          name: 'MyPosts',
          component: () => import('../views/MyPostsPage.vue'),
          meta: { requiresAuth: true }
      },
      {
          path: '/search',
          name: 'SearchResult',
          component: () => import('@/views/SearchResultPage.vue'),
          meta: { requiresAuth: true }
      },
      {
          path: '/user/:userId/posts',
          name: 'userPosts',
          component: () => import('../views/UserPostsPage.vue'),
          meta: { requiresAuth: true }
      },
      {
          path: '/gameHall',
          name: 'GameHall',
          component: () => import('@/views/GameHall.vue'),
          meta: { requiresAuth: true }
      },
      {
                path: '/onlineGame',
                name: 'OnlineGame',
                component: () => import('@/views/OnlineGame.vue'),
                meta: { requiresAuth: true }
      },
    {
        path: '/chat',
        name: 'ChatMain',
        component: () => import('../views/ChatView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/home',
        name: 'home',
        component: () => import('../views/HomeView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/setup',
        name: 'setup',
        component: () => import('../views/SetupView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/player/:id',
        name: 'player',
        component: () => import('../views/PlayerHandView.vue'),
        meta: { requiresAuth: true },
        props: true
    },
    {
              path: '/replay',
              name: 'Replay',
              component: () => import('../views/ReplayView.vue'), // 对应刚才创建的文件
              meta: { requiresAuth: true }
    },
    {
        path: '/game',
        name: 'game',
        component: () => import('../views/GameView.vue'),
        meta: { requiresAuth: true }
    }
  ]
})

router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  const { isValid, role } = token ? parseJwt(token) : { isValid: false, role: null }

  if (to.name === 'login' || to.name === 'register') {
    if (token && isValid) {
      if (role === 'ADMIN') {
        next({ name: 'admin' })
      } else {
        next({ name: 'ChatMain' })
      }
    } else {
      if (token && !isValid) {
        localStorage.removeItem('token')
        localStorage.removeItem('username')
      }
      next()
    }
  }
    else if (to.meta.requiresAdmin) {
    if (token && isValid && role === 'ADMIN') {
      next()
    } else {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      ElMessage.error('无管理员权限')
      next({ name: 'login' })
    }
  }

   else if (to.meta.requiresAuth) {
    if (token && isValid) {
      next()
    } else {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      next({ name: 'login' })
    }

  } else {
    next()
  }
})

export default router
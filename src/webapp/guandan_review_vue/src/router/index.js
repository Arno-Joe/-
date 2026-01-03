import { createRouter, createWebHistory } from 'vue-router'
import { parseJwt } from '../utils/jwt'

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
          path: '/search',
          name: 'SearchResult',
          component: () => import('@/views/SearchResultPage.vue')
      },
      {
          path: '/user/:userId/posts',
          name: 'userPosts',
          component: () => import('../views/UserPostsPage.vue'),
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
        path: '/game',
        name: 'game',
        component: () => import('../views/GameView.vue'),
        meta: { requiresAuth: true }
    }
  ]
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const { isValid } = token ? parseJwt(token) : { isValid: false }

  if (to.name === 'login' || to.name === 'register') {
    if (token && isValid) {
      next({ name: 'ChatMain' })
    } else {
      if (token && !isValid) localStorage.removeItem('token')
      next()
    }
  } else if (to.meta.requiresAuth) {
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
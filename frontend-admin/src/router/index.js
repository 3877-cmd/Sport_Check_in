import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../layout/Index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue')
      },
      {
        path: 'banner',
        name: 'Banner',
        component: () => import('../views/banner/Index.vue')
      },
      {
        path: 'news',
        name: 'News',
        component: () => import('../views/news/Index.vue')
      },
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('../views/notice/Index.vue')
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('../views/user/Index.vue')
      },
      {
        path: 'sport-type',
        name: 'SportType',
        component: () => import('../views/sport-type/Index.vue')
      },
      {
        path: 'sport-record',
        name: 'SportRecord',
        component: () => import('../views/sport-record/Index.vue')
      },
      {
        path: 'points',
        name: 'Points',
        component: () => import('../views/points/Index.vue')
      },
      {
        path: 'level-rule',
        name: 'LevelRule',
        component: () => import('../views/level-rule/Index.vue')
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue')
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 修复重复导航错误
const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated') {
      return Promise.reject(err)
    }
  })
}

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router


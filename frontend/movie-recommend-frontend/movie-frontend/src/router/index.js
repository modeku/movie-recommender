import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Detail from '../views/Detail.vue'
import UserCenter from '../views/UserCenter.vue'
import Genre from '../views/Genre.vue'
import CategoryHome from '../views/CategoryHome.vue'
import Search from '../views/Search.vue'
import AiRecommend from '../views/Recommend.vue'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/login', name: 'Login', component: Login },
  { path: '/register', name: 'Register', component: Register },
  { path: '/detail/:id', name: 'Detail', component: Detail },
  { path: '/user', name: 'UserCenter', component: UserCenter },
  { path: '/genre', name: 'Genre', component: Genre },
  { path: '/category', name: 'CategoryHome', component: CategoryHome },
  { path: '/search', name: 'Search', component: Search },
  { path: '/airecommend', name: 'AiRecommend', component: AiRecommend }
]

const router = createRouter({
  history: createWebHistory(),
  routes,

  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// ==AI 推荐登录拦截（sessionStorage 版本）===
router.beforeEach((to, from, next) => {
  const userId = sessionStorage.getItem('userId')

  if (to.path === '/airecommend') {
    if (!userId) {
      const confirmTip = window.confirm('AI 个性化推荐需要登录后使用，是否前往登录？')
      if (confirmTip) {
        next('/login')
      } else {
        next(false)
      }
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
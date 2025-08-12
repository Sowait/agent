import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import Devices from '../views/Devices.vue'
import Scenes from '../views/Scenes.vue'
import Stats from '../views/Stats.vue'
import Logs from '../views/Logs.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { 
    path: '/home', 
    component: Layout,
    children: [
      { path: '', component: Dashboard },
      { path: 'devices', component: Devices },
      { path: 'scenes', component: Scenes },
      { path: 'stats', component: Stats },
      { path: 'logs', component: Logs }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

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
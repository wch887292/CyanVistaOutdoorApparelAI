import { createRouter, createWebHistory } from 'vue-router'
import ChatView from '@/views/ChatView.vue'
import KnowledgeView from '@/views/KnowledgeView.vue'
import LoginView from '@/views/LoginView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/chat' },
    { path: '/login', name: 'Login', component: LoginView },
    { path: '/chat', name: 'Chat', component: ChatView },
    { path: '/knowledge', name: 'Knowledge', component: KnowledgeView },
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('otllm_token')
  if (to.path !== '/login' && !token) {
    return '/login'
  }
  if (to.path === '/login' && token) {
    return '/chat'
  }
})

export default router

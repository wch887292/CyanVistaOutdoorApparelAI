<template>
  <div class="min-h-screen bg-gray-50 flex flex-col">
    <!-- 顶部导航 -->
    <header class="bg-white border-b border-gray-200 px-6 py-3 flex items-center justify-between shrink-0">
      <div class="flex items-center gap-3">
        <div class="w-8 h-8 bg-primary-600 rounded-lg flex items-center justify-center">
          <span class="text-white font-bold text-sm">户外</span>
        </div>
        <div>
          <h1 class="font-semibold text-gray-900 text-base">户纺智芯大模型</h1>
          <p class="text-xs text-gray-500">OutdoorTextile-LLM · V3.0 MVP</p>
        </div>
      </div>
      <nav class="flex items-center gap-1 bg-gray-100 rounded-lg p-1">
        <router-link to="/chat"
          class="px-4 py-1.5 rounded-md text-sm font-medium transition-all"
          :class="$route.path === '/chat' ? 'bg-white text-gray-900 shadow-sm' : 'text-gray-600 hover:text-gray-900'">
          💬 AI 对话
        </router-link>
        <router-link to="/knowledge"
          class="px-4 py-1.5 rounded-md text-sm font-medium transition-all"
          :class="$route.path === '/knowledge' ? 'bg-white text-gray-900 shadow-sm' : 'text-gray-600 hover:text-gray-900'">
          📚 知识库
        </router-link>
      </nav>
      <div class="flex items-center gap-3">
        <div v-if="authStore.isAuthenticated" class="flex items-center gap-2 text-xs text-gray-600">
          <span class="px-2 py-1 bg-gray-100 rounded-md">{{ authStore.username }}</span>
          <button @click="authStore.logout"
            class="px-2 py-1 text-gray-500 hover:text-red-600 transition-colors">退出</button>
        </div>
        <div class="hidden sm:block text-xs text-gray-400">
          晋江市飞虹智科技企业管理有限公司
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="flex-1 overflow-hidden">
      <router-view />
    </main>

    <!-- 页脚 -->
    <footer class="bg-white border-t border-gray-100 px-6 py-2 text-center text-xs text-gray-400 shrink-0">
      飞扬企源研发中心 · 负责人：吴赐虹 · 户纺智芯大模型 OutdoorTextile-LLM V3.0
    </footer>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useChatStore } from '@/stores/chat'
import { useAuthStore } from '@/stores/auth'

const chatStore = useChatStore()
const authStore = useAuthStore()
onMounted(() => {
  chatStore.loadSessions()
})
</script>

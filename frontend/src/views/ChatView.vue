<template>
  <div class="flex h-full">
    <!-- 左侧会话列表 -->
    <aside class="w-64 bg-white border-r border-gray-200 flex flex-col shrink-0">
      <div class="p-3 border-b border-gray-100">
        <button class="btn-primary w-full flex items-center justify-center gap-2"
                @click="handleNewChat">
          <span class="text-lg">+</span> 新建对话
        </button>
      </div>
      <div class="flex-1 overflow-y-auto p-2">
        <div v-for="session in chatStore.sessions" :key="session.id"
             class="group flex items-center gap-2 px-3 py-2.5 rounded-lg cursor-pointer mb-1 transition-all"
             :class="chatStore.currentSessionId === session.id ? 'bg-primary-50 border border-primary-200' : 'hover:bg-gray-50 border border-transparent'"
             @click="chatStore.selectSession(session.id)">
          <span class="text-base">💬</span>
          <div class="flex-1 min-w-0">
            <div class="text-sm font-medium text-gray-800 truncate">{{ session.title }}</div>
            <div class="text-xs text-gray-400">{{ session.messageCount }} 条消息</div>
          </div>
          <button class="opacity-0 group-hover:opacity-100 text-gray-400 hover:text-red-500 transition-all"
                  @click.stop="chatStore.deleteSession(session.id)">
            ✕
          </button>
        </div>
        <div v-if="chatStore.sessions.length === 0" class="text-center py-8 text-sm text-gray-400">
          暂无对话记录
        </div>
      </div>
    </aside>

    <!-- 右侧对话区 -->
    <section class="flex-1 flex flex-col min-w-0">
      <!-- 消息列表 -->
      <div ref="messageContainer" class="flex-1 overflow-y-auto p-4 space-y-4">
        <div v-if="chatStore.messages.length === 0" class="flex-1 flex flex-col items-center justify-center text-center py-16">
          <div class="w-16 h-16 bg-primary-100 rounded-2xl flex items-center justify-center mb-4">
            <span class="text-3xl">🤖</span>
          </div>
          <h2 class="text-lg font-semibold text-gray-800 mb-2">欢迎使用户纺智芯大模型</h2>
          <p class="text-sm text-gray-500 max-w-md">
            基于服饰户外行业知识库的垂直AI助手，支持面料性能查询、工艺标准检索、供应链分析等。
            <br>AI输出仅供决策参考，重要参数需人工复核。
          </p>
          <div class="flex flex-wrap gap-2 mt-6 justify-center">
            <button v-for="q in quickQuestions" :key="q"
                    class="px-3 py-1.5 bg-white border border-gray-200 rounded-full text-xs text-gray-600 hover:border-primary-300 hover:text-primary-600 transition-all"
                    @click="sendMessage(q)">
              {{ q }}
            </button>
          </div>
        </div>

        <div v-for="msg in chatStore.messages" :key="msg.id"
             class="flex gap-3 fade-in"
             :class="msg.role === 'user' ? 'flex-row-reverse' : ''">
          <!-- 头像 -->
          <div class="w-8 h-8 rounded-full flex items-center justify-center shrink-0 text-sm"
               :class="msg.role === 'user' ? 'bg-primary-600 text-white' : 'bg-blue-100 text-blue-700'">
            {{ msg.role === 'user' ? '我' : 'AI' }}
          </div>
          <!-- 消息气泡 -->
          <div class="max-w-[75%]">
            <div class="px-4 py-3 rounded-2xl text-sm leading-relaxed whitespace-pre-wrap"
                 :class="msg.role === 'user'
                   ? 'bg-primary-600 text-white rounded-tr-sm'
                   : 'bg-white border border-gray-100 text-gray-800 rounded-tl-sm shadow-sm'">
              {{ msg.content }}
            </div>
            <!-- 来源引用 -->
            <div v-if="msg.sources && msg.role === 'assistant'" class="mt-1 text-xs text-gray-400 px-1">
              📄 来源：{{ msg.sources }}
            </div>
            <div class="text-xs text-gray-300 px-1 mt-0.5">
              {{ formatTime(msg.createdAt) }}
            </div>
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="chatStore.isLoading" class="flex gap-3">
          <div class="w-8 h-8 rounded-full bg-blue-100 text-blue-700 flex items-center justify-center text-sm shrink-0">AI</div>
          <div class="bg-white border border-gray-100 rounded-2xl rounded-tl-sm px-4 py-3 shadow-sm">
            <div class="flex gap-1">
              <span class="typing-dot w-2 h-2 bg-gray-400 rounded-full inline-block"></span>
              <span class="typing-dot w-2 h-2 bg-gray-400 rounded-full inline-block"></span>
              <span class="typing-dot w-2 h-2 bg-gray-400 rounded-full inline-block"></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="border-t border-gray-200 bg-white p-4 shrink-0">
        <div class="flex gap-3 max-w-4xl mx-auto">
          <textarea
            v-model="inputMessage"
            class="input-field flex-1 resize-none"
            rows="3"
            placeholder="输入您的行业问题，如：冲锋衣压胶工艺标准是什么？"
            @keydown.enter.prevent="handleSend"
            :disabled="chatStore.isLoading"
          ></textarea>
          <button class="btn-primary self-end px-6" @click="handleSend" :disabled="!inputMessage.trim() || chatStore.isLoading">
            发送
          </button>
        </div>
        <div class="text-center mt-2 text-xs text-gray-400">
          ⚠️ AI生成内容仅供参考，重要决策请人工复核 · 户纺智芯大模型 V3.0
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, watch } from 'vue'
import { useChatStore } from '@/stores/chat'

const chatStore = useChatStore()
const inputMessage = ref('')
const messageContainer = ref<HTMLElement>()

const quickQuestions = [
  '冲锋衣压胶工艺标准是什么？',
  'GORE-TEX面料的防水透湿性能参数？',
  '户外冲锋衣面料选型建议',
  'DWR防泼水处理工艺要点',
]

onMounted(async () => {
  await chatStore.loadSessions()
})

async function handleSend() {
  const content = inputMessage.value.trim()
  if (!content) return
  inputMessage.value = ''
  await sendMessage(content)
}

async function sendMessage(content: string) {
  await chatStore.sendMessage(content)
  await nextTick()
  scrollToBottom()
}

function scrollToBottom() {
  if (messageContainer.value) {
    messageContainer.value.scrollTop = messageContainer.value.scrollHeight
  }
}

function formatTime(time: string) {
  return new Date(time).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

function handleNewChat() {
  chatStore.createSession()
  chatStore.currentSessionId = null
  chatStore.messages = []
}

watch(() => chatStore.messages, () => {
  nextTick(scrollToBottom)
}, { deep: true })
</script>

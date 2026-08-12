import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/api'
import type { ChatMessage } from '@/types'

export const useChatStore = defineStore('chat', () => {
  const sessions = ref<any[]>([])
  const currentSessionId = ref<number | null>(null)
  const messages = ref<ChatMessage[]>([])
  const isLoading = ref(false)

  async function loadSessions() {
    const res = await api.get('/chat/sessions')
    sessions.value = res
  }

  async function createSession(title?: string, category?: string) {
    const res = await api.post('/chat/session', { title: title || '新对话', category })
    await loadSessions()
    return res
  }

  async function selectSession(id: number) {
    currentSessionId.value = id
    const res = await api.get(`/chat/session/${id}/messages`)
    messages.value = res
  }

  async function sendMessage(content: string, category?: string) {
    isLoading.value = true
    try {
      const res = await api.post('/chat/send', {
        sessionId: currentSessionId.value || undefined,
        message: content,
        category,
        enableRag: true,
        topK: 3
      })
      const data = res
      messages.value.push({
        id: messages.value.length + 1,
        role: 'user',
        content,
        createdAt: new Date().toISOString()
      })
      messages.value.push({
        id: messages.value.length + 1,
        role: 'assistant',
        content: data.answer,
        sources: data.sourceContent,
        createdAt: new Date().toISOString()
      })
      if (!currentSessionId.value) {
        currentSessionId.value = data.sessionId
        await loadSessions()
      }
      return data
    } finally {
      isLoading.value = false
    }
  }

  async function deleteSession(id: number) {
    await api.delete(`/chat/session/${id}`)
    if (currentSessionId.value === id) {
      currentSessionId.value = null
      messages.value = []
    }
    await loadSessions()
  }

  return { sessions, currentSessionId, messages, isLoading, loadSessions, createSession, selectSession, sendMessage, deleteSession }
})

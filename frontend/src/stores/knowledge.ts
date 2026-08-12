import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/api'
import type { KnowledgeDoc } from '@/types'

export const useKnowledgeStore = defineStore('knowledge', () => {
  const docs = ref<KnowledgeDoc[]>([])
  const isUploading = ref(false)

  async function loadDocs() {
    const res = await api.get('/knowledge/list')
    docs.value = res
  }

  async function uploadFile(file: File, name: string, category: string) {
    isUploading.value = true
    try {
      const formData = new FormData()
      formData.append('file', file)
      formData.append('name', name)
      formData.append('category', category)
      const res = await api.post('/knowledge/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      await loadDocs()
      return res
    } finally {
      isUploading.value = false
    }
  }

  async function deleteDoc(id: number) {
    await api.delete(`/knowledge/${id}`)
    await loadDocs()
  }

  return { docs, isUploading, loadDocs, uploadFile, deleteDoc }
})

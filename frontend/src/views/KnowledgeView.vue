<template>
  <div class="h-full flex flex-col bg-gray-50">
    <div class="px-6 py-4 bg-white border-b border-gray-200">
      <h2 class="text-lg font-semibold text-gray-900">知识库管理</h2>
      <p class="text-sm text-gray-500 mt-1">上传行业文档，构建RAG知识库（PDF/Word/Excel）</p>
    </div>

    <div class="flex-1 overflow-y-auto p-6">
      <div class="max-w-4xl mx-auto space-y-6">
        <!-- 上传卡片 -->
        <div class="glass-card p-6">
          <h3 class="font-medium text-gray-800 mb-4">上传文档</h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">文档名称</label>
              <input v-model="uploadName" class="input-field" placeholder="如：冲锋衣生产工艺规范" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">分类</label>
              <select v-model="uploadCategory" class="input-field">
                <option v-for="c in categories" :key="c.value" :value="c.value">{{ c.label }}</option>
              </select>
            </div>
          </div>
          <div class="mt-4">
            <label class="flex flex-col items-center justify-center w-full h-32 border-2 border-dashed border-gray-300 rounded-lg cursor-pointer hover:border-primary-400 transition-colors">
              <span class="text-3xl mb-2">📄</span>
              <span class="text-sm text-gray-500">点击选择文件或拖拽到此处</span>
              <span class="text-xs text-gray-400 mt-1">支持 PDF / Word / Excel，单文件最大 50MB</span>
              <input type="file" class="hidden" accept=".pdf,.doc,.docx,.xls,.xlsx" @change="handleFileChange" />
            </label>
          </div>
          <div v-if="selectedFile" class="mt-3 flex items-center gap-2 text-sm text-gray-600">
            <span>📎</span>
            <span class="flex-1 truncate">{{ selectedFile.name }}</span>
            <span class="text-gray-400">{{ formatSize(selectedFile.size) }}</span>
          </div>
          <button class="btn-primary mt-4 w-full" @click="handleUpload" :disabled="!selectedFile || knowledgeStore.isUploading">
            {{ knowledgeStore.isUploading ? '上传解析中...' : '上传并入库' }}
          </button>
        </div>

        <!-- 文档列表 -->
        <div class="glass-card p-6">
          <h3 class="font-medium text-gray-800 mb-4">已入库文档</h3>
          <div v-if="knowledgeStore.docs.length === 0" class="text-center py-8 text-sm text-gray-400">
            暂无文档，请先上传
          </div>
          <div v-else class="space-y-3">
            <div v-for="doc in knowledgeStore.docs" :key="doc.id"
                 class="flex items-center gap-4 p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors">
              <span class="text-2xl">{{ fileTypeIcon(doc.fileType) }}</span>
              <div class="flex-1 min-w-0">
                <div class="font-medium text-gray-800 text-sm truncate">{{ doc.name }}</div>
                <div class="text-xs text-gray-400 mt-0.5">
                  {{ doc.fileType.toUpperCase() }} · {{ formatSize(doc.fileSize || 0) }}
                  · {{ doc.category || '未分类' }}
                  · {{ formatDate(doc.createdAt) }}
                </div>
              </div>
              <span class="tag" :class="doc.status === 'completed' ? 'bg-green-50 text-green-700 border-green-200' : 'bg-red-50 text-red-700 border-red-200'">
                {{ doc.status === 'completed' ? '✅ 已入库' : '❌ 失败' }}
              </span>
              <button class="text-red-400 hover:text-red-600 text-sm transition-colors" @click="knowledgeStore.deleteDoc(doc.id)">删除</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useKnowledgeStore } from '@/stores/knowledge'

const knowledgeStore = useKnowledgeStore()
const uploadName = ref('')
const uploadCategory = ref('')
const selectedFile = ref<File | null>(null)

const categories = [
  { value: '', label: '请选择分类' },
  { value: '研发设计', label: '研发设计' },
  { value: '生产工艺', label: '生产工艺' },
  { value: '供应链', label: '供应链' },
  { value: '场景应用', label: '场景应用' },
  { value: '营销销售', label: '营销销售' },
  { value: '跨境合规', label: '跨境合规' },
  { value: '企业经营', label: '企业经营' },
]

onMounted(() => knowledgeStore.loadDocs())

function handleFileChange(e: Event) {
  const target = e.target as HTMLInputElement
  selectedFile.value = target.files?.[0] || null
  if (selectedFile.value && !uploadName.value) {
    uploadName.value = selectedFile.value.name.replace(/\.[^/.]+$/, '')
  }
}

async function handleUpload() {
  if (!selectedFile.value) return
  await knowledgeStore.uploadFile(selectedFile.value, uploadName.value, uploadCategory.value)
  selectedFile.value = null
  uploadName.value = ''
  uploadCategory.value = ''
}

function fileTypeIcon(ext: string) {
  const map: Record<string, string> = { pdf: '📕', doc: '📘', docx: '📘', xls: '📗', xlsx: '📗' }
  return map[ext] || '📄'
}

function formatSize(bytes: number) {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  let size = bytes
  while (size >= 1024 && i < units.length - 1) { size /= 1024; i++ }
  return size.toFixed(1) + ' ' + units[i]
}

function formatDate(dateStr: string) {
  return new Date(dateStr).toLocaleDateString('zh-CN')
}
</script>

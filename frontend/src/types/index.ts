export interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  content: string
  sources?: string
  createdAt: string
}

export interface Session {
  id: number
  title: string
  category: string
  createdAt: string
  messageCount: number
}

export interface KnowledgeDoc {
  id: number
  name: string
  fileType: string
  fileSize: number
  category: string
  chunkCount: number
  status: string
  errorMsg?: string
  createdAt: string
}

export const CATEGORIES = [
  { value: '', label: '全部' },
  { value: '研发设计', label: '研发设计' },
  { value: '生产工艺', label: '生产工艺' },
  { value: '供应链', label: '供应链' },
  { value: '场景应用', label: '场景应用' },
  { value: '营销销售', label: '营销销售' },
  { value: '跨境合规', label: '跨境合规' },
  { value: '企业经营', label: '企业经营' },
] as const

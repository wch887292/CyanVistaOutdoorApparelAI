import axios from 'axios'

// 后端统一返回 ApiResponse<T> = { code, message, data }
// 响应拦截器自动解包，使调用方直接拿到内层 data（运行时已解包）
// 以下 get/post/delete 包装仅做类型转换，避免 axios 默认 AxiosResponse 类型干扰
const http = axios.create({
  baseURL: '/api',
  timeout: 60000
})

// 请求拦截器：自动附加 JWT
http.interceptors.request.use(config => {
  const token = localStorage.getItem('otllm_token')
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  response => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body && 'data' in body) {
      return body.data
    }
    return body
  },
  error => {
    const status = error.response?.status
    if (status === 401) {
      localStorage.removeItem('otllm_token')
      localStorage.removeItem('otllm_user')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    console.error('API Error:', error.response?.data || error.message)
    return Promise.reject(error)
  }
)

export function get<T = any>(url: string, config?: any): Promise<T> {
  return http.get(url, config) as unknown as Promise<T>
}

export function post<T = any>(url: string, data?: any, config?: any): Promise<T> {
  return http.post(url, data, config) as unknown as Promise<T>
}

export function del<T = any>(url: string, config?: any): Promise<T> {
  return http.delete(url, config) as unknown as Promise<T>
}

export default { get, post, delete: del }

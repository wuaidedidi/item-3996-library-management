import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const recentMessages = new Set()

const showError = (message) => {
  if (!message || recentMessages.has(message)) return
  recentMessages.add(message)
  setTimeout(() => recentMessages.delete(message), 2000)
  ElMessage.error({ message, grouping: true })
}

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      showError(res.message || '请求失败')
      const error = new Error(res.message)
      error._isBusinessError = true
      return Promise.reject(error)
    }
    return res
  },
  (error) => {
    if (error._isBusinessError) {
      return Promise.reject(error)
    }

    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        showError('登录已过期，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
      } else if (status === 403) {
        showError(data?.message || '无权限执行此操作')
      } else if (status === 400) {
        showError(data?.message || '请求参数错误')
      } else {
        showError(data?.message || '服务器错误，请稍后重试')
      }
    } else if (error.code === 'ECONNABORTED') {
      showError('请求超时，请稍后重试')
    } else {
      showError('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default request

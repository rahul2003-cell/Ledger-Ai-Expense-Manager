import axios from 'axios'

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8095'

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
})

export const expenseApi = {
  create: (payload) => api.post('/api/expenses', payload),
  getAll: () => api.get('/api/expenses'),
  summary: () => api.get('/api/expenses/summary'),
  extractReceipt: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/api/expenses/extract-receipt', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
}

export const chatApi = {
  ask: (message) => api.post('/api/chat', { message }),
}

export default api

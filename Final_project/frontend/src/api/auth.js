import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 5000
})

export const login = (data) => {
  return api.post('/public/auth/login', data)
}

export const register = (data) => {
  return api.post('/public/auth/register', data)
}

export default api

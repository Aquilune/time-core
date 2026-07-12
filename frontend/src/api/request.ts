import axios from 'axios'

export const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

request.interceptors.response.use(
  (response) => response.data,
  (error) => Promise.reject(error),
)

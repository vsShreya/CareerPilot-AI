import axios from 'axios'

const api = axios.create({
  baseURL:
    import.meta.env.VITE_API_BASE_URL ||
    'http://localhost:8080/api',
})

// Always get the latest token from localStorage
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('careerpilot_token')

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    } else {
      delete config.headers.Authorization
    }

    return config
  },
  (error) => Promise.reject(error)
)

export function setAuthToken(token) {
  if (token) {
    localStorage.setItem('careerpilot_token', token)
  } else {
    localStorage.removeItem('careerpilot_token')
  }
}

export default api
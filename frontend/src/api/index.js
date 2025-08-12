import axios from 'axios'

const api = axios.create({ baseURL: '/api' })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

export const getCaptcha = () => api.get('/auth/captcha')
export const login = (data) => api.post('/auth/login', data)
export const register = (data) => api.post('/auth/register', data)

export const listRooms = () => api.get('/rooms')
export const listDevices = (roomId) => api.get('/devices', { params: { roomId } })
export const addDevice = (data) => api.post('/devices', data)
export const controlDevice = (data) => api.post('/devices/control', data)

export const listScenes = () => api.get('/scenes')
export const executeScene = (data) => api.post('/scenes/execute', data)

export const listLogs = (deviceId) => api.get('/logs', { params: { deviceId } })

export const weekStats = () => api.get('/stats/week')

export default api
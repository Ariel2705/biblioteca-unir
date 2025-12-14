import api from './api'

export const login = (username: string, password: string) => api.post('/auth/login', { username, password })
export const register = (data: any) => api.post('/auth/register', data)
export const me = () => api.get('/auth/me')

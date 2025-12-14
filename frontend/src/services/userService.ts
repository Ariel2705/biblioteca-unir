import api from './api'

export const listUsers = (page = 0, size = 10) => api.get(`/users?page=${page}&size=${size}`)
export const getUser = (id: number) => api.get(`/users/${id}`)
export const updateUser = (id: number, data: any) => api.put(`/users/${id}`, data)
export const deleteUser = (id: number) => api.delete(`/users/${id}`)

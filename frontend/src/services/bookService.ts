import api from './api'

export const listBooks = (page = 0, size = 10) => api.get(`/books?page=${page}&size=${size}`)
export const getBook = (id: number) => api.get(`/books/${id}`)
export const createBook = (data: any) => api.post(`/books`, data)
export const updateBook = (id: number, data: any) => api.put(`/books/${id}`, data)
export const deleteBook = (id: number) => api.delete(`/books/${id}`)
export const searchBooks = (q: string, page = 0, size = 10) => api.get(`/books/search?q=${encodeURIComponent(q)}&page=${page}&size=${size}`)

import api from './api'

export const createLoan = (userId: number, bookId: number, dueDateIso: string) => api.post(`/loans?userId=${userId}&bookId=${bookId}&dueDateIso=${encodeURIComponent(dueDateIso)}`)
export const listLoans = (page = 0, size = 10) => api.get(`/loans?page=${page}&size=${size}`)
export const returnLoan = (id: number) => api.put(`/loans/${id}/return`)
export const extendLoan = (id: number, newDueIso: string) => api.patch(`/loans/${id}/extend?newDueDateIso=${encodeURIComponent(newDueIso)}`)

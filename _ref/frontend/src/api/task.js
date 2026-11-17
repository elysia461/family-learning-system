import request from './request'

export const getTasks = (params) => request.get('/tasks', { params })
export const addTask = (data) => request.post('/tasks', data)
export const updateTask = (id, data) => request.put(`/tasks/${id}`, data)
export const setTaskStatus = (id, status) =>
  request.patch(`/tasks/${id}/status`, { status })
export const getTaskStats = (childId) =>
  request.get('/tasks/stats', { params: { childId } })

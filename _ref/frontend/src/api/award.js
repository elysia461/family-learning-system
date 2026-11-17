import request from './request'

export const getAwards = (params) => request.get('/awards', { params })
export const addAward = (data) => request.post('/awards', data, { timeout: 60000 })
export const deleteAward = (id) => request.delete(`/awards/${id}`)
export const getAwardStats = (childId) =>
  request.get('/awards/stats', { params: { childId } })

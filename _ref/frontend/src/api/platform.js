import request from './request'

export const getPlatforms = () => request.get('/platforms')
export const bindPlatform = (data) => request.post('/platforms/bind', data)
export const unbindPlatform = (id) => request.post(`/platforms/${id}/unbind`)
export const getSyncRecords = () => request.get('/platforms/sync-records')
export const triggerSync = (id) => request.post(`/platforms/${id}/sync`)

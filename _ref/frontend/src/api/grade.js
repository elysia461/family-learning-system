import request from './request'

export const getGrades = (params) => request.get('/grades', { params })
export const addGrade = (data) => request.post('/grades', data)
export const deleteGrade = (id) => request.delete(`/grades/${id}`)
export const getGradeTrend = (childId) =>
  request.get('/grades/trend', { params: { childId } })
export const getStudyTime = (childId) =>
  request.get('/grades/study-time', { params: { childId } })

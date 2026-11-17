import request from './request'

// 孩子档案
export const getChildren = () => request.get('/family/children')
export const addChild = (data) => request.post('/family/children', data)
export const updateChild = (id, data) => request.put(`/family/children/${id}`, data)

// 家庭成员
export const getMembers = () => request.get('/family/members')
export const addMember = (data) => request.post('/family/members', data)

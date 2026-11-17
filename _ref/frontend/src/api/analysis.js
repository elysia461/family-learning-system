import request from './request'

// AI 智能分析（供应商/模型/预算待确认，接口契约先行）
export const getWeakness = (childId) =>
  request.get('/analysis/weakness', { params: { childId } })
export const getSummary = (childId) =>
  request.get('/analysis/summary', { params: { childId } })
export const getSuggestions = (childId) =>
  request.get('/analysis/suggestions', { params: { childId } })
export const getReport = (params) => request.get('/analysis/report', { params })

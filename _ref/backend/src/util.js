import crypto from 'node:crypto'

// 统一成功响应：{ code: 0, message: 'ok', data }
export const ok = (res, data) => res.json({ code: 0, message: 'ok', data })

// 统一业务失败响应：HTTP 200 + code 非 0，前端拦截器据此弹错
export const fail = (res, message, code = 1001) =>
  res.json({ code, message, data: null })

// 生成唯一 id：前缀 + 12 位随机十六进制
export const genId = (prefix = '') => prefix + crypto.randomBytes(6).toString('hex')

export const now = () => new Date().toISOString()

// 取当天日期 YYYY-MM-DD（UTC）
export const today = () => now().slice(0, 10)

// 取本地时区的当天日期 YYYY-MM-DD（用于学习时长按自然日统计）
export const todayLocal = () => {
  const d = new Date()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}

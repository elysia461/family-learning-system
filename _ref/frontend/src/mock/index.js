import MockAdapter from 'axios-mock-adapter'
import service from '@/api/request'
import {
  mockChildren,
  mockMembers,
  mockTasks,
  mockGrades,
  mockAwards,
  mockPlatforms,
  mockSyncRecords,
  mockAnalysis,
} from './data'

const mock = new MockAdapter(service, { delayResponse: 300 })

// 统一返回结构
const ok = (data) => [200, { code: 0, message: 'ok', data }]
const fail = (message, code = 1001) => [200, { code, message, data: null }]

// 取路径分段，如 /tasks/t1/status -> ['tasks','t1','status']
const segs = (url) => (url || '').replace(/^\/+/, '').split('/')

// 按 "method:path" 分发，支持 ":id" 参数占位
const routes = {
  // ---- 认证 ----
  'post:auth/login': (config) => {
    const body = JSON.parse(config.data || '{}')
    if (!body.username || !body.password) return fail('请输入用户名和密码')
    return ok({
      token: 'mock-token-' + Date.now(),
      userInfo: { id: 'u1', username: body.username, nickname: '张女士', phone: '138****0001' },
    })
  },
  'post:auth/register': (config) => {
    const body = JSON.parse(config.data || '{}')
    if (!body.username || !body.password) return fail('请输入用户名和密码')
    return ok({
      token: 'mock-token-' + Date.now(),
      userInfo: {
        id: 'u' + Date.now(),
        username: body.username,
        nickname: body.nickname || body.username,
        phone: '138****0001',
      },
    })
  },
  'post:auth/logout': () => ok(null),
  'get:auth/userinfo': () =>
    ok({ id: 'u1', username: 'zhang', nickname: '张女士', phone: '138****0001' }),

  // ---- 家庭与孩子 ----
  'get:family/children': () => ok(mockChildren),
  'post:family/children': (config) => {
    const body = JSON.parse(config.data || '{}')
    const child = { id: 'c' + Date.now(), status: 'active', ...body }
    mockChildren.push(child)
    return ok(child)
  },
  'put:family/children/:id': (config) => {
    const id = segs(config.url).pop()
    const body = JSON.parse(config.data || '{}')
    const idx = mockChildren.findIndex((c) => c.id === id)
    if (idx > -1) mockChildren[idx] = { ...mockChildren[idx], ...body }
    return ok(mockChildren[idx])
  },
  'get:family/members': () => ok(mockMembers),
  'post:family/members': (config) => {
    const body = JSON.parse(config.data || '{}')
    const member = { id: 'm' + Date.now(), role: '家庭成员（协管）', ...body }
    mockMembers.push(member)
    return ok(member)
  },

  // ---- 学习任务 ----
  'get:tasks': (config) => {
    const { childId, status } = config.params || {}
    let list = [...mockTasks]
    if (childId) list = list.filter((t) => t.childId === childId)
    if (status) list = list.filter((t) => t.status === status)
    return ok(list)
  },
  'post:tasks': (config) => {
    const body = JSON.parse(config.data || '{}')
    const task = { id: 't' + Date.now(), status: 'pending', source: 'manual', ...body }
    mockTasks.push(task)
    return ok(task)
  },
  'put:tasks/:id': (config) => {
    const id = segs(config.url).pop()
    const body = JSON.parse(config.data || '{}')
    const idx = mockTasks.findIndex((t) => t.id === id)
    if (idx > -1) mockTasks[idx] = { ...mockTasks[idx], ...body }
    return ok(mockTasks[idx])
  },
  'patch:tasks/:id/status': (config) => {
    const id = segs(config.url)[1]
    const { status } = JSON.parse(config.data || '{}')
    const task = mockTasks.find((t) => t.id === id)
    if (task) task.status = status
    return ok(task)
  },
  'get:tasks/stats': (config) => {
    const { childId } = config.params || {}
    const list = childId ? mockTasks.filter((t) => t.childId === childId) : mockTasks
    const total = list.length
    const done = list.filter((t) => t.status === 'done').length
    const doing = list.filter((t) => t.status === 'doing').length
    const pending = list.filter((t) => t.status === 'pending').length
    return ok({ total, done, doing, pending, rate: total ? Math.round((done / total) * 100) : 0 })
  },

  // ---- 成绩与学习 ----
  'get:grades': (config) => {
    const { childId, subject } = config.params || {}
    let list = [...mockGrades]
    if (childId) list = list.filter((g) => g.childId === childId)
    if (subject) list = list.filter((g) => g.subject === subject)
    return ok(list)
  },
  'post:grades': (config) => {
    const body = JSON.parse(config.data || '{}')
    const grade = { id: 'g' + Date.now(), source: 'manual', ...body }
    mockGrades.push(grade)
    return ok(grade)
  },
  'get:grades/trend': (config) => {
    const { childId } = config.params || {}
    const list = mockGrades.filter((g) => g.childId === childId)
    const subjects = [...new Set(list.map((g) => g.subject))]
    const dates = [...new Set(list.map((g) => g.examDate))].sort()
    return ok({ subjects, dates, list })
  },
  'get:grades/study-time': (config) => {
    const { childId } = config.params || {}
    const days = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    const minutes = days.map(() => Math.round(30 + Math.random() * 90))
    return ok({ childId, days, minutes, total: minutes.reduce((a, b) => a + b, 0) })
  },

  // ---- 电子奖状 ----
  'get:awards': (config) => {
    const { childId } = config.params || {}
    let list = [...mockAwards]
    if (childId) list = list.filter((a) => a.childId === childId)
    return ok(list)
  },
  'post:awards': (config) => {
    const body = JSON.parse(config.data || '{}')
    const award = { id: 'a' + Date.now(), hasImage: false, ...body }
    mockAwards.push(award)
    return ok(award)
  },
  'get:awards/stats': (config) => {
    const { childId } = config.params || {}
    const list = childId ? mockAwards.filter((a) => a.childId === childId) : mockAwards
    return ok({ total: list.length, categories: [...new Set(list.map((a) => a.category))] })
  },

  // ---- 平台接入 ----
  'get:platforms': () => ok(mockPlatforms),
  'post:platforms/bind': (config) => {
    const body = JSON.parse(config.data || '{}')
    const p = mockPlatforms.find((x) => x.id === body.id)
    if (p) {
      p.status = 'connected'
      p.boundAt = new Date().toLocaleString('zh-CN')
    }
    return ok(p)
  },
  'post:platforms/:id/unbind': (config) => {
    const id = segs(config.url)[1]
    const p = mockPlatforms.find((x) => x.id === id)
    if (p) p.status = 'disconnected'
    return ok(p)
  },
  'get:platforms/sync-records': () => ok(mockSyncRecords),
  'post:platforms/:id/sync': (config) => {
    const id = segs(config.url)[1]
    const record = {
      id: 's' + Date.now(),
      platformId: id,
      status: 'success',
      message: '手动同步成功',
      count: Math.floor(Math.random() * 20),
      at: new Date().toLocaleString('zh-CN'),
    }
    mockSyncRecords.unshift(record)
    return ok(record)
  },

  // ---- AI 智能分析 ----
  'get:analysis/weakness': (config) =>
    ok(mockAnalysis[config.params?.childId]?.weakness || mockAnalysis.c1.weakness),
  'get:analysis/summary': (config) =>
    ok(mockAnalysis[config.params?.childId]?.summary || mockAnalysis.c1.summary),
  'get:analysis/suggestions': (config) =>
    ok(mockAnalysis[config.params?.childId]?.suggestions || mockAnalysis.c1.suggestions),
  'get:analysis/report': (config) =>
    ok({
      childId: config.params?.childId,
      period: config.params?.period || 'week',
      generatedAt: new Date().toLocaleString('zh-CN'),
      content: '（示例报告）本期学习时长与任务完成情况整体平稳，详见 AI 智能分析模块。',
    }),
}

mock.onAny().reply((config) => {
  const url = (config.url || '').replace(/^\/+/, '')
  const method = (config.method || 'get').toLowerCase()
  const key = `${method}:${url}`

  // 精确匹配
  if (routes[key]) return routes[key](config)

  // 带 :id 参数的路由匹配
  for (const [routeKey, handler] of Object.entries(routes)) {
    if (!routeKey.includes(':')) continue
    const regex = new RegExp('^' + routeKey.replace(/:[^/]+/g, '[^/]+') + '$')
    if (regex.test(key)) return handler(config)
  }

  return [404, { code: 404, message: '接口不存在: ' + key, data: null }]
})

export default mock

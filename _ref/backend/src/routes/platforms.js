import { Router } from 'express'
import { db } from '../db.js'
import { ok, fail, genId } from '../util.js'
import { authRequired } from '../auth.js'

const router = Router()
router.use(authRequired)

const fmt = () => new Date().toLocaleString('zh-CN', { hour12: false })

// 平台列表
router.get('/', (req, res) => {
  return ok(res, db.prepare('SELECT * FROM platforms WHERE userId = ?').all(req.userId))
})

// 同步记录
router.get('/sync-records', (req, res) => {
  return ok(
    res,
    db.prepare('SELECT * FROM syncRecords WHERE userId = ? ORDER BY at DESC').all(req.userId)
  )
})

// 绑定平台
router.post('/bind', (req, res) => {
  const { id } = req.body || {}
  const p = db.prepare('SELECT * FROM platforms WHERE id = ? AND userId = ?').get(id, req.userId)
  if (!p) return fail(res, '平台不存在')
  const boundAt = fmt()
  db.prepare('UPDATE platforms SET status = ?, boundAt = ? WHERE id = ?').run('connected', boundAt, p.id)
  return ok(res, { ...p, status: 'connected', boundAt })
})

// 解绑平台
router.post('/:id/unbind', (req, res) => {
  const p = db
    .prepare('SELECT * FROM platforms WHERE id = ? AND userId = ?')
    .get(req.params.id, req.userId)
  if (!p) return fail(res, '平台不存在')
  db.prepare('UPDATE platforms SET status = ? WHERE id = ?').run('disconnected', p.id)
  return ok(res, { ...p, status: 'disconnected' })
})

// 手动同步
router.post('/:id/sync', (req, res) => {
  const p = db
    .prepare('SELECT * FROM platforms WHERE id = ? AND userId = ?')
    .get(req.params.id, req.userId)
  if (!p) return fail(res, '平台不存在')
  const record = {
    id: genId('s'),
    userId: req.userId,
    platformId: p.id,
    status: 'success',
    message: '手动同步成功',
    count: Math.floor(Math.random() * 20),
    at: fmt(),
  }
  db.prepare(
    'INSERT INTO syncRecords (id, userId, platformId, status, message, count, at) VALUES (@id, @userId, @platformId, @status, @message, @count, @at)'
  ).run(record)
  return ok(res, record)
})

export default router

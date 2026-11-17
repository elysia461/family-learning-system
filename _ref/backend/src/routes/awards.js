import { Router } from 'express'
import { db } from '../db.js'
import { ok, fail, genId, now } from '../util.js'
import { authRequired } from '../auth.js'

const router = Router()
router.use(authRequired)

// 奖状列表
router.get('/', (req, res) => {
  const { childId } = req.query
  let sql = 'SELECT * FROM awards WHERE userId = ?'
  const params = [req.userId]
  if (childId) {
    sql += ' AND childId = ?'
    params.push(childId)
  }
  sql += ' ORDER BY date DESC, createdAt DESC'
  const rows = db.prepare(sql).all(...params)
  return ok(res, rows.map((r) => ({ ...r, hasImage: !!r.hasImage })))
})

// 奖状统计
router.get('/stats', (req, res) => {
  const { childId } = req.query
  let sql = 'SELECT * FROM awards WHERE userId = ?'
  const params = [req.userId]
  if (childId) {
    sql += ' AND childId = ?'
    params.push(childId)
  }
  const list = db.prepare(sql).all(...params)
  return ok(res, { total: list.length, categories: [...new Set(list.map((a) => a.category))] })
})

// 新增奖状
router.post('/', (req, res) => {
  const { childId, title, category, date, description, image } = req.body || {}
  if (!title) return fail(res, '请输入奖状名称')
  const award = {
    id: genId('a'),
    userId: req.userId,
    childId: childId || '',
    title,
    category: category || '班级荣誉',
    date: date || now().slice(0, 10),
    description: description || '',
    hasImage: image ? 1 : 0,
    image: image || '',
    createdAt: now(),
  }
  db.prepare(
    'INSERT INTO awards (id, userId, childId, title, category, date, description, hasImage, image, createdAt) VALUES (@id, @userId, @childId, @title, @category, @date, @description, @hasImage, @image, @createdAt)'
  ).run(award)
  return ok(res, { ...award, hasImage: !!award.hasImage })
})

// 删除奖状
router.delete('/:id', (req, res) => {
  const row = db
    .prepare('SELECT * FROM awards WHERE id = ? AND userId = ?')
    .get(req.params.id, req.userId)
  if (!row) return fail(res, '奖状不存在')
  db.prepare('DELETE FROM awards WHERE id = ?').run(req.params.id)
  return ok(res, null)
})

export default router

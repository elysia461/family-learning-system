import { Router } from 'express'
import { db, addStudyMinutes } from '../db.js'
import { ok, fail, genId, now, todayLocal } from '../util.js'
import { authRequired } from '../auth.js'

const router = Router()
router.use(authRequired)

// 任务列表（可按孩子 / 状态过滤）
router.get('/', (req, res) => {
  const { childId, status } = req.query
  let sql = 'SELECT * FROM tasks WHERE userId = ?'
  const params = [req.userId]
  if (childId) {
    sql += ' AND childId = ?'
    params.push(childId)
  }
  if (status) {
    sql += ' AND status = ?'
    params.push(status)
  }
  sql += ' ORDER BY createdAt ASC'
  return ok(res, db.prepare(sql).all(...params))
})

// 任务统计
router.get('/stats', (req, res) => {
  const { childId } = req.query
  let sql = 'SELECT * FROM tasks WHERE userId = ?'
  const params = [req.userId]
  if (childId) {
    sql += ' AND childId = ?'
    params.push(childId)
  }
  const list = db.prepare(sql).all(...params)
  const total = list.length
  const done = list.filter((t) => t.status === 'done').length
  const doing = list.filter((t) => t.status === 'doing').length
  const pending = list.filter((t) => t.status === 'pending').length
  return ok(res, { total, done, doing, pending, rate: total ? Math.round((done / total) * 100) : 0 })
})

// 新建任务
router.post('/', (req, res) => {
  const { title, subject, category, dueAt, childId } = req.body || {}
  if (!title) return fail(res, '请输入任务内容')
  const task = {
    id: genId('t'),
    userId: req.userId,
    childId: childId || '',
    title,
    subject: subject || '语文',
    category: category || '作业',
    dueAt: dueAt || '',
    status: 'pending',
    source: 'manual',
    createdAt: now(),
  }
  db.prepare(
    'INSERT INTO tasks (id, userId, childId, title, subject, category, dueAt, status, source, createdAt) VALUES (@id, @userId, @childId, @title, @subject, @category, @dueAt, @status, @source, @createdAt)'
  ).run(task)
  return ok(res, task)
})

// 编辑任务
router.put('/:id', (req, res) => {
  const row = db
    .prepare('SELECT * FROM tasks WHERE id = ? AND userId = ?')
    .get(req.params.id, req.userId)
  if (!row) return fail(res, '任务不存在')
  const b = req.body || {}
  const updated = {
    ...row,
    title: b.title ?? row.title,
    subject: b.subject ?? row.subject,
    category: b.category ?? row.category,
    dueAt: b.dueAt ?? row.dueAt,
  }
  db.prepare(
    'UPDATE tasks SET title=@title, subject=@subject, category=@category, dueAt=@dueAt WHERE id=@id'
  ).run(updated)
  return ok(res, updated)
})

// 修改任务状态（“进行中”状态联动学习时长计时）
router.patch('/:id/status', (req, res) => {
  const row = db
    .prepare('SELECT * FROM tasks WHERE id = ? AND userId = ?')
    .get(req.params.id, req.userId)
  if (!row) return fail(res, '任务不存在')
  const status = req.body?.status || 'pending'
  const prev = row.status
  const time = now()

  if (status === 'doing' && prev !== 'doing') {
    // 进入“进行中”：开始计时
    db.prepare('UPDATE tasks SET status = @status, doingAt = @doingAt WHERE id = @id')
      .run({ status, doingAt: time, id: row.id })
  } else if (prev === 'doing' && status !== 'doing') {
    // 离开“进行中”：把这段时间结算到今天的记录
    const startMs = row.doingAt ? Date.parse(row.doingAt) : Date.now()
    const mins = Math.max(0, Math.round((Date.now() - startMs) / 60000))
    addStudyMinutes(req.userId, row.childId, todayLocal(), mins)
    db.prepare('UPDATE tasks SET status = @status, doingAt = NULL WHERE id = @id')
      .run({ status, id: row.id })
  } else {
    db.prepare('UPDATE tasks SET status = @status WHERE id = @id').run({ status, id: row.id })
  }

  const updated = db.prepare('SELECT * FROM tasks WHERE id = ?').get(row.id)
  return ok(res, updated)
})

export default router

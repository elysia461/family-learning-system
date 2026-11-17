import { Router } from 'express'
import { db } from '../db.js'
import { ok, fail, genId, now } from '../util.js'
import { authRequired } from '../auth.js'

const router = Router()
router.use(authRequired)

// 孩子列表
router.get('/children', (req, res) => {
  const rows = db
    .prepare('SELECT * FROM children WHERE userId = ? ORDER BY createdAt ASC')
    .all(req.userId)
  return ok(res, rows)
})

// 添加孩子
router.post('/children', (req, res) => {
  const { name, gender, birthday, grade, school, className } = req.body || {}
  if (!name) return fail(res, '请输入孩子姓名')
  const child = {
    id: genId('c'),
    userId: req.userId,
    name,
    gender: gender || '男',
    birthday: birthday || '',
    grade: grade || '',
    school: school || '',
    className: className || '',
    status: 'active',
    createdAt: now(),
  }
  db.prepare(
    'INSERT INTO children (id, userId, name, gender, birthday, grade, school, className, status, createdAt) VALUES (@id, @userId, @name, @gender, @birthday, @grade, @school, @className, @status, @createdAt)'
  ).run(child)
  return ok(res, child)
})

// 更新孩子档案
router.put('/children/:id', (req, res) => {
  const row = db
    .prepare('SELECT * FROM children WHERE id = ? AND userId = ?')
    .get(req.params.id, req.userId)
  if (!row) return fail(res, '孩子不存在')
  const b = req.body || {}
  const updated = {
    ...row,
    name: b.name ?? row.name,
    gender: b.gender ?? row.gender,
    birthday: b.birthday ?? row.birthday,
    grade: b.grade ?? row.grade,
    school: b.school ?? row.school,
    className: b.className ?? row.className,
  }
  db.prepare(
    'UPDATE children SET name=@name, gender=@gender, birthday=@birthday, grade=@grade, school=@school, className=@className WHERE id=@id'
  ).run(updated)
  return ok(res, updated)
})

// 家庭成员（当前仅主账号，页面已下线，保留接口）
router.get('/members', (req, res) => {
  const user = db
    .prepare('SELECT id, username, nickname, phone FROM users WHERE id = ?')
    .get(req.userId)
  return ok(res, [
    {
      id: 'm' + user.id,
      name: user.nickname || user.username,
      role: '家长（主账号）',
      phone: user.phone || '',
      permissions: ['全部功能'],
    },
  ])
})

router.post('/members', (req, res) => {
  const b = req.body || {}
  return ok(res, { id: genId('m'), role: '家庭成员（协管）', ...b })
})

export default router

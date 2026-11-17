import { Router } from 'express'
import { db } from '../db.js'
import { ok, fail, now } from '../util.js'
import { hashPassword, verifyPassword, signToken, authRequired } from '../auth.js'

const router = Router()

const publicUser = (u) => ({
  id: u.id,
  username: u.username,
  nickname: u.nickname,
  phone: u.phone || '',
})

// 注册
router.post('/register', (req, res) => {
  const { username, password, nickname } = req.body || {}
  const name = String(username || '').trim()
  const pwd = String(password || '')
  if (!name || !pwd) return fail(res, '请输入用户名和密码')
  if (name.length < 2) return fail(res, '用户名至少 2 个字符')
  if (pwd.length < 6) return fail(res, '密码至少 6 位')
  if (db.prepare('SELECT id FROM users WHERE username = ?').get(name)) {
    return fail(res, '该用户名已被注册')
  }
  const info = db
    .prepare('INSERT INTO users (username, password, nickname, phone, createdAt) VALUES (?, ?, ?, ?, ?)')
    .run(name, hashPassword(pwd), nickname || name, '', now().slice(0, 10))
  const user = { id: info.lastInsertRowid, username: name, nickname: nickname || name, phone: '' }
  return ok(res, { token: signToken(user.id), userInfo: user })
})

// 登录
router.post('/login', (req, res) => {
  const { username, password } = req.body || {}
  const name = String(username || '').trim()
  const pwd = String(password || '')
  if (!name || !pwd) return fail(res, '请输入用户名和密码')
  const user = db.prepare('SELECT * FROM users WHERE username = ?').get(name)
  if (!user || !verifyPassword(pwd, user.password)) return fail(res, '用户名或密码错误')
  return ok(res, { token: signToken(user.id), userInfo: publicUser(user) })
})

// 退出登录（JWT 无状态，前端清除本地 token 即可）
router.post('/logout', (_req, res) => ok(res, null))

// 当前用户信息
router.get('/userinfo', authRequired, (req, res) => {
  const user = db.prepare('SELECT * FROM users WHERE id = ?').get(req.userId)
  if (!user) return res.status(401).json({ code: 401, message: '用户不存在', data: null })
  return ok(res, publicUser(user))
})

export default router

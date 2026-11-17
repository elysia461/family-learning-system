import { Router } from 'express'
import { db } from '../db.js'
import { ok } from '../util.js'
import { authRequired } from '../auth.js'

const router = Router()
router.use(authRequired)

function gradesFor(userId, childId) {
  let sql = 'SELECT * FROM grades WHERE userId = ?'
  const params = [userId]
  if (childId) {
    sql += ' AND childId = ?'
    params.push(childId)
  }
  return db.prepare(sql).all(...params)
}

function childName(userId, childId) {
  if (!childId) return ''
  const c = db
    .prepare('SELECT name FROM children WHERE id = ? AND userId = ?')
    .get(childId, userId)
  return c?.name || ''
}

function subjectStats(grades) {
  const map = new Map()
  for (const g of grades) {
    if (!map.has(g.subject)) map.set(g.subject, { total: 0, count: 0 })
    const s = map.get(g.subject)
    s.total += g.score
    s.count += 1
  }
  return [...map.entries()].map(([subject, s]) => ({
    subject,
    avg: Math.round((s.total / s.count) * 10) / 10,
  }))
}

function weakness(grades) {
  return subjectStats(grades)
    .sort((a, b) => a.avg - b.avg)
    .slice(0, 2)
    .map((s) => ({
      subject: s.subject,
      score: s.avg,
      level: s.avg < 85 ? '待加强' : s.avg < 90 ? '提升空间' : '保持',
      reason: `${s.subject}近期平均 ${s.avg} 分，${
        s.avg < 85 ? '基础知识点需巩固' : s.avg < 90 ? '仍有提升空间' : '掌握良好'
      }`,
    }))
}

function summary(grades, name) {
  const stats = subjectStats(grades).sort((a, b) => b.avg - a.avg)
  if (!stats.length) return '暂无成绩数据，录入成绩后可自动生成学习分析。'
  const best = stats[0]
  const worst = stats[stats.length - 1]
  const who = name || '孩子'
  return `${who}整体学习状态稳定，${best.subject}表现最好（平均 ${best.avg} 分），${worst.subject}是当前需要重点关注的学科（平均 ${worst.avg} 分），建议加强针对性训练。`
}

function suggestions(grades) {
  const tips = {
    语文: '语文：保持每日阅读 20 分钟，每周精读 1 篇短文并摘抄好词好句。',
    数学: '数学：针对错题进行专项练习，重点培养审题与列式习惯。',
    英语: '英语：每天坚持 15 分钟单词听写，加强听读训练。',
  }
  const list = weakness(grades)
    .map((w) => tips[w.subject])
    .filter(Boolean)
  if (!list.length) return ['继续保持当前学习节奏，可适当拓展课外阅读。']
  return list
}

router.get('/weakness', (req, res) =>
  ok(res, weakness(gradesFor(req.userId, req.query.childId)))
)

router.get('/summary', (req, res) =>
  ok(
    res,
    summary(gradesFor(req.userId, req.query.childId), childName(req.userId, req.query.childId))
  )
)

router.get('/suggestions', (req, res) =>
  ok(res, suggestions(gradesFor(req.userId, req.query.childId)))
)

router.get('/report', (req, res) =>
  ok(res, {
    childId: req.query.childId || '',
    period: req.query.period || 'week',
    generatedAt: new Date().toLocaleString('zh-CN', { hour12: false }),
    content: summary(gradesFor(req.userId, req.query.childId), childName(req.userId, req.query.childId)),
  })
)

export default router

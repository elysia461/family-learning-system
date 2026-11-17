import { Router } from 'express'
import { db } from '../db.js'
import { ok, fail, genId, now } from '../util.js'
import { authRequired } from '../auth.js'

const router = Router()
router.use(authRequired)

function listGrades(userId, { childId, subject } = {}) {
  let sql = 'SELECT * FROM grades WHERE userId = ?'
  const params = [userId]
  if (childId) {
    sql += ' AND childId = ?'
    params.push(childId)
  }
  if (subject) {
    sql += ' AND subject = ?'
    params.push(subject)
  }
  sql += ' ORDER BY examDate ASC, createdAt ASC'
  return db.prepare(sql).all(...params)
}

function localDate(d) {
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}

// 本周（周一 ~ 周日）的自然日列表
function weekDays() {
  const nowD = new Date()
  const diffToMonday = (nowD.getDay() + 6) % 7
  const monday = new Date(nowD.getFullYear(), nowD.getMonth(), nowD.getDate() - diffToMonday)
  const labels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  return labels.map((label, i) => ({
    label,
    date: localDate(new Date(monday.getFullYear(), monday.getMonth(), monday.getDate() + i)),
  }))
}

// 成绩列表
router.get('/', (req, res) => ok(res, listGrades(req.userId, req.query)))

// 成绩趋势
router.get('/trend', (req, res) => {
  const list = listGrades(req.userId, { childId: req.query.childId })
  const subjects = [...new Set(list.map((g) => g.subject))]
  const dates = [...new Set(list.map((g) => g.examDate))].sort()
  return ok(res, { subjects, dates, list })
})

// 本周学习时长（由任务“进行中”状态累计，每周一自然清零）
router.get('/study-time', (req, res) => {
  const childId = req.query.childId || ''
  const days = weekDays()
  const start = days[0].date
  const end = days[6].date

  const minuteMap = {}
  if (childId) {
    const records = db
      .prepare(
        'SELECT day, minutes FROM studyRecords WHERE userId = @userId AND childId = @childId AND day >= @start AND day <= @end'
      )
      .all({ userId: req.userId, childId, start, end })
    for (const r of records) minuteMap[r.day] = r.minutes
  }

  // 正在“进行中”的任务，实时累计到“今天”
  let live = 0
  const todayStr = localDate(new Date())
  if (childId) {
    const doing = db
      .prepare(
        "SELECT doingAt FROM tasks WHERE userId = @userId AND childId = @childId AND status = 'doing' AND doingAt IS NOT NULL"
      )
      .all({ userId: req.userId, childId })
    live = doing.reduce(
      (sum, t) => sum + Math.max(0, Math.round((Date.now() - Date.parse(t.doingAt)) / 60000)),
      0
    )
  }

  const minutes = days.map((d) => {
    let m = minuteMap[d.date] || 0
    if (d.date === todayStr) m += live
    return m
  })

  return ok(res, {
    childId,
    days: days.map((d) => d.label),
    minutes,
    total: minutes.reduce((a, b) => a + b, 0),
  })
})

// 录入成绩
router.post('/', (req, res) => {
  const { childId, subject, name, score, fullScore, examDate } = req.body || {}
  if (!subject || score == null) return fail(res, '请填写科目和分数')
  const grade = {
    id: genId('g'),
    userId: req.userId,
    childId: childId || '',
    subject,
    name: name || '测试',
    score: Number(score),
    fullScore: Number(fullScore) || 100,
    examDate: examDate || now().slice(0, 10),
    source: 'manual',
    createdAt: now(),
  }
  db.prepare(
    'INSERT INTO grades (id, userId, childId, subject, name, score, fullScore, examDate, source, createdAt) VALUES (@id, @userId, @childId, @subject, @name, @score, @fullScore, @examDate, @source, @createdAt)'
  ).run(grade)
  return ok(res, grade)
})

// 删除成绩
router.delete('/:id', (req, res) => {
  const row = db
    .prepare('SELECT * FROM grades WHERE id = ? AND userId = ?')
    .get(req.params.id, req.userId)
  if (!row) return fail(res, '成绩不存在')
  db.prepare('DELETE FROM grades WHERE id = ?').run(req.params.id)
  return ok(res, null)
})

export default router

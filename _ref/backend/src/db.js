import { DatabaseSync } from 'node:sqlite'
import { fileURLToPath } from 'node:url'
import { dirname, join } from 'node:path'
import fs from 'node:fs'
import { hashPassword } from './auth.js'
import { genId, now } from './util.js'

const __dirname = dirname(fileURLToPath(import.meta.url))
const dataDir = join(__dirname, '..', 'data')
fs.mkdirSync(dataDir, { recursive: true })

export const db = new DatabaseSync(join(dataDir, 'app.db'))
db.exec('PRAGMA journal_mode = WAL;')

db.exec(`
  CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    nickname TEXT,
    phone TEXT,
    createdAt TEXT
  );
  CREATE TABLE IF NOT EXISTS children (
    id TEXT PRIMARY KEY,
    userId INTEGER NOT NULL,
    name TEXT,
    gender TEXT,
    birthday TEXT,
    grade TEXT,
    school TEXT,
    className TEXT,
    status TEXT DEFAULT 'active',
    createdAt TEXT
  );
  CREATE TABLE IF NOT EXISTS tasks (
    id TEXT PRIMARY KEY,
    userId INTEGER NOT NULL,
    childId TEXT,
    title TEXT,
    subject TEXT,
    category TEXT,
    dueAt TEXT,
    status TEXT DEFAULT 'pending',
    source TEXT DEFAULT 'manual',
    createdAt TEXT
  );
  CREATE TABLE IF NOT EXISTS grades (
    id TEXT PRIMARY KEY,
    userId INTEGER NOT NULL,
    childId TEXT,
    subject TEXT,
    name TEXT,
    score REAL,
    fullScore REAL,
    examDate TEXT,
    source TEXT DEFAULT 'manual',
    createdAt TEXT
  );
  CREATE TABLE IF NOT EXISTS awards (
    id TEXT PRIMARY KEY,
    userId INTEGER NOT NULL,
    childId TEXT,
    title TEXT,
    category TEXT,
    date TEXT,
    description TEXT,
    hasImage INTEGER DEFAULT 0,
    image TEXT,
    createdAt TEXT
  );
  CREATE TABLE IF NOT EXISTS platforms (
    id TEXT PRIMARY KEY,
    userId INTEGER NOT NULL,
    name TEXT,
    type TEXT,
    status TEXT,
    boundAt TEXT
  );
  CREATE TABLE IF NOT EXISTS syncRecords (
    id TEXT PRIMARY KEY,
    userId INTEGER NOT NULL,
    platformId TEXT,
    status TEXT,
    message TEXT,
    count INTEGER,
    at TEXT
  );
  CREATE TABLE IF NOT EXISTS studyRecords (
    id TEXT PRIMARY KEY,
    userId INTEGER NOT NULL,
    childId TEXT NOT NULL,
    day TEXT NOT NULL,
    minutes INTEGER NOT NULL DEFAULT 0,
    updatedAt TEXT,
    UNIQUE(userId, childId, day)
  );
`)

// 迁移：为 tasks 增加 doingAt 列，记录任务进入“进行中”的时间
const taskColumns = db.prepare('PRAGMA table_info(tasks)').all().map((c) => c.name)
if (!taskColumns.includes('doingAt')) {
  db.exec('ALTER TABLE tasks ADD COLUMN doingAt TEXT')
}

// 迁移：为 awards 增加 image 列，存储奖状照片（base64 data URL）
const awardColumns = db.prepare('PRAGMA table_info(awards)').all().map((c) => c.name)
if (!awardColumns.includes('image')) {
  db.exec('ALTER TABLE awards ADD COLUMN image TEXT')
}

// 累计某孩子某天的学习分钟数（任务结束“进行中”时结算）
export function addStudyMinutes(userId, childId, day, minutes) {
  if (!childId || minutes <= 0) return
  const existing = db
    .prepare('SELECT minutes FROM studyRecords WHERE userId = @userId AND childId = @childId AND day = @day')
    .get({ userId, childId, day })
  if (existing) {
    db.prepare(
      'UPDATE studyRecords SET minutes = @minutes, updatedAt = @updatedAt WHERE userId = @userId AND childId = @childId AND day = @day'
    ).run({ minutes: existing.minutes + minutes, updatedAt: now(), userId, childId, day })
  } else {
    db.prepare(
      'INSERT INTO studyRecords (id, userId, childId, day, minutes, updatedAt) VALUES (@id, @userId, @childId, @day, @minutes, @updatedAt)'
    ).run({ id: genId('r'), userId, childId, day, minutes, updatedAt: now() })
  }
}

// 首次运行：创建 demo 账号并灌入示例数据，方便直接登录查看效果
if (db.prepare('SELECT COUNT(*) AS n FROM users').get().n === 0) {
  seed()
}

// 演示账号：补一份本周学习时长示例（只在一条记录都没有时写入，绝不覆盖真实数据）
ensureDemoStudyRecords()

function localDay(d) {
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}

function ensureDemoStudyRecords() {
  const user = db.prepare("SELECT id FROM users WHERE username = 'demo'").get()
  if (!user) return
  const nowD = new Date()
  const diffToMonday = (nowD.getDay() + 6) % 7
  const monday = new Date(nowD.getFullYear(), nowD.getMonth(), nowD.getDate() - diffToMonday)
  const mondayStr = localDay(monday)
  const today = localDay(nowD)
  // 只要「本周」还没有记录就补一份，换周/过几天再打开首页同样有曲线
  const weekCount = db
    .prepare('SELECT COUNT(*) AS n FROM studyRecords WHERE userId = ? AND day >= ?')
    .get(user.id, mondayStr)
  if (weekCount.n > 0) return
  // 按建档顺序取前两个孩子（第一个是「当前查看」的孩子，用完整分钟数）
  const kids = db.prepare('SELECT id FROM children WHERE userId = ? ORDER BY rowid').all(user.id).slice(0, 2)
  if (kids.length === 0) return
  // 周一 ~ 周日的示例分钟数，第二个孩子按 0.7 折算
  const plan = [38, 52, 24, 61, 45, 30, 18]
  const insert = db.prepare(
    'INSERT INTO studyRecords (id, userId, childId, day, minutes, updatedAt) VALUES (@id, @userId, @childId, @day, @minutes, @updatedAt)'
  )
  kids.forEach(({ id: childId }, ci) => {
    plan.forEach((min, i) => {
      const day = localDay(new Date(monday.getFullYear(), monday.getMonth(), monday.getDate() + i))
      if (day > today) return
      insert.run({
        id: genId('r'),
        userId: user.id,
        childId,
        day,
        minutes: Math.round(min * (ci === 0 ? 1 : 0.7)),
        updatedAt: now(),
      })
    })
  })
  console.log('已写入演示账号本周学习时长示例')
}

// 生成递增的时间戳，保证示例数据按顺序展示
function ts(i) {
  return new Date(Date.UTC(2026, 8, 1, 8, 0, i)).toISOString()
}

function seed() {
  const info = db
    .prepare('INSERT INTO users (username, password, nickname, phone, createdAt) VALUES (?, ?, ?, ?, ?)')
    .run('demo', hashPassword('demo123'), '张女士', '138****0001', '2026-09-01')
  const userId = info.lastInsertRowid

  const children = [
    { id: 'c1', name: '小明', gender: '男', birthday: '2017-05-12', grade: '三年级', school: '阳光小学', className: '三（2）班', status: 'active' },
    { id: 'c2', name: '小红', gender: '女', birthday: '2019-03-08', grade: '一年级', school: '阳光小学', className: '一（1）班', status: 'active' },
  ]
  const insertChild = db.prepare(
    'INSERT INTO children (id, userId, name, gender, birthday, grade, school, className, status, createdAt) VALUES (@id, @userId, @name, @gender, @birthday, @grade, @school, @className, @status, @createdAt)'
  )
  children.forEach((c, i) => insertChild.run({ ...c, userId, createdAt: ts(i) }))

  const tasks = [
    { id: 't1', childId: 'c1', title: '背诵课文《望庐山瀑布》', subject: '语文', category: '背诵', dueAt: '2026-10-14 20:00', status: 'pending', source: 'manual' },
    { id: 't2', childId: 'c1', title: '背诵古诗《山行》', subject: '语文', category: '背诵', dueAt: '2026-10-16 20:00', status: 'pending', source: 'manual' },
    { id: 't3', childId: 'c1', title: '抄写第三单元生字词', subject: '语文', category: '作业', dueAt: '2026-10-14 20:00', status: 'doing', source: 'manual' },
    { id: 't4', childId: 'c1', title: '阅读理解《秋天的雨》两篇', subject: '语文', category: '阅读', dueAt: '2026-10-15 20:00', status: 'pending', source: 'manual' },
    { id: 't5', childId: 'c1', title: '作文《我的周末》300 字', subject: '语文', category: '写作', dueAt: '2026-10-18 20:00', status: 'pending', source: 'manual' },
    { id: 't6', childId: 'c1', title: '每日朗读打卡 20 分钟', subject: '语文', category: '打卡', dueAt: '2026-10-13 21:00', status: 'done', source: 'sync' },
    { id: 't7', childId: 'c1', title: '数学练习册 P32-35', subject: '数学', category: '作业', dueAt: '2026-10-14 20:00', status: 'pending', source: 'manual' },
    { id: 't8', childId: 'c1', title: '应用题专项练习 8 题', subject: '数学', category: '练习', dueAt: '2026-10-15 20:00', status: 'doing', source: 'manual' },
    { id: 't9', childId: 'c1', title: '口算 100 以内加减法', subject: '数学', category: '练习', dueAt: '2026-10-13 19:00', status: 'done', source: 'manual' },
    { id: 't10', childId: 'c1', title: '单元测试卷（二）订正', subject: '数学', category: '试卷', dueAt: '2026-10-17 20:00', status: 'pending', source: 'manual' },
    { id: 't11', childId: 'c1', title: '英语单词打卡 Unit 3', subject: '英语', category: '打卡', dueAt: '2026-10-13 21:00', status: 'done', source: 'sync' },
    { id: 't12', childId: 'c1', title: '英语单词打卡 Unit 4', subject: '英语', category: '打卡', dueAt: '2026-10-14 21:00', status: 'pending', source: 'sync' },
    { id: 't13', childId: 'c1', title: '听力练习 Lesson 12', subject: '英语', category: '听力', dueAt: '2026-10-16 20:00', status: 'pending', source: 'manual' },
    { id: 't14', childId: 'c1', title: '课文朗读《My Family》', subject: '英语', category: '朗读', dueAt: '2026-10-15 20:00', status: 'doing', source: 'manual' },
    { id: 't18', childId: 'c2', title: '拼音练习 a-o-e', subject: '语文', category: '作业', dueAt: '2026-10-14 18:00', status: 'pending', source: 'manual' },
    { id: 't19', childId: 'c2', title: '背诵儿歌《小小的船》', subject: '语文', category: '背诵', dueAt: '2026-10-16 18:00', status: 'pending', source: 'manual' },
    { id: 't20', childId: 'c2', title: '识字卡片复习（前 50 字）', subject: '语文', category: '打卡', dueAt: '2026-10-13 19:00', status: 'done', source: 'manual' },
    { id: 't21', childId: 'c2', title: '口算 20 以内加减法', subject: '数学', category: '练习', dueAt: '2026-10-13 19:00', status: 'done', source: 'manual' },
    { id: 't22', childId: 'c2', title: '数学练习册 P18-20', subject: '数学', category: '作业', dueAt: '2026-10-15 18:00', status: 'doing', source: 'manual' },
  ]
  const insertTask = db.prepare(
    'INSERT INTO tasks (id, userId, childId, title, subject, category, dueAt, status, source, createdAt) VALUES (@id, @userId, @childId, @title, @subject, @category, @dueAt, @status, @source, @createdAt)'
  )
  tasks.forEach((t, i) => insertTask.run({ ...t, userId, createdAt: ts(i + 2) }))

  const grades = [
    { id: 'g1', childId: 'c1', subject: '语文', name: '第一次月考', score: 92, fullScore: 100, examDate: '2026-09-18', source: 'manual' },
    { id: 'g2', childId: 'c1', subject: '数学', name: '第一次月考', score: 85, fullScore: 100, examDate: '2026-09-18', source: 'manual' },
    { id: 'g3', childId: 'c1', subject: '英语', name: '第一次月考', score: 78, fullScore: 100, examDate: '2026-09-18', source: 'sync' },
    { id: 'g4', childId: 'c1', subject: '语文', name: '单元测试', score: 88, fullScore: 100, examDate: '2026-10-08', source: 'manual' },
    { id: 'g5', childId: 'c1', subject: '数学', name: '单元测试', score: 91, fullScore: 100, examDate: '2026-10-08', source: 'manual' },
    { id: 'g7', childId: 'c1', subject: '英语', name: '单元测试', score: 80, fullScore: 100, examDate: '2026-10-08', source: 'manual' },
    { id: 'g8', childId: 'c1', subject: '语文', name: '期中测试', score: 90, fullScore: 100, examDate: '2026-10-12', source: 'manual' },
    { id: 'g9', childId: 'c1', subject: '数学', name: '期中测试', score: 88, fullScore: 100, examDate: '2026-10-12', source: 'manual' },
    { id: 'g10', childId: 'c1', subject: '英语', name: '期中测试', score: 82, fullScore: 100, examDate: '2026-10-12', source: 'sync' },
    { id: 'g12', childId: 'c1', subject: '语文', name: '随堂听写', score: 96, fullScore: 100, examDate: '2026-09-30', source: 'manual' },
    { id: 'g6', childId: 'c2', subject: '数学', name: '口算小测', score: 95, fullScore: 100, examDate: '2026-10-08', source: 'manual' },
    { id: 'g13', childId: 'c2', subject: '语文', name: '拼音小测', score: 98, fullScore: 100, examDate: '2026-10-09', source: 'manual' },
    { id: 'g14', childId: 'c2', subject: '数学', name: '随堂练习', score: 92, fullScore: 100, examDate: '2026-10-10', source: 'manual' },
  ]
  const insertGrade = db.prepare(
    'INSERT INTO grades (id, userId, childId, subject, name, score, fullScore, examDate, source, createdAt) VALUES (@id, @userId, @childId, @subject, @name, @score, @fullScore, @examDate, @source, @createdAt)'
  )
  grades.forEach((g, i) => insertGrade.run({ ...g, userId, createdAt: ts(i + 30) }))

  const awards = [
    { id: 'a1', childId: 'c1', title: '三好学生', category: '校级荣誉', date: '2026-06-01', description: '德智体美劳全面发展', hasImage: 0 },
    { id: 'a2', childId: 'c1', title: '数学竞赛二等奖', category: '学科竞赛', date: '2026-05-20', description: '全市小学生数学竞赛', hasImage: 0 },
    { id: 'a4', childId: 'c1', title: '作文比赛一等奖', category: '学科竞赛', date: '2026-09-28', description: '校级征文比赛', hasImage: 0 },
    { id: 'a5', childId: 'c1', title: '阅读之星', category: '班级荣誉', date: '2026-10-08', description: '九月阅读打卡全勤', hasImage: 0 },
    { id: 'a3', childId: 'c2', title: '阅读小达人', category: '班级荣誉', date: '2026-06-15', description: '学期阅读打卡全勤', hasImage: 0 },
    { id: 'a6', childId: 'c2', title: '书写规范奖', category: '班级荣誉', date: '2026-10-09', description: '写字工整美观', hasImage: 0 },
  ]
  const insertAward = db.prepare(
    'INSERT INTO awards (id, userId, childId, title, category, date, description, hasImage, createdAt) VALUES (@id, @userId, @childId, @title, @category, @date, @description, @hasImage, @createdAt)'
  )
  awards.forEach((a, i) => insertAward.run({ ...a, userId, createdAt: ts(i + 50) }))

  const platforms = [
    { id: 'p1', name: '某作业平台', type: '作业 / 成绩', status: 'connected', boundAt: '2026-09-01 10:00' },
    { id: 'p2', name: '某在线课程', type: '课程 / 学习记录', status: 'connected', boundAt: '2026-09-05 14:30' },
    { id: 'p3', name: '某题库平台', type: '练习', status: 'disconnected', boundAt: '' },
  ]
  const insertPlatform = db.prepare(
    'INSERT INTO platforms (id, userId, name, type, status, boundAt) VALUES (@id, @userId, @name, @type, @status, @boundAt)'
  )
  platforms.forEach((p) => insertPlatform.run({ ...p, userId }))

  const syncRecords = [
    { id: 's1', platformId: 'p1', status: 'success', message: '同步成功，新增 12 条数据', count: 12, at: '2026-10-13 08:00' },
    { id: 's2', platformId: 'p2', status: 'success', message: '同步成功，新增 5 条数据', count: 5, at: '2026-10-13 08:02' },
    { id: 's3', platformId: 'p1', status: 'fail', message: '授权过期，请重新绑定', count: 0, at: '2026-10-12 08:00' },
  ]
  const insertSync = db.prepare(
    'INSERT INTO syncRecords (id, userId, platformId, status, message, count, at) VALUES (@id, @userId, @platformId, @status, @message, @count, @at)'
  )
  syncRecords.forEach((s) => insertSync.run({ ...s, userId }))

  console.log('已初始化数据库并写入演示账号：demo / demo123')
}

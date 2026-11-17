import express from 'express'
import cors from 'cors'
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

import './db.js'
import authRoutes from './routes/auth.js'
import familyRoutes from './routes/family.js'
import taskRoutes from './routes/tasks.js'
import gradeRoutes from './routes/grades.js'
import awardRoutes from './routes/awards.js'
import platformRoutes from './routes/platforms.js'
import analysisRoutes from './routes/analysis.js'

const app = express()
app.use(cors())
app.use(express.json({ limit: '10mb' }))

app.use('/api/auth', authRoutes)
app.use('/api/family', familyRoutes)
app.use('/api/tasks', taskRoutes)
app.use('/api/grades', gradeRoutes)
app.use('/api/awards', awardRoutes)
app.use('/api/platforms', platformRoutes)
app.use('/api/analysis', analysisRoutes)

app.get('/api/health', (_req, res) =>
  res.json({ code: 0, message: 'ok', data: { status: 'up' } })
)

// 生产部署：若前端已 npm run build，则一并托管 dist（并支持 history 路由）
const __dirname = path.dirname(fileURLToPath(import.meta.url))
const dist = path.join(__dirname, '..', '..', 'frontend', 'dist')
if (fs.existsSync(dist)) {
  app.use(express.static(dist))
  app.get(/^(?!\/api\/).*/, (_req, res) => res.sendFile(path.join(dist, 'index.html')))
}

const PORT = process.env.PORT || 8080
app.listen(PORT, () => {
  console.log(`后端服务已启动：http://localhost:${PORT}`)
  if (fs.existsSync(dist)) console.log(`已托管前端构建产物：${dist}`)
})

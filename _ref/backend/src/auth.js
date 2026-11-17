import jwt from 'jsonwebtoken'
import bcrypt from 'bcryptjs'

// 生产环境请通过环境变量覆盖：JWT_SECRET=xxx
const SECRET = process.env.JWT_SECRET || 'family-learning-dev-secret-change-me'
const TOKEN_TTL = '7d'

export const hashPassword = (pwd) => bcrypt.hashSync(pwd, 10)
export const verifyPassword = (pwd, hash) => bcrypt.compareSync(pwd, hash)

export const signToken = (userId) => jwt.sign({ userId }, SECRET, { expiresIn: TOKEN_TTL })

// 鉴权中间件：校验 Authorization: Bearer <token>
export function authRequired(req, res, next) {
  const header = req.headers.authorization || ''
  const token = header.startsWith('Bearer ') ? header.slice(7) : ''
  if (!token) {
    return res.status(401).json({ code: 401, message: '未登录或登录已过期', data: null })
  }
  try {
    const payload = jwt.verify(token, SECRET)
    req.userId = payload.userId
    next()
  } catch {
    return res.status(401).json({ code: 401, message: '登录已过期，请重新登录', data: null })
  }
}

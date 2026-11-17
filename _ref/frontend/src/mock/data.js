// 演示用 Mock 数据（接入真实后端后整体删除本目录即可）

export const mockChildren = [
  {
    id: 'c1',
    name: '小明',
    gender: '男',
    birthday: '2017-05-12',
    grade: '三年级',
    school: '阳光小学',
    className: '三（2）班',
    status: 'active',
  },
  {
    id: 'c2',
    name: '小红',
    gender: '女',
    birthday: '2019-03-08',
    grade: '一年级',
    school: '阳光小学',
    className: '一（1）班',
    status: 'active',
  },
]

export const mockMembers = [
  { id: 'm1', name: '张女士', role: '家长（主账号）', phone: '138****0001', permissions: ['全部功能'] },
  { id: 'm2', name: '王先生', role: '家庭成员（协管）', phone: '138****0002', permissions: ['学习任务', '成绩查看'] },
]

export const mockTasks = [
  // —— 小明（c1，三年级） ——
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
  // —— 小红（c2，一年级） ——
  { id: 't18', childId: 'c2', title: '拼音练习 a-o-e', subject: '语文', category: '作业', dueAt: '2026-10-14 18:00', status: 'pending', source: 'manual' },
  { id: 't19', childId: 'c2', title: '背诵儿歌《小小的船》', subject: '语文', category: '背诵', dueAt: '2026-10-16 18:00', status: 'pending', source: 'manual' },
  { id: 't20', childId: 'c2', title: '识字卡片复习（前 50 字）', subject: '语文', category: '打卡', dueAt: '2026-10-13 19:00', status: 'done', source: 'manual' },
  { id: 't21', childId: 'c2', title: '口算 20 以内加减法', subject: '数学', category: '练习', dueAt: '2026-10-13 19:00', status: 'done', source: 'manual' },
  { id: 't22', childId: 'c2', title: '数学练习册 P18-20', subject: '数学', category: '作业', dueAt: '2026-10-15 18:00', status: 'doing', source: 'manual' },
]

export const mockGrades = [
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

export const mockAwards = [
  { id: 'a1', childId: 'c1', title: '三好学生', category: '校级荣誉', date: '2026-06-01', description: '德智体美劳全面发展', hasImage: false },
  { id: 'a2', childId: 'c1', title: '数学竞赛二等奖', category: '学科竞赛', date: '2026-05-20', description: '全市小学生数学竞赛', hasImage: false },
  { id: 'a4', childId: 'c1', title: '作文比赛一等奖', category: '学科竞赛', date: '2026-09-28', description: '校级征文比赛', hasImage: false },
  { id: 'a5', childId: 'c1', title: '阅读之星', category: '班级荣誉', date: '2026-10-08', description: '九月阅读打卡全勤', hasImage: false },
  { id: 'a3', childId: 'c2', title: '阅读小达人', category: '班级荣誉', date: '2026-06-15', description: '学期阅读打卡全勤', hasImage: false },
  { id: 'a6', childId: 'c2', title: '书写规范奖', category: '班级荣誉', date: '2026-10-09', description: '写字工整美观', hasImage: false },
]

export const mockPlatforms = [
  { id: 'p1', name: '某作业平台', type: '作业 / 成绩', status: 'connected', boundAt: '2026-09-01 10:00' },
  { id: 'p2', name: '某在线课程', type: '课程 / 学习记录', status: 'connected', boundAt: '2026-09-05 14:30' },
  { id: 'p3', name: '某题库平台', type: '练习', status: 'disconnected', boundAt: '' },
]

export const mockSyncRecords = [
  { id: 's1', platformId: 'p1', status: 'success', message: '同步成功，新增 12 条数据', count: 12, at: '2026-10-13 08:00' },
  { id: 's2', platformId: 'p2', status: 'success', message: '同步成功，新增 5 条数据', count: 5, at: '2026-10-13 08:02' },
  { id: 's3', platformId: 'p1', status: 'fail', message: '授权过期，请重新绑定', count: 0, at: '2026-10-12 08:00' },
]

export const mockAnalysis = {
  c1: {
    weakness: [
      { subject: '英语', score: 78, level: '待加强', reason: '单词拼写与语法错误较多' },
      { subject: '数学', score: 85, level: '提升空间', reason: '应用题审题不仔细' },
    ],
    summary:
      '小明整体学习状态良好，语文基础扎实，数学稳步提升，英语是当前主要薄弱学科，建议加强单词与语法训练。',
    suggestions: [
      '英语：每天坚持 15 分钟单词听写，重点复习 Unit 1-3 词汇。',
      '数学：针对应用题进行专项练习，培养审题与列式习惯。',
      '语文：保持每日阅读，每周精读 1 篇短文并做摘抄。',
    ],
  },
  c2: {
    weakness: [
      { subject: '语文', score: 90, level: '保持', reason: '拼音与识字掌握良好' },
    ],
    summary: '小红基础扎实，学习习惯良好，各科表现均衡。',
    suggestions: ['保持每日阅读，可适当增加绘本阅读量，培养表达习惯。'],
  },
}

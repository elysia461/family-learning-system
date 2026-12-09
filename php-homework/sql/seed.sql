-- =============================================================
-- 少儿学习管理系统 · 演示数据
-- 口令：demo / demo123   （bcrypt 散列，cost=10）
-- 时间型数据用相对日期生成，保证任何时候演示都有“本周”数据
-- =============================================================
USE learning_php;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE sync_records;
TRUNCATE TABLE study_records;
TRUNCATE TABLE awards;
TRUNCATE TABLE grades;
TRUNCATE TABLE tasks;
TRUNCATE TABLE platforms;
TRUNCATE TABLE children;
TRUNCATE TABLE subjects;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO users (id, username, password_hash, display_name, role) VALUES
(1, 'demo', '$2y$10$24yRE2Es5bU/IxNDL5J4COWbeCpBzhamuG4eY364D4ySxKatsVGoa', '张女士', 'parent');

INSERT INTO children (id, user_id, name, grade, school, class_name, is_current) VALUES
(1, 1, '小明', '三年级', '阳光小学', '三（2）班', 1),
(2, 1, '小红', '一年级', '阳光小学', '一（1）班', 0),
(3, 1, '小咸鱼', '三年级', '阳光小学', '三（2）班', 0);

INSERT INTO subjects (id, code, name, sort_no) VALUES
(1, 'chinese', '语文', 1),
(2, 'math',    '数学', 2),
(3, 'english', '英语', 3),
(4, 'science', '科学', 4),
(5, 'art',     '美术', 5),
(6, 'sport',   '体育', 6);

INSERT INTO tasks (child_id, subject_id, title, type, source, status, due_at, remark) VALUES
(1, 1, '抄写第三单元生字词', '作业', '手动', '进行中', DATE_ADD(NOW(), INTERVAL 1 DAY),  '每课两遍'),
(1, 1, '春江花月夜',         '背诵', '手动', '未开始', DATE_ADD(NOW(), INTERVAL 3 DAY),  ''),
(1, 1, '背诵课文《望庐山瀑布》', '背诵', '手动', '未开始', DATE_ADD(NOW(), INTERVAL 2 DAY), ''),
(1, 1, '背诵古诗《山行》',     '背诵', '手动', '已完成', DATE_SUB(NOW(), INTERVAL 1 DAY), '已背完第二遍'),
(1, 2, '每日口算打卡 20 题',   '打卡', '平台同步', '已完成', DATE_SUB(NOW(), INTERVAL 1 DAY), '平台同步完成'),
(1, 2, '数学练习册 P32–35',   '作业', '手动', '未开始', DATE_ADD(NOW(), INTERVAL 2 DAY), ''),
(1, 3, '阅读理解《秋天的雨》两篇', '阅读', '手动', '未开始', DATE_ADD(NOW(), INTERVAL 4 DAY), '读完写 50 字感受'),
(1, 3, '英语单词听写 Unit 4',  '作业', '手动', '进行中', DATE_ADD(NOW(), INTERVAL 1 DAY), '错词抄三遍'),
(1, 1, '作文《我的周末》300 字', '写作', '手动', '未开始', DATE_ADD(NOW(), INTERVAL 5 DAY), ''),
(2, 1, '拼音拼读练习',        '阅读', '手动', '进行中', DATE_ADD(NOW(), INTERVAL 2 DAY), ''),
(2, 2, '十以内加减法 30 题',  '作业', '平台同步', '已完成', DATE_SUB(NOW(), INTERVAL 1 DAY), '平台同步完成'),
(3, 1, '课外阅读 20 分钟',    '阅读', '手动', '未开始', DATE_ADD(NOW(), INTERVAL 3 DAY), '');

INSERT INTO grades (child_id, subject_id, exam_name, score, full_score, exam_date) VALUES
(1, 1, '第一次月考', 92, 100, DATE_SUB(CURDATE(), INTERVAL 60 DAY)),
(1, 2, '第一次月考', 85, 100, DATE_SUB(CURDATE(), INTERVAL 60 DAY)),
(1, 3, '第一次月考', 78, 100, DATE_SUB(CURDATE(), INTERVAL 60 DAY)),
(1, 1, '期中考试',   86, 100, DATE_SUB(CURDATE(), INTERVAL 30 DAY)),
(1, 2, '期中考试',   88, 100, DATE_SUB(CURDATE(), INTERVAL 30 DAY)),
(1, 3, '期中考试',   75, 100, DATE_SUB(CURDATE(), INTERVAL 30 DAY)),
(1, 1, '单元测试',   96, 100, DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
(1, 2, '单元测试',   91, 100, DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
(1, 3, '单元测试',   80, 100, DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
(1, 1, '随堂听写',   88, 100, DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(2, 1, '期中考试',   94, 100, DATE_SUB(CURDATE(), INTERVAL 30 DAY)),
(2, 2, '期中考试',   90, 100, DATE_SUB(CURDATE(), INTERVAL 30 DAY));

INSERT INTO awards (child_id, title, category, awarded_on, remark) VALUES
(1, '阅读之星',           '班级荣誉', DATE_SUB(CURDATE(), INTERVAL 62 DAY), '九月阅读打卡全勤'),
(1, '作文比赛一等奖',      '学科竞赛', DATE_SUB(CURDATE(), INTERVAL 92 DAY), '校级征文比赛'),
(1, '三好学生',           '校级荣誉', DATE_SUB(CURDATE(), INTERVAL 210 DAY), '德智体美劳全面发展'),
(1, '数学竞赛二等奖',      '学科竞赛', DATE_SUB(CURDATE(), INTERVAL 222 DAY), '全市小学生数学竞赛'),
(2, '小小朗读家',          '班级荣誉', DATE_SUB(CURDATE(), INTERVAL 40 DAY), '班级朗读比赛');

INSERT INTO platforms (id, user_id, name, kind, account, is_bound, bound_at, last_sync_at) VALUES
(1, 1, '某作业平台', '作业 / 成绩',   'zhang_demo', 1, DATE_SUB(NOW(), INTERVAL 40 DAY), DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(2, 1, '某在线课程', '课程 / 学习记录', 'zhang_demo', 1, DATE_SUB(NOW(), INTERVAL 36 DAY), DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(3, 1, '某题库平台', '练习',          '',           0, NULL, NULL);

INSERT INTO sync_records (platform_id, child_id, synced_at, ok, message, item_count) VALUES
(2, 1, DATE_SUB(NOW(), INTERVAL 5 HOUR), 1, '同步成功，新增 5 条数据', 5),
(1, 1, DATE_SUB(NOW(), INTERVAL 7 HOUR), 1, '同步成功，新增 12 条数据', 12),
(1, 1, DATE_SUB(NOW(), INTERVAL 31 HOUR), 0, '授权过期，请重新绑定', 0);

-- 本周学习时长：周一至今天，按 ELT 取计划分钟数（38/52/24/61/45/30/18）
INSERT INTO study_records (child_id, subject_id, day, minutes, source)
SELECT c.id, NULL,
       DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY) + INTERVAL d.n DAY,
       ELT(d.n + 1, 38, 52, 24, 61, 45, 30, 18), '打卡'
FROM children c
JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
      UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6) d
WHERE c.is_current = 1 AND d.n <= WEEKDAY(CURDATE());

INSERT INTO study_records (child_id, subject_id, day, minutes, source)
SELECT c.id, NULL,
       DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY) + INTERVAL d.n DAY,
       ROUND(ELT(d.n + 1, 38, 52, 24, 61, 45, 30, 18) * 0.7), '打卡'
FROM children c
JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
      UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6) d
WHERE c.name = '小红' AND d.n <= WEEKDAY(CURDATE());

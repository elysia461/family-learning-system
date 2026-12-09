-- =============================================================
-- 少儿学习管理系统 · 数据库结构（MySQL / MariaDB 兼容）
-- 数据库：learning_php     字符集：utf8mb4   引擎：InnoDB
-- 说明：所有表均定义主键（实体完整性）与外键（参照完整性），
--       金额/分数类字段用 DECIMAL，时间用 DATETIME/DATE，
--       并对取值范围加 CHECK 约束。
-- =============================================================

CREATE DATABASE IF NOT EXISTS learning_php
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE learning_php;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS sync_records;
DROP TABLE IF EXISTS study_records;
DROP TABLE IF EXISTS awards;
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS platforms;
DROP TABLE IF EXISTS children;
DROP TABLE IF EXISTS subjects;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 用户（家长账号）
CREATE TABLE users (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username      VARCHAR(32)  NOT NULL                COMMENT '登录名',
  password_hash VARCHAR(255) NOT NULL                COMMENT 'bcrypt 口令散列',
  display_name  VARCHAR(32)  NOT NULL                COMMENT '称呼',
  role          ENUM('parent','admin') NOT NULL DEFAULT 'parent' COMMENT '角色',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 孩子档案
CREATE TABLE children (
  id         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '孩子ID',
  user_id    INT UNSIGNED NOT NULL                COMMENT '所属家长',
  name       VARCHAR(32)  NOT NULL                COMMENT '姓名',
  grade      VARCHAR(16)  NOT NULL                COMMENT '年级，如 三年级',
  school     VARCHAR(64)  NOT NULL DEFAULT ''     COMMENT '学校',
  class_name VARCHAR(32)  NOT NULL DEFAULT ''     COMMENT '班级',
  is_current TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '是否当前查看（同一家长至多一个1）',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_children_user (user_id),
  CONSTRAINT fk_children_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='孩子档案表';

-- 3. 学科字典
CREATE TABLE subjects (
  id      INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '学科ID',
  code    VARCHAR(16)  NOT NULL                COMMENT '学科代码',
  name    VARCHAR(16)  NOT NULL                COMMENT '学科名称',
  sort_no SMALLINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '排序号',
  PRIMARY KEY (id),
  UNIQUE KEY uk_subjects_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学科字典表';

-- 4. 学习任务
CREATE TABLE tasks (
  id         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  child_id   INT UNSIGNED NOT NULL                COMMENT '所属孩子',
  subject_id INT UNSIGNED NOT NULL                COMMENT '学科',
  title      VARCHAR(128) NOT NULL                COMMENT '任务内容',
  type       ENUM('作业','背诵','阅读','打卡','写作') NOT NULL DEFAULT '作业' COMMENT '任务类型',
  source     ENUM('手动','平台同步') NOT NULL DEFAULT '手动' COMMENT '来源',
  status     ENUM('未开始','进行中','已完成') NOT NULL DEFAULT '未开始' COMMENT '状态',
  due_at     DATETIME     NOT NULL                COMMENT '截止时间',
  remark     VARCHAR(255) NOT NULL DEFAULT ''     COMMENT '备注',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_tasks_child_status (child_id, status),
  KEY idx_tasks_due (due_at),
  CONSTRAINT fk_tasks_child FOREIGN KEY (child_id)
    REFERENCES children (id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_tasks_subject FOREIGN KEY (subject_id)
    REFERENCES subjects (id) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习任务表';

-- 5. 成绩
CREATE TABLE grades (
  id         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
  child_id   INT UNSIGNED NOT NULL                COMMENT '所属孩子',
  subject_id INT UNSIGNED NOT NULL                COMMENT '学科',
  exam_name  VARCHAR(64)  NOT NULL                COMMENT '考试名称',
  score      DECIMAL(5,2) NOT NULL                COMMENT '得分',
  full_score DECIMAL(5,2) NOT NULL DEFAULT 100.00 COMMENT '满分',
  exam_date  DATE         NOT NULL                COMMENT '考试日期',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_grades_exam (child_id, subject_id, exam_name, exam_date),
  KEY idx_grades_child_date (child_id, exam_date),
  CONSTRAINT fk_grades_child FOREIGN KEY (child_id)
    REFERENCES children (id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_grades_subject FOREIGN KEY (subject_id)
    REFERENCES subjects (id) ON UPDATE CASCADE,
  CONSTRAINT chk_grades_score CHECK (score >= 0 AND score <= full_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 6. 电子奖状
CREATE TABLE awards (
  id         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '奖状ID',
  child_id   INT UNSIGNED NOT NULL                COMMENT '所属孩子',
  title      VARCHAR(64)  NOT NULL                COMMENT '奖项名称',
  category   VARCHAR(32)  NOT NULL DEFAULT '校级荣誉' COMMENT '类别',
  awarded_on DATE         NOT NULL                COMMENT '获奖日期',
  remark     VARCHAR(255) NOT NULL DEFAULT ''     COMMENT '说明',
  photo_path VARCHAR(255) NOT NULL DEFAULT ''     COMMENT '照片相对路径',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_awards_child (child_id),
  CONSTRAINT fk_awards_child FOREIGN KEY (child_id)
    REFERENCES children (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子奖状表';

-- 7. 第三方平台
CREATE TABLE platforms (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '平台ID',
  user_id       INT UNSIGNED NOT NULL                COMMENT '所属家长',
  name          VARCHAR(64)  NOT NULL                COMMENT '平台名称',
  kind          VARCHAR(32)  NOT NULL                COMMENT '类型：作业/课程/练习',
  account       VARCHAR(64)  NOT NULL DEFAULT ''     COMMENT '绑定账号',
  is_bound      TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '是否已绑定',
  bound_at      DATETIME     NULL                    COMMENT '绑定时间',
  last_sync_at  DATETIME     NULL                    COMMENT '最近同步时间',
  PRIMARY KEY (id),
  KEY idx_platforms_user (user_id),
  CONSTRAINT fk_platforms_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方平台表';

-- 8. 同步记录
CREATE TABLE sync_records (
  id         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  platform_id INT UNSIGNED NOT NULL               COMMENT '平台',
  child_id   INT UNSIGNED NULL                    COMMENT '同步到哪个孩子',
  synced_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '同步时间',
  ok         TINYINT(1)   NOT NULL DEFAULT 1      COMMENT '是否成功',
  message    VARCHAR(255) NOT NULL DEFAULT ''     COMMENT '结果说明',
  item_count INT          NOT NULL DEFAULT 0      COMMENT '新增数据条数',
  PRIMARY KEY (id),
  KEY idx_sync_platform (platform_id, synced_at),
  CONSTRAINT fk_sync_platform FOREIGN KEY (platform_id)
    REFERENCES platforms (id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_sync_child FOREIGN KEY (child_id)
    REFERENCES children (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台同步记录表';

-- 9. 学习时长
CREATE TABLE study_records (
  id         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  child_id   INT UNSIGNED NOT NULL                COMMENT '孩子',
  subject_id INT UNSIGNED NULL                    COMMENT '学科，可空表示综合',
  day        DATE         NOT NULL                COMMENT '学习日期',
  minutes    SMALLINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '学习分钟数',
  source     ENUM('打卡','平台','手动') NOT NULL DEFAULT '打卡' COMMENT '来源',
  PRIMARY KEY (id),
  UNIQUE KEY uk_study_day (child_id, day, subject_id),
  KEY idx_study_child_day (child_id, day),
  CONSTRAINT fk_study_child FOREIGN KEY (child_id)
    REFERENCES children (id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_study_subject FOREIGN KEY (subject_id)
    REFERENCES subjects (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习时长表';

-- 10. 汇总视图：每个孩子本周的学习与任务情况
CREATE OR REPLACE VIEW v_child_week_summary AS
SELECT
  c.id                                        AS child_id,
  c.name                                      AS child_name,
  DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY) AS week_start,
  COALESCE((SELECT SUM(s.minutes) FROM study_records s
             WHERE s.child_id = c.id
               AND s.day >= DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY)
               AND s.day <= CURDATE()), 0)     AS week_minutes,
  (SELECT COUNT(*) FROM tasks t WHERE t.child_id = c.id)                       AS task_total,
  (SELECT COUNT(*) FROM tasks t WHERE t.child_id = c.id AND t.status='已完成') AS task_done,
  (SELECT COUNT(*) FROM awards a WHERE a.child_id = c.id)                      AS award_total
FROM children c;

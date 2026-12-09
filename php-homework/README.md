# 少儿学习管理系统 · PHP + MySQL 版

数据库课程大作业（实验 15、17-18：数据库 Web 应用软件系统设计开发）。
一个家长侧的 Web 系统：管理多个孩子的学习任务、成绩、学习时长、
电子奖状与第三方平台同步，数据全部落在 MySQL（MariaDB）里。

- 技术栈：**PHP 8.3（服务端渲染） + MySQL/MariaDB 10.11 + 原生 HTML/CSS/JS + ECharts**
- 无框架、无构建步骤：改完 PHP 刷新即可
- 19 条功能用例 + 20 条自动化冒烟测试全部通过（见 `docs/03-测试用例.md`）

![首页](docs/screenshots/01_dashboard.png)

## 目录结构

```
php-homework/
├── index.php            入口（已登录跳首页，未登录跳登录）
├── login.php            登录（bcrypt 校验 + CSRF）
├── logout.php
├── dashboard.php        本周概览
├── tasks.php            学习任务（增删改 + 状态筛选）
├── grades.php           成绩与学习（增删改 + 趋势图）
├── analysis.php         智能分析（薄弱学科 + 建议）
├── awards.php           电子奖状（含图片上传）
├── platforms.php        平台接入（绑定/解绑/手动同步）
├── children.php         孩子档案（增删改 + 切换当前）
├── child_switch.php     切换当前孩子
├── lib/
│   ├── boot.php         数据库连接、鉴权、CSRF、通用工具
│   └── layout.php       页面外壳（侧栏、顶栏、票根页头、页脚、图标）
├── api/
│   ├── study_time.php   本周每天学习时长（JSON）
│   └── grade_trend.php  各科成绩趋势（JSON）
├── assets/
│   ├── css/app.css      颜色/字号变量 + 全部组件样式
│   ├── js/app.js        ECharts 主题、弹层、确认框、贴纸自适应
│   ├── vendor/echarts.min.js
│   └── img/             插画、印章、角落贴纸
├── sql/
│   ├── schema.sql       建库建表（9 表 + 1 视图）
│   └── seed.sql         演示数据
├── tests/smoke_test.py  20 条自动化冒烟测试
├── docs/                需求分析 / 数据库设计 / 测试用例 / 答辩提纲 / 截图
└── uploads/             奖状照片（运行时生成，已 gitignore）
```

## 环境要求

| 项 | 版本 |
| --- | --- |
| PHP | 8.0+（开发环境 8.3.37 NTS），需 `pdo_mysql`、`mbstring` |
| 数据库 | MySQL 5.7+ / MariaDB 10.4+（开发环境 MariaDB 10.11，端口 3307） |
| 浏览器 | Edge / Chrome |

## 快速开始

### 1. 建库并导入演示数据

```bash
# 建库建表
mysql -h 127.0.0.1 -P 3307 -u root --default-character-set=utf8mb4 < sql/schema.sql
# 演示数据（1 家长 / 3 孩子 / 12 任务 / 12 成绩 / 5 奖状 / 3 平台）
mysql -h 127.0.0.1 -P 3307 -u root --default-character-set=utf8mb4 < sql/seed.sql
```

> 用 phpMyAdmin 的话：新建数据库 `learning_php`（`utf8mb4_unicode_ci`），再导入这两个 `.sql` 文件即可。

### 2. 改连接配置

编辑 `lib/boot.php` 顶部常量：

```php
const DB_HOST = '127.0.0.1';
const DB_PORT = 3307;         // MySQL 默认 3306，按实际改
const DB_NAME = 'learning_php';
const DB_USER = 'root';
const DB_PASS = '';
```

### 3. 启动

```bash
# 方式 A：PHP 内置服务器（最快）
php -S 127.0.0.1:8090 -t php-homework

# 方式 B：放到 phpstudy 的站点根目录（如 D:/phpstudy_pro/WWW/），用 Apache/Nginx 访问
```

浏览器打开 <http://127.0.0.1:8090/login.php>。

**演示账号：`demo` / `demo123`**

## 功能一览

| 模块 | 能做什么 |
| --- | --- |
| 本周概览 | 任务数 / 完成数 / 完成率 / 奖状数、本周学习时长折线、待办 TOP5、最近 5 条成绩 |
| 学习任务 | 按状态筛选、按学科分组显示完成进度；新建、编辑、下拉直接改状态、删除 |
| 成绩与学习 | 各科趋势折线、各科平均分与等级、成绩列表；录入（得分不得超过满分、同考试防重）、编辑、删除 |
| 智能分析 | 平均分 < 80 判为薄弱学科，给出原因与 3 条可执行建议、综合分析摘要 |
| 电子奖状 | 荣誉墙卡片；上传照片（jpg/png/webp，≤4MB）、新增、编辑、删除（同步清理图片） |
| 平台接入 | 绑定 / 解绑第三方平台；手动同步会写入平台来源任务 + 学习记录 + 同步记录 |
| 孩子档案 | 多孩子增删改，至少保留 1 个；切换当前孩子，全站数据跟随切换；删除时级联清理 |

## 界面

| 首页 | 任务 |
| --- | --- |
| ![首页](docs/screenshots/01_dashboard.png) | ![任务](docs/screenshots/02_tasks.png) |

| 成绩 | 智能分析 |
| --- | --- |
| ![成绩](docs/screenshots/03_grades.png) | ![分析](docs/screenshots/04_analysis.png) |

| 电子奖状 | 平台接入 |
| --- | --- |
| ![奖状](docs/screenshots/05_awards.png) | ![平台](docs/screenshots/06_platforms.png) |

| 孩子档案 | 登录 |
| --- | --- |
| ![孩子](docs/screenshots/07_children.png) | ![登录](docs/screenshots/00_login.png) |

## 测试

```bash
# 先启动服务与数据库，然后：
python tests/smoke_test.py
```

脚本用标准库模拟浏览器，覆盖登录、鉴权、CSRF、增删改、唯一键、平台同步等 20 条用例，
并直接查库校验结果。明细与缺陷记录见 [`docs/03-测试用例.md`](docs/03-测试用例.md)。

## 设计要点

1. **服务端渲染 + 少量 JSON 接口**：页面直出，图表数据走 `api/`，避免前端路由与打包。
2. **唯一索引兜底业务规则**：成绩 `UNIQUE(child_id, subject_id, exam_name, exam_date)`、
   学习时长 `UNIQUE(child_id, day, subject_id)`，同步时用 `ON DUPLICATE KEY UPDATE` 累加。
3. **`is_current` 标记当前孩子**：库里存 + 会话存，切浏览器不用重选；删除当前孩子时自动补位。
4. **安全**：PDO 预处理防注入、`htmlspecialchars` 防 XSS、CSRF 令牌、bcrypt 存密码、
   上传做类型与大小双校验。
5. **样式集中管理**：颜色、字号、间距与组件样式写在 `assets/css/app.css` 顶部的变量区，
   页面只引用类名，换配色或调整密度改一处即可全站生效。

## 小组分工

| 成员 | 负责 | 主要交付物 |
| --- | --- | --- |
| 杨海真 | 数据库设计与后端实现 | `sql/schema.sql`、`sql/seed.sql`、`lib/boot.php`、`lib/layout.php`、`api/*.php` |
| 陈晓玲 | 页面实现与交互 | 7 个业务页面、`assets/css/app.css`、`assets/js/app.js` |
| 黄悦淳 | 需求、测试与文档 | `docs/01–04`、`tests/smoke_test.py`、答辩 PPT |

讲解分工见 [docs/04-答辩提纲.md](docs/04-答辩提纲.md)。

## 文档

- [需求分析](docs/01-需求分析.md)
- [数据库设计（E-R、数据字典、关键 SQL）](docs/02-数据库设计.md)
- [测试用例与结果](docs/03-测试用例.md)
- [答辩提纲（10 分钟演示流程）](docs/04-答辩提纲.md)

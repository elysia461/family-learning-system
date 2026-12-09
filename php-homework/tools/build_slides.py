"""生成答辩 PPT（数据库大作业）—— python-pptx 构建，16:9。

用法：
    python tools/build_slides.py
输出：
    docs/少儿学习管理系统-答辩.pptx
"""
import os
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE, MSO_CONNECTOR
from pptx.oxml.ns import qn
import copy

NAVY = RGBColor(0x0A, 0x3F, 0x72)
BLUE = RGBColor(0x16, 0x68, 0xB8)
MID = RGBColor(0x4E, 0x9B, 0xD6)
WASH = RGBColor(0xE8, 0xF1, 0xFA)
GOLD = RGBColor(0xC7, 0xA2, 0x53)
INK = RGBColor(0x0D, 0x13, 0x19)
SOFT = RGBColor(0x55, 0x61, 0x6B)
FAINT = RGBColor(0x8A, 0x95, 0x9E)
HAIR = RGBColor(0xD8, 0xE2, 0xEC)
PAPER = RGBColor(0xFF, 0xFF, 0xFF)
GROUND = RGBColor(0xF4, 0xF8, 0xFC)
ALARM = RGBColor(0xB3, 0x40, 0x2F)
OK = RGBColor(0x1D, 0x7A, 0x4D)

SERIF = "SimSun"
SANS = "Microsoft YaHei"
MONO = "Consolas"

W, H = 13.333, 7.5
HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def new_deck():
    prs = Presentation()
    prs.slide_width = Inches(W)
    prs.slide_height = Inches(H)
    return prs


def blank(prs):
    s = prs.slides.add_slide(prs.slide_layouts[6])
    bg = s.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, Inches(W), Inches(H))
    bg.fill.solid()
    bg.fill.fore_color.rgb = PAPER
    bg.line.fill.background()
    bg.shadow.inherit = False
    return s


def rect(slide, x, y, w, h, fill=None, line=None, lw=0.75, shape=MSO_SHAPE.RECTANGLE):
    sh = slide.shapes.add_shape(shape, Inches(x), Inches(y), Inches(w), Inches(h))
    if fill is None:
        sh.fill.background()
    else:
        sh.fill.solid()
        sh.fill.fore_color.rgb = fill
    if line is None:
        sh.line.fill.background()
    else:
        sh.line.color.rgb = line
        sh.line.width = Pt(lw)
    sh.shadow.inherit = False
    return sh


def hline(slide, x, y, w, color=HAIR, lw=0.75):
    ln = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x), Inches(y), Inches(x + w), Inches(y))
    ln.line.color.rgb = color
    ln.line.width = Pt(lw)


def vline(slide, x, y, h, color=HAIR, lw=0.75):
    ln = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x), Inches(y), Inches(x), Inches(y + h))
    ln.line.color.rgb = color
    ln.line.width = Pt(lw)


def text(slide, x, y, w, h, s, size=12, color=INK, bold=False, font=SANS,
         align=PP_ALIGN.LEFT, anchor=MSO_ANCHOR.TOP, spacing=1.0, space_after=2):
    tb = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = tb.text_frame
    tf.word_wrap = True
    tf.margin_left = 0
    tf.margin_right = 0
    tf.margin_top = 0
    tf.margin_bottom = 0
    tf.vertical_anchor = anchor
    lines = s.split("\n")
    for i, line in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.alignment = align
        p.line_spacing = spacing
        p.space_after = Pt(space_after)
        r = p.add_run()
        r.text = line
        r.font.size = Pt(size)
        r.font.bold = bold
        r.font.name = font
        r.font.color.rgb = color
    return tb


def mono_caps(slide, x, y, w, s, size=9, color=FAINT, align=PP_ALIGN.LEFT):
    return text(slide, x, y, w, 0.22, s, size=size, color=color, font=MONO, align=align)


def ticket_bar(slide, page):
    rect(slide, 0, 0, W, 0.34, fill=NAVY)
    mono_caps(slide, 0.5, 0.075, 6.0, "F A M I L Y   ·   L E A R N I N G   ·   S Y S T E M", 8.5, RGBColor(0xD8, 0xE6, 0xF4))
    mono_caps(slide, 10.4, 0.075, 2.4, f"PHP + MySQL   /   {page:02d}", 8.5, RGBColor(0xD8, 0xE6, 0xF4), PP_ALIGN.RIGHT)


def footer(slide, page, note="SHENZHEN TECHNOLOGY UNIVERSITY  ·  DATABASE SYSTEMS"):
    hline(slide, 0.5, 6.98, W - 1.0, HAIR)
    mono_caps(slide, 0.5, 7.06, 7.0, note, 7.5, FAINT)
    mono_caps(slide, 10.3, 7.06, 2.5, f"{page:02d} / 11", 7.5, FAINT, PP_ALIGN.RIGHT)


def diamond(slide, x, y, size=0.1, color=GOLD):
    d = rect(slide, x, y, size, size, fill=color, shape=MSO_SHAPE.DIAMOND)
    return d


def slide_head(slide, kicker, title, sub=None, page=1):
    ticket_bar(slide, page)
    diamond(slide, 0.5, 0.86, 0.13)
    text(slide, 0.72, 0.74, 9.5, 0.5, title, 26, INK, True, SERIF)
    mono_caps(slide, 9.9, 0.86, 3.0, kicker, 9, FAINT, PP_ALIGN.RIGHT)
    if sub:
        text(slide, 0.5, 1.32, 11.5, 0.32, sub, 11.5, SOFT, spacing=1.15)
    hline(slide, 0.5, 1.74, W - 1.0, HAIR)
    footer(slide, page)


# ---------------------------------------------------------------- 1. 封面
def s01(prs):
    s = blank(prs)
    rect(s, 0, 0, W, 0.34, fill=NAVY)
    mono_caps(s, 0.5, 0.075, 7.0, "F A M I L Y   ·   L E A R N I N G   ·   S Y S T E M", 8.5, RGBColor(0xD8, 0xE6, 0xF4))
    mono_caps(s, 10.2, 0.075, 2.6, "2026 / 12", 8.5, RGBColor(0xD8, 0xE6, 0xF4), PP_ALIGN.RIGHT)

    # 右侧坐标纸块
    rect(s, 9.0, 0.34, W - 9.0, H - 0.34, fill=GROUND)

    diamond(s, 0.9, 2.06, 0.16)
    text(s, 1.18, 1.86, 7.6, 0.85, "少儿学习管理系统", 44, INK, True, SERIF)
    mono_caps(s, 1.2, 2.86, 7.0, "PHP  +  MYSQL   DATABASE  WEB  APPLICATION", 10, BLUE)

    hline(s, 0.9, 3.36, 7.4, INK, 1.0)
    text(s, 0.9, 3.56, 7.4, 0.9,
         "一个家长侧 Web 系统，把多个孩子的学习数据收在一处：\n任务、成绩、学习时长、奖状与平台同步，全部落在 MySQL。",
         12.5, SOFT, spacing=1.55)

    # 三联指标
    for i, (num, label) in enumerate([("9", "数据表 + 1 视图"), ("19", "功能用例"), ("20", "自动化测试全通过")]):
        x = 0.9 + i * 2.55
        mono_caps(s, x, 4.86, 2.3, f"0{i + 1}", 8.5, FAINT)
        text(s, x, 5.06, 2.3, 0.5, num, 26, NAVY, True, SERIF)
        text(s, x, 5.56, 2.3, 0.3, label, 10, SOFT)

    hline(s, 0.9, 6.5, 7.4, HAIR)
    text(s, 0.9, 6.58, 8.2, 0.6, "数据库系统 · 实验 15、17-18 综合大作业\n杨海真 · 陈晓玲 · 黄悦淳　|　深圳技术大学 大数据与互联网学院 · 物联网工程 2024 级", 9.2, SOFT, spacing=1.4)

    # 右侧信息卡
    rect(s, 9.55, 1.35, 3.3, 4.85, fill=PAPER, line=INK, lw=1.0)
    vline(s, 9.55 + 0.14, 1.35 + 0.14, 0.9, BLUE, 1.6)
    hline(s, 9.55 + 0.14, 1.35 + 0.14, 0.9, BLUE, 1.6)
    mono_caps(s, 9.78, 1.6, 2.9, "CONTENTS", 9, FAINT)
    items = ["01  背景与目标", "02  系统架构", "03  功能结构", "04  数据库设计",
             "05  关键 SQL", "06  三人分工", "07  现场演示", "08  测试与安全"]
    for i, it in enumerate(items):
        y = 1.96 + i * 0.5
        text(s, 9.78, y, 2.9, 0.3, it, 10.8, INK, True, SANS)
        if i < len(items) - 1:
            hline(s, 9.78, y + 0.38, 2.86, HAIR)
    return s


# ------------------------------------------------------- 2. 背景与目标
def s02(prs):
    s = blank(prs)
    slide_head(s, "BACKGROUND  /  GOAL", "为什么做这个系统", "家长的焦虑不在「不会用手机」，而在「数据散得到处都是」。", 2)

    pains = [
        ("任务靠记", "作业截止时间在班级群、纸质便签里，漏一次就被老师点名。"),
        ("成绩只有分数", "卷子拍完就沉底，看不出「哪一科在掉」，更不会自动算平均分。"),
        ("学习时长没概念", "孩子说「学了两小时」，家长无法核对，也没法和任务对上。"),
    ]
    for i, (t, d) in enumerate(pains):
        x = 0.5 + i * 4.15
        rect(s, x, 2.0, 3.85, 1.62, fill=PAPER, line=HAIR, lw=1.0)
        mono_caps(s, x + 0.22, 2.14, 3.4, f"PAIN  0{i + 1}", 8.5, ALARM)
        text(s, x + 0.22, 2.4, 3.4, 0.36, t, 14, INK, True, SERIF)
        text(s, x + 0.22, 2.86, 3.4, 0.95, d, 10.5, SOFT, spacing=1.5)

    mono_caps(s, 0.5, 3.95, 6.0, "OUR  ANSWER", 9, BLUE)
    text(s, 0.5, 4.2, 6.6, 1.0,
         "一个家长侧 Web 系统：登录后在同一个界面里管理多个孩子的\n"
         "任务、成绩、学习时长、奖状，并依据数据自动给出薄弱学科与建议。",
         13, INK, spacing=1.6)

    bullets = ["按孩子隔离数据，顶栏一键切换", "增删改全部在列表里完成，演示即可复现", "约束放在数据库层，重复录入与脏数据进不来"]
    for i, b in enumerate(bullets):
        y = 5.12 + i * 0.42
        diamond(s, 0.55, y + 0.07, 0.09)
        text(s, 0.78, y, 5.6, 0.34, b, 10.5, SOFT)

    # 右侧目标卡：范围
    rect(s, 7.55, 3.95, 5.3, 2.55, fill=WASH, line=None)
    mono_caps(s, 7.8, 4.11, 4.8, "SCOPE", 9, NAVY)
    rows = [("载体", "Web（PC 浏览器）"), ("角色", "家长"), ("不做", "学生端 / 真实第三方授权 / 消息推送"), ("数据库", "MySQL 8（开发用 MariaDB 10.11）")]
    for i, (k, v) in enumerate(rows):
        y = 4.4 + i * 0.5
        text(s, 7.8, y, 0.9, 0.3, k, 10, NAVY, True)
        text(s, 8.75, y, 3.9, 0.3, v, 10, SOFT)
    return s


# --------------------------------------------------------- 3. 系统架构
def s03(prs):
    s = blank(prs)
    slide_head(s, "ARCHITECTURE", "系统架构：服务端渲染 + 少量 JSON 接口", "无框架、无构建步骤：改完 PHP 刷新即可，方便课上演示与排错。", 3)

    boxes = [
        (0.5, "浏览器", "Edge / Chrome\nHTML + CSS + JS\nECharts 5.5（本地引入）", PAPER, HAIR),
        (3.6, "PHP 8.3 页面层", "10 个页面 + 2 个接口\nlib/boot.php 鉴权与工具\nlib/layout.php 页面外壳", WASH, None),
        (6.7, "PDO 数据访问", "全部预处理语句\nex() / q() / q1() / qv()\n事务处理切换孩子", PAPER, HAIR),
        (9.8, "MySQL / MariaDB", "learning_php\n9 表 + 1 视图\nInnoDB · utf8mb4", NAVY, None),
    ]
    for x, t, d, fill, line in boxes:
        rect(s, x, 2.15, 2.85, 1.6, fill=fill, line=line, lw=1.0)
        dark = fill == NAVY
        text(s, x + 0.2, 2.3, 2.5, 0.34, t, 12.5, PAPER if dark else INK, True, SERIF)
        text(s, x + 0.2, 2.72, 2.55, 0.95, d, 9.5, RGBColor(0xC9, 0xDD, 0xF0) if dark else SOFT, spacing=1.35)
    for x in (3.35, 6.45, 9.55):
        ln = s.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x), Inches(2.95), Inches(x + 0.22), Inches(2.95))
        ln.line.color.rgb = BLUE
        ln.line.width = Pt(1.2)

    # 请求链路
    mono_caps(s, 0.5, 4.05, 6.0, "REQUEST  路径", 9, BLUE)
    path = [
        ("登录", "POST login.php → password_verify → session"),
        ("页面", "GET tasks.php → 预处理查询 → HTML 直出"),
        ("图表", "GET api/study_time.php → JSON → ECharts 渲染"),
    ]
    for i, (k, v) in enumerate(path):
        y = 4.34 + i * 0.46
        text(s, 0.55, y, 0.75, 0.3, k, 10, NAVY, True)
        mono_caps(s, 1.4, y + 0.02, 5.4, v, 9, SOFT)

    # 右下：文件结构
    rect(s, 7.3, 4.05, 5.55, 2.65, fill=GROUND)
    mono_caps(s, 7.55, 4.2, 5.0, "目录结构", 9, BLUE)
    tree = ("php-homework/\n"
            "├─ *.php            8 个业务页面 + 登录/切换\n"
            "├─ api/             study_time · grade_trend\n"
            "├─ lib/             boot.php · layout.php\n"
            "├─ assets/          css · js · vendor · img\n"
            "├─ sql/             schema.sql · seed.sql\n"
            "└─ tests/           smoke_test.py（20 条）")
    text(s, 7.55, 4.48, 5.05, 2.1, tree, 8.5, SOFT, font=MONO, spacing=1.3)
    return s


# --------------------------------------------------------- 4. 功能结构
def s04(prs):
    s = blank(prs)
    slide_head(s, "FEATURES", "七块功能，覆盖一整个学习周", "每块都能独立演示增删改；数据都挂在「当前孩子」下。", 4)

    mods = [
        ("01", "本周概览", "任务数 / 完成率 / 奖状数\n学习时长折线 · 待办 TOP5\n最近 5 条成绩"),
        ("02", "学习任务", "按状态筛选、按学科分组\n新建 · 编辑 · 下拉改状态 · 删除\n平台来源标签"),
        ("03", "成绩与学习", "各科趋势折线 · 平均分与等级\n录入（满分校验 / 防重）\n编辑 · 删除"),
        ("04", "智能分析", "平均分 < 80 判为薄弱\n原因拆解 · 3 条建议\n综合分析摘要"),
        ("05", "电子奖状", "荣誉墙卡片\n上传照片（≤4MB）\n新增 · 编辑 · 删除"),
        ("06", "平台接入", "绑定 / 解绑\n手动同步写任务与时长\n同步记录表"),
        ("07", "孩子档案", "增删改 · 至少保留 1 个\n切换当前孩子\n删除级联清理"),
    ]
    for i, (no, t, d) in enumerate(mods):
        col, row = i % 4, i // 4
        x = 0.5 + col * 3.16
        y = 2.0 + row * 2.16
        h = 1.86
        rect(s, x, y, 2.92, h, fill=PAPER, line=HAIR, lw=1.0)
        mono_caps(s, x + 0.18, y + 0.14, 2.5, no, 13, GOLD)
        text(s, x + 0.18, y + 0.46, 2.5, 0.34, t, 13.5, INK, True, SERIF)
        hline(s, x + 0.18, y + 0.86, 2.56, HAIR)
        text(s, x + 0.18, y + 0.98, 2.56, 1.05, d, 9, SOFT, spacing=1.4)
    return s


# ----------------------------------------------------------- 5. E-R 图
def s05(prs):
    s = blank(prs)
    slide_head(s, "DATABASE  /  E-R", "数据库设计：9 表 1 视图", "一条主线：家长 → 孩子 → 任务 / 成绩 / 奖状 / 学习时长；学科与平台在两侧。", 5)

    def card(x, y, w, h, name, fields, dark=False):
        rect(s, x, y, w, h, fill=PAPER, line=INK, lw=0.9)
        rect(s, x, y, w, 0.27, fill=NAVY)
        text(s, x + 0.1, y + 0.045, w - 0.2, 0.22, name, 9, PAPER, True, MONO)
        text(s, x + 0.11, y + 0.34, w - 0.22, h - 0.38, fields, 7.8, SOFT, font=MONO, spacing=1.28)

    # 第一列：账号与档案
    mono_caps(s, 0.5, 1.82, 2.6, "ACCOUNT", 8, BLUE)
    card(0.5, 2.02, 2.7, 0.82, "users", "id PK · username UNIQUE\npassword_hash · role")
    card(0.5, 3.02, 2.7, 1.12, "children", "id PK\nuser_id FK → users CASCADE\nname / grade / school\nis_current  ← 当前孩子")
    card(0.5, 4.32, 2.7, 0.82, "platforms", "id PK · user_id FK\nname / kind / is_bound")

    # 第二列：业务数据
    mono_caps(s, 4.65, 1.82, 3.0, "DATA  (child_id)", 8, BLUE)
    card(4.65, 2.02, 3.1, 1.0, "tasks", "id PK · child_id FK · subject_id FK\ntitle / type / source / status\ndue_at  INDEX")
    card(4.65, 3.16, 3.1, 1.16, "grades", "id PK · child_id FK · subject_id FK\nscore ≤ full_score  CHECK\nUNIQUE(child, subject, exam, date)")
    card(4.65, 4.46, 3.1, 0.86, "awards", "id PK · child_id FK\ntitle / category / photo_path")
    card(4.65, 5.46, 3.1, 1.14, "study_records", "id PK · child_id FK · subject_id FK\nday / minutes / source\nUNIQUE(child, day, subject_id)")

    # 第三列：字典与同步
    mono_caps(s, 8.6, 1.82, 2.4, "DICT  /  SYNC", 8, BLUE)
    card(8.6, 2.02, 2.45, 0.82, "subjects", "id PK · code UNIQUE\nname / sort_no")
    card(8.6, 3.02, 2.45, 1.0, "sync_records", "id PK · platform_id FK\nchild_id  SET NULL\nok / message / item_count")

    rect(s, 8.6, 4.46, 2.45, 1.14, fill=WASH)
    mono_caps(s, 8.72, 4.58, 2.2, "VIEW", 8, NAVY)
    text(s, 8.72, 4.76, 2.3, 0.4, "v_child_week_summary", 7.4, NAVY, True, MONO)
    text(s, 8.72, 5.06, 2.3, 0.6, "本周分钟数 / 任务完成数 / 奖状数", 8, NAVY)

    text(s, 8.6, 5.72, 2.6, 0.75, "subjects 被 tasks /\ngrades / study_records\n三张表共同引用", 8, FAINT, spacing=1.35)

    # 关系线：children → 业务表
    def arrow(x1, y1, x2, y2, label="", dashed=False, color=BLUE, lx=None, ly=None):
        ln = s.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x1), Inches(y1), Inches(x2), Inches(y2))
        ln.line.color.rgb = color
        ln.line.width = Pt(1.0)
        if label:
            lx = (x1 + x2) / 2 + 0.02 if lx is None else lx
            ly = (y1 + y2) / 2 - 0.3 if ly is None else ly
            text(s, lx, ly, 0.6, 0.2, label, 7.5, FAINT, font=MONO)

    arrow(1.85, 2.86, 1.85, 3.02, "1:N", lx=2.02, ly=2.86)
    arrow(3.25, 3.44, 4.65, 2.62, "1:N")
    arrow(3.25, 3.66, 4.65, 3.7, "1:N")
    arrow(3.25, 4.02, 4.65, 4.82, "1:N")
    arrow(3.25, 4.3, 4.65, 5.92, "1:N")

    hline(s, 0.5, 6.84, W - 1.0, HAIR)
    mono_caps(s, 0.5, 6.92, 12.3, "FK 全部 InnoDB  ·  删孩子 CASCADE 清理业务数据  ·  同步记录 SET NULL 保留历史  ·  唯一索引防重复 / 重复计时", 8, FAINT)
    return s


# ---------------------------------------------------------- 6. 表清单
def s06(prs):
    s = blank(prs)
    slide_head(s, "DATABASE  /  TABLES", "表结构与关键约束", "9 张表各司其职，业务规则优先由数据库保证。", 6)

    heads = ["表名", "作用", "关键字段与约束"]
    colx = [0.5, 2.5, 5.2]
    colw = [1.9, 2.6, 7.4]
    rect(s, 0.5, 1.95, W - 1.0, 0.34, fill=WASH)
    for h, x, w in zip(heads, colx, colw):
        mono_caps(s, x + 0.08, 2.02, w, h.upper() if h == "表名" else h, 9, NAVY)

    rows = [
        ("users", "家长账号", "username UNIQUE；password_hash 存 bcrypt；role 预留管理员"),
        ("children", "孩子档案", "user_id FK CASCADE；is_current 标记当前查看的孩子"),
        ("subjects", "学科字典", "code UNIQUE（chinese/math/…）；任务、成绩、时长共用"),
        ("tasks", "学习任务", "child_id / subject_id FK；type·source·status 三个 ENUM；索引 (child_id, due_at)"),
        ("grades", "成绩", "UNIQUE(child, subject, exam_name, exam_date)；CHECK(score ≤ full_score)"),
        ("awards", "电子奖状", "child_id FK CASCADE；photo_path 指向 uploads/"),
        ("platforms", "第三方平台", "user_id FK；is_bound · bound_at · last_sync_at"),
        ("sync_records", "同步记录", "platform_id FK CASCADE；child_id ON DELETE SET NULL 保留历史"),
        ("study_records", "学习时长", "UNIQUE(child, day, subject_id)；同步时 ON DUPLICATE KEY UPDATE 累加"),
    ]
    y = 2.32
    for i, (t, d, c) in enumerate(rows):
        h = 0.44
        if i % 2 == 1:
            rect(s, 0.5, y, W - 1.0, h, fill=GROUND)
        mono_caps(s, colx[0] + 0.08, y + 0.11, colw[0], t, 9.5, INK)
        text(s, colx[1] + 0.08, y + 0.09, colw[1], 0.3, d, 10, SOFT)
        text(s, colx[2] + 0.08, y + 0.09, colw[2], 0.3, c, 9, SOFT)
        hline(s, 0.5, y + h, W - 1.0, HAIR)
        y += h

    rect(s, 0.5, 6.42, W - 1.0, 0.46, fill=WASH)
    mono_caps(s, 0.65, 6.53, 1.2, "VIEW", 9, NAVY)
    text(s, 1.5, 6.5, 10.8, 0.3, "v_child_week_summary：本周一为起点，聚合每个孩子的学习分钟、任务完成数、奖状数（首页与档案列表共用）", 9, NAVY)
    return s


# ---------------------------------------------------------- 7. 关键 SQL
def s07(prs):
    s = blank(prs)
    slide_head(s, "DATABASE  /  SQL", "关键 SQL：约束与统计怎么写", "页面里的 SQL 全部预处理；这里挑三段最能体现设计的。", 7)

    def code(x, y, w, h, title, body):
        rect(s, x, y, w, h, fill=RGBColor(0x0B, 0x18, 0x24))
        mono_caps(s, x + 0.18, y + 0.12, w - 0.3, title, 8, RGBColor(0x8F, 0xB4, 0xD6))
        text(s, x + 0.18, y + 0.42, w - 0.36, h - 0.5, body, 8.5,
             RGBColor(0xE6, 0xEF, 0xF7), font=MONO, spacing=1.32)

    code(0.5, 1.98, 6.05, 2.2, "01 本周学习时长（按天）", """SELECT day, SUM(minutes) AS m
FROM study_records
WHERE child_id = ? AND day >= ?
  AND day <= CURDATE()
GROUP BY day ORDER BY day;""")

    code(6.75, 1.98, 6.05, 2.2, "02 各科平均分（薄弱学科）", """SELECT s.id, s.name,
       ROUND(AVG(g.score), 1) AS avg_score,
       COUNT(g.id) AS cnt
FROM subjects s
LEFT JOIN grades g
  ON g.subject_id = s.id AND g.child_id = ?
GROUP BY s.id, s.name ORDER BY s.sort_no;""")

    code(0.5, 4.35, 6.05, 2.25, "03 平台同步：时长累加", """INSERT INTO study_records
  (child_id, subject_id, day, minutes, source)
VALUES (?, ?, CURDATE(), 12, '平台')
ON DUPLICATE KEY UPDATE
  minutes = minutes + VALUES(minutes);""")

    # 右侧要点
    rect(s, 6.75, 4.35, 6.05, 2.25, fill=WASH)
    mono_caps(s, 6.95, 4.5, 5.6, "为什么这么写", 9, NAVY)
    pts = [
        "本周起点用 WEEKDAY() 推算，不依赖 PHP 时区计算。",
        "薄弱学科在 SQL 里聚合完再判断，避免把全部成绩拉到 PHP 里算。",
        "同步用唯一键 + ON DUPLICATE KEY UPDATE，同一天多次同步只累加分钟。",
    ]
    for i, p in enumerate(pts):
        y = 4.82 + i * 0.56
        diamond(s, 7.0, y + 0.08, 0.09)
        text(s, 7.22, y, 5.3, 0.5, p, 9.5, NAVY, spacing=1.4)
    return s


# ---------------------------------------------------------- 8. 三人分工
def s08(prs):
    s = blank(prs)
    slide_head(s, "TEAM", "三人分工：一个人一条线，最后在联调时合上",
               "杨海真负责数据与服务端，陈晓玲负责页面与交互，黄悦淳负责需求、测试与文档。", 8)

    people = [
        ("杨海真", "组长 · 数据库与后端",
         ["9 表 1 视图：主外键、唯一索引、CHECK 与级联策略",
          "PDO 数据访问层、登录鉴权（bcrypt + 会话）",
          "CSRF 校验、上传校验、两个统计接口",
          "交付 sql/schema.sql、sql/seed.sql、lib/boot.php"]),
        ("陈晓玲", "页面实现与交互",
         ["7 个业务页面的模板结构、列表与表单",
          "弹层新增 / 编辑、状态下拉、筛选与二次确认",
          "ECharts 趋势图接入（两个 JSON 接口取数）",
          "交付 7 个页面、assets/css/app.css、assets/js/app.js"]),
        ("黄悦淳", "需求、测试与文档",
         ["需求分析：19 条用例、业务规则与验收标准",
          "20 条自动化测试脚本、缺陷复现与回归",
          "测试记录、答辩 PPT 与讲解节奏",
          "交付 docs/01–04、tests/smoke_test.py"]),
    ]
    for i, (name, role, bullets) in enumerate(people):
        x = 0.5 + i * 4.17
        rect(s, x, 1.95, 3.95, 3.25, fill=PAPER, line=INK, lw=0.9)
        rect(s, x, 1.95, 3.95, 0.07, fill=BLUE)
        text(s, x + 0.22, 2.12, 3.4, 0.42, name, 15, NAVY, True)
        mono_caps(s, x + 0.22, 2.55, 3.4, role, 8.5, GOLD)
        hline(s, x + 0.22, 2.78, 3.5, HAIR)
        for j, b in enumerate(bullets):
            text(s, x + 0.22, 2.86 + j * 0.56, 3.55, 0.5, "·  " + b, 8.6, SOFT, spacing=1.2)

    rect(s, 0.5, 5.4, 12.33, 1.42, fill=WASH)
    mono_caps(s, 0.75, 5.54, 4.0, "讲解分工  /  10 分钟", 9, NAVY)
    plan = [("杨海真", "P2 背景 · P3 架构 · P5 E-R\nP6 表结构 · P7 关键 SQL", "约 4.5 分钟"),
            ("陈晓玲", "P4 七块功能 · P9 现场演示\n（增 / 改 / 删 / 联动）", "约 3.5 分钟"),
            ("黄悦淳", "P10 测试与安全\nP11 总结与展望", "约 2 分钟")]
    for i, (who, what, dur) in enumerate(plan):
        x = 0.75 + i * 4.05
        text(s, x, 5.78, 3.8, 0.28, who, 10.5, NAVY, True)
        text(s, x, 6.06, 3.8, 0.5, what, 8.2, NAVY, spacing=1.25)
        mono_caps(s, x + 2.35, 6.4, 1.5, dur, 7.6, FAINT)
    return s


# -------------------------------------------------------- 9. 演示脚本
def s09(prs):
    s = blank(prs)
    slide_head(s, "DEMO", "现场演示：四步走完增 · 改 · 删", "老师要求至少演示增删改；下面每一步都能在 40 秒内完成。", 9)

    steps = [
        ("01", "增", "新建任务 + 录入成绩", "英语 / 作业 / 单词听写 Unit 5 → 保存\n英语 / 单元测验 / 87 / 满分 100 → 保存\n列表、进度条、趋势图同时更新"),
        ("02", "改", "改状态 + 编辑成绩", "任务下拉改「进行中」（表单直接提交）\n成绩 87 改 91，等级「良好」→「优秀」\n均不刷新整页"),
        ("03", "删", "删任务 + 删成绩", "二次确认后删除\n趋势图对应点消失\n各科平均分重新计算"),
        ("04", "联动", "平台同步 + 删孩子", "手动同步：多 1 条平台任务 + 1 条同步记录\n删孩子：ON DELETE CASCADE 连带清理"),
    ]
    for i, (no, tag, t, d) in enumerate(steps):
        x = 0.5 + (i % 2) * 6.35
        y = 1.98 + (i // 2) * 2.14
        rect(s, x, y, 6.05, 1.92, fill=PAPER, line=HAIR, lw=1.0)
        rect(s, x, y, 0.09, 1.92, fill=BLUE if i < 3 else GOLD)
        mono_caps(s, x + 0.28, y + 0.16, 0.8, no, 11, FAINT)
        text(s, x + 0.28, y + 0.44, 0.6, 0.4, tag, 18, NAVY, True, SERIF)
        text(s, x + 1.0, y + 0.2, 4.8, 0.34, t, 13, INK, True, SERIF)
        text(s, x + 1.0, y + 0.68, 4.85, 1.3, d, 9.5, SOFT, spacing=1.45)

    rect(s, 0.5, 6.36, W - 1.0, 0.42, fill=WASH)
    text(s, 0.7, 6.43, 11.8, 0.3, "演示账号 demo / demo123　·　切换孩子后所有页面数据跟随变化　·　所有删除都有二次确认", 9.5, NAVY)
    return s


# ------------------------------------------------------- 10. 测试与安全
def s10(prs):
    s = blank(prs)
    slide_head(s, "TEST  /  SECURITY", "测试与安全", "20 条自动化用例 + 8 个页面逐一复查；发现问题 5 个，全部修复后回归通过。", 10)

    # 左：测试统计
    rect(s, 0.5, 1.96, 4.0, 4.6, fill=PAPER, line=HAIR, lw=1.0)
    mono_caps(s, 0.72, 2.12, 3.6, "SMOKE TEST", 9, BLUE)
    text(s, 0.72, 2.36, 2.0, 0.7, "20 / 20", 30, OK, True, SERIF)
    text(s, 0.72, 3.02, 3.5, 0.3, "条用例全部通过", 10, SOFT)
    hline(s, 0.72, 3.36, 3.55, HAIR)
    cats = [("登录 / 鉴权 / CSRF", 5), ("孩子档案增删改切换", 4), ("任务增删改状态", 3),
            ("成绩录入 / 防重 / 删除", 3), ("平台绑定同步", 3), ("级联删除与恢复", 2)]
    for i, (k, n) in enumerate(cats):
        y = 3.48 + i * 0.46
        text(s, 0.72, y, 2.9, 0.3, k, 9, SOFT)
        text(s, 3.55, y, 0.75, 0.3, str(n), 9, NAVY, True, MONO, PP_ALIGN.RIGHT)

    # 右：安全清单
    rect(s, 4.85, 1.96, 7.95, 2.15, fill=WASH)
    mono_caps(s, 5.05, 2.1, 7.5, "SECURITY  实测", 9, NAVY)
    sec = [("SQL 注入", "全部预处理，注入串无法登录"), ("越权", "受限页面 302 回登录；改他人 id 提示无权"),
           ("CSRF", "缺令牌 POST → HTTP 400，不写库"), ("XSS", "标题注入被转义为文本"),
           ("密码", "bcrypt（$2y$10$…），无明文"), ("上传", "类型 + 4MB 双校验，拒绝时不落盘")]
    for i, (k, v) in enumerate(sec):
        col, row = i % 2, i // 2
        x = 5.05 + col * 3.85
        y = 2.38 + row * 0.56
        text(s, x, y, 0.85, 0.28, k, 9, NAVY, True)
        text(s, x + 0.92, y, 2.8, 0.28, v, 8.5, SOFT)

    # 右下：缺陷记录
    rect(s, 4.85, 4.28, 7.95, 2.3, fill=PAPER, line=HAIR, lw=1.0)
    mono_caps(s, 5.05, 4.42, 7.5, "DEFECTS  已修复", 9, ALARM)
    bugs = ["80 分显示成 8：去尾零逻辑写错 → 统一 num()",
            "贴纸压住表格行 → 内容超一屏自动隐藏",
            "删当前孩子后 is_current 全 0 → 自动补位",
            "上传类型/大小失败无提示 → 补 flash 提示",
            "图表 y 轴名贴顶 → nameGap: 12"]
    for i, b in enumerate(bugs):
        y = 4.72 + i * 0.34
        diamond(s, 5.1, y + 0.07, 0.08, ALARM)
        text(s, 5.32, y, 7.3, 0.3, b, 9, SOFT)
    return s


# ------------------------------------------------------------ 11. 总结
def s11(prs):
    s = blank(prs)
    slide_head(s, "SUMMARY", "把约束放进数据库，把统计交给 SQL", "", 11)

    text(s, 0.5, 1.96, 7.6, 2.4,
         "一个家长可以管理多个孩子的学习全流程：\n"
         "任务、成绩、学习时长、奖状、平台同步，全部落在 9 张 MySQL 表里；\n"
         "页面用 PHP 服务端渲染，图表走两个 JSON 接口；\n"
         "统计口径统一写在 SQL 里（WEEKDAY、ROUND、LEFT JOIN），页面只负责展示。",
         12.5, INK, spacing=1.7)

    cols = [("9 表 + 1 视图", "users / children / subjects / tasks\ngrades / awards / platforms\nsync_records / study_records"),
            ("19 条功能用例", "覆盖 7 个模块\n增删改均可现场复现"),
            ("20 条自动化测试", "tests/smoke_test.py\n失败 0 条")]
    for i, (t, d) in enumerate(cols):
        x = 0.5 + i * 2.62
        mono_caps(s, x, 4.5, 2.4, f"0{i + 1}", 9, GOLD)
        text(s, x, 4.72, 2.45, 0.34, t, 12, NAVY, True, SERIF)
        text(s, x, 5.12, 2.45, 1.0, d, 8.5, SOFT, spacing=1.4)

    rect(s, 8.6, 1.96, 4.2, 4.4, fill=NAVY)
    mono_caps(s, 8.85, 2.16, 3.7, "NEXT", 9, RGBColor(0x8F, 0xB4, 0xD6))
    nxt = ["学生端登录与打卡", "真实第三方平台授权", "把页面 API 化，前端独立", "成绩与任务的自动关联"]
    for i, n in enumerate(nxt):
        y = 2.5 + i * 0.62
        text(s, 8.85, y, 3.7, 0.5, "0" + str(i + 1) + "  " + n, 10.5, PAPER, spacing=1.35)
        hline(s, 8.85, y + 0.46, 3.65, RGBColor(0x1E, 0x55, 0x86))

    hline(s, 0.5, 6.55, 7.6, HAIR)
    text(s, 0.5, 6.66, 7.6, 0.3, "谢谢，请老师提问。", 11, SOFT)
    return s


def main():
    prs = new_deck()
    for fn in (s01, s02, s03, s04, s05, s06, s07, s08, s09, s10, s11):
        fn(prs)
    out = os.path.join(HERE, "docs", "少儿学习管理系统-答辩.pptx")
    prs.save(out)
    print("saved", out, os.path.getsize(out))


if __name__ == "__main__":
    main()

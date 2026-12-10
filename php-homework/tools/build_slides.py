"""生成答辩 PPT（数据库大作业）—— python-pptx 构建，16:9，8 页。

结构：需求分析 3 页 + E-R 设计 2 页 + 演示 1 页 + 分工收尾 1 页 + 封面。

用法：
    python tools/build_slides.py
输出：
    docs/少儿学习管理系统-答辩.pptx
"""
import os
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE, MSO_CONNECTOR

NAVY = RGBColor(0x0A, 0x3F, 0x72)
BLUE = RGBColor(0x16, 0x68, 0xB8)
WASH = RGBColor(0xE8, 0xF1, 0xFA)
GOLD = RGBColor(0xC7, 0xA2, 0x53)
INK = RGBColor(0x0D, 0x13, 0x19)
SOFT = RGBColor(0x55, 0x61, 0x6B)
FAINT = RGBColor(0x8A, 0x95, 0x9E)
HAIR = RGBColor(0xD8, 0xE2, 0xEC)
PAPER = RGBColor(0xFF, 0xFF, 0xFF)
GROUND = RGBColor(0xF4, 0xF8, 0xFC)

SERIF = "SimSun"
SANS = "Microsoft YaHei"
MONO = "Consolas"

W, H = 13.333, 7.5
TOTAL = 8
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
    for i, line in enumerate(s.split("\n")):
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
    rect(slide, 0, 0, W, 0.28, fill=NAVY)
    mono_caps(slide, 0.5, 0.05, 6.0, "F A M I L Y   ·   L E A R N I N G   ·   S Y S T E M", 8, RGBColor(0xD8, 0xE6, 0xF4))
    mono_caps(slide, 10.6, 0.05, 2.2, f"PHP + MySQL   /   {page:02d}", 8, RGBColor(0xD8, 0xE6, 0xF4), PP_ALIGN.RIGHT)


def footer(slide, page):
    hline(slide, 0.5, 7.02, W - 1.0, HAIR)
    mono_caps(slide, 0.5, 7.1, 7.0, "SHENZHEN TECHNOLOGY UNIVERSITY   ·   DATABASE SYSTEMS", 7.2, FAINT)
    mono_caps(slide, 10.6, 7.1, 2.2, f"{page:02d} / {TOTAL:02d}", 7.2, FAINT, PP_ALIGN.RIGHT)


def diamond(slide, x, y, size=0.1, color=GOLD):
    return rect(slide, x, y, size, size, fill=color, shape=MSO_SHAPE.DIAMOND)


def slide_head(slide, kicker, title, sub=None, page=1):
    ticket_bar(slide, page)
    diamond(slide, 0.5, 0.72, 0.13)
    text(slide, 0.72, 0.6, 9.5, 0.5, title, 25, INK, True, SERIF)
    mono_caps(slide, 9.9, 0.72, 3.0, kicker, 9, FAINT, PP_ALIGN.RIGHT)
    if sub:
        text(slide, 0.5, 1.14, 11.6, 0.3, sub, 11.5, SOFT, spacing=1.2)
    hline(slide, 0.5, 1.56, W - 1.0, HAIR)
    footer(slide, page)


# ---------------------------------------------------------------- 1. 封面
def s01(prs):
    s = blank(prs)
    rect(s, 0, 0, W, 0.28, fill=NAVY)
    mono_caps(s, 0.5, 0.05, 7.0, "F A M I L Y   ·   L E A R N I N G   ·   S Y S T E M", 8, RGBColor(0xD8, 0xE6, 0xF4))
    mono_caps(s, 10.6, 0.05, 2.2, "2026 / 12", 8, RGBColor(0xD8, 0xE6, 0xF4), PP_ALIGN.RIGHT)

    rect(s, 9.4, 0.28, W - 9.4, H - 0.28, fill=GROUND)
    mono_caps(s, 9.95, 1.7, 2.8, "PPT 结构", 9, BLUE)
    parts = [("01", "需求分析", "P2 – P4"), ("02", "E-R 设计", "P5 – P6"), ("03", "演示与分工", "P7 – P8")]
    for i, (no, name, rng) in enumerate(parts):
        y = 2.1 + i * 1.35
        mono_caps(s, 9.95, y, 0.6, no, 9, GOLD)
        text(s, 9.95, y + 0.26, 2.9, 0.4, name, 15, NAVY, True, SERIF)
        mono_caps(s, 9.95, y + 0.72, 2.9, rng, 8, FAINT)

    diamond(s, 0.9, 2.1, 0.16)
    text(s, 1.2, 1.9, 8.0, 0.85, "少儿学习管理系统", 42, INK, True, SERIF)
    mono_caps(s, 1.22, 2.86, 7.4, "PHP  +  MYSQL   DATABASE  WEB  APPLICATION", 10, BLUE)

    hline(s, 0.9, 3.3, 7.8, INK, 1.0)
    text(s, 0.9, 3.48, 8.0, 0.9,
         "家长侧的 Web 系统：一个账号管理多个孩子的\n任务、成绩、学习时长、奖状与平台同步。",
         12.5, SOFT, spacing=1.6)

    for i, (num, label) in enumerate([("9", "张表 + 1 视图"), ("19", "条功能用例"), ("20", "条自动化测试")]):
        x = 0.9 + i * 2.7
        mono_caps(s, x, 4.9, 2.4, f"0{i + 1}", 8.5, FAINT)
        text(s, x, 5.1, 2.4, 0.5, num, 26, NAVY, True, SERIF)
        text(s, x, 5.6, 2.4, 0.3, label, 10, SOFT)

    hline(s, 0.9, 6.44, 8.1, HAIR)
    text(s, 0.9, 6.52, 9.0, 0.6,
         "数据库系统 · 实验 15、17-18 综合大作业\n杨海真 · 陈晓玲 · 黄悦淳　|　深圳技术大学 大数据与互联网学院 · 物联网工程 2024 级",
         9.2, SOFT, spacing=1.4)
    footer(s, 1)


# ------------------------------------------------------- 2. 需求分析：背景与目标
def s02(prs):
    s = blank(prs)
    slide_head(s, "REQUIREMENT  /  01", "需求分析 · 要解决什么问题",
               "家长手里不缺 App，缺的是一处能对账、能复盘的数据。", 2)

    pains = [
        ("任务散", "截止时间在班级群和便签里，漏一次才被发现。"),
        ("成绩只剩分数", "卷子拍完就沉底，看不出哪一科在掉。"),
        ("时长没人核", "孩子说学了两小时，家长没法对上任务。"),
    ]
    for i, (title, desc) in enumerate(pains):
        y = 1.86 + i * 1.02
        mono_caps(s, 0.5, y, 1.2, f"PAIN {i + 1}", 8, SOFT)
        text(s, 0.5, y + 0.24, 2.4, 0.32, title, 14, NAVY, True)
        text(s, 3.1, y + 0.26, 5.1, 0.6, desc, 10.5, SOFT, spacing=1.35)

    vline(s, 8.55, 1.9, 4.5, HAIR)

    mono_caps(s, 8.85, 1.86, 3.8, "目标", 9, BLUE)
    goals = [
        "一个家长账号管多个孩子，一键切换",
        "任务 / 成绩 / 时长 / 奖状 / 平台同步进同一个库",
        "关键规则由数据库保证，不靠页面自觉",
    ]
    for i, g in enumerate(goals):
        text(s, 8.85, 2.14 + i * 0.5, 4.1, 0.45, "·  " + g, 10.2, INK, spacing=1.3)

    mono_caps(s, 8.85, 3.92, 3.8, "范围", 9, BLUE)
    text(s, 8.85, 4.2, 4.1, 0.5, "做：家长端 Web（PC 浏览器）", 10.2, INK, spacing=1.3)
    text(s, 8.85, 4.62, 4.1, 0.5, "不做：学生端、真实第三方授权、消息推送", 10.2, SOFT, spacing=1.3)

    hline(s, 0.5, 5.72, W - 1.0, HAIR)
    mono_caps(s, 0.5, 5.86, 4.0, "五类数据", 9, FAINT)
    data_names = ["任务", "成绩", "学习时长", "奖状", "平台同步"]
    for i, n in enumerate(data_names):
        x = 0.5 + i * 2.5
        rect(s, x, 6.14, 2.2, 0.5, fill=WASH)
        text(s, x, 6.22, 2.2, 0.34, n, 11, NAVY, True, align=PP_ALIGN.CENTER)
    return s


# ----------------------------------------------------- 3. 需求分析：功能需求
def s03(prs):
    s = blank(prs)
    slide_head(s, "REQUIREMENT  /  02", "需求分析 · 七块功能需求",
               "每个模块都要能独立完成增删改，数据都挂在「当前孩子」下。", 3)

    head_y = 1.72
    mono_caps(s, 0.5, head_y, 2.2, "模块", 9, FAINT)
    mono_caps(s, 2.85, head_y, 5.3, "做什么", 9, FAINT)
    mono_caps(s, 8.4, head_y, 4.4, "关键规则", 9, FAINT)
    hline(s, 0.5, head_y + 0.24, W - 1.0, INK, 0.75)

    rows = [
        ("本周概览", "任务数、完成率、奖状数 + 本周时长折线 + 待办 TOP5", "时长按周聚合，起点用 WEEKDAY() 推算"),
        ("学习任务", "状态筛选、学科分组、行内改状态、新建 / 编辑 / 删除", "四种状态；平台来源任务加只读标记"),
        ("成绩与学习", "各科趋势折线、各科平均分、录入 / 编辑 / 删除", "同场考试唯一；得分不得超满分"),
        ("智能分析", "平均分 < 80 判为薄弱学科，给出三条建议", "平均值与占比在 SQL 里算完再交给页面"),
        ("电子奖状", "荣誉墙卡片、上传照片、新增 / 编辑 / 删除", "仅 jpg/png/webp，且不超过 4MB"),
        ("平台接入", "绑定 / 解绑、手动同步、同步记录留痕", "同步写一条任务，并按唯一键累加时长"),
        ("孩子档案", "增删改、切换当前孩子、查看各项计数", "至少保留一个孩子；删除级联清理业务数据"),
    ]
    for i, (name, what, rule) in enumerate(rows):
        y = 2.04 + i * 0.66
        if i % 2 == 1:
            rect(s, 0.5, y - 0.06, W - 1.0, 0.62, fill=RGBColor(0xFA, 0xFC, 0xFE))
        text(s, 0.5, y, 2.2, 0.3, name, 10.8, NAVY, True)
        text(s, 2.85, y + 0.02, 5.3, 0.5, what, 10, INK, spacing=1.25)
        text(s, 8.4, y + 0.02, 4.4, 0.5, rule, 9.6, SOFT, spacing=1.25)

    hline(s, 0.5, 6.78, W - 1.0, HAIR)
    mono_caps(s, 0.5, 6.86, 12.0, "7 个模块 → 19 条用例，其中 12 条属于「增 / 改 / 删」的完整流程", 8, FAINT)
    return s


# ------------------------------------------- 4. 需求分析：业务规则与非功能
def s04(prs):
    s = blank(prs)
    slide_head(s, "REQUIREMENT  /  03", "需求分析 · 业务规则与非功能",
               "页面能拦的只是体验，真正兜底的是表结构与约束。", 4)

    mono_caps(s, 0.5, 1.8, 5.0, "业务规则", 9, BLUE)
    rules = [
        ("R1", "一个家长可见多个孩子，数据按 child_id 隔离"),
        ("R2", "任何查询都要校验 child_id 属于当前家长"),
        ("R3", "成绩：(孩子, 学科, 考试名, 日期) 唯一"),
        ("R4", "成绩：0 ≤ 得分 ≤ 满分"),
        ("R5", "时长：(孩子, 日期, 学科) 唯一，同步时累加"),
        ("R6", "删孩子：业务数据级联删，同步记录置空保留"),
    ]
    for i, (code, desc) in enumerate(rules):
        y = 2.12 + i * 0.56
        mono_caps(s, 0.5, y + 0.03, 0.6, code, 8.5, GOLD)
        text(s, 1.15, y, 5.4, 0.45, desc, 10.4, INK, spacing=1.25)

    vline(s, 7.0, 1.86, 4.4, HAIR)

    mono_caps(s, 7.3, 1.8, 5.3, "非功能需求", 9, BLUE)
    nf = [
        ("安全", "bcrypt 存密码、CSRF 令牌、PDO 预处理、输出转义"),
        ("权限", "未登录访问受限页 → 302 回登录；越权访问孩子 → 拒绝"),
        ("上传", "只收 jpg / png / webp，单张 ≤ 4MB，失败要提示原因"),
        ("性能", "列表按 child_id + 日期走索引，单页 10 条记录内"),
    ]
    for i, (k, v) in enumerate(nf):
        y = 2.12 + i * 1.0
        text(s, 7.3, y, 1.2, 0.3, k, 10.8, NAVY, True)
        text(s, 7.3, y + 0.3, 5.2, 0.55, v, 9.8, SOFT, spacing=1.35)

    hline(s, 0.5, 6.5, W - 1.0, HAIR)
    mono_caps(s, 0.5, 6.6, 12.2, "验收：19 条用例逐条走通；20 条自动化测试覆盖登录、权限、增删改、唯一键、平台同步与级联", 8, FAINT)
    return s


# ------------------------------------------------------------- 5. E-R 图
def s05(prs):
    s = blank(prs)
    slide_head(s, "DATABASE  /  E-R", "E-R 设计 · 9 表 1 视图",
               "一条主线：家长 → 孩子 → 任务 / 成绩 / 奖状 / 学习时长；学科与平台在两侧。", 5)

    def ent(x, y, w, h, name, fields):
        rect(s, x, y, w, h, fill=PAPER, line=INK, lw=0.9)
        rect(s, x, y, w, 0.28, fill=NAVY)
        text(s, x + 0.12, y + 0.045, w - 0.2, 0.22, name, 9.5, PAPER, True, MONO)
        text(s, x + 0.12, y + 0.36, w - 0.24, h - 0.4, fields, 8, SOFT, font=MONO, spacing=1.32)

    mono_caps(s, 0.5, 1.74, 2.6, "ACCOUNT", 8.5, BLUE)
    ent(0.5, 1.96, 2.8, 0.95, "users", "id PK · username UNIQUE\npassword_hash · role")
    ent(0.5, 3.06, 2.8, 1.25, "children", "id PK\nuser_id FK → users CASCADE\nname / grade / school\nis_current")
    ent(0.5, 4.5, 2.8, 0.95, "platforms", "id PK · user_id FK\nname / kind / is_bound")

    mono_caps(s, 4.7, 1.74, 3.2, "DATA  (child_id)", 8.5, BLUE)
    ent(4.7, 1.96, 3.1, 1.05, "tasks", "id PK · child_id FK · subject_id FK\ntitle / type / source / status\ndue_at INDEX")
    ent(4.7, 3.16, 3.1, 1.2, "grades", "id PK · child_id FK · subject_id FK\nscore ≤ full_score  CHECK\nUNIQUE(child, subject, exam, date)")
    ent(4.7, 4.5, 3.1, 0.9, "awards", "id PK · child_id FK\ntitle / category / photo_path")
    ent(4.7, 5.55, 3.1, 1.2, "study_records", "id PK · child_id FK · subject_id FK\nday / minutes / source\nUNIQUE(child, day, subject_id)")

    mono_caps(s, 8.7, 1.74, 2.4, "DICT / SYNC", 8.5, BLUE)
    ent(8.7, 1.96, 2.5, 0.85, "subjects", "id PK · code UNIQUE\nname / sort_no")
    ent(8.7, 3.0, 2.5, 1.05, "sync_records", "id PK · platform_id FK\nchild_id  SET NULL\nok / message / item_count")

    rect(s, 8.7, 4.28, 2.5, 1.15, fill=WASH)
    mono_caps(s, 8.82, 4.4, 2.2, "VIEW", 8, NAVY)
    text(s, 8.82, 4.6, 2.3, 0.4, "v_child_week", 7.6, NAVY, True, MONO)
    text(s, 8.82, 4.82, 2.3, 0.4, "_summary", 7.6, NAVY, True, MONO)
    text(s, 8.82, 5.04, 2.3, 0.35, "本周分钟 / 任务 / 奖状", 7.8, NAVY)

    text(s, 8.7, 5.62, 3.9, 0.6, "subjects 被 tasks / grades /\nstudy_records 三张表共同引用", 8, FAINT, spacing=1.35)

    def arrow(x1, y1, x2, y2, lx, ly, label="1:N"):
        ln = s.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x1), Inches(y1), Inches(x2), Inches(y2))
        ln.line.color.rgb = BLUE
        ln.line.width = Pt(1.0)
        text(s, lx, ly, 0.6, 0.2, label, 7.5, FAINT, font=MONO)

    arrow(1.9, 2.91, 1.9, 3.06, 2.3, 2.84)
    arrow(3.3, 3.6, 4.7, 2.55, 3.95, 2.86)
    arrow(3.3, 3.72, 4.7, 3.76, 3.95, 3.5)
    arrow(3.3, 4.14, 4.7, 4.9, 3.95, 4.4)
    arrow(3.3, 4.3, 4.7, 6.0, 3.95, 5.15)

    hline(s, 0.5, 6.9, W - 1.0, HAIR)
    mono_caps(s, 0.5, 6.96, 12.2, "全部 InnoDB · utf8mb4　|　FK 均为显式外键，级联策略写在建表语句里", 7.6, FAINT)
    return s


# --------------------------------------------------- 6. 关系模式与设计说明
def s06(prs):
    s = blank(prs)
    slide_head(s, "DATABASE  /  SCHEMA", "关系模式 · 每张表只做一件事",
               "9 张表按职责分三层：账号、业务、字典与同步。", 6)

    head_y = 1.74
    mono_caps(s, 0.55, head_y, 1.5, "表", 8.5, FAINT)
    mono_caps(s, 2.25, head_y, 6.0, "主要字段", 8.5, FAINT)
    hline(s, 0.5, head_y + 0.22, 7.9, INK, 0.75)

    rows = [
        ("users", "username, password_hash, role", "家长账号"),
        ("children", "user_id, name, grade, school, class_name, is_current", "孩子档案 + 当前孩子"),
        ("subjects", "code, name, sort_no", "学科字典"),
        ("tasks", "child_id, subject_id, title, type, source, status, due_at", "学习任务"),
        ("grades", "child_id, subject_id, exam_name, score, full_score, exam_date", "成绩记录"),
        ("awards", "child_id, title, category, awarded_on, photo_path", "电子奖状"),
        ("platforms", "user_id, name, kind, is_bound, bound_at, last_sync_at", "第三方平台"),
        ("sync_records", "platform_id, child_id, synced_at, ok, message, item_count", "同步历史"),
        ("study_records", "child_id, subject_id, day, minutes, source", "学习时长"),
    ]
    for i, (t, fields, duty) in enumerate(rows):
        y = 2.02 + i * 0.44
        if i % 2 == 1:
            rect(s, 0.5, y - 0.03, 7.9, 0.42, fill=RGBColor(0xFA, 0xFC, 0xFE))
        text(s, 0.55, y, 1.6, 0.3, t, 9.5, NAVY, True, MONO)
        text(s, 2.25, y, 5.9, 0.3, fields, 8.4, SOFT, font=MONO)

    rect(s, 0.5, 6.06, 7.9, 0.5, fill=WASH)
    text(s, 0.62, 6.14, 7.7, 0.34, "VIEW  v_child_week_summary  →  本周分钟 / 任务数 / 完成数 / 奖状数", 8.6, NAVY, font=MONO)

    vline(s, 8.62, 1.36, 5.3, HAIR)

    mono_caps(s, 8.95, 1.8, 4.0, "三处设计取舍", 9, BLUE)
    notes = [
        ("唯一索引兜规则", "成绩与时长各一条唯一键，重复写入直接被数据库拒绝。"),
        ("CASCADE 与 SET NULL", "业务数据跟着孩子删；同步历史置空保留，便于追溯。"),
        ("统计写进视图", "本周口径在 SQL 里固定，首页与档案页不会算出两个数。"),
    ]
    for i, (k, v) in enumerate(notes):
        y = 2.14 + i * 1.36
        text(s, 8.95, y, 3.9, 0.32, k, 10.8, NAVY, True)
        text(s, 8.95, y + 0.34, 3.9, 0.7, v, 9.2, SOFT, spacing=1.4)
    return s


# ------------------------------------------------------------- 7. 现场演示
def s07(prs):
    s = blank(prs)
    slide_head(s, "DEMO", "现场演示 · 四步走完增 · 改 · 删",
               "每组 40 秒左右；数据在演示前先定名，删的时候一眼能找到。", 7)

    steps = [
        ("01", "增", "新建任务 + 录入成绩",
         "任务：英语 / 作业 / 单词听写 Unit 5\n成绩：英语 / 单元测验 / 87 / 满分 100\n列表、进度条、折线图同步更新"),
        ("02", "改", "改状态 + 改分数",
         "任务行内下拉改「进行中」，不刷新整页\n成绩 87 → 91，等级由良好变优秀"),
        ("03", "删", "删任务 + 删成绩",
         "两步都有二次确认\n趋势图对应点消失，平均分重新计算"),
        ("04", "联动", "平台同步 + 删孩子",
         "手动同步：多一条平台任务与一行同步记录\n删孩子：级联清理任务 / 成绩 / 奖状"),
    ]
    for i, (no, tag, title, detail) in enumerate(steps):
        col, row = i % 2, i // 2
        x = 0.5 + col * 6.25
        y = 1.86 + row * 2.42
        rect(s, x, y, 5.95, 2.16, fill=PAPER, line=HAIR, lw=0.9)
        rect(s, x, y, 0.07, 2.16, fill=BLUE if i < 3 else GOLD)
        mono_caps(s, x + 0.26, y + 0.14, 2.0, no, 8.5, FAINT)
        text(s, x + 0.26, y + 0.36, 0.8, 0.5, tag, 20, NAVY, True, SERIF)
        text(s, x + 1.05, y + 0.38, 4.6, 0.35, title, 12.5, INK, True)
        text(s, x + 1.05, y + 0.86, 4.7, 1.1, detail, 9.6, SOFT, spacing=1.5)

    mono_caps(s, 0.5, 6.86, 12.0, "演示账号 demo / demo123　·　全程浏览器，不切 IDE", 8, FAINT)
    return s


# ------------------------------------------------------------- 8. 分工与收尾
def s08(prs):
    s = blank(prs)
    slide_head(s, "TEAM", "三人分工 · 一个人一条线", "杨海真做数据与服务端，陈晓玲做页面与交互，黄悦淳做需求、测试与文档。", 8)

    people = [
        ("杨海真", "数据库与后端",
         ["9 表 1 视图、约束与级联策略", "PDO 数据访问、登录鉴权、CSRF", "两个统计接口与部署"]),
        ("陈晓玲", "页面与交互",
         ["7 个业务页面与列表表单", "弹层增改、状态下拉、二次确认", "图表接入与现场演示"]),
        ("黄悦淳", "需求、测试与文档",
         ["需求分析与 19 条用例", "20 条自动化测试与缺陷回归", "测试报告与答辩材料"]),
    ]
    for i, (name, role, bullets) in enumerate(people):
        x = 0.5 + i * 4.17
        rect(s, x, 1.86, 3.95, 2.95, fill=PAPER, line=INK, lw=0.9)
        rect(s, x, 1.86, 3.95, 0.06, fill=BLUE)
        text(s, x + 0.22, 2.02, 3.4, 0.4, name, 15, NAVY, True)
        mono_caps(s, x + 0.22, 2.44, 3.4, role, 8.5, GOLD)
        hline(s, x + 0.22, 2.7, 3.45, HAIR)
        for j, b in enumerate(bullets):
            text(s, x + 0.22, 2.82 + j * 0.5, 3.5, 0.45, "·  " + b, 9, SOFT, spacing=1.25)

    rect(s, 0.5, 5.06, W - 1.0, 1.3, fill=WASH)
    mono_caps(s, 0.75, 5.18, 4.0, "讲解分工  /  10 分钟", 8.5, NAVY)
    plan = [("杨海真", "P1–P2 · P4–P6　背景、规则、E-R 与表结构", "5 分钟"),
            ("陈晓玲", "P3 功能需求 · P7 现场演示", "3.5 分钟"),
            ("黄悦淳", "P8 分工与收尾 · 答疑", "1.5 分钟")]
    for i, (who, what, dur) in enumerate(plan):
        x = 0.75 + i * 4.05
        text(s, x, 5.44, 3.4, 0.28, who, 10.2, NAVY, True)
        text(s, x, 5.72, 2.55, 0.44, what, 8.4, NAVY, spacing=1.15)
        mono_caps(s, x + 2.75, 5.74, 1.2, dur, 7.6, FAINT)

    text(s, 0.5, 6.62, 12.0, 0.3, "谢谢老师，欢迎提问。", 11, SOFT)
    return s


def main():
    prs = new_deck()
    for fn in (s01, s02, s03, s04, s05, s06, s07, s08):
        fn(prs)
    out = os.path.join(HERE, "docs", "少儿学习管理系统-答辩.pptx")
    prs.save(out)
    print("saved", out, os.path.getsize(out))


if __name__ == "__main__":
    main()

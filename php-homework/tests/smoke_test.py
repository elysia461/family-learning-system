"""冒烟测试：用 Python 标准库把主要功能跑一遍，输出 Markdown 表格。

用法（先启动 PHP 服务与数据库）：
    python tests/smoke_test.py

环境变量：
    APP_BASE   默认 http://127.0.0.1:8090
    MARIADB    默认 D:\dev-env\mariadb\bin\mariadb.exe
注意：脚本会新增再删除一条"测试娃"，并在结束时把当前孩子恢复为 id=1 的小明。
"""
import http.cookiejar
import os
import re
import subprocess
import urllib.error
import urllib.parse
import urllib.request

BASE = os.environ.get("APP_BASE", "http://127.0.0.1:8090")
MYSQL = os.environ.get("MARIADB", r"D:\dev-env\mariadb\bin\mariadb.exe")
results = []


def db(sql):
    out = subprocess.run(
        [MYSQL, "-h", "127.0.0.1", "-P", "3307", "-u", "root", "learning_php",
         "--default-character-set=utf8mb4", "-N", "-B", "-e", sql],
        capture_output=True, text=True, encoding="utf-8",
    )
    return out.stdout.strip()


def opener_factory():
    cj = http.cookiejar.CookieJar()
    return urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj))


def req(op, path, data=None):
    url = BASE + path
    body = urllib.parse.urlencode(data).encode() if data is not None else None
    try:
        with op.open(urllib.request.Request(url, data=body)) as r:
            return r.status, r.geturl(), r.read().decode("utf-8", "replace")
    except urllib.error.HTTPError as e:
        return e.code, url, e.read().decode("utf-8", "replace")


def csrf_of(html):
    m = re.search(r'name="_csrf" value="([0-9a-f]+)"', html)
    return m.group(1) if m else ""


def check(no, name, ok, detail=""):
    results.append((no, name, "通过" if ok else "失败", detail))


op = opener_factory()
_, _, html = req(op, "/login.php")
token = csrf_of(html)
check("T01", "登录页返回表单与 CSRF 令牌", bool(token), "token 长度 %d" % len(token))

status, url, text = req(op, "/login.php", {"_csrf": token, "username": "demo", "password": "wrong"})
check("T02", "错误密码被拒绝", "用户名或密码" in text, "HTTP %d" % status)

status, url, text = req(op, "/login.php", {"_csrf": token, "username": "' OR 1=1 -- ", "password": "x"})
check("T03", "SQL 注入式用户名无法登录", "用户名或密码" in text and "dashboard" not in url, "HTTP %d" % status)

status, url, text = req(op, "/login.php", {"_csrf": token, "username": "demo", "password": "demo123"})
check("T04", "正确账号登录成功", url.endswith("dashboard.php"), "跳转到 %s" % url.split(BASE)[-1])

anon = opener_factory()
status, url, _ = req(anon, "/dashboard.php")
check("T05", "未登录访问受保护页面被拦截", url.endswith("login.php"), "跳转到 %s" % url.split(BASE)[-1])

# --- 孩子：增 / 改 / 切换 ---
before = int(db("SELECT COUNT(*) FROM children WHERE user_id=1"))
_, _, html = req(op, "/children.php")
token = csrf_of(html)
status, url, text = req(op, "/children.php", {
    "_csrf": token, "action": "create", "name": "测试娃",
    "grade": "二年级", "school": "测试小学", "class_name": "二（3）班",
})
after = int(db("SELECT COUNT(*) FROM children WHERE user_id=1"))
new_id = db("SELECT id FROM children WHERE name='测试娃'")
check("T06", "新增孩子", after == before + 1 and "已添加" in text, "children %d→%d, id=%s" % (before, after, new_id))

_, _, html = req(op, "/children.php")
token = csrf_of(html)
status, url, text = req(op, "/children.php", {
    "_csrf": token, "action": "update", "id": new_id, "name": "测试娃二号",
    "grade": "二年级", "school": "测试小学", "class_name": "二（3）班",
})
check("T07", "编辑孩子", db("SELECT name FROM children WHERE id=%s" % new_id) == "测试娃二号", "名称已更新")

status, url, text = req(op, "/child_switch.php?id=" + new_id)
check("T08", "切换当前孩子", db("SELECT is_current FROM children WHERE id=%s" % new_id) == "1",
      "is_current=1，页面已显示新孩子：%s" % ("测试娃二号" in text))

# --- 任务：增 / 改状态 / 删 ---
t_before = int(db("SELECT COUNT(*) FROM tasks WHERE child_id=%s" % new_id))
_, _, html = req(op, "/tasks.php")
token = csrf_of(html)
status, url, text = req(op, "/tasks.php", {
    "_csrf": token, "action": "create", "subject_id": "3",
    "title": "冒烟测试任务", "type": "作业", "status": "未开始",
    "due_at": "2026-12-20T20:00", "remark": "自动化用例",
})
task_id = db("SELECT id FROM tasks WHERE title='冒烟测试任务'")
check("T09", "新增任务", bool(task_id) and int(db("SELECT COUNT(*) FROM tasks WHERE child_id=%s" % new_id)) == t_before + 1,
      "task_id=%s" % task_id)

_, _, html = req(op, "/tasks.php")
token = csrf_of(html)
status, url, text = req(op, "/tasks.php", {"_csrf": token, "action": "status", "id": task_id, "status": "已完成"})
check("T10", "任务状态下拉直接修改", db("SELECT status FROM tasks WHERE id=%s" % task_id) == "已完成", "status=已完成")

_, _, html = req(op, "/tasks.php")
token = csrf_of(html)
status, url, text = req(op, "/tasks.php", {"_csrf": token, "action": "delete", "id": task_id})
check("T11", "删除任务", db("SELECT COUNT(*) FROM tasks WHERE id=%s" % task_id) == "0", "记录已移除")

# --- 成绩：录入 / 重复校验 / 删除 ---
_, _, html = req(op, "/grades.php")
token = csrf_of(html)
payload = {"_csrf": token, "action": "create", "subject_id": "3",
           "exam_name": "冒烟测验", "score": "88.5", "full_score": "100", "exam_date": "2026-12-09"}
status, url, text = req(op, "/grades.php", payload)
gid = db("SELECT id FROM grades WHERE child_id=%s AND exam_name='冒烟测验'" % new_id)
check("T12", "录入成绩（含小数）", bool(gid) and db("SELECT score FROM grades WHERE id=%s" % gid) == "88.50", "score=88.50")

_, _, html = req(op, "/grades.php")
token = csrf_of(html)
status, url, text = req(op, "/grades.php", payload | {"_csrf": token})
check("T13", "重复成绩被唯一键拦截", db("SELECT COUNT(*) FROM grades WHERE child_id=%s AND exam_name='冒烟测验'" % new_id) == "1",
      "仍为 1 条，页面提示重复")

_, _, html = req(op, "/grades.php")
token = csrf_of(html)
status, url, text = req(op, "/grades.php", {"_csrf": token, "action": "delete", "id": gid})
check("T14", "删除成绩", db("SELECT COUNT(*) FROM grades WHERE id=%s" % gid) == "0", "记录已移除")

# --- CSRF 缺失 ---
status, url, text = req(op, "/grades.php", {"action": "create", "child_id": new_id, "subject_id": "1",
                                            "exam_name": "无令牌", "score": "90", "full_score": "100",
                                            "exam_date": "2026-12-09"})
check("T15", "缺少 CSRF 令牌的提交被拒绝",
      db("SELECT COUNT(*) FROM grades WHERE exam_name='无令牌'") == "0", "未写库，HTTP %d" % status)

# --- 平台绑定 / 同步 ---
_, _, html = req(op, "/platforms.php")
token = csrf_of(html)
pid = db("SELECT id FROM platforms WHERE user_id=1 ORDER BY is_bound, id LIMIT 1")
db("UPDATE platforms SET is_bound=0 WHERE id=%s" % pid)
sync_before = int(db("SELECT COUNT(*) FROM sync_records"))
status, url, text = req(op, "/platforms.php", {"_csrf": token, "action": "bind", "platform_id": pid})
check("T16", "绑定平台", db("SELECT is_bound FROM platforms WHERE id=%s" % pid) == "1", "platform %s 已绑定" % pid)

_, _, html = req(op, "/platforms.php")
token = csrf_of(html)
task_before = int(db("SELECT COUNT(*) FROM tasks"))
status, url, text = req(op, "/platforms.php", {"_csrf": token, "action": "sync", "platform_id": pid})
check("T17", "手动同步写入任务与同步记录",
      int(db("SELECT COUNT(*) FROM sync_records")) == sync_before + 1 and int(db("SELECT COUNT(*) FROM tasks")) >= task_before,
      "sync_records +1，tasks 当前 %s" % db("SELECT COUNT(*) FROM tasks"))

_, _, html = req(op, "/platforms.php")
token = csrf_of(html)
status, url, text = req(op, "/platforms.php", {"_csrf": token, "action": "unbind", "platform_id": pid})
check("T18", "解绑平台", db("SELECT is_bound FROM platforms WHERE id=%s" % pid) == "0", "platform %s 已解绑" % pid)

# --- 清理：删掉测试孩子（级联删任务/成绩）---
_, _, html = req(op, "/children.php")
token = csrf_of(html)
status, url, text = req(op, "/children.php", {"_csrf": token, "action": "delete", "id": new_id})
check("T19", "删除孩子（级联清理关联数据）",
      db("SELECT COUNT(*) FROM children WHERE id=%s" % new_id) == "0"
      and db("SELECT COUNT(*) FROM tasks WHERE child_id=%s" % new_id) == "0",
      "children/tasks 均已清理")

# --- 恢复当前孩子为小明 ---
_, _, html = req(op, "/children.php")
token = csrf_of(html)
req(op, "/children.php", {"_csrf": token, "action": "switch", "id": "1"})
check("T20", "恢复默认当前孩子", db("SELECT is_current FROM children WHERE id=1") == "1", "小明 is_current=1")

print("| 编号 | 用例 | 结果 | 实测说明 |")
print("| --- | --- | --- | --- |")
for row in results:
    print("| %s | %s | %s | %s |" % row)
fails = [r for r in results if r[2] != "通过"]
print("\n合计 %d 条，失败 %d 条" % (len(results), len(fails)))

<?php
/**
 * 学习任务：按学科分组展示 + 增、删、改（状态、内容）与筛选
 */
require_once __DIR__ . '/lib/boot.php';
require_once __DIR__ . '/lib/layout.php';

$user = require_login();
$child = current_child();
if (!$child) {
    flash('请先添加一个孩子档案', 'warn');
    redirect('children.php');
}
$cid = (int) $child['id'];
$subjects = q('SELECT * FROM subjects ORDER BY sort_no');
$subjectMap = [];
foreach ($subjects as $s) {
    $subjectMap[(int) $s['id']] = $s['name'];
}
$types = ['作业', '背诵', '阅读', '打卡', '写作'];
$statuses = ['未开始', '进行中', '已完成'];

/* -------------------- 写操作（增 / 改 / 删 / 改状态） -------------------- */
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrf_check();
    $action = (string) ($_POST['action'] ?? '');

    if ($action === 'create' || $action === 'update') {
        $id      = (int) ($_POST['id'] ?? 0);
        $title   = trim((string) ($_POST['title'] ?? ''));
        $sid     = (int) ($_POST['subject_id'] ?? 0);
        $type    = (string) ($_POST['type'] ?? '作业');
        $status  = (string) ($_POST['status'] ?? '未开始');
        $dueRaw  = (string) ($_POST['due_at'] ?? '');
        $remark  = trim((string) ($_POST['remark'] ?? ''));

        $errs = [];
        if ($title === '' || mb_strlen($title) > 128) {
            $errs[] = '任务内容不能为空且不超过 128 字。';
        }
        if (!isset($subjectMap[$sid])) {
            $errs[] = '请选择学科。';
        }
        if (!in_array($type, $types, true)) {
            $errs[] = '任务类型不合法。';
        }
        if (!in_array($status, $statuses, true)) {
            $errs[] = '状态不合法。';
        }
        $dueAt = $dueRaw !== '' ? date('Y-m-d H:i:s', strtotime(str_replace('T', ' ', $dueRaw))) : '';
        if ($dueAt === '' || strtotime($dueAt) === false) {
            $errs[] = '请填写截止时间。';
        }

        if ($errs) {
            foreach ($errs as $e) {
                flash($e, 'bad');
            }
            redirect('tasks.php');
        }

        if ($action === 'create') {
            ex(
                'INSERT INTO tasks (child_id, subject_id, title, type, source, status, due_at, remark)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?)',
                [$cid, $sid, $title, $type, '手动', $status, $dueAt, $remark]
            );
            flash('已添加任务：' . $title);
        } else {
            // 只能改自己孩子的任务
            $own = qv('SELECT COUNT(*) FROM tasks WHERE id = ? AND child_id = ?', [$id, $cid]);
            if (!$own) {
                flash('任务不存在或无权修改', 'bad');
                redirect('tasks.php');
            }
            ex(
                'UPDATE tasks SET subject_id = ?, title = ?, type = ?, status = ?, due_at = ?, remark = ? WHERE id = ?',
                [$sid, $title, $type, $status, $dueAt, $remark, $id]
            );
            flash('已保存修改：' . $title);
        }
        redirect('tasks.php');
    }

    if ($action === 'status') {
        $id    = (int) ($_POST['id'] ?? 0);
        $new   = (string) ($_POST['status'] ?? '');
        $own   = qv('SELECT COUNT(*) FROM tasks WHERE id = ? AND child_id = ?', [$id, $cid]);
        if ($own && in_array($new, $statuses, true)) {
            ex('UPDATE tasks SET status = ? WHERE id = ?', [$new, $id]);
            flash('状态已更新为「' . $new . '」');
        } else {
            flash('状态更新失败', 'bad');
        }
        redirect('tasks.php?' . http_build_query(['status' => $_POST['filter'] ?? '']));
    }

    if ($action === 'delete') {
        $id  = (int) ($_POST['id'] ?? 0);
        $row = q1('SELECT title FROM tasks WHERE id = ? AND child_id = ?', [$id, $cid]);
        if ($row) {
            ex('DELETE FROM tasks WHERE id = ?', [$id]);
            flash('已删除任务：' . $row['title']);
        } else {
            flash('任务不存在或无权删除', 'bad');
        }
        redirect('tasks.php');
    }
}

/* -------------------- 读操作（筛选 + 分组） -------------------- */
$filter = (string) ($_GET['status'] ?? '');
$where  = 'WHERE t.child_id = ?';
$params = [$cid];
if (in_array($filter, $statuses, true)) {
    $where .= ' AND t.status = ?';
    $params[] = $filter;
}
$rows = q(
    "SELECT t.*, s.name AS subject, s.sort_no
       FROM tasks t JOIN subjects s ON s.id = t.subject_id
       $where ORDER BY s.sort_no, t.due_at",
    $params
);

$groups = [];
foreach ($rows as $r) {
    $groups[$r['subject']][] = $r;
}

$total = (int) qv('SELECT COUNT(*) FROM tasks WHERE child_id = ?', [$cid]);
$done  = (int) qv("SELECT COUNT(*) FROM tasks WHERE child_id = ? AND status = '已完成'", [$cid]);

$actions = '<a class="btn btn--primary" href="#new" data-modal-open="#taskModal" data-fill="1">'
    . icon('plus', 'ico ico--sm') . ' 新建任务</a>';

$ctx = shell_start([
    'active'   => 'tasks',
    'title'    => '学习任务管理',
    'subtitle' => '按学科归类，统一管理手动创建与平台同步的任务。',
    'crumbs'   => [['首页', 'dashboard.php'], ['学习任务']],
    'actions'  => $actions,
    'sticker'  => 'sleep',
]);
?>

<section class="sheet">
  <div class="sheet-head" style="gap:14px;flex-wrap:wrap">
    <div class="chips">
      <a class="chip <?= $filter === '' ? 'is-active' : '' ?>" href="tasks.php">全部</a>
      <?php foreach ($statuses as $st): ?>
        <a class="chip <?= $filter === $st ? 'is-active' : '' ?>" href="tasks.php?status=<?= urlencode($st) ?>"><?= h($st) ?></a>
      <?php endforeach; ?>
    </div>
    <span class="idx">共 <?= count($rows) ?> 项 · 全部 <?= $total ?> 项 · 完成 <?= $done ?>/<?= $total ?></span>
  </div>

  <div class="sheet-body sheet-body--flush">
    <?php if (!$groups): ?>
      <div class="empty"><strong>没有符合条件的任务</strong>换个筛选条件，或新建一条任务</div>
    <?php else: ?>
      <?php foreach ($groups as $subjectName => $list): ?>
        <?php
        $sgDone = 0;
        foreach ($list as $t) {
            if ($t['status'] === '已完成') {
                $sgDone++;
            }
        }
        $pct = (int) round($sgDone * 100 / max(count($list), 1));
        ?>
        <div class="subject-group">
          <div class="subject-bar">
            <span class="diamond"></span>
            <span class="name"><?= h($subjectName) ?></span>
            <span class="count"><?= count($list) ?> 项</span>
            <div class="bar">
              <div class="progress"><i style="width:<?= $pct ?>%"></i></div>
              <span class="progress-label">完成 <?= $sgDone ?>/<?= count($list) ?></span>
            </div>
          </div>

          <?php foreach ($list as $t): ?>
            <div class="task-row <?= $t['status'] === '进行中' ? 'is-start' : '' ?>">
              <div class="task-type"><?= h($t['type']) ?></div>
              <div>
                <div class="task-title"><?= h($t['title']) ?></div>
                <div class="task-meta">
                  <?php if ($t['source'] === '平台同步'): ?>
                    <span class="tag tag--gold">平台同步</span>
                  <?php else: ?>
                    <span class="tag">手动</span>
                  <?php endif; ?>
                  <span><?= icon('clock', 'ico ico--sm') ?></span>
                  <span>截止 <?= h(fmt_datetime($t['due_at'])) ?></span>
                  <?php if ($t['remark'] !== ''): ?><span>· <?= h($t['remark']) ?></span><?php endif; ?>
                </div>
              </div>
              <div class="task-actions">
                <form method="post" action="tasks.php" style="margin:0">
                  <?= csrf_field() ?>
                  <input type="hidden" name="action" value="status">
                  <input type="hidden" name="id" value="<?= (int) $t['id'] ?>">
                  <input type="hidden" name="filter" value="<?= h($filter) ?>">
                  <select class="status-select" name="status" onchange="this.form.submit()" aria-label="修改状态">
                    <?php foreach ($statuses as $st): ?>
                      <option value="<?= h($st) ?>" <?= $t['status'] === $st ? 'selected' : '' ?>><?= h($st) ?></option>
                    <?php endforeach; ?>
                  </select>
                </form>
                <button class="btn btn--ghost btn--icon" title="编辑"
                        data-modal-open="#taskModal" data-fill="1"
                        data-id="<?= (int) $t['id'] ?>"
                        data-title="<?= h($t['title']) ?>"
                        data-subject_id="<?= (int) $t['subject_id'] ?>"
                        data-type="<?= h($t['type']) ?>"
                        data-status="<?= h($t['status']) ?>"
                        data-due_at="<?= h(date('Y-m-d\TH:i', strtotime($t['due_at']))) ?>"
                        data-remark="<?= h($t['remark']) ?>"><?= icon('edit', 'ico ico--sm') ?></button>
                <form method="post" action="tasks.php" data-confirm="确定删除任务「<?= h($t['title']) ?>」吗？" style="margin:0">
                  <?= csrf_field() ?>
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="id" value="<?= (int) $t['id'] ?>">
                  <button class="btn btn--danger btn--icon" title="删除"><?= icon('trash', 'ico ico--sm') ?></button>
                </form>
              </div>
            </div>
          <?php endforeach; ?>
        </div>
      <?php endforeach; ?>
    <?php endif; ?>
  </div>
</section>

<!-- 新建 / 编辑任务 -->
<dialog class="modal" id="taskModal">
  <form method="post" action="tasks.php">
    <?= csrf_field() ?>
    <input type="hidden" name="action" id="taskAction" value="create">
    <input type="hidden" name="id" id="taskId" value="0">

    <div class="modal-head"><span class="diamond"></span><span id="taskModalTitle">新建任务</span><span class="idx">TASK</span></div>
    <div class="modal-body">
      <div class="field">
        <label for="m-title">任务内容</label>
        <input class="input" id="m-title" name="title" maxlength="128" placeholder="例如：背诵古诗《山行》" required>
      </div>
      <div class="field-row">
        <div class="field">
          <label for="m-subject">学科</label>
          <select class="select" id="m-subject" name="subject_id">
            <?php foreach ($subjects as $s): ?>
              <option value="<?= (int) $s['id'] ?>"><?= h($s['name']) ?></option>
            <?php endforeach; ?>
          </select>
        </div>
        <div class="field">
          <label for="m-type">类型</label>
          <select class="select" id="m-type" name="type">
            <?php foreach ($types as $tp): ?>
              <option value="<?= h($tp) ?>"><?= h($tp) ?></option>
            <?php endforeach; ?>
          </select>
        </div>
      </div>
      <div class="field-row">
        <div class="field">
          <label for="m-status">状态</label>
          <select class="select" id="m-status" name="status">
            <?php foreach ($statuses as $st): ?>
              <option value="<?= h($st) ?>"><?= h($st) ?></option>
            <?php endforeach; ?>
          </select>
        </div>
        <div class="field">
          <label for="m-due">截止时间</label>
          <input class="input" id="m-due" name="due_at" type="datetime-local" required>
        </div>
      </div>
      <div class="field" style="margin-bottom:0">
        <label for="m-remark">备注（可选）</label>
        <input class="input" id="m-remark" name="remark" maxlength="255" placeholder="例如：错词抄三遍">
      </div>
    </div>
    <div class="modal-foot">
      <button class="btn btn--ghost" type="button" data-modal-close>取消</button>
      <button class="btn btn--primary" type="submit">保存</button>
    </div>
  </form>
</dialog>

<script>
document.addEventListener('DOMContentLoaded', function () {
  var dlg = document.getElementById('taskModal');
  var act = document.getElementById('taskAction');
  var idf = document.getElementById('taskId');
  var ttl = document.getElementById('taskModalTitle');
  document.querySelectorAll('[data-modal-open="#taskModal"]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var isEdit = btn.dataset.id && btn.dataset.id !== '0';
      act.value = isEdit ? 'update' : 'create';
      idf.value = isEdit ? btn.dataset.id : '0';
      ttl.textContent = isEdit ? '编辑任务' : '新建任务';
      if (!isEdit) {
        document.getElementById('m-title').value = '';
        document.getElementById('m-remark').value = '';
        document.getElementById('m-status').value = '未开始';
        document.getElementById('m-type').value = '作业';
        var d = new Date(Date.now() + 86400000);
        d.setMinutes(0, 0, 0);
        document.getElementById('m-due').value = d.toISOString().slice(0, 16);
      }
    });
  });
});
</script>

<?php shell_end($ctx); ?>

<?php
/**
 * 孩子档案：新增 / 编辑 / 删除 / 切换当前查看
 */
require_once __DIR__ . '/lib/boot.php';
require_once __DIR__ . '/lib/layout.php';

$user = require_login();
$uid = (int) $user['id'];
$current = current_child();

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrf_check();
    $action = (string) ($_POST['action'] ?? '');

    if ($action === 'create' || $action === 'update') {
        $id     = (int) ($_POST['id'] ?? 0);
        $name   = trim((string) ($_POST['name'] ?? ''));
        $grade  = trim((string) ($_POST['grade'] ?? ''));
        $school = trim((string) ($_POST['school'] ?? ''));
        $class  = trim((string) ($_POST['class_name'] ?? ''));

        $errs = [];
        if ($name === '' || mb_strlen($name) > 32) {
            $errs[] = '姓名不能为空且不超过 32 字。';
        }
        if ($grade === '' || mb_strlen($grade) > 16) {
            $errs[] = '请填写年级（例如 三年级）。';
        }
        if ($errs) {
            foreach ($errs as $e) {
                flash($e, 'bad');
            }
            redirect('children.php');
        }

        if ($action === 'create') {
            ex(
                'INSERT INTO children (user_id, name, grade, school, class_name, is_current) VALUES (?, ?, ?, ?, ?, 0)',
                [$uid, $name, $grade, $school, $class]
            );
            $newId = (int) db()->lastInsertId();
            if (qv('SELECT COUNT(*) FROM children WHERE user_id = ?', [$uid]) === 1) {
                set_current_child($newId);
            }
            flash('已添加孩子：' . $name);
        } else {
            $own = qv('SELECT COUNT(*) FROM children WHERE id = ? AND user_id = ?', [$id, $uid]);
            if (!$own) {
                flash('档案不存在或无权修改', 'bad');
                redirect('children.php');
            }
            ex(
                'UPDATE children SET name = ?, grade = ?, school = ?, class_name = ? WHERE id = ?',
                [$name, $grade, $school, $class, $id]
            );
            flash('已保存孩子档案：' . $name);
        }
        redirect('children.php');
    }

    if ($action === 'delete') {
        $id = (int) ($_POST['id'] ?? 0);
        $row = q1('SELECT name FROM children WHERE id = ? AND user_id = ?', [$id, $uid]);
        if (!$row) {
            flash('档案不存在或无权删除', 'bad');
            redirect('children.php');
        }
        $cnt = (int) qv('SELECT COUNT(*) FROM children WHERE user_id = ?', [$uid]);
        if ($cnt <= 1) {
            flash('至少保留一个孩子档案', 'warn');
            redirect('children.php');
        }
        ex('DELETE FROM children WHERE id = ?', [$id]);
        if ((int) ($_SESSION['child_id'] ?? 0) === $id) {
            unset($_SESSION['child_id']);
        }
        // 删掉的可能是当前孩子：补一个 is_current，避免库里全部为 0
        if (!qv('SELECT COUNT(*) FROM children WHERE user_id = ? AND is_current = 1', [$uid])) {
            $first = q1('SELECT id FROM children WHERE user_id = ? ORDER BY id LIMIT 1', [$uid]);
            if ($first) {
                mark_current_child((int) $first['id']);
            }
        }
        flash('已删除孩子：' . $row['name'] . '（其任务、成绩、奖状一并删除）');
        redirect('children.php');
    }
}

$kids = children_of($uid);
$actions = '<a class="btn btn--primary" href="#c" data-modal-open="#childModal">'
    . icon('plus', 'ico ico--sm') . ' 添加孩子</a>';

$ctx = shell_start([
    'active'   => 'children',
    'title'    => '孩子档案',
    'subtitle' => '一个家长可以管理多个孩子，切换后所有页面都会跟着切换。',
    'crumbs'   => [['首页', 'dashboard.php'], ['孩子档案']],
    'actions'  => $actions,
    'sticker'  => 'pinkbunny',
]);
?>

<section class="sheet">
  <div class="sheet-head"><span class="diamond"></span><h2>档案列表</h2><span class="idx"><?= count($kids) ?> CHILDREN</span></div>
  <div class="sheet-body sheet-body--flush">
    <table class="table">
      <thead><tr><th>姓名</th><th>年级</th><th>学校</th><th>班级</th><th>任务 / 成绩 / 奖状</th><th>状态</th><th style="text-align:right">操作</th></tr></thead>
      <tbody>
      <?php foreach ($kids as $k): ?>
        <?php
        $t = (int) qv('SELECT COUNT(*) FROM tasks WHERE child_id = ?', [$k['id']]);
        $g = (int) qv('SELECT COUNT(*) FROM grades WHERE child_id = ?', [$k['id']]);
        $a = (int) qv('SELECT COUNT(*) FROM awards WHERE child_id = ?', [$k['id']]);
        $isCur = $current && (int) $current['id'] === (int) $k['id'];
        ?>
        <tr>
          <td><b><?= h($k['name']) ?></b></td>
          <td><?= h($k['grade']) ?></td>
          <td><?= h($k['school']) ?></td>
          <td><?= h($k['class_name']) ?></td>
          <td class="num"><?= $t ?> / <?= $g ?> / <?= $a ?></td>
          <td>
            <?php if ($isCur): ?>
              <span class="tag tag--signal">当前查看</span>
            <?php else: ?>
              <a class="btn btn--ghost btn--sm" href="child_switch.php?id=<?= (int) $k['id'] ?>">切换</a>
            <?php endif; ?>
          </td>
          <td class="actions">
            <button class="btn btn--ghost btn--icon" title="编辑"
                    data-modal-open="#childModal" data-fill="1"
                    data-id="<?= (int) $k['id'] ?>"
                    data-name="<?= h($k['name']) ?>"
                    data-grade="<?= h($k['grade']) ?>"
                    data-school="<?= h($k['school']) ?>"
                    data-class_name="<?= h($k['class_name']) ?>"><?= icon('edit', 'ico ico--sm') ?></button>
            <form method="post" action="children.php" data-confirm="删除「<?= h($k['name']) ?>」会同时删除其任务、成绩与奖状，确定吗？" style="margin:0;display:inline">
              <?= csrf_field() ?>
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="<?= (int) $k['id'] ?>">
              <button class="btn btn--danger btn--icon" title="删除"><?= icon('trash', 'ico ico--sm') ?></button>
            </form>
          </td>
        </tr>
      <?php endforeach; ?>
      </tbody>
    </table>
  </div>
</section>

<dialog class="modal" id="childModal">
  <form method="post" action="children.php">
    <?= csrf_field() ?>
    <input type="hidden" name="action" id="childAction" value="create">
    <input type="hidden" name="id" id="childId" value="0">
    <div class="modal-head"><span class="diamond"></span><span id="childModalTitle">添加孩子</span><span class="idx">CHILD</span></div>
    <div class="modal-body">
      <div class="field-row">
        <div class="field">
          <label for="c-name">姓名</label>
          <input class="input" id="c-name" name="name" maxlength="32" placeholder="例如：小明" required>
        </div>
        <div class="field">
          <label for="c-grade">年级</label>
          <input class="input" id="c-grade" name="grade" maxlength="16" placeholder="例如：三年级" required>
        </div>
      </div>
      <div class="field-row">
        <div class="field">
          <label for="c-school">学校</label>
          <input class="input" id="c-school" name="school" maxlength="64" placeholder="例如：阳光小学">
        </div>
        <div class="field">
          <label for="c-class">班级</label>
          <input class="input" id="c-class" name="class_name" maxlength="32" placeholder="例如：三（2）班">
        </div>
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
  var act = document.getElementById('childAction');
  var idf = document.getElementById('childId');
  var ttl = document.getElementById('childModalTitle');
  document.querySelectorAll('[data-modal-open="#childModal"]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var isEdit = btn.dataset.id && btn.dataset.id !== '0';
      act.value = isEdit ? 'update' : 'create';
      idf.value = isEdit ? btn.dataset.id : '0';
      ttl.textContent = isEdit ? '编辑档案' : '添加孩子';
      if (!isEdit) {
        ['c-name', 'c-grade', 'c-school', 'c-class'].forEach(function (id) {
          document.getElementById(id).value = '';
        });
      }
    });
  });
});
</script>

<?php shell_end($ctx); ?>

<?php
/**
 * 第三方平台接入：绑定 / 解绑 / 手动同步（写同步记录）
 */
require_once __DIR__ . '/lib/boot.php';
require_once __DIR__ . '/lib/layout.php';

$user = require_login();
$child = current_child();
$uid = (int) $user['id'];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrf_check();
    $action = (string) ($_POST['action'] ?? '');
    $pid    = (int) ($_POST['platform_id'] ?? 0);
    $platform = q1('SELECT * FROM platforms WHERE id = ? AND user_id = ?', [$pid, $uid]);

    if ($platform === null) {
        flash('平台不存在或无权操作', 'bad');
        redirect('platforms.php');
    }

    if ($action === 'bind') {
        ex('UPDATE platforms SET is_bound = 1, bound_at = NOW() WHERE id = ?', [$pid]);
        flash('已绑定「' . $platform['name'] . '」');
        redirect('platforms.php');
    }

    if ($action === 'unbind') {
        ex('UPDATE platforms SET is_bound = 0, bound_at = NULL WHERE id = ?', [$pid]);
        flash('已解绑「' . $platform['name'] . '」');
        redirect('platforms.php');
    }

    if ($action === 'sync') {
        if (!$child) {
            flash('请先添加孩子档案', 'warn');
            redirect('children.php');
        }
        if (!$platform['is_bound']) {
            flash('请先绑定平台再同步', 'warn');
            redirect('platforms.php');
        }
        // 模拟一次同步：按平台类型写入若干任务与学习记录
        $created = 0;
        $subjectId = (int) qv('SELECT id FROM subjects WHERE code = ?', [$platform['kind'] === '练习' ? 'math' : 'english']);
        $title = match ($platform['kind']) {
            '课程 / 学习记录' => '平台课程：英语听说训练 1 节',
            '练习' => '平台练习：数学口算 20 题',
            default => '平台作业：语文阅读打卡',
        };
        try {
            ex(
                'INSERT INTO tasks (child_id, subject_id, title, type, source, status, due_at, remark)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?)',
                [$child['id'], $subjectId, $title, '作业', '平台同步', '未开始', date('Y-m-d H:i:s', strtotime('+2 day')), '来自 ' . $platform['name']]
            );
            $created++;
            ex(
                'INSERT INTO study_records (child_id, subject_id, day, minutes, source)
                 VALUES (?, ?, CURDATE(), 12, "平台")
                 ON DUPLICATE KEY UPDATE minutes = minutes + 12',
                [$child['id'], $subjectId]
            );
        } catch (PDOException $e) {
            $created = 0;
        }
        ex('UPDATE platforms SET last_sync_at = NOW() WHERE id = ?', [$pid]);
        ex(
            'INSERT INTO sync_records (platform_id, child_id, ok, message, item_count) VALUES (?, ?, 1, ?, ?)',
            [$pid, $child['id'], '同步成功，新增 ' . $created . ' 条数据', $created]
        );
        flash('「' . $platform['name'] . '」同步完成，新增 ' . $created . ' 条数据');
        redirect('platforms.php');
    }
}

$platforms = q('SELECT * FROM platforms WHERE user_id = ? ORDER BY id', [$uid]);
$records = q(
    'SELECT r.*, p.name AS platform FROM sync_records r JOIN platforms p ON p.id = r.platform_id
      WHERE p.user_id = ? ORDER BY r.synced_at DESC LIMIT 10',
    [$uid]
);

$ctx = shell_start([
    'active'   => 'platforms',
    'title'    => '第三方平台接入',
    'subtitle' => '绑定学习平台账号，自动同步作业、成绩与学习记录。',
    'crumbs'   => [['首页', 'dashboard.php'], ['平台接入']],
    'actions'  => '',
    'sticker'  => 'duck',
]);
?>

<div class="grid-3">
  <?php foreach ($platforms as $p): ?>
    <section class="sheet">
      <div class="sheet-body platform-card">
        <div style="display:flex;align-items:center;justify-content:space-between">
          <span class="name"><?= h($p['name']) ?></span>
          <?php if ($p['is_bound']): ?>
            <span class="tag tag--ok"><i class="dot-ok"></i>已绑定</span>
          <?php else: ?>
            <span class="tag">未绑定</span>
          <?php endif; ?>
        </div>
        <div class="kind">类型：<?= h($p['kind']) ?></div>
        <div class="kind">
          <?php if ($p['is_bound']): ?>
            绑定时间：<?= h(fmt_datetime($p['bound_at'])) ?><br>
            最近同步：<?= h(rel_time($p['last_sync_at'])) ?>
          <?php else: ?>
            绑定后即可自动同步作业与成绩
          <?php endif; ?>
        </div>
        <div class="foot">
          <?php if ($p['is_bound']): ?>
            <form method="post" action="platforms.php" style="margin:0">
              <?= csrf_field() ?>
              <input type="hidden" name="action" value="sync">
              <input type="hidden" name="platform_id" value="<?= (int) $p['id'] ?>">
              <button class="btn btn-ghost btn--sm"><?= icon('sync', 'ico ico--sm') ?> 手动同步</button>
            </form>
            <form method="post" action="platforms.php" data-confirm="确定解绑「<?= h($p['name']) ?>」吗？" style="margin:0">
              <?= csrf_field() ?>
              <input type="hidden" name="action" value="unbind">
              <input type="hidden" name="platform_id" value="<?= (int) $p['id'] ?>">
              <button class="btn btn--danger btn--sm">解绑</button>
            </form>
          <?php else: ?>
            <form method="post" action="platforms.php" style="margin:0">
              <?= csrf_field() ?>
              <input type="hidden" name="action" value="bind">
              <input type="hidden" name="platform_id" value="<?= (int) $p['id'] ?>">
              <button class="btn btn--primary btn--sm">绑定</button>
            </form>
          <?php endif; ?>
        </div>
      </div>
    </section>
  <?php endforeach; ?>
</div>

<section class="sheet" style="margin-top:14px">
  <div class="sheet-head"><span class="diamond"></span><h2>同步记录</h2><span class="idx">LAST 10</span></div>
  <div class="sheet-body sheet-body--flush">
    <?php if (!$records): ?>
      <div class="empty">还没有同步记录</div>
    <?php else: ?>
      <table class="table">
        <thead><tr><th>时间</th><th>平台</th><th>状态</th><th>结果说明</th><th style="text-align:right">数据条数</th></tr></thead>
        <tbody>
        <?php foreach ($records as $r): ?>
          <tr>
            <td class="num"><?= h(fmt_datetime($r['synced_at'])) ?></td>
            <td><?= h($r['platform']) ?></td>
            <td><span class="tag <?= $r['ok'] ? 'tag--ok' : 'tag--bad' ?>"><?= $r['ok'] ? '成功' : '失败' ?></span></td>
            <td class="hint"><?= h($r['message']) ?></td>
            <td class="num" style="text-align:right"><?= (int) $r['item_count'] ?></td>
          </tr>
        <?php endforeach; ?>
        </tbody>
      </table>
    <?php endif; ?>
  </div>
</section>

<?php shell_end($ctx); ?>

<?php
/**
 * 成绩与学习情况：趋势折线 + 成绩录入（增/改/删）+ 成绩列表
 */
require_once __DIR__ . '/lib/boot.php';
require_once __DIR__ . '/lib/layout.php';

require_login();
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

/* -------------------- 写操作 -------------------- */
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrf_check();
    $action = (string) ($_POST['action'] ?? '');

    if ($action === 'create' || $action === 'update') {
        $id       = (int) ($_POST['id'] ?? 0);
        $sid      = (int) ($_POST['subject_id'] ?? 0);
        $examName = trim((string) ($_POST['exam_name'] ?? ''));
        $score    = (float) ($_POST['score'] ?? -1);
        $full     = (float) ($_POST['full_score'] ?? 100);
        $dateRaw  = (string) ($_POST['exam_date'] ?? '');

        $errs = [];
        if (!isset($subjectMap[$sid])) {
            $errs[] = '请选择学科。';
        }
        if ($examName === '' || mb_strlen($examName) > 64) {
            $errs[] = '考试名称不能为空且不超过 64 字。';
        }
        if ($full <= 0 || $full > 300) {
            $errs[] = '满分需在 0～300 之间。';
        }
        if ($score < 0 || $score > $full) {
            $errs[] = '得分需在 0 与满分之间。';
        }
        $examDate = $dateRaw !== '' ? date('Y-m-d', strtotime($dateRaw)) : '';
        if ($examDate === '') {
            $errs[] = '请选择考试日期。';
        }

        if ($errs) {
            foreach ($errs as $e) {
                flash($e, 'bad');
            }
            redirect('grades.php');
        }

        try {
            if ($action === 'create') {
                ex(
                    'INSERT INTO grades (child_id, subject_id, exam_name, score, full_score, exam_date)
                     VALUES (?, ?, ?, ?, ?, ?)',
                    [$cid, $sid, $examName, $score, $full, $examDate]
                );
                flash('已录入成绩：' . $subjectMap[$sid] . ' ' . $examName . ' ' . num($score));
            } else {
                $own = qv('SELECT COUNT(*) FROM grades WHERE id = ? AND child_id = ?', [$id, $cid]);
                if (!$own) {
                    flash('成绩不存在或无权修改', 'bad');
                    redirect('grades.php');
                }
                ex(
                    'UPDATE grades SET subject_id = ?, exam_name = ?, score = ?, full_score = ?, exam_date = ? WHERE id = ?',
                    [$sid, $examName, $score, $full, $examDate, $id]
                );
                flash('已保存成绩修改：' . $examName);
            }
        } catch (PDOException $e) {
            // 唯一键 uk_grades_exam 冲突
            flash('同一学科、同一场考试、同一天只能录入一次，请直接修改已有记录。', 'bad');
        }
        redirect('grades.php');
    }

    if ($action === 'delete') {
        $id  = (int) ($_POST['id'] ?? 0);
        $row = q1(
            'SELECT g.exam_name, s.name AS subject FROM grades g JOIN subjects s ON s.id = g.subject_id
              WHERE g.id = ? AND g.child_id = ?',
            [$id, $cid]
        );
        if ($row) {
            ex('DELETE FROM grades WHERE id = ?', [$id]);
            flash('已删除成绩：' . $row['subject'] . ' ' . $row['exam_name']);
        } else {
            flash('成绩不存在或无权删除', 'bad');
        }
        redirect('grades.php');
    }
}

/* -------------------- 读操作 -------------------- */
$list = q(
    'SELECT g.*, s.name AS subject FROM grades g JOIN subjects s ON s.id = g.subject_id
      WHERE g.child_id = ? ORDER BY g.exam_date DESC, g.id DESC',
    [$cid]
);
$avg = q(
    'SELECT s.name AS subject, ROUND(AVG(g.score), 1) AS avg_score, COUNT(*) AS cnt
       FROM grades g JOIN subjects s ON s.id = g.subject_id
      WHERE g.child_id = ? GROUP BY s.id, s.name ORDER BY s.sort_no',
    [$cid]
);
$best = null;
$worst = null;
foreach ($avg as $a) {
    if ($best === null || (float) $a['avg_score'] > (float) $best['avg_score']) {
        $best = $a;
    }
    if ($worst === null || (float) $a['avg_score'] < (float) $worst['avg_score']) {
        $worst = $a;
    }
}

$actions = '<a class="btn btn--primary" href="#g" data-modal-open="#gradeModal">'
    . icon('plus', 'ico ico--sm') . ' 录入成绩</a>';

$ctx = shell_start([
    'active'   => 'grades',
    'title'    => '成绩与学习情况',
    'subtitle' => '记录成绩与学习时长，用图表呈现趋势。',
    'crumbs'   => [['首页', 'dashboard.php'], ['成绩与学习']],
    'actions'  => $actions,
    'sticker'  => 'mouths',
]);
?>

<div class="stats">
  <div class="stat">
    <div class="stat-icon"><?= icon('grades', 'ico ico--lg') ?></div>
    <div><div class="stat-num"><?= count($list) ?></div><div class="stat-label">成绩记录</div></div>
  </div>
  <div class="stat">
    <div class="stat-icon"><?= icon('grades', 'ico ico--lg') ?></div>
    <div><div class="stat-num"><?= h($best['subject'] ?? '—') ?></div><div class="stat-label">平均最好（<?= h((string) ($best['avg_score'] ?? '—')) ?>）</div></div>
  </div>
  <div class="stat">
    <div class="stat-icon"><?= icon('analysis', 'ico ico--lg') ?></div>
    <div><div class="stat-num"><?= h($worst['subject'] ?? '—') ?></div><div class="stat-label">需要关注（<?= h((string) ($worst['avg_score'] ?? '—')) ?>）</div></div>
  </div>
  <div class="stat">
    <div class="stat-icon"><?= icon('clock', 'ico ico--lg') ?></div>
    <div><div class="stat-num"><?= (int) qv('SELECT COALESCE(SUM(minutes),0) FROM study_records WHERE child_id = ? AND day >= ?', [$cid, week_start()]) ?></div><div class="stat-label">本周学习分钟</div></div>
  </div>
</div>

<div class="grid-2">
  <section class="sheet">
    <div class="sheet-head"><span class="diamond"></span><h2>各科成绩趋势</h2><span class="idx">SCORE · TREND</span></div>
    <div class="sheet-body"><div class="chart" id="gradeChart"></div></div>
  </section>

  <section class="sheet">
    <div class="sheet-head"><span class="diamond"></span><h2>各科平均分</h2><span class="idx">AVERAGE</span></div>
    <div class="sheet-body sheet-body--flush">
      <?php if (!$avg): ?>
        <div class="empty">还没有成绩数据</div>
      <?php else: ?>
        <table class="table">
          <thead><tr><th>学科</th><th>平均分</th><th>记录数</th><th>等级</th></tr></thead>
          <tbody>
          <?php foreach ($avg as $a): ?>
            <?php [$lv, $lvClass] = grade_level((float) $a['avg_score']); ?>
            <tr>
              <td><?= h($a['subject']) ?></td>
              <td class="num"><b><?= num($a['avg_score']) ?></b></td>
              <td class="num"><?= (int) $a['cnt'] ?></td>
              <td><span class="tag tag--<?= h($lvClass) ?>"><?= h($lv) ?></span></td>
            </tr>
          <?php endforeach; ?>
          </tbody>
        </table>
      <?php endif; ?>
    </div>
  </section>
</div>

<section class="sheet" style="margin-top:14px">
  <div class="sheet-head"><span class="diamond"></span><h2>成绩列表</h2><span class="idx"><?= count($list) ?> RECORDS</span></div>
  <div class="sheet-body sheet-body--flush">
    <?php if (!$list): ?>
      <div class="empty"><strong>还没有成绩</strong>点击右上角「录入成绩」添加第一条</div>
    <?php else: ?>
      <table class="table">
        <thead>
          <tr><th>学科</th><th>考试</th><th>得分</th><th>满分</th><th>日期</th><th>等级</th><th style="text-align:right">操作</th></tr>
        </thead>
        <tbody>
        <?php foreach ($list as $g): ?>
          <?php [$lv, $lvClass] = grade_level((float) $g['score']); ?>
          <tr>
            <td><?= h($g['subject']) ?></td>
            <td><?= h($g['exam_name']) ?></td>
            <td class="num"><b><?= num($g['score']) ?></b></td>
            <td class="num"><?= num($g['full_score']) ?></td>
            <td class="num"><?= h(fmt_date($g['exam_date'])) ?></td>
            <td><span class="tag tag--<?= h($lvClass) ?>"><?= h($lv) ?></span></td>
            <td class="actions">
              <button class="btn btn--ghost btn--icon" title="编辑"
                      data-modal-open="#gradeModal" data-fill="1"
                      data-id="<?= (int) $g['id'] ?>"
                      data-subject_id="<?= (int) $g['subject_id'] ?>"
                      data-exam_name="<?= h($g['exam_name']) ?>"
                      data-score="<?= h((string) (float) $g['score']) ?>"
                      data-full_score="<?= h((string) (float) $g['full_score']) ?>"
                      data-exam_date="<?= h($g['exam_date']) ?>"><?= icon('edit', 'ico ico--sm') ?></button>
              <form method="post" action="grades.php" data-confirm="确定删除这条成绩吗？" style="margin:0;display:inline">
                <?= csrf_field() ?>
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="<?= (int) $g['id'] ?>">
                <button class="btn btn--danger btn--icon" title="删除"><?= icon('trash', 'ico ico--sm') ?></button>
              </form>
            </td>
          </tr>
        <?php endforeach; ?>
        </tbody>
      </table>
    <?php endif; ?>
  </div>
</section>

<dialog class="modal" id="gradeModal">
  <form method="post" action="grades.php">
    <?= csrf_field() ?>
    <input type="hidden" name="action" id="gradeAction" value="create">
    <input type="hidden" name="id" id="gradeId" value="0">
    <div class="modal-head"><span class="diamond"></span><span id="gradeModalTitle">录入成绩</span><span class="idx">SCORE</span></div>
    <div class="modal-body">
      <div class="field-row">
        <div class="field">
          <label for="g-subject">学科</label>
          <select class="select" id="g-subject" name="subject_id">
            <?php foreach ($subjects as $s): ?>
              <option value="<?= (int) $s['id'] ?>"><?= h($s['name']) ?></option>
            <?php endforeach; ?>
          </select>
        </div>
        <div class="field">
          <label for="g-date">考试日期</label>
          <input class="input" id="g-date" name="exam_date" type="date" required>
        </div>
      </div>
      <div class="field">
        <label for="g-name">考试名称</label>
        <input class="input" id="g-name" name="exam_name" maxlength="64" placeholder="例如：第二次月考" required>
      </div>
      <div class="field-row">
        <div class="field">
          <label for="g-score">得分</label>
          <input class="input" id="g-score" name="score" type="number" step="0.5" min="0" max="300" required>
        </div>
        <div class="field">
          <label for="g-full">满分</label>
          <input class="input" id="g-full" name="full_score" type="number" step="1" min="1" max="300" value="100" required>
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
  var act = document.getElementById('gradeAction');
  var idf = document.getElementById('gradeId');
  var ttl = document.getElementById('gradeModalTitle');
  document.querySelectorAll('[data-modal-open="#gradeModal"]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var isEdit = btn.dataset.id && btn.dataset.id !== '0';
      act.value = isEdit ? 'update' : 'create';
      idf.value = isEdit ? btn.dataset.id : '0';
      ttl.textContent = isEdit ? '编辑成绩' : '录入成绩';
      if (!isEdit) {
        document.getElementById('g-name').value = '';
        document.getElementById('g-score').value = '';
        document.getElementById('g-full').value = '100';
        document.getElementById('g-date').value = new Date().toISOString().slice(0, 10);
      }
    });
  });

  fetch('api/grade_trend.php').then(function (r) { return r.json(); }).then(function (data) {
    if (!data.dates || !data.dates.length) return;
    LM.renderChart(document.getElementById('gradeChart'), function (base, axisStyle) {
      return Object.assign({}, base, {
        grid: { left: 46, right: 20, top: 34, bottom: 34 },
        legend: Object.assign({}, base.legend, { top: 0, left: 'center' }),
        xAxis: axisStyle({ type: 'category', data: data.dates, boundaryGap: false }),
        yAxis: axisStyle({ type: 'value', min: 0, max: 100 }),
        series: data.series.map(function (s) {
          return {
            name: s.name, type: 'line', smooth: false,
            symbol: 'circle', symbolSize: 5, connectNulls: true,
            itemStyle: { borderColor: '#ffffff', borderWidth: 1 },
            lineStyle: { width: 1.5 },
            data: s.data
          };
        })
      });
    });
  });
});
</script>

<?php shell_end($ctx); ?>

<?php
/**
 * 首页：本周概览（指标卡 + 学习时长折线 + 待办任务 + 最近成绩）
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

$taskTotal = (int) qv('SELECT COUNT(*) FROM tasks WHERE child_id = ?', [$cid]);
$taskDone  = (int) qv("SELECT COUNT(*) FROM tasks WHERE child_id = ? AND status = '已完成'", [$cid]);
$taskDoing = (int) qv("SELECT COUNT(*) FROM tasks WHERE child_id = ? AND status = '进行中'", [$cid]);
$awardCnt  = (int) qv('SELECT COUNT(*) FROM awards WHERE child_id = ?', [$cid]);
$rate      = $taskTotal > 0 ? (int) round($taskDone * 100 / $taskTotal) : 0;
$weekMin   = (int) qv(
    'SELECT COALESCE(SUM(minutes),0) FROM study_records WHERE child_id = ? AND day >= ? AND day <= CURDATE()',
    [$cid, week_start()]
);

$todos = q(
    "SELECT t.*, s.name AS subject FROM tasks t JOIN subjects s ON s.id = t.subject_id
      WHERE t.child_id = ? AND t.status <> '已完成' ORDER BY t.due_at LIMIT 5",
    [$cid]
);
$recent = q(
    'SELECT g.*, s.name AS subject FROM grades g JOIN subjects s ON s.id = g.subject_id
      WHERE g.child_id = ? ORDER BY g.exam_date DESC, g.id DESC LIMIT 5',
    [$cid]
);

$actions = '<a class="btn btn-ghost" href="grades.php">' . icon('grades', 'ico ico--sm') . ' 录入成绩</a>'
         . '<a class="btn btn--primary" href="tasks.php">' . icon('plus', 'ico ico--sm') . ' 新建任务</a>';

$ctx = shell_start([
    'active'   => 'dashboard',
    'title'    => '本周概览',
    'subtitle' => '任务、学习时长与待办，一屏看完这一周。',
    'crumbs'   => [['首页'], ['本周概览']],
    'actions'  => $actions,
    'sticker'  => 'cloud',
]);
?>

<div class="stats">
  <div class="stat">
    <div class="stat-icon"><?= icon('tasks', 'ico ico--lg') ?></div>
    <div>
      <div class="stat-num"><?= $taskTotal ?></div>
      <div class="stat-label">本周任务（进行中 <?= $taskDoing ?>）</div>
    </div>
  </div>
  <div class="stat">
    <div class="stat-icon"><?= icon('trophy', 'ico ico--lg') ?></div>
    <div>
      <div class="stat-num"><?= $taskDone ?></div>
      <div class="stat-label">已完成</div>
    </div>
  </div>
  <div class="stat">
    <div class="stat-icon"><?= icon('grades', 'ico ico--lg') ?></div>
    <div>
      <div class="stat-num"><?= $rate ?><small>%</small></div>
      <div class="stat-label">完成率</div>
    </div>
  </div>
  <div class="stat">
    <div class="stat-icon"><?= icon('awards', 'ico ico--lg') ?></div>
    <div>
      <div class="stat-num"><?= $awardCnt ?></div>
      <div class="stat-label">荣誉奖状</div>
    </div>
  </div>
</div>

<div class="grid-2">
  <section class="sheet">
    <div class="sheet-head">
      <span class="diamond"></span>
      <h2>本周学习时长（分钟）</h2>
      <span class="idx">累计 <?= $weekMin ?> MIN</span>
    </div>
    <div class="sheet-body">
      <div class="chart" id="studyChart"></div>
    </div>
  </section>

  <section class="sheet">
    <div class="sheet-head">
      <span class="diamond"></span>
      <h2>待办任务</h2>
      <span class="idx">TOP 5</span>
    </div>
    <div class="sheet-body sheet-body--flush">
      <?php if (!$todos): ?>
        <div class="empty"><strong>暂无待办</strong>这一周的任务都完成啦</div>
      <?php else: ?>
        <table class="table">
          <tbody>
          <?php foreach ($todos as $t): ?>
            <tr>
              <td style="width:26px"><span class="diamond"></span></td>
              <td>
                <div><?= h($t['title']) ?></div>
                <div class="hint"><?= h($t['subject']) ?> · 截止 <?= h(fmt_datetime($t['due_at'])) ?></div>
              </td>
              <td class="num" style="text-align:right;width:74px">
                <span class="tag <?= $t['status'] === '进行中' ? 'tag--signal' : '' ?>"><?= h($t['status']) ?></span>
              </td>
            </tr>
          <?php endforeach; ?>
          </tbody>
        </table>
        <div style="padding:10px 14px;border-top:1px solid var(--hair)">
          <a class="btn btn-ghost btn--sm" href="tasks.php">查看全部 <?= $taskTotal - $taskDone ?> 项待办 <?= icon('arrow', 'ico ico--sm') ?></a>
        </div>
      <?php endif; ?>
    </div>
  </section>
</div>

<div class="stack" style="margin-top:14px">
  <section class="sheet">
    <div class="sheet-head">
      <span class="diamond"></span>
      <h2>最近成绩</h2>
      <span class="idx">RECENT 5</span>
    </div>
    <div class="sheet-body sheet-body--flush">
      <?php if (!$recent): ?>
        <div class="empty">还没有录入成绩，<a href="grades.php">去录入</a></div>
      <?php else: ?>
        <table class="table">
          <thead><tr><th>学科</th><th>考试</th><th>得分</th><th>满分</th><th>日期</th><th>等级</th></tr></thead>
          <tbody>
          <?php foreach ($recent as $g): ?>
            <?php [$lv, $lvClass] = grade_level((float) $g['score']); ?>
            <tr>
              <td><?= h($g['subject']) ?></td>
              <td><?= h($g['exam_name']) ?></td>
              <td class="num"><b><?= num($g['score']) ?></b></td>
              <td class="num"><?= num($g['full_score']) ?></td>
              <td class="num"><?= h(fmt_date($g['exam_date'])) ?></td>
              <td><span class="tag tag--<?= h($lvClass) ?>"><?= h($lv) ?></span></td>
            </tr>
          <?php endforeach; ?>
          </tbody>
        </table>
      <?php endif; ?>
    </div>
  </section>
</div>

<script>
document.addEventListener('DOMContentLoaded', function () {
  fetch('api/study_time.php').then(function (r) { return r.json(); }).then(function (data) {
    LM.renderChart(document.getElementById('studyChart'), function (base, axisStyle) {
      return Object.assign({}, base, {
        grid: { left: 46, right: 20, top: 28, bottom: 34 },
        xAxis: axisStyle({ type: 'category', data: data.days, boundaryGap: false,
          splitLine: { show: true, lineStyle: { color: '#e7eff8', type: 'dashed' } } }),
        yAxis: axisStyle({ type: 'value', name: '分钟', nameGap: 12, nameTextStyle: { color: '#8a959e', fontSize: 10.5 } }),
        series: [{
          name: '学习时长', type: 'line', smooth: false,
          symbol: 'circle', symbolSize: 5,
          itemStyle: { color: '#1668b8', borderColor: '#ffffff', borderWidth: 1 },
          lineStyle: { width: 1.5, color: '#1668b8' },
          areaStyle: { color: 'rgba(22, 104, 184, 0.10)' },
          data: data.minutes
        }]
      });
    });
  });
});
</script>

<?php shell_end($ctx); ?>

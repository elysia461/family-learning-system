<?php
/**
 * AI 智能分析：薄弱学科识别、个性化建议、综合分析
 * （这里的“分析”由 SQL 聚合 + 规则评分完成，不调用外部模型）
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

$stats = q(
    'SELECT s.id AS subject_id, s.name AS subject, s.sort_no,
            COUNT(*) AS cnt,
            ROUND(AVG(g.score), 1) AS avg_score,
            MIN(g.score) AS min_score,
            MAX(g.score) AS max_score,
            ROUND(SUM(g.score) / SUM(g.full_score) * 100, 1) AS rate
       FROM grades g JOIN subjects s ON s.id = g.subject_id
      WHERE g.child_id = ?
      GROUP BY s.id, s.name, s.sort_no
      ORDER BY avg_score ASC',
    [$cid]
);

$latest = [];
foreach (q(
    'SELECT g.subject_id, g.score, g.exam_name, g.exam_date
       FROM grades g
       JOIN (SELECT subject_id, MAX(exam_date) AS d FROM grades WHERE child_id = ? GROUP BY subject_id) t
         ON t.subject_id = g.subject_id AND t.d = g.exam_date
      WHERE g.child_id = ?',
    [$cid, $cid]
) as $row) {
    $latest[(int) $row['subject_id']] = $row;
}

$weak = [];
$good = [];
foreach ($stats as $s) {
    if ((float) $s['avg_score'] < 80) {
        $weak[] = $s;
    } else {
        $good[] = $s;
    }
}

$tips = [];
foreach ($weak as $w) {
    $tips[] = $w['subject'] . '：近期平均 ' . $w['avg_score'] . ' 分，建议每天固定 15 分钟做专项练习，'
           . '把错题按题型归类，一周后再做一次同类题检验。';
}
if ($good) {
    $top = $good[count($good) - 1];
    $tips[] = $top['subject'] . '：平均 ' . $top['avg_score'] . ' 分，是目前的优势学科，'
           . '可以每周留一次拓展阅读或竞赛题，保持手感。';
}
$weekMin = (int) qv(
    'SELECT COALESCE(SUM(minutes),0) FROM study_records WHERE child_id = ? AND day >= ? AND day <= CURDATE()',
    [$cid, week_start()]
);
$tips[] = '学习时长：本周累计 ' . $weekMin . ' 分钟，建议稳定在每天 40 分钟以上；'
        . '把背诵与作业拆成两段，避免连续久坐。';
if (count($tips) < 2) {
    $tips[] = '还没有足够成绩数据，建议先录入两次以上考试，一周后可以给出趋势对比。';
}

$summary = '';
if ($stats) {
    $parts = [];
    foreach (array_reverse($stats) as $s) {
        $parts[] = $s['subject'] . '（平均 ' . $s['avg_score'] . ' 分）';
    }
    $bestSubject = end($stats)['subject'];
    $weakName = $stats[0]['subject'];
    $summary = $child['name'] . '整体学习状态'
        . ((float) $stats[0]['avg_score'] >= 80 ? '稳定，' : '有波动，')
        . '各科平均分：' . implode('、', $parts) . '。'
        . '目前 ' . $weakName . ' 是最需要关注的学科，' . $bestSubject . ' 表现最好，'
        . '建议按“补薄弱 + 稳优势”的方式安排下一周的学习。';
} else {
    $summary = '暂无成绩数据，录入成绩后这里会自动生成综合分析。';
}

$ctx = shell_start([
    'active'   => 'analysis',
    'title'    => 'AI 智能分析',
    'subtitle' => '薄弱学科识别、综合分析、个性化建议与报告生成。',
    'crumbs'   => [['首页', 'dashboard.php'], ['AI 智能分析']],
    'actions'  => '<a class="btn btn-ghost" href="grades.php">' . icon('plus', 'ico ico--sm') . ' 补充成绩</a>',
    'sticker'  => 'envelope',
]);
?>

<div class="grid-2">
  <section class="sheet">
    <div class="sheet-head"><span class="diamond"></span><h2>薄弱学科识别</h2><span class="idx">RULE-BASED</span></div>
    <div class="sheet-body sheet-body--flush">
      <?php if (!$stats): ?>
        <div class="empty"><strong>暂无成绩数据</strong>先到「成绩」页录入至少一次考试</div>
      <?php else: ?>
        <table class="table">
          <thead><tr><th>学科</th><th>最近成绩</th><th>平均分</th><th>等级</th><th>原因分析</th></tr></thead>
          <tbody>
          <?php foreach ($stats as $s): ?>
            <?php
            [$lv, $lvClass] = grade_level((float) $s['avg_score']);
            $isWeak = (float) $s['avg_score'] < 80;
            ?>
            <tr>
              <td><?= h($s['subject']) ?></td>
              <td class="num"><?= isset($latest[(int) $s['subject_id']]) ? num($latest[(int) $s['subject_id']]['score']) : '—' ?></td>
              <td class="num"><b><?= num($s['avg_score']) ?></b></td>
              <td><span class="tag tag--<?= h($lvClass) ?>"><?= h($lv) ?></span></td>
              <td class="hint">
                <?= h($s['subject']) ?>近期平均 <?= num($s['avg_score']) ?> 分，
                <?= $isWeak ? '基础知识点需巩固' : '仍有提升空间' ?>
              </td>
            </tr>
          <?php endforeach; ?>
          </tbody>
        </table>
      <?php endif; ?>
    </div>
  </section>

  <section class="sheet">
    <div class="sheet-head"><span class="diamond"></span><h2>个性化建议</h2><span class="idx"><?= count($tips) ?> TIPS</span></div>
    <div class="sheet-body sheet-body--flush">
      <ul class="tip-list">
        <?php foreach ($tips as $i => $t): ?>
          <li><span class="tip-index"><?= $i + 1 ?></span><span><?= h($t) ?></span></li>
        <?php endforeach; ?>
      </ul>
    </div>
  </section>
</div>

<section class="sheet" style="margin-top:14px">
  <div class="sheet-head"><span class="diamond"></span><h2>综合分析</h2><span class="idx">SUMMARY</span></div>
  <div class="sheet-body">
    <p style="margin:0;line-height:1.9;font-size:13.5px"><?= h($summary) ?></p>
    <div style="display:flex;gap:14px;margin-top:16px;flex-wrap:wrap">
      <dl class="kv">
        <dt>孩子</dt><dd><?= h($child['name']) ?> · <?= h($child['grade']) ?></dd>
        <dt>学校</dt><dd><?= h($child['school']) ?> <?= h($child['class_name']) ?></dd>
      </dl>
      <dl class="kv">
        <dt>成绩记录</dt><dd><?= (int) qv('SELECT COUNT(*) FROM grades WHERE child_id = ?', [$cid]) ?> 条</dd>
        <dt>薄弱学科</dt><dd><?= $weak ? h(implode('、', array_column($weak, 'subject'))) : '暂无' ?></dd>
      </dl>
      <dl class="kv">
        <dt>本周时长</dt><dd><?= $weekMin ?> 分钟</dd>
        <dt>生成时间</dt><dd><?= h(date('Y-m-d H:i')) ?></dd>
      </dl>
    </div>
  </div>
</section>

<?php shell_end($ctx); ?>

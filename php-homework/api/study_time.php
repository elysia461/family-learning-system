<?php
/** 接口：当前孩子本周每天的学习分钟数（供首页折线图 AJAX 使用） */
require_once __DIR__ . '/../lib/boot.php';
require_login();
$child = current_child();
if (!$child) {
    json_out(['days' => [], 'minutes' => [], 'total' => 0]);
}
$start = week_start();
$rows = q(
    'SELECT day, SUM(minutes) AS m FROM study_records
      WHERE child_id = ? AND day >= ? AND day <= CURDATE()
      GROUP BY day ORDER BY day',
    [$child['id'], $start]
);
$byDay = [];
foreach ($rows as $r) {
    $byDay[$r['day']] = (int) $r['m'];
}
$labels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
$days = [];
$minutes = [];
for ($i = 0; $i < 7; $i++) {
    $d = date('Y-m-d', strtotime($start . ' +' . $i . ' day'));
    if ($d > date('Y-m-d')) {
        continue;
    }
    $days[] = $labels[$i];
    $minutes[] = $byDay[$d] ?? 0;
}
json_out(['child' => $child['name'], 'days' => $days, 'minutes' => $minutes, 'total' => array_sum($minutes)]);

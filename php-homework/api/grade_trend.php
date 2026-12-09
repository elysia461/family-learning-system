<?php
/** 接口：当前孩子各科成绩趋势（多列序列，供成绩页折线图 AJAX 使用） */
require_once __DIR__ . '/../lib/boot.php';
require_login();
$child = current_child();
if (!$child) {
    json_out(['dates' => [], 'series' => []]);
}
$rows = q(
    'SELECT g.exam_date, s.name AS subject, g.score
       FROM grades g JOIN subjects s ON s.id = g.subject_id
      WHERE g.child_id = ? ORDER BY g.exam_date, s.sort_no',
    [$child['id']]
);
$dates = [];
$series = [];
foreach ($rows as $r) {
    $d = date('m-d', strtotime($r['exam_date']));
    if (!in_array($d, $dates, true)) {
        $dates[] = $d;
    }
}
foreach ($rows as $r) {
    $name = $r['subject'];
    if (!isset($series[$name])) {
        $series[$name] = [];
    }
    $series[$name][date('m-d', strtotime($r['exam_date']))] = (float) $r['score'];
}
$out = [];
foreach ($series as $name => $map) {
    $data = [];
    foreach ($dates as $d) {
        $data[] = $map[$d] ?? null;
    }
    $out[] = ['name' => $name, 'data' => $data];
}
json_out(['dates' => $dates, 'series' => $out]);

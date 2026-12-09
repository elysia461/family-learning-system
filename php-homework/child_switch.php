<?php
/** 切换当前查看的孩子（写 session + 数据库 is_current 标记） */
require_once __DIR__ . '/lib/boot.php';
require_login();
$id = (int) ($_GET['id'] ?? 0);
if ($id > 0) {
    set_current_child($id);
    $kid = q1('SELECT name FROM children WHERE id = ?', [$id]);
    flash('已切换到 ' . ($kid['name'] ?? '该孩子'));
}
$back = $_SERVER['HTTP_REFERER'] ?? 'dashboard.php';
redirect($back);

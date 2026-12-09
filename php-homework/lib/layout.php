<?php
/**
 * 页面骨架：侧栏 + 顶栏 + 页头 + 页脚
 * 所有需要“蓝白图纸”皮肤的后台页面都调用 shell_start() / shell_end()
 */
require_once __DIR__ . '/boot.php';

/** 线性图标（stroke 风格，统一 24 viewBox） */
function icon(string $name, string $class = 'ico'): string
{
    $paths = [
        'home'    => '<path d="M3 11l9-8 9 8"/><path d="M5 9.6V21h14V9.6"/>',
        'tasks'   => '<path d="M9 4.5h6v3H9z"/><path d="M7 4.5H5V21h14V4.5h-2"/><path d="M8.5 11h7M8.5 15h4.5"/>',
        'grades'  => '<path d="M4 20V11M10 20V4M16 20v-6M22 20H2"/>',
        'analysis'=> '<path d="M4 4v16h16"/><path d="M6.5 15l4-5 3 3 5-7"/>',
        'awards'  => '<path d="M8 4h8v5a4 4 0 0 1-8 0z"/><path d="M12 13v4M9 21h6"/><path d="M8 5.5H5.5V7a3 3 0 0 0 2.5 3M16 5.5h2.5V7a3 3 0 0 1-2.5 3"/>',
        'platform'=> '<path d="M10 14a4 4 0 0 0 5.7 0l2.3-2.3a4 4 0 0 0-5.7-5.7L11 7.3"/><path d="M14 10a4 4 0 0 0-5.7 0L6 12.3a4 4 0 0 0 5.7 5.7l1.3-1.3"/>',
        'children'=> '<circle cx="9" cy="7.5" r="3.2"/><path d="M2.6 20v-1.6a4.6 4.6 0 0 1 4.6-4.6h3.6a4.6 4.6 0 0 1 4.6 4.6V20"/><path d="M16 5.2a3.2 3.2 0 0 1 0 6.1M18.4 20v-1.4a4.6 4.6 0 0 0-2-3.8"/>',
        'plus'    => '<path d="M12 5v14M5 12h14"/>',
        'edit'    => '<path d="M4 20h4L20 8l-4-4L4 16z"/>',
        'trash'   => '<path d="M4 7h16M9 7V4.5h6V7M6.5 7l1 13h9l1-13"/>',
        'search'  => '<circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/>',
        'logout'  => '<path d="M10 4H5v16h5"/><path d="M14.5 8.5L19 12l-4.5 3.5M9 12h10"/>',
        'clock'   => '<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/>',
        'sync'    => '<path d="M20 12a8 8 0 0 1-13.7 5.6M4 12a8 8 0 0 1 13.7-5.6"/><path d="M17.5 3v3.6h-3.6M6.5 21v-3.6h3.6"/>',
        'trophy'  => '<path d="M8 4h8v5a4 4 0 0 1-8 0z"/><path d="M12 13v4M9 21h6M8 5.5H5.5V7a3 3 0 0 0 2.5 3"/>',
        'arrow'   => '<path d="M5 12h14M13 6l6 6-6 6"/>',
        'close'   => '<path d="M6 6l12 12M18 6L6 18"/>',
    ];
    $p = $paths[$name] ?? $paths['arrow'];
    return '<svg class="' . h($class) . '" viewBox="0 0 24 24" aria-hidden="true">' . $p . '</svg>';
}

/** 侧栏菜单定义 */
function nav_items(): array
{
    return [
        ['key' => 'dashboard', 'file' => 'dashboard.php', 'label' => '首页',   'icon' => 'home'],
        ['key' => 'tasks',     'file' => 'tasks.php',     'label' => '学习任务', 'icon' => 'tasks'],
        ['key' => 'grades',    'file' => 'grades.php',    'label' => '成绩',   'icon' => 'grades'],
        ['key' => 'analysis',  'file' => 'analysis.php',  'label' => 'AI 分析', 'icon' => 'analysis'],
        ['key' => 'awards',    'file' => 'awards.php',    'label' => '电子奖状', 'icon' => 'awards'],
        ['key' => 'platforms', 'file' => 'platforms.php', 'label' => '平台接入', 'icon' => 'platform'],
        ['key' => 'children',  'file' => 'children.php',  'label' => '孩子档案', 'icon' => 'children'],
    ];
}

/**
 * 输出页面开始部分
 * $opt: active, title, subtitle, crumb(数组), actions(HTML 字符串), stickers(bool)
 */
function shell_start(array $opt): array
{
    $user   = current_user();
    $child  = current_child();
    $active = $opt['active'] ?? '';
    $title  = $opt['title'] ?? APP_NAME;
    $sub    = $opt['subtitle'] ?? '';
    $crumbs = $opt['crumbs'] ?? [];
    $action = $opt['actions'] ?? '';
    $kids   = $user ? children_of((int) $user['id']) : [];

    header('Content-Type: text/html; charset=utf-8');
    ?>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><?= h($title) ?> · <?= h(APP_NAME) ?></title>
<link rel="stylesheet" href="assets/css/app.css">
</head>
<body>
<div class="app">
  <aside class="sidebar">
    <a class="brand" href="dashboard.php" title="<?= h(APP_NAME) ?>">LM</a>
    <nav class="nav">
      <?php foreach (nav_items() as $item): ?>
        <a href="<?= h($item['file']) ?>" class="<?= $item['key'] === $active ? 'is-active' : '' ?>" title="<?= h($item['label']) ?>">
          <?= icon($item['icon']) ?>
        </a>
      <?php endforeach; ?>
    </nav>
  </aside>

  <div class="shell">
    <header class="topbar">
      <div class="crumb">
        <?php
        $parts = [];
        foreach ($crumbs as $c) {
            $parts[] = isset($c[1]) ? '<a href="' . h($c[1]) . '">' . h($c[0]) . '</a>' : '<b>' . h($c[0]) . '</b>';
        }
        echo implode(' / ', $parts) ?: '<b>' . h($title) . '</b>';
        ?>
      </div>
      <div class="topbar-right">
        <?php if ($child): ?>
          <div class="child-switch">
            <span class="avatar"><?= h(mb_substr($child['name'], 0, 1)) ?></span>
            <select onchange="location.href='child_switch.php?id='+this.value" aria-label="切换孩子">
              <?php foreach ($kids as $k): ?>
                <option value="<?= (int) $k['id'] ?>" <?= (int) $k['id'] === (int) $child['id'] ? 'selected' : '' ?>>
                  <?= h($k['name']) ?> · <?= h($k['grade']) ?>
                </option>
              <?php endforeach; ?>
            </select>
          </div>
        <?php endif; ?>
        <?php if ($user): ?>
          <div class="user-chip">
            <span class="avatar"><?= h(mb_substr($user['display_name'], 0, 1)) ?></span>
            <span><?= h($user['display_name']) ?></span>
            <a class="btn btn--ghost btn--sm" href="logout.php" title="退出登录"><?= icon('logout', 'ico ico--sm') ?></a>
          </div>
        <?php endif; ?>
      </div>
    </header>

    <main class="content">
      <div class="page-head">
        <div>
          <div class="page-title"><span class="diamond"></span><h1><?= h($title) ?></h1></div>
          <?php if ($sub !== ''): ?><div class="page-sub"><?= h($sub) ?></div><?php endif; ?>
        </div>
        <?php if ($action !== ''): ?><div class="page-actions"><?= $action ?></div><?php endif; ?>
      </div>
      <?php
      $flashes = take_flash();
      if ($flashes) {
          echo '<div class="flashes" id="flashes">';
          foreach ($flashes as $f) {
              $cls = match ($f['type']) {
                  'bad' => 'flash flash--bad',
                  'warn' => 'flash flash--warn',
                  'ok' => 'flash flash--ok',
                  default => 'flash',
              };
              echo '<div class="' . $cls . '">' . h($f['msg']) . '</div>';
          }
          echo '</div>';
      }
      return ['sticker' => $opt['sticker'] ?? ''];
}

/** 输出页面收尾（页脚 + 脚本） */
function shell_end(array $ctx = []): void
{
    $sticker = $ctx['sticker'] ?? '';
    ?>
      <footer class="page-foot">
        <span>FAMILY · LEARNING · SYSTEM</span>
        <img class="foot-doodle" src="assets/img/doodle/jeep.png" alt="">
        <span class="right">DATA · /api</span>
      </footer>
      <?php if ($sticker !== '' && is_file(__DIR__ . '/../assets/img/doodle/' . $sticker . '.png')): ?>
        <img class="sticker" src="assets/img/doodle/<?= h($sticker) ?>.png" alt="">
      <?php endif; ?>
    </main>
  </div>
</div>
<script src="assets/vendor/echarts.min.js"></script>
<script src="assets/js/app.js"></script>
</body>
</html>
    <?php
}

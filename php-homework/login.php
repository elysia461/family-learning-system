<?php
/**
 * 登录页：左侧票面（插画带 + 票根 + 标题），右侧登录票
 */
require_once __DIR__ . '/lib/boot.php';
require_once __DIR__ . '/lib/layout.php';

if (current_user() !== null) {
    redirect('dashboard.php');
}

$errors = [];
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrf_check();
    $username = trim((string) ($_POST['username'] ?? ''));
    $password = (string) ($_POST['password'] ?? '');

    if ($username === '' || $password === '') {
        $errors[] = '用户名和密码都不能为空。';
    } else {
        $user = q1('SELECT * FROM users WHERE username = ?', [$username]);
        if ($user === null || !password_verify($password, $user['password_hash'])) {
            $errors[] = '用户名或密码不正确，请重新输入。';
        } else {
            session_regenerate_id(true);
            $_SESSION['uid'] = (int) $user['id'];
            $kid = q1('SELECT id FROM children WHERE user_id = ? AND is_current = 1 ORDER BY id LIMIT 1', [$user['id']]);
            if ($kid) {
                $_SESSION['child_id'] = (int) $kid['id'];
            }
            flash('欢迎回来，' . $user['display_name']);
            redirect('dashboard.php');
        }
    }
}

$flashes = take_flash();
?>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>登录 · <?= h(APP_NAME) ?></title>
<link rel="stylesheet" href="assets/css/app.css">
</head>
<body>
<div class="login-wrap">
  <section class="login-cover">
    <div class="cover-art"><img src="assets/img/art-header.jpg" alt=""></div>
    <div class="cover-ticket">
      <span>FAMILY · LEARNING · SYSTEM</span>
      <span class="right">SIGN IN</span>
    </div>

    <div class="cover-body">
      <div class="cover-title"><span class="diamond"></span><h1>少儿学习管理系统</h1></div>
      <div class="cover-lead">家长端 · 与移动端共用一套账号</div>

      <p class="cover-text">
        任务、成绩、分析三块拼在一起，<br>
        就是孩子这一周的样子。
      </p>

      <ul class="cover-list">
        <li><span class="diamond"></span>学习任务，一目了然</li>
        <li><span class="diamond"></span>成绩趋势，心中有数</li>
        <li><span class="diamond"></span>成长印记，值得珍藏</li>
      </ul>
    </div>

    <div class="cover-greet"><img src="assets/img/doodle/bunnies.png" alt=""></div>

    <div class="cover-foot">
      <img src="assets/img/seal-fish.png" alt="">
      <img src="assets/img/seal-mail.png" alt="">
      <img src="assets/img/seal-jeep.png" alt="">
      <span class="right">DATA · /api</span>
    </div>
  </section>

  <section class="login-side">
    <div class="sheet login-card">
      <div class="sheet-head">
        <div class="login-title"><span class="diamond"></span>家长登录</div>
        <span class="idx">01</span>
      </div>

      <p class="login-hint">登录后继续管理孩子的学习</p>

      <?php foreach ($errors as $e): ?>
        <div class="flash flash--bad" style="margin-bottom:12px"><?= h($e) ?></div>
      <?php endforeach; ?>

      <form class="login-form" method="post" action="login.php" autocomplete="on">
        <?= csrf_field() ?>
        <div class="field">
          <label for="username">用户名</label>
          <input class="input" id="username" name="username" placeholder="请输入用户名" required
                 value="<?= h($_POST['username'] ?? '') ?>">
        </div>
        <div class="field">
          <label for="password">密码</label>
          <input class="input" id="password" name="password" type="password" placeholder="请输入密码" required>
        </div>
        <button class="btn btn--primary" type="submit">登 录</button>
      </form>

      <div class="login-foot">
        <span class="login-demo">演示账号 demo / demo123</span>
        <span style="margin-left:auto" class="tag tag--signal">PHP 8.3 · MySQL</span>
      </div>
    </div>

    <img class="form-doodle" src="assets/img/doodle/envelope.png" alt="">
  </section>
</div>

<?php if ($flashes): ?>
  <div class="flashes" id="flashes">
    <?php foreach ($flashes as $f): ?>
      <div class="flash flash--<?= h($f['type']) ?>"><?= h($f['msg']) ?></div>
    <?php endforeach; ?>
  </div>
<?php endif; ?>
<script src="assets/js/app.js"></script>
</body>
</html>

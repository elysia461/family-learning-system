<?php
/**
 * 电子奖状：荣誉墙 + 上传/录入（含图片上传）+ 编辑 + 删除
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
$categories = ['班级荣誉', '校级荣誉', '学科竞赛', '社会实践', '其他'];

if (!is_dir(UPLOAD_DIR)) {
    @mkdir(UPLOAD_DIR, 0777, true);
}

/** 保存上传的照片，返回相对路径（失败返回空串） */
function save_award_photo(array $file): string
{
    if (!isset($file['error']) || $file['error'] === UPLOAD_ERR_NO_FILE) {
        return '';
    }
    if ($file['error'] !== UPLOAD_ERR_OK) {
        if (in_array($file['error'], [UPLOAD_ERR_INI_SIZE, UPLOAD_ERR_FORM_SIZE], true)) {
            flash('照片未保存：文件超过服务器的上传上限（' . ini_get('upload_max_filesize') . '）。', 'warn');
        } else {
            flash('照片未保存：上传失败，请重试。', 'warn');
        }
        return '';
    }
    if ($file['size'] > 4 * 1024 * 1024) {
        flash('照片未保存：文件超过 4MB，请压缩后再上传。', 'warn');
        return '';
    }
    $info = @getimagesize($file['tmp_name']);
    if ($info === false) {
        flash('照片未保存：只支持 jpg / png / webp 图片。', 'warn');
        return '';
    }
    $ext = match ($info[2]) {
        IMAGETYPE_JPEG => 'jpg',
        IMAGETYPE_PNG => 'png',
        IMAGETYPE_WEBP => 'webp',
        default => '',
    };
    if ($ext === '') {
        flash('照片未保存：只支持 jpg / png / webp 图片。', 'warn');
        return '';
    }
    $name = 'award_' . date('YmdHis') . '_' . bin2hex(random_bytes(3)) . '.' . $ext;
    if (!move_uploaded_file($file['tmp_name'], UPLOAD_DIR . '/' . $name)) {
        return '';
    }
    return 'uploads/' . $name;
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrf_check();
    $action = (string) ($_POST['action'] ?? '');

    if ($action === 'create' || $action === 'update') {
        $id      = (int) ($_POST['id'] ?? 0);
        $title   = trim((string) ($_POST['title'] ?? ''));
        $cat     = (string) ($_POST['category'] ?? '校级荣誉');
        $dateRaw = (string) ($_POST['awarded_on'] ?? '');
        $remark  = trim((string) ($_POST['remark'] ?? ''));

        $errs = [];
        if ($title === '' || mb_strlen($title) > 64) {
            $errs[] = '奖项名称不能为空且不超过 64 字。';
        }
        if (!in_array($cat, $categories, true)) {
            $errs[] = '类别不合法。';
        }
        $on = $dateRaw !== '' ? date('Y-m-d', strtotime($dateRaw)) : '';
        if ($on === '') {
            $errs[] = '请选择获奖日期。';
        }
        if ($errs) {
            foreach ($errs as $e) {
                flash($e, 'bad');
            }
            redirect('awards.php');
        }

        $photo = save_award_photo($_FILES['photo'] ?? []);
        if (!empty($_FILES['photo']['name']) && $photo === '') {
            flash('照片上传失败：仅支持 4MB 以内的 JPG/PNG/WEBP', 'warn');
        }

        if ($action === 'create') {
            ex(
                'INSERT INTO awards (child_id, title, category, awarded_on, remark, photo_path)
                 VALUES (?, ?, ?, ?, ?, ?)',
                [$cid, $title, $cat, $on, $remark, $photo]
            );
            flash('已添加奖状：' . $title);
        } else {
            $own = q1('SELECT photo_path FROM awards WHERE id = ? AND child_id = ?', [$id, $cid]);
            if (!$own) {
                flash('奖状不存在或无权修改', 'bad');
                redirect('awards.php');
            }
            if ($photo === '' && $own['photo_path'] !== '') {
                $photo = $own['photo_path'];
            }
            ex(
                'UPDATE awards SET title = ?, category = ?, awarded_on = ?, remark = ?, photo_path = ? WHERE id = ?',
                [$title, $cat, $on, $remark, $photo, $id]
            );
            flash('已保存奖状：' . $title);
        }
        redirect('awards.php');
    }

    if ($action === 'delete') {
        $id  = (int) ($_POST['id'] ?? 0);
        $row = q1('SELECT title, photo_path FROM awards WHERE id = ? AND child_id = ?', [$id, $cid]);
        if ($row) {
            if ($row['photo_path'] !== '' && is_file(__DIR__ . '/' . $row['photo_path'])) {
                @unlink(__DIR__ . '/' . $row['photo_path']);
            }
            ex('DELETE FROM awards WHERE id = ?', [$id]);
            flash('已删除奖状：' . $row['title']);
        } else {
            flash('奖状不存在或无权删除', 'bad');
        }
        redirect('awards.php');
    }
}

$awards = q('SELECT * FROM awards WHERE child_id = ? ORDER BY awarded_on DESC, id DESC', [$cid]);

$actions = '<a class="btn btn--primary" href="#a" data-modal-open="#awardModal">'
    . icon('plus', 'ico ico--sm') . ' 上传奖状</a>';

$ctx = shell_start([
    'active'   => 'awards',
    'title'    => '电子奖状 · 荣誉墙',
    'subtitle' => '上传奖状照片或手动录入，沉淀孩子的成长荣誉。',
    'crumbs'   => [['首页', 'dashboard.php'], ['电子奖状']],
    'actions'  => $actions,
    'sticker'  => 'bunnies',
]);
?>

<section class="sheet">
  <div class="sheet-head"><span class="diamond"></span><h2>荣誉墙</h2><span class="idx">共 <?= count($awards) ?> 项</span></div>
  <div class="sheet-body sheet-body--flush">
    <?php if (!$awards): ?>
      <div class="empty"><strong>还没有奖状</strong>点击右上角「上传奖状」记录第一份荣誉</div>
    <?php else: ?>
      <div class="award-grid">
        <?php foreach ($awards as $a): ?>
          <article class="award-card">
            <form method="post" action="awards.php" data-confirm="确定删除「<?= h($a['title']) ?>」吗？" class="award-del">
              <?= csrf_field() ?>
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="<?= (int) $a['id'] ?>">
              <button class="btn btn--ghost btn--icon" style="border:0" title="删除"><?= icon('trash', 'ico ico--sm') ?></button>
            </form>

            <?php if ($a['photo_path'] !== ''): ?>
              <div class="award-icon" style="overflow:hidden">
                <img src="<?= h($a['photo_path']) ?>" alt="" style="width:100%;height:100%;object-fit:cover">
              </div>
            <?php else: ?>
              <div class="award-icon"><?= icon('trophy', 'ico ico--lg') ?></div>
            <?php endif; ?>

            <div class="award-title"><?= h($a['title']) ?></div>
            <div class="award-cat"><?= h($a['category']) ?></div>
            <div class="award-date"><?= h(fmt_date($a['awarded_on'])) ?></div>
            <div class="award-note"><?= h($a['remark']) ?></div>

            <button class="btn btn--ghost btn--sm" style="margin-top:10px"
                    data-modal-open="#awardModal" data-fill="1"
                    data-id="<?= (int) $a['id'] ?>"
                    data-title="<?= h($a['title']) ?>"
                    data-category="<?= h($a['category']) ?>"
                    data-awarded_on="<?= h($a['awarded_on']) ?>"
                    data-remark="<?= h($a['remark']) ?>"><?= icon('edit', 'ico ico--sm') ?> 编辑</button>
          </article>
        <?php endforeach; ?>
      </div>
    <?php endif; ?>
  </div>
</section>

<dialog class="modal" id="awardModal">
  <form method="post" action="awards.php" enctype="multipart/form-data">
    <?= csrf_field() ?>
    <input type="hidden" name="action" id="awardAction" value="create">
    <input type="hidden" name="id" id="awardId" value="0">
    <div class="modal-head"><span class="diamond"></span><span id="awardModalTitle">录入奖状</span><span class="idx">AWARD</span></div>
    <div class="modal-body">
      <div class="field">
        <label for="a-title">奖项名称</label>
        <input class="input" id="a-title" name="title" maxlength="64" placeholder="例如：阅读之星" required>
      </div>
      <div class="field-row">
        <div class="field">
          <label for="a-cat">类别</label>
          <select class="select" id="a-cat" name="category">
            <?php foreach ($categories as $c): ?>
              <option value="<?= h($c) ?>"><?= h($c) ?></option>
            <?php endforeach; ?>
          </select>
        </div>
        <div class="field">
          <label for="a-date">获奖日期</label>
          <input class="input" id="a-date" name="awarded_on" type="date" required>
        </div>
      </div>
      <div class="field">
        <label for="a-note">说明（可选）</label>
        <input class="input" id="a-note" name="remark" maxlength="255" placeholder="例如：九月阅读打卡全勤">
      </div>
      <div class="field" style="margin-bottom:0">
        <label for="a-photo">奖状照片（可选，≤4MB，JPG/PNG/WEBP）</label>
        <input class="input" id="a-photo" name="photo" type="file" accept="image/jpeg,image/png,image/webp" style="padding:5px 8px;height:auto">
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
  var act = document.getElementById('awardAction');
  var idf = document.getElementById('awardId');
  var ttl = document.getElementById('awardModalTitle');
  document.querySelectorAll('[data-modal-open="#awardModal"]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var isEdit = btn.dataset.id && btn.dataset.id !== '0';
      act.value = isEdit ? 'update' : 'create';
      idf.value = isEdit ? btn.dataset.id : '0';
      ttl.textContent = isEdit ? '编辑奖状' : '录入奖状';
      if (!isEdit) {
        document.getElementById('a-title').value = '';
        document.getElementById('a-note').value = '';
        document.getElementById('a-date').value = new Date().toISOString().slice(0, 10);
      }
    });
  });
});
</script>

<?php shell_end($ctx); ?>

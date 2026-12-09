<?php
/**
 * 统一引导文件：配置、数据库连接、会话、鉴权与通用工具函数
 * 所有页面第一行 require 本文件即可。
 */
declare(strict_types=1);

// ---------- 基础配置 ----------
const DB_HOST   = '127.0.0.1';
const DB_PORT   = 3307;
const DB_NAME   = 'learning_php';
const DB_USER   = 'root';
const DB_PASS   = '';
const APP_NAME  = '少儿学习管理系统';
const APP_VER   = 'v1.0';
const UPLOAD_DIR = __DIR__ . '/../uploads';

date_default_timezone_set('Asia/Shanghai');
mb_internal_encoding('UTF-8');

// ---------- 会话 ----------
if (session_status() !== PHP_SESSION_ACTIVE) {
    session_name('FAMILY_LEARN_PHP');
    session_set_cookie_params(['httponly' => true, 'samesite' => 'Lax']);
    session_start();
}

// ---------- 数据库 ----------
function db(): PDO
{
    static $pdo = null;
    if ($pdo instanceof PDO) {
        return $pdo;
    }
    $dsn = sprintf('mysql:host=%s;port=%d;dbname=%s;charset=utf8mb4', DB_HOST, DB_PORT, DB_NAME);
    $pdo = new PDO($dsn, DB_USER, DB_PASS, [
        PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES   => false,
    ]);
    return $pdo;
}

/** 查询多行 */
function q(string $sql, array $params = []): array
{
    $st = db()->prepare($sql);
    $st->execute($params);
    return $st->fetchAll();
}

/** 查询单行，无结果返回 null */
function q1(string $sql, array $params = []): ?array
{
    $st = db()->prepare($sql);
    $st->execute($params);
    $row = $st->fetch();
    return $row === false ? null : $row;
}

/** 查询单个标量值 */
function qv(string $sql, array $params = [])
{
    $st = db()->prepare($sql);
    $st->execute($params);
    return $st->fetchColumn();
}

/** 执行写操作，返回受影响行数 */
function ex(string $sql, array $params = []): int
{
    $st = db()->prepare($sql);
    $st->execute($params);
    return $st->rowCount();
}

// ---------- 输出与跳转 ----------
function h(?string $s): string
{
    return htmlspecialchars((string) $s, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function redirect(string $url): never
{
    header('Location: ' . $url);
    exit;
}

/** 一次性提示，存放在 session 里，页面渲染后清除 */
function flash(string $msg, string $type = 'ok'): void
{
    $_SESSION['flash'][] = ['msg' => $msg, 'type' => $type];
}

function take_flash(): array
{
    $list = $_SESSION['flash'] ?? [];
    unset($_SESSION['flash']);
    return $list;
}

// ---------- 鉴权 ----------
function current_user(): ?array
{
    static $cache = null;
    if ($cache !== null) {
        return $cache;
    }
    $id = (int) ($_SESSION['uid'] ?? 0);
    if ($id <= 0) {
        return null;
    }
    $cache = q1('SELECT id, username, display_name, role FROM users WHERE id = ?', [$id]);
    return $cache;
}

function require_login(): array
{
    $u = current_user();
    if ($u === null) {
        flash('请先登录', 'warn');
        redirect('login.php');
    }
    return $u;
}

// ---------- 孩子档案 ----------
function children_of(int $userId): array
{
    return q('SELECT * FROM children WHERE user_id = ? ORDER BY id', [$userId]);
}

/** 当前查看的孩子：优先 session，其次数据库里 is_current=1，最后取第一个 */
function current_child(): ?array
{
    $u = current_user();
    if ($u === null) {
        return null;
    }
    $cid = (int) ($_SESSION['child_id'] ?? 0);
    if ($cid > 0) {
        $row = q1('SELECT * FROM children WHERE id = ? AND user_id = ?', [$cid, $u['id']]);
        if ($row) {
            return $row;
        }
        unset($_SESSION['child_id']);
    }
    $row = q1('SELECT * FROM children WHERE user_id = ? AND is_current = 1 ORDER BY id LIMIT 1', [$u['id']]);
    if (!$row) {
        $row = q1('SELECT * FROM children WHERE user_id = ? ORDER BY id LIMIT 1', [$u['id']]);
    }
    if ($row) {
        if ((int) $row['is_current'] !== 1) {
            mark_current_child((int) $row['id']);
            $row['is_current'] = 1;
        }
        $_SESSION['child_id'] = (int) $row['id'];
    }
    return $row;
}

/** 切换当前孩子（同时写回数据库标记） */
/** 只写库里的 is_current 标记（不动 session） */
function mark_current_child(int $childId): void
{
    $u = current_user();
    if ($u === null) {
        return;
    }
    $ok = q1('SELECT id FROM children WHERE id = ? AND user_id = ?', [$childId, $u['id']]);
    if (!$ok) {
        return;
    }
    db()->beginTransaction();
    ex('UPDATE children SET is_current = 0 WHERE user_id = ?', [$u['id']]);
    ex('UPDATE children SET is_current = 1 WHERE id = ?', [$childId]);
    db()->commit();
}

function set_current_child(int $childId): void
{
    $u = current_user();
    if ($u === null) {
        return;
    }
    $ok = q1('SELECT id FROM children WHERE id = ? AND user_id = ?', [$childId, $u['id']]);
    if (!$ok) {
        return;
    }
    mark_current_child($childId);
    $_SESSION['child_id'] = $childId;
}

// ---------- CSRF ----------
function csrf_token(): string
{
    if (empty($_SESSION['csrf'])) {
        $_SESSION['csrf'] = bin2hex(random_bytes(16));
    }
    return $_SESSION['csrf'];
}

function csrf_field(): string
{
    return '<input type="hidden" name="_csrf" value="' . h(csrf_token()) . '">';
}

function csrf_check(): void
{
    if (($_POST['_csrf'] ?? '') !== ($_SESSION['csrf'] ?? '')) {
        http_response_code(400);
        exit('会话已过期或请求来源不合法，请刷新页面重试。');
    }
}

// ---------- 日期与格式化 ----------
function week_start(string $date = 'today'): string
{
    $ts = strtotime($date);
    return date('Y-m-d', strtotime('monday this week', $ts));
}

function fmt_date(?string $dt, string $format = 'Y-m-d'): string
{
    if (!$dt) {
        return '—';
    }
    $ts = strtotime($dt);
    return $ts ? date($format, $ts) : '—';
}

function fmt_datetime(?string $dt): string
{
    return fmt_date($dt, 'Y-m-d H:i');
}

function rel_time(?string $dt): string
{
    if (!$dt) {
        return '—';
    }
    $diff = time() - strtotime($dt);
    if ($diff < 60) {
        return '刚刚';
    }
    if ($diff < 3600) {
        return intdiv($diff, 60) . ' 分钟前';
    }
    if ($diff < 86400) {
        return intdiv($diff, 3600) . ' 小时前';
    }
    return intdiv($diff, 86400) . ' 天前';
}

/** 根据分数给出等级与颜色 */
function grade_level(float $score): array
{
    if ($score >= 90) {
        return ['优秀', 'ok'];
    }
    if ($score >= 80) {
        return ['良好', 'info'];
    }
    if ($score >= 70) {
        return ['达标', 'warn'];
    }
    return ['待加强', 'bad'];
}

/** 数字显示：整数不带小数点，小数最多两位 */
function num($v): string
{
    $f = (float) $v;
    if (abs($f - round($f)) < 0.005) {
        return (string) (int) round($f);
    }
    return rtrim(rtrim(number_format($f, 2, '.', ''), '0'), '.');
}

function json_out($data): never
{
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($data, JSON_UNESCAPED_UNICODE);
    exit;
}

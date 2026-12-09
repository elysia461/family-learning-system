<?php
require_once __DIR__ . '/lib/boot.php';
redirect(current_user() === null ? 'login.php' : 'dashboard.php');

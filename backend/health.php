<?php
require_once __DIR__ . '/db.php';

try {
    db();
    json_response([
        'success' => true,
        'message' => 'backend ok',
        'time' => date('c'),
    ]);
} catch (Throwable $e) {
    fail('Backend hoặc cơ sở dữ liệu đang lỗi', 500, $e);
}


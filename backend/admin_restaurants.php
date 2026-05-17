<?php
require_once __DIR__ . '/db.php';
require_method('GET');
require_admin();

try {
    $status = isset($_GET['status']) ? trim((string)$_GET['status']) : '';
    $allowed = ['active', 'inactive'];

    $sql = 'SELECT id, name, address, district, image_url, rating, tables_count,
                   description, phone, open_time, close_time, status
            FROM restaurants';
    $params = [];
    if ($status !== '') {
        if (!in_array($status, $allowed, true)) {
            fail('Trạng thái không hợp lệ', 400);
        }
        $sql .= ' WHERE status = :status';
        $params[':status'] = $status;
    }
    $sql .= ' ORDER BY CASE status WHEN "active" THEN 0 ELSE 1 END, rating DESC, id DESC LIMIT 500';

    $stmt = db()->prepare($sql);
    $stmt->execute($params);
    $rows = $stmt->fetchAll();

    foreach ($rows as &$r) {
        $r['id'] = (int)$r['id'];
        $r['rating'] = (float)$r['rating'];
        $r['tables_count'] = (int)$r['tables_count'];
    }

    json_response([
        'success' => true,
        'data' => $rows,
    ]);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}


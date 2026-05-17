<?php
require_once __DIR__ . '/db.php';
require_method('GET');

try {
    $id = isset($_GET['id']) ? (int)$_GET['id'] : 0;
    if ($id <= 0) {
        json_response(['error' => 'Thiếu hoặc sai tham số id'], 400);
    }

    $stmt = db()->prepare(
        'SELECT id, name, address, district, image_url, rating, tables_count, description, phone, open_time, close_time
         FROM restaurants WHERE id = :id AND status = \'active\' LIMIT 1'
    );
    $stmt->execute([':id' => $id]);
    $row = $stmt->fetch();

    if (!$row) {
        json_response(['error' => 'Không tìm thấy nhà hàng'], 404);
    }

    $row['id']     = (int)$row['id'];
    $row['rating'] = (float)$row['rating'];
    $row['tables_count'] = (int)$row['tables_count'];
    json_response($row);
} catch (Throwable $e) {
    error_log('[appdatban] ' . $e->getMessage());
    json_response(['error' => 'Lỗi máy chủ'], 500);
}

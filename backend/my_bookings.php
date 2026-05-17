<?php
require_once __DIR__ . '/db.php';
require_method('GET');

try {
    $userId = isset($_GET['user_id']) ? (int)$_GET['user_id'] : 0;
    if ($userId <= 0) {
        json_response(['error' => 'Thiếu hoặc sai tham số user_id'], 400);
    }

    $stmt = db()->prepare(
        'SELECT b.id, b.restaurant_id, r.name AS restaurant_name,
                b.booking_date, b.booking_time, b.party_size, b.table_number, b.table_capacity,
                b.status, b.note, b.created_at
         FROM bookings b
         JOIN restaurants r ON r.id = b.restaurant_id
         WHERE b.user_id = :uid
         ORDER BY b.booking_date DESC, b.booking_time DESC
         LIMIT 200'
    );
    $stmt->execute([':uid' => $userId]);
    $rows = $stmt->fetchAll();

    foreach ($rows as &$r) {
        $r['id']            = (int)$r['id'];
        $r['restaurant_id'] = (int)$r['restaurant_id'];
        $r['party_size']    = (int)$r['party_size'];
        $r['table_number']  = $r['table_number'] !== null ? (int)$r['table_number'] : null;
        $r['table_capacity'] = $r['table_capacity'] !== null ? (int)$r['table_capacity'] : null;
    }
    json_response($rows);
} catch (Throwable $e) {
    error_log('[appdatban] ' . $e->getMessage());
    json_response(['error' => 'Lỗi máy chủ'], 500);
}

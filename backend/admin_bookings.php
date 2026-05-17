<?php
require_once __DIR__ . '/db.php';
require_method('GET');
require_admin();

try {
    $status = isset($_GET['status']) ? trim((string)$_GET['status']) : '';
    $allowed = ['pending', 'approved', 'rejected', 'cancelled'];

    $sql = 'SELECT b.id, b.restaurant_id, r.name AS restaurant_name,
                   b.user_id, b.customer_name, b.customer_phone, b.customer_email,
                   b.booking_date, b.booking_time, b.party_size, b.table_number, b.table_capacity,
                   b.status, b.note, b.created_at
            FROM bookings b
            JOIN restaurants r ON r.id = b.restaurant_id';
    $params = [];
    if ($status !== '') {
        if (!in_array($status, $allowed, true)) {
            fail('Trạng thái không hợp lệ', 400);
        }
        $sql .= ' WHERE b.status = :s';
        $params[':s'] = $status;
    }
    $sql .= ' ORDER BY b.created_at DESC LIMIT 500';

    $stmt = db()->prepare($sql);
    $stmt->execute($params);
    $rows = $stmt->fetchAll();

    foreach ($rows as &$r) {
        $r['id']            = (int)$r['id'];
        $r['restaurant_id'] = (int)$r['restaurant_id'];
        $r['user_id']       = $r['user_id'] !== null ? (int)$r['user_id'] : null;
        $r['party_size']    = (int)$r['party_size'];
        $r['table_number']  = $r['table_number'] !== null ? (int)$r['table_number'] : null;
        $r['table_capacity'] = $r['table_capacity'] !== null ? (int)$r['table_capacity'] : null;
    }

    json_response([
        'success' => true,
        'data' => $rows,
    ]);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}

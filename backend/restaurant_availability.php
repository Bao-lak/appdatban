<?php
require_once __DIR__ . '/db.php';
require_once __DIR__ . '/booking_seat_utils.php';
require_method('GET');

try {
    $restaurantId = isset($_GET['restaurant_id']) ? (int)$_GET['restaurant_id'] : 0;
    $date = isset($_GET['booking_date']) ? trim((string)$_GET['booking_date']) : '';
    $time = isset($_GET['booking_time']) ? trim((string)$_GET['booking_time']) : '';
    $partySize = isset($_GET['party_size']) ? (int)$_GET['party_size'] : 0;

    if ($restaurantId <= 0) {
        fail('Thiếu hoặc sai restaurant_id', 400);
    }
    if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $date)) {
        fail('Ngày đặt sai định dạng (yyyy-MM-dd)', 400);
    }
    if (!preg_match('/^\d{2}:\d{2}(:\d{2})?$/', $time)) {
        fail('Giờ đặt sai định dạng (HH:mm)', 400);
    }
    if ($partySize <= 0 || $partySize > 50) {
        fail('Số người không hợp lệ (1..50)', 400);
    }

    $restaurantStmt = db()->prepare(
        'SELECT id, name, tables_count, status
         FROM restaurants
         WHERE id = :id AND status = \'active\' LIMIT 1'
    );
    $restaurantStmt->execute([':id' => $restaurantId]);
    $restaurant = $restaurantStmt->fetch();
    if (!$restaurant) {
        fail('Nhà hàng hiện đang tạm nghỉ hoặc không tồn tại', 404);
    }

    json_response(array_merge(
        [
            'success' => true,
            'restaurant_id' => (int)$restaurant['id'],
            'restaurant_name' => $restaurant['name'],
            'tables_count' => (int)$restaurant['tables_count'],
            'booking_date' => $date,
            'booking_time' => $time,
            'party_size' => $partySize,
        ],
        get_table_availability(db(), $restaurantId, $date, $time, $partySize)
    ));
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}


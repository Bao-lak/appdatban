<?php
require_once __DIR__ . '/db.php';
require_once __DIR__ . '/booking_seat_utils.php';
require_method('POST');

try {
    $body         = read_json_body();
    $restaurantId = (int)($body['restaurant_id'] ?? 0);
    if ($restaurantId <= 0) {
        fail('Thiếu hoặc sai restaurant_id', 400);
    }

    $name  = require_str($body, 'customer_name', 2, 150);
    $phone = require_str($body, 'customer_phone', 8, 30);
    $email = opt_str($body, 'customer_email', 150);
    $date  = require_str($body, 'booking_date', 10, 10);
    $time  = require_str($body, 'booking_time', 5, 8);
    $note  = opt_str($body, 'note', 500);

    if (!valid_phone($phone)) {
        fail('Số điện thoại không hợp lệ', 400);
    }
    if ($email !== null && !filter_var($email, FILTER_VALIDATE_EMAIL)) {
        fail('Email không hợp lệ', 400);
    }
    if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $date)) {
        fail('Ngày đặt sai định dạng (yyyy-MM-dd)', 400);
    }
    if (!preg_match('/^\d{2}:\d{2}(:\d{2})?$/', $time)) {
        fail('Giờ đặt sai định dạng (HH:mm)', 400);
    }
    if (strtotime($date) === false) {
        fail('Ngày đặt không hợp lệ', 400);
    }
    if ($date < date('Y-m-d')) {
        fail('Không thể đặt bàn cho ngày trong quá khứ', 400);
    }
    $size = (int)($body['party_size'] ?? 0);
    if ($size <= 0 || $size > 50) {
        fail('Số người không hợp lệ (1..50)', 400);
    }

    $userId = isset($body['user_id']) ? (int)$body['user_id'] : null;
    if ($userId !== null && $userId > 0) {
        $u = db()->prepare('SELECT id FROM users WHERE id = :id LIMIT 1');
        $u->execute([':id' => $userId]);
        if (!$u->fetch()) {
            fail('Người dùng không tồn tại', 404);
        }
    } else {
        $userId = null;
    }

    $r = db()->prepare('SELECT id FROM restaurants WHERE id = :id AND status = \'active\' LIMIT 1');
    $r->execute([':id' => $restaurantId]);
    if (!$r->fetch()) {
        fail('Nhà hàng hiện đang tạm nghỉ hoặc không tồn tại', 404);
    }

    $table = assign_table_for_booking(db(), $restaurantId, $date, $time, $size);
    if ($table === null) {
        fail('Không còn bàn phù hợp trong khung giờ này', 409);
    }

    $stmt = db()->prepare(
        'INSERT INTO bookings
            (user_id, restaurant_id, customer_name, customer_phone, customer_email,
             booking_date, booking_time, party_size, table_number, table_capacity, note, created_at)
         VALUES
            (:user_id, :restaurant_id, :customer_name, :customer_phone, :customer_email,
             :booking_date, :booking_time, :party_size, :table_number, :table_capacity, :note, NOW())'
    );
    $stmt->execute([
        ':user_id'        => $userId,
        ':restaurant_id'  => $restaurantId,
        ':customer_name'  => $name,
        ':customer_phone' => $phone,
        ':customer_email' => $email,
        ':booking_date'   => $date,
        ':booking_time'   => $time,
        ':party_size'     => $size,
        ':table_number'   => $table['table_number'],
        ':table_capacity' => $table['capacity'],
        ':note'           => $note,
    ]);

    json_response([
        'success'    => true,
        'booking_id' => (int)db()->lastInsertId(),
        'table_number' => (int)$table['table_number'],
        'message'    => 'Đặt bàn thành công'
    ], 201);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}

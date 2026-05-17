<?php
require_once __DIR__ . '/db.php';
require_method('POST');

try {
    $body      = read_json_body();
    $action    = (string)($body['action'] ?? '');
    $bookingId = (int)($body['booking_id'] ?? 0);
    $userId    = (int)($body['user_id'] ?? 0);

    if ($bookingId <= 0 || $userId <= 0) {
        fail('Thiếu booking_id hoặc user_id', 400);
    }
    if (!in_array($action, ['cancel', 'update'], true)) {
        fail('Action không hợp lệ', 400);
    }

    $own = db()->prepare('SELECT id, status FROM bookings WHERE id = :id AND user_id = :uid LIMIT 1');
    $own->execute([':id' => $bookingId, ':uid' => $userId]);
    $row = $own->fetch();
    if (!$row) {
        fail('Không tìm thấy booking', 404);
    }

    if ($action === 'cancel') {
        if ($row['status'] === 'cancelled') {
            json_response(['success' => true, 'booking_id' => $bookingId, 'message' => 'Đã huỷ trước đó']);
        }
        $upd = db()->prepare("UPDATE bookings SET status = 'cancelled' WHERE id = :id");
        $upd->execute([':id' => $bookingId]);
        json_response(['success' => true, 'booking_id' => $bookingId, 'message' => 'Đã huỷ booking']);
    }

    // action === 'update'
    $date = require_str($body, 'booking_date', 10, 10);
    $time = require_str($body, 'booking_time', 5, 8);
    $note = opt_str($body, 'note', 500);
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
        fail('Không thể cập nhật về ngày trong quá khứ', 400);
    }
    $size = (int)($body['party_size'] ?? 0);
    if ($size <= 0 || $size > 50) {
        fail('Số người không hợp lệ (1..50)', 400);
    }

    $upd = db()->prepare(
        'UPDATE bookings SET booking_date = :d, booking_time = :t,
                             party_size = :s, note = :n
         WHERE id = :id'
    );
    $upd->execute([
        ':d'  => $date,
        ':t'  => $time,
        ':s'  => $size,
        ':n'  => $note,
        ':id' => $bookingId,
    ]);
    json_response(['success' => true, 'booking_id' => $bookingId, 'message' => 'Đã cập nhật booking']);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}

<?php
require_once __DIR__ . '/db.php';
require_method('POST');
require_admin();

try {
    $body      = read_json_body();
    $bookingId = (int)($body['booking_id'] ?? 0);
    $action    = (string)($body['action'] ?? '');

    if ($bookingId <= 0) {
        fail('Thiếu booking_id', 400);
    }
    $map = [
        'approve' => 'approved',
        'reject'  => 'rejected',
        'cancel'  => 'cancelled',
        'pending' => 'pending',
    ];
    if (!isset($map[$action])) {
        fail('Action không hợp lệ', 400);
    }
    $newStatus = $map[$action];

    $check = db()->prepare('SELECT id FROM bookings WHERE id = :id LIMIT 1');
    $check->execute([':id' => $bookingId]);
    $booking = $check->fetch();
    if (!$booking) {
        fail('Không tìm thấy booking', 404);
    }

    $current = db()->prepare('SELECT status FROM bookings WHERE id = :id LIMIT 1');
    $current->execute([':id' => $bookingId]);
    $currentStatus = (string)($current->fetch()['status'] ?? '');

    if ($currentStatus === $newStatus) {
        json_response([
            'success'    => true,
            'booking_id' => $bookingId,
            'status'     => $newStatus,
            'message'    => 'Trạng thái đã ở mức này trước đó',
        ]);
    }

    if (in_array($currentStatus, ['rejected', 'cancelled'], true) && $newStatus === 'approved') {
        fail('Không thể duyệt lại đơn đã bị từ chối hoặc huỷ', 409);
    }

    if ($currentStatus === 'cancelled' && $newStatus === 'rejected') {
        fail('Đơn đã huỷ không thể chuyển sang từ chối', 409);
    }

    $upd = db()->prepare('UPDATE bookings SET status = :s WHERE id = :id');
    $upd->execute([':s' => $newStatus, ':id' => $bookingId]);

    json_response([
        'success'    => true,
        'booking_id' => $bookingId,
        'status'     => $newStatus,
        'message'    => 'Đã cập nhật trạng thái',
    ]);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}

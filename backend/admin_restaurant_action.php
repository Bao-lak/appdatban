<?php
require_once __DIR__ . '/db.php';
require_method('POST');
require_admin();

try {
    $body = read_json_body();
    $action = isset($body['action']) ? trim((string)$body['action']) : '';
    $restaurantId = (int)($body['restaurant_id'] ?? 0);

    if ($restaurantId <= 0) {
        fail('Thiếu restaurant_id', 400);
    }

    $check = db()->prepare('SELECT id FROM restaurants WHERE id = :id LIMIT 1');
    $check->execute([':id' => $restaurantId]);
    if (!$check->fetch()) {
        fail('Không tìm thấy nhà hàng', 404);
    }

    if ($action === 'delete') {
        $del = db()->prepare('DELETE FROM restaurants WHERE id = :id');
        $del->execute([':id' => $restaurantId]);
        json_response([
            'success' => true,
            'restaurant_id' => $restaurantId,
            'message' => 'Đã xoá nhà hàng',
        ]);
    }

    if ($action === 'status') {
        $status = isset($body['status']) ? trim((string)$body['status']) : '';
        if (!in_array($status, ['active', 'inactive'], true)) {
            fail('Trạng thái không hợp lệ', 400);
        }

        $upd = db()->prepare('UPDATE restaurants SET status = :status WHERE id = :id');
        $upd->execute([':status' => $status, ':id' => $restaurantId]);
        json_response([
            'success' => true,
            'restaurant_id' => $restaurantId,
            'status' => $status,
            'message' => 'Đã cập nhật trạng thái nhà hàng',
        ]);
    }

    if ($action === 'update') {
        $name        = require_str($body, 'name', 2, 150);
        $address     = require_str($body, 'address', 2, 255);
        $district    = require_str($body, 'district', 2, 50);
        $imageUrl    = require_str($body, 'image_url', 5, 500);
        $description = opt_str($body, 'description', 2000);
        $phone       = opt_str($body, 'phone', 30);
        $openTime    = opt_str($body, 'open_time', 10);
        $closeTime   = opt_str($body, 'close_time', 10);
        $tablesCount = isset($body['tables_count']) ? (int)$body['tables_count'] : 0;

        if ($tablesCount < 1 || $tablesCount > 30) {
            fail('Số lượng bàn phải từ 1 đến 30', 400);
        }
        if ($phone !== null && !valid_phone($phone)) {
            fail('Số điện thoại không hợp lệ', 400);
        }
        if (!filter_var($imageUrl, FILTER_VALIDATE_URL)) {
            fail('image_url không hợp lệ', 400);
        }

        $stmt = db()->prepare(
            'UPDATE restaurants
             SET name = :n,
                 address = :a,
                 district = :d,
                 image_url = :img,
                 tables_count = :tc,
                 description = :des,
                 phone = :p,
                 open_time = :o,
                 close_time = :c
             WHERE id = :id'
        );
        $stmt->execute([
            ':n' => $name,
            ':a' => $address,
            ':d' => $district,
            ':img' => $imageUrl,
            ':tc' => $tablesCount,
            ':des' => $description,
            ':p' => $phone,
            ':o' => $openTime,
            ':c' => $closeTime,
            ':id' => $restaurantId,
        ]);

        json_response([
            'success' => true,
            'restaurant_id' => $restaurantId,
            'message' => 'Đã cập nhật nhà hàng',
        ]);
    }

    fail('Action không hợp lệ', 400);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}


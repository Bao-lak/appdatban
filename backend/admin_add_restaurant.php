<?php
require_once __DIR__ . '/db.php';
require_method('POST');
require_admin();

try {
    $body        = read_json_body();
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
        'INSERT INTO restaurants
            (name, address, district, image_url, tables_count, description, phone, open_time, close_time, status)
         VALUES
            (:n, :a, :d, :img, :tc, :des, :p, :o, :c, :s)'
    );
    $stmt->execute([
        ':n'   => $name,
        ':a'   => $address,
        ':d'   => $district,
        ':img' => $imageUrl,
        ':tc'  => $tablesCount,
        ':des' => $description,
        ':p'   => $phone,
        ':o'   => $openTime,
        ':c'   => $closeTime,
        ':s'   => 'active',
    ]);

    json_response([
        'success'       => true,
        'restaurant_id' => (int)db()->lastInsertId(),
        'message'       => 'Đã thêm nhà hàng',
    ], 201);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}

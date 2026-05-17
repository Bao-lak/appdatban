<?php
require_once __DIR__ . '/db.php';
require_method('POST');
require_admin();

try {
    // Tạo thư mục uploads nếu chưa có
    $uploadsDir = __DIR__ . '/uploads';
    if (!is_dir($uploadsDir)) {
        mkdir($uploadsDir, 0755, true);
    }

    // Kiểm tra file uploaded
    if (!isset($_FILES['image']) || $_FILES['image']['error'] !== UPLOAD_ERR_OK) {
        fail('Chưa chọn ảnh hoặc lỗi upload', 400);
    }

    $file = $_FILES['image'];
    $maxSize = 5 * 1024 * 1024; // 5MB
    $allowedTypes = ['image/jpeg', 'image/png', 'image/webp'];

    // Validate file
    if ($file['size'] > $maxSize) {
        fail('Ảnh không được vượt quá 5MB', 400);
    }
    if (!in_array($file['type'], $allowedTypes, true)) {
        fail('Chỉ hỗ trợ JPEG, PNG, WebP', 400);
    }

    // Tạo tên file duy nhất
    $ext = pathinfo($file['name'], PATHINFO_EXTENSION);
    $filename = 'restaurant_' . time() . '_' . bin2hex(random_bytes(4)) . '.' . $ext;
    $filepath = $uploadsDir . '/' . $filename;

    // Upload file
    if (!move_uploaded_file($file['tmp_name'], $filepath)) {
        fail('Lỗi lưu ảnh', 500);
    }

    // Trả về URL ảnh
    $imageUrl = 'http://' . $_SERVER['HTTP_HOST'] . '/backend/uploads/' . $filename;

    json_response([
        'success'   => true,
        'image_url' => $imageUrl,
        'message'   => 'Ảnh upload thành công',
    ]);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}


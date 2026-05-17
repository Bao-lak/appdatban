<?php
require_once __DIR__ . '/db.php';
require_method('POST');

try {
    $body     = read_json_body();
    $fullName = require_str($body, 'full_name', 2, 150);
    $email    = strtolower(require_str($body, 'email', 5, 150));
    $phone    = opt_str($body, 'phone', 30);
    $password = (string)($body['password'] ?? '');

    if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        fail('Email không hợp lệ', 400);
    }
    $pwLen = strlen($password);
    if ($pwLen < 6 || $pwLen > 100) {
        fail('Mật khẩu phải từ 6 đến 100 ký tự', 400);
    }
    if ($phone !== null && !valid_phone($phone)) {
        fail('Số điện thoại không hợp lệ', 400);
    }

    $check = db()->prepare('SELECT id FROM users WHERE email = :email LIMIT 1');
    $check->execute([':email' => $email]);
    if ($check->fetch()) {
        fail('Email đã được sử dụng', 409);
    }

    $hash  = password_hash($password, PASSWORD_BCRYPT);
    $token = bin2hex(random_bytes(24));

    $stmt = db()->prepare(
        'INSERT INTO users (full_name, email, phone, password_hash, token, created_at)
         VALUES (:n, :e, :p, :h, :t, NOW())'
    );
    $stmt->execute([
        ':n' => $fullName, ':e' => $email, ':p' => $phone, ':h' => $hash, ':t' => $token,
    ]);

    json_response([
        'success'   => true,
        'user_id'   => (int)db()->lastInsertId(),
        'full_name' => $fullName,
        'email'     => $email,
        'phone'     => $phone,
        'role'      => 'user',
        'token'     => $token,
    ], 201);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}

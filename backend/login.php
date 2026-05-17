<?php
require_once __DIR__ . '/db.php';
require_method('POST');

try {
    $body     = read_json_body();
    $email    = strtolower(require_str($body, 'email', 5, 150));
    $password = (string)($body['password'] ?? '');
    if ($password === '' || strlen($password) > 100) {
        fail('Thiếu hoặc sai mật khẩu', 400);
    }
    if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        fail('Email hoặc mật khẩu không đúng', 401);
    }

    $stmt = db()->prepare(
        'SELECT id, full_name, email, phone, password_hash, role FROM users WHERE email = :email LIMIT 1'
    );
    $stmt->execute([':email' => $email]);
    $row = $stmt->fetch();

    if (!$row || !password_verify($password, $row['password_hash'])) {
        fail('Email hoặc mật khẩu không đúng', 401);
    }

    $token = bin2hex(random_bytes(24));
    $upd = db()->prepare('UPDATE users SET token = :t WHERE id = :id');
    $upd->execute([':t' => $token, ':id' => (int)$row['id']]);

    json_response([
        'success'   => true,
        'user_id'   => (int)$row['id'],
        'full_name' => $row['full_name'],
        'email'     => $row['email'],
        'phone'     => $row['phone'],
        'role'      => $row['role'] ?: 'user',
        'token'     => $token,
    ]);
} catch (Throwable $e) {
    fail('Lỗi máy chủ', 500, $e);
}

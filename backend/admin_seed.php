<?php
// Chạy 1 lần qua trình duyệt: http://localhost/backend/admin_seed.php
// Tự thêm cột role nếu thiếu và tạo tài khoản admin mặc định.
require_once __DIR__ . '/db.php';

try {
    $pdo = db();

    // Đảm bảo cột role tồn tại (idempotent)
    $col = $pdo->query("SHOW COLUMNS FROM users LIKE 'role'")->fetch();
    if (!$col) {
        $pdo->exec("ALTER TABLE users
                    ADD COLUMN role ENUM('user','admin') NOT NULL DEFAULT 'user'
                    AFTER password_hash");
    }

    $email    = 'admin@appdatban.com';
    $password = 'admin123';
    $fullName = 'Quản trị viên';

    $check = $pdo->prepare('SELECT id FROM users WHERE email = :e LIMIT 1');
    $check->execute([':e' => $email]);
    $row = $check->fetch();

    if ($row) {
        $upd = $pdo->prepare(
            "UPDATE users SET role='admin', password_hash=:h WHERE id=:id"
        );
        $upd->execute([
            ':h'  => password_hash($password, PASSWORD_BCRYPT),
            ':id' => (int)$row['id'],
        ]);
        $msg = 'Đã cập nhật tài khoản admin (id=' . (int)$row['id'] . ')';
    } else {
        $ins = $pdo->prepare(
            "INSERT INTO users (full_name, email, password_hash, role, created_at)
             VALUES (:n, :e, :h, 'admin', NOW())"
        );
        $ins->execute([
            ':n' => $fullName,
            ':e' => $email,
            ':h' => password_hash($password, PASSWORD_BCRYPT),
        ]);
        $msg = 'Đã tạo tài khoản admin (id=' . (int)$pdo->lastInsertId() . ')';
    }

    json_response([
        'success'  => true,
        'message'  => $msg,
        'email'    => $email,
        'password' => $password,
        'note'     => 'Đăng nhập bằng email/mật khẩu trên rồi đổi mật khẩu nếu cần.',
    ]);
} catch (Throwable $e) {
    fail('Lỗi seed admin', 500, $e);
}

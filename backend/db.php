<?php
// Cấu hình kết nối MySQL — đổi cho phù hợp môi trường
const DB_HOST = '127.0.0.1';
const DB_NAME = 'appdatban';
const DB_USER = 'root';
const DB_PASS = '';

function db(): PDO {
    static $pdo = null;
    if ($pdo === null) {
        $dsn = 'mysql:host=' . DB_HOST . ';dbname=' . DB_NAME . ';charset=utf8mb4';
        $pdo = new PDO($dsn, DB_USER, DB_PASS, [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES   => false,
        ]);
        ensure_restaurant_status_column($pdo);
        ensure_booking_columns($pdo);
    }
    return $pdo;
}

function ensure_restaurant_status_column(PDO $pdo): void {
    static $done = false;
    if ($done) return;
    $done = true;

    $col = $pdo->query("SHOW COLUMNS FROM restaurants LIKE 'status'")->fetch();
    if (!$col) {
        $pdo->exec("ALTER TABLE restaurants
                    ADD COLUMN status ENUM('active','inactive') NOT NULL DEFAULT 'active'
                    AFTER close_time");
    }
}

function ensure_booking_columns(PDO $pdo): void {
    static $done = false;
    if ($done) return;
    $done = true;

    $tableNumber = $pdo->query("SHOW COLUMNS FROM bookings LIKE 'table_number'")->fetch();
    if (!$tableNumber) {
        $pdo->exec("ALTER TABLE bookings
                    ADD COLUMN table_number INT NULL AFTER party_size");
    }

    $tableCapacity = $pdo->query("SHOW COLUMNS FROM bookings LIKE 'table_capacity'")->fetch();
    if (!$tableCapacity) {
        $pdo->exec("ALTER TABLE bookings
                    ADD COLUMN table_capacity INT NULL AFTER table_number");
    }
}

function json_response($data, int $status = 200): void {
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    header('X-Content-Type-Options: nosniff');
    echo json_encode($data, JSON_UNESCAPED_UNICODE);
    exit;
}

function fail(string $message, int $status = 400, ?Throwable $log = null): void {
    if ($log !== null) {
        error_log('[appdatban] ' . $log->getMessage());
    }
    json_response(['success' => false, 'message' => $message], $status);
}

function require_method(string $method): void {
    if ($_SERVER['REQUEST_METHOD'] !== $method) {
        fail('Phương thức không được hỗ trợ', 405);
    }
}

function read_json_body(): array {
    static $cached = null;
    if ($cached !== null) return $cached;
    $raw = file_get_contents('php://input');
    // If request body is empty, return empty array and let callers validate required fields.
    if ($raw === false || trim($raw) === '') {
        $cached = [];
        return $cached;
    }

    $body = json_decode($raw, true);
    // If json_decode failed due to invalid JSON, try parsing as form-encoded body as a fallback.
    if (!is_array($body)) {
        // If decoding failed with an explicit JSON error, attempt fallback parse
        if ($body === null && json_last_error() !== JSON_ERROR_NONE) {
            // Try parse_str when content looks like form data (e.g. "a=1&b=2")
            if (strpos($raw, '=') !== false) {
                parse_str($raw, $parsed);
                if (is_array($parsed) && count($parsed) > 0) {
                    // Trim all values
                    $clean = [];
                    foreach ($parsed as $k => $v) {
                        if (is_array($v)) {
                            $clean[$k] = $v;
                        } else {
                            $clean[$k] = trim((string)$v);
                        }
                    }
                    $cached = $clean;
                    return $cached;
                }
            }
            // Not form-encoded or couldn't parse -> invalid JSON
            fail('JSON không hợp lệ', 400);
        }

        // If decoded value is simply not an associative array, treat as empty body (callers will validate fields).
        if (!is_array($body)) {
            $cached = [];
            return $cached;
        }
    }

    $cached = $body;
    return $cached;
}

function require_str(array $body, string $key, int $min = 1, int $max = 255): string {
    $v = isset($body[$key]) ? trim((string)$body[$key]) : '';
    $len = function_exists('mb_strlen') ? mb_strlen($v) : strlen($v);
    if ($len < $min || $len > $max) {
        fail("Trường '$key' không hợp lệ (độ dài $min..$max)", 400);
    }
    return $v;
}

function opt_str(array $body, string $key, int $max = 255): ?string {
    if (!isset($body[$key])) return null;
    $v = trim((string)$body[$key]);
    if ($v === '') return null;
    $len = function_exists('mb_strlen') ? mb_strlen($v) : strlen($v);
    if ($len > $max) {
        fail("Trường '$key' quá dài (tối đa $max ký tự)", 400);
    }
    return $v;
}

function valid_phone(string $phone): bool {
    return (bool)preg_match('/^[0-9+\-\s().]{8,20}$/', $phone);
}

function read_token(): string {
    $headerCandidates = [];

    if (isset($_SERVER['HTTP_AUTHORIZATION'])) {
        $headerCandidates[] = (string)$_SERVER['HTTP_AUTHORIZATION'];
    }
    if (isset($_SERVER['REDIRECT_HTTP_AUTHORIZATION'])) {
        $headerCandidates[] = (string)$_SERVER['REDIRECT_HTTP_AUTHORIZATION'];
    }

    if (function_exists('getallheaders')) {
        $all = getallheaders();
        if (is_array($all)) {
            foreach ($all as $k => $v) {
                if (strtolower((string)$k) === 'authorization') {
                    $headerCandidates[] = (string)$v;
                }
            }
        }
    }

    if (function_exists('apache_request_headers')) {
        $all = apache_request_headers();
        if (is_array($all)) {
            foreach ($all as $k => $v) {
                if (strtolower((string)$k) === 'authorization') {
                    $headerCandidates[] = (string)$v;
                }
            }
        }
    }

    foreach ($headerCandidates as $header) {
        if (stripos($header, 'Bearer ') === 0) {
            $token = trim(substr($header, 7));
            if ($token !== '') {
                error_log('[appdatban] Token from Authorization header: ' . substr($token, 0, 15) . '...');
                return $token;
            }
        }
    }

    if (isset($_GET['token'])) {
        $token = trim((string)$_GET['token']);
        error_log('[appdatban] Token from query param: ' . substr($token, 0, 15) . '...');
        return $token;
    }

    $loggedHeaders = function_exists('getallheaders') ? getallheaders() : [];
    error_log('[appdatban] No Authorization header found. Headers: ' . print_r($loggedHeaders, true));
    return '';
}

function require_admin(): array {
    $token = read_token();
    if ($token === '') {
        // For GET requests we prefer token via Authorization header or ?token= query param.
        // Avoid parsing request body on GET to prevent "JSON không hợp lệ" when some servers send unexpected content.
        if (isset($_SERVER['REQUEST_METHOD']) && $_SERVER['REQUEST_METHOD'] === 'GET') {
            $token = isset($_GET['token']) ? trim((string)$_GET['token']) : '';
        } else {
            $body  = read_json_body();
            $token = isset($body['token']) ? trim((string)$body['token']) : '';
        }
    }
    error_log('[appdatban] require_admin: token=' . substr($token, 0, 15) . '... (len=' . strlen($token) . ')');

    if ($token === '' || strlen($token) > 64) {
        error_log('[appdatban] ❌ Token validation failed: empty=' . ($token === '' ? 'yes' : 'no') . ', len=' . strlen($token));
        fail('Thiếu hoặc sai token', 401);
    }
    $stmt = db()->prepare('SELECT id, role FROM users WHERE token = :t LIMIT 1');
    $stmt->execute([':t' => $token]);
    $row = $stmt->fetch();
    if (!$row) {
        error_log('[appdatban] ❌ Token not found in database');
        fail('Token không hợp lệ', 401);
    }
    if ($row['role'] !== 'admin') {
        error_log('[appdatban] ❌ User role is not admin: ' . $row['role']);
        fail('Không có quyền quản trị', 403);
    }
    error_log('[appdatban] ✅ Admin verified: userId=' . $row['id']);
    return ['id' => (int)$row['id']];
}

<?php
require_once __DIR__ . '/db.php';
require_method('GET');

try {
    $district = isset($_GET['district']) ? trim((string)$_GET['district']) : '';
    $keyword  = isset($_GET['q']) ? trim((string)$_GET['q']) : '';
    if (strlen($district) > 50)  fail('Tham số district quá dài', 400);
    if (strlen($keyword)  > 100) fail('Tham số q quá dài', 400);

    $sql    = 'SELECT id, name, address, district, image_url, rating, tables_count, description, phone, open_time, close_time
               FROM restaurants WHERE status = \'active\'';
    $params = [];
    if ($district !== '') {
        $sql .= ' AND district = :district';
        $params[':district'] = $district;
    }
    if ($keyword !== '') {
        $escaped = str_replace(['\\', '%', '_'], ['\\\\', '\\%', '\\_'], $keyword);
        $sql    .= ' AND name LIKE :kw';
        $params[':kw'] = '%' . $escaped . '%';
    }
    $sql .= ' ORDER BY rating DESC LIMIT 100';

    $stmt = db()->prepare($sql);
    $stmt->execute($params);

    $rows = $stmt->fetchAll();
    foreach ($rows as &$r) {
        $r['id']     = (int)$r['id'];
        $r['rating'] = (float)$r['rating'];
        $r['tables_count'] = (int)$r['tables_count'];
    }
    json_response($rows);
} catch (Throwable $e) {
    error_log('[appdatban] ' . $e->getMessage());
    json_response(['error' => 'Lỗi máy chủ'], 500);
}

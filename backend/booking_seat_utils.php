<?php

function generate_table_layout(int $tablesCount): array {
    $tablesCount = max(0, $tablesCount);
    $pattern = [2, 4, 6, 8];
    $tables = [];

    for ($i = 1; $i <= $tablesCount; $i++) {
        $capacity = $pattern[($i - 1) % count($pattern)];
        $tables[] = [
            'table_number' => $i,
            'label' => 'Bàn ' . $i,
            'capacity' => $capacity,
        ];
    }

    return $tables;
}

function time_to_minutes(string $time): int {
    $parts = explode(':', $time);
    $hour = isset($parts[0]) ? (int)$parts[0] : 0;
    $minute = isset($parts[1]) ? (int)$parts[1] : 0;
    return ($hour * 60) + $minute;
}

function booking_windows_overlap(string $existingTime, string $targetTime, int $durationMinutes = 120): bool {
    $existingStart = time_to_minutes(substr($existingTime, 0, 5));
    $targetStart = time_to_minutes(substr($targetTime, 0, 5));
    $existingEnd = $existingStart + $durationMinutes;
    $targetEnd = $targetStart + $durationMinutes;

    return $existingStart < $targetEnd && $targetStart < $existingEnd;
}

function get_restaurant_table_rows(PDO $pdo, int $restaurantId): array {
    $stmt = $pdo->prepare('SELECT id, tables_count FROM restaurants WHERE id = :id LIMIT 1');
    $stmt->execute([':id' => $restaurantId]);
    $restaurant = $stmt->fetch();
    if (!$restaurant) {
        fail('Không tìm thấy nhà hàng', 404);
    }

    return [
        'restaurant_id' => (int)$restaurant['id'],
        'tables_count' => (int)$restaurant['tables_count'],
        'tables' => generate_table_layout((int)$restaurant['tables_count']),
    ];
}

function get_table_availability(PDO $pdo, int $restaurantId, string $bookingDate, string $bookingTime, int $partySize): array {
    $restaurant = get_restaurant_table_rows($pdo, $restaurantId);
    $tables = $restaurant['tables'];

    $stmt = $pdo->prepare(
        "SELECT booking_time, table_number, table_capacity
         FROM bookings
         WHERE restaurant_id = :rid
           AND booking_date = :d
           AND status IN ('pending', 'approved')
           AND table_number IS NOT NULL"
    );
    $stmt->execute([
        ':rid' => $restaurantId,
        ':d' => $bookingDate,
    ]);
    $bookings = $stmt->fetchAll();

    $availableTables = [];
    $blocked = [];

    foreach ($tables as $table) {
        if ($table['capacity'] < $partySize) {
            $blocked[$table['table_number']] = 'capacity';
            continue;
        }

        $conflict = false;
        foreach ($bookings as $booking) {
            if ((int)$booking['table_number'] !== (int)$table['table_number']) {
                continue;
            }
            if (booking_windows_overlap((string)$booking['booking_time'], $bookingTime)) {
                $conflict = true;
                break;
            }
        }

        if ($conflict) {
            $blocked[$table['table_number']] = 'booked';
        } else {
            $availableTables[] = $table;
        }
    }

    $recommended = $availableTables[0] ?? null;

    return [
        'restaurant_id' => $restaurant['restaurant_id'],
        'tables_count' => $restaurant['tables_count'],
        'tables' => array_map(function (array $table) use ($bookingTime, $bookings, $partySize) {
            $available = $table['capacity'] >= $partySize;
            if ($available) {
                foreach ($bookings as $booking) {
                    if ((int)$booking['table_number'] !== (int)$table['table_number']) {
                        continue;
                    }
                    if (booking_windows_overlap((string)$booking['booking_time'], $bookingTime)) {
                        $available = false;
                        break;
                    }
                }
            }
            return [
                'table_number' => $table['table_number'],
                'label' => $table['label'],
                'capacity' => $table['capacity'],
                'available' => $available,
            ];
        }, $tables),
        'recommended_table_number' => $recommended['table_number'] ?? null,
        'recommended_capacity' => $recommended['capacity'] ?? null,
        'available_table_numbers' => array_values(array_map(
            fn(array $table) => $table['table_number'],
            $availableTables
        )),
    ];
}

function assign_table_for_booking(PDO $pdo, int $restaurantId, string $bookingDate, string $bookingTime, int $partySize): ?array {
    $availability = get_table_availability($pdo, $restaurantId, $bookingDate, $bookingTime, $partySize);
    foreach ($availability['tables'] as $table) {
        if ($table['available']) {
            return $table;
        }
    }
    return null;
}


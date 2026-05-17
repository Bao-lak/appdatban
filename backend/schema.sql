-- Tạo database & tables cho ứng dụng đặt bàn nhà hàng Đà Nẵng
CREATE DATABASE IF NOT EXISTS appdatban
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE appdatban;

CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(150) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    phone         VARCHAR(30)  NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('user','admin') NOT NULL DEFAULT 'user',
    token         VARCHAR(64)  NULL,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_token (token)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Migration nếu DB cũ đã tồn tại không có cột role:
--   ALTER TABLE users ADD COLUMN role ENUM('user','admin') NOT NULL DEFAULT 'user' AFTER password_hash;

CREATE TABLE IF NOT EXISTS restaurants (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(150) NOT NULL,
    address      VARCHAR(255) NOT NULL,
    district     VARCHAR(50)  NOT NULL,
    image_url    VARCHAR(500) NOT NULL,
    rating       DECIMAL(2,1) NOT NULL DEFAULT 0.0,
    tables_count INT NOT NULL DEFAULT 10,
    status       ENUM('active','inactive') NOT NULL DEFAULT 'active',
    description  TEXT NULL,
    phone        VARCHAR(30)  NULL,
    open_time    VARCHAR(10)  NULL,
    close_time   VARCHAR(10)  NULL,
    INDEX idx_district (district)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Migration nếu DB cũ đã tồn tại không có cột tables_count:
--   ALTER TABLE restaurants ADD COLUMN tables_count INT NOT NULL DEFAULT 10 AFTER rating;
-- Migration nếu DB cũ chưa có cột status:
--   ALTER TABLE restaurants ADD COLUMN status ENUM('active','inactive') NOT NULL DEFAULT 'active' AFTER tables_count;

CREATE TABLE IF NOT EXISTS bookings (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NULL,
    restaurant_id   INT NOT NULL,
    -- status: 'pending' | 'approved' | 'rejected' | 'cancelled'
    customer_name   VARCHAR(150) NOT NULL,
    customer_phone  VARCHAR(30)  NOT NULL,
    customer_email  VARCHAR(150) NULL,
    booking_date    DATE NOT NULL,
    booking_time    TIME NOT NULL,
    party_size      INT  NOT NULL,
    table_number    INT  NULL,
    table_capacity  INT  NULL,
    note            TEXT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'pending',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_restaurant (restaurant_id),
    INDEX idx_date (booking_date),
    CONSTRAINT fk_booking_restaurant
        FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_booking_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Dữ liệu mẫu
INSERT INTO restaurants (name, address, district, image_url, rating, description, phone, open_time, close_time) VALUES
('Madame Lan',      '4 Bạch Đằng',           'Hải Châu',     'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4', 4.6, 'Ẩm thực Việt truyền thống bên sông Hàn.', '0236 3616 226', '10:00', '22:00'),
('Bé Mặn',          '14 Phan Tứ',            'Sơn Trà',      'https://images.unsplash.com/photo-1555939594-58d7cb561ad1',     4.4, 'Hải sản tươi sống view biển Mỹ Khê.',     '0905 123 456', '10:00', '23:00'),
('Bếp Hên',         '47 Lê Hồng Phong',      'Hải Châu',     'https://images.unsplash.com/photo-1559339352-11d035aa65de',     4.5, 'Cơm niêu, món Việt gia đình.',            '0236 3812 345', '09:30', '22:00'),
('Nhà Hàng Memory', '7 Bạch Đằng',           'Hải Châu',     'https://images.unsplash.com/photo-1414235077428-338989a2e8c0',     4.3, 'View đẹp cầu Rồng, fine dining.',          '0236 3565 555', '11:00', '23:00'),
('Cô Sáu Mỳ Quảng', '215 Nguyễn Văn Linh',   'Thanh Khê',    'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38',     4.2, 'Mỳ Quảng đặc sản Đà Nẵng.',               '0905 222 333', '06:00', '21:00'),
('Mountain View',   '85 Hoàng Sa',           'Sơn Trà',      'https://images.unsplash.com/photo-1466978913421-dad2ebd01d17',     4.7, 'Nhà hàng view núi Sơn Trà.',               '0905 999 111', '11:00', '22:00');

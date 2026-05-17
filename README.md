# 🍽️ AppDatBan - Ứng Dụng Đặt Bàn Nhà Hàng Đà Nẵng

## 📱 Mô Tả Project

**AppDatBan** là một ứng dụng mobile (Android) giúp khách hàng đặt bàn tại các nhà hàng ở Đà Nẵng. App có 2 vai trò:

1. **User**: Duyệt nhà hàng, đặt bàn, quản lý lịch đặt
2. **Admin**: Quản lý nhà hàng, duyệt đơn đặt bàn, cập nhật trạng thái

---

## 🏗️ Kiến Trúc Project

### Stack Công Nghệ

**Frontend:**
- 🎨 **Kotlin** + **Jetpack Compose** (Modern Android UI)
- 🏗️ **MVVM** architecture
- 💉 **Hilt** (Dependency Injection)
- 🔗 **Retrofit 2** (REST API client)
- 💾 **Room Database** (Local cache)
- 🔑 **DataStore** (Secure preferences)

**Backend:**
- 🐘 **PHP 7.4+** (REST API)
- 🗄️ **MySQL** (Database)
- 🔐 **Token-based Auth** (Bearer tokens)

**Database:**
- 🗄️ **MySQL** 5.7+
- 📋 Schema: 3 tables (users, restaurants, bookings)

---

## 📂 Cấu Trúc Thư Mục

```
AppDatBan/
├── app/src/main/
│   ├── java/com/example/appdatban/
│   │   ├── data/
│   │   │   ├── local/           # Room database, DataStore
│   │   │   ├── model/           # Data classes (Restaurant, Booking, etc.)
│   │   │   ├── remote/          # Retrofit API interface
│   │   │   └── repository/      # Data layer (combines local + remote)
│   │   ├── di/                  # Dagger Hilt modules (AppModule)
│   │   ├── domain/              # Use cases, Resource classes
│   │   ├── presentation/        # UI screens, ViewModels
│   │   │   ├── admin/           # Admin screens (new: AdminRestaurantsScreen)
│   │   │   ├── auth/            # Login, Register
│   │   │   ├── booking/         # Booking flow
│   │   │   ├── detail/          # Restaurant details
│   │   │   ├── history/         # User's bookings
│   │   │   ├── home/            # Restaurant list
│   │   │   └── navigation/      # AppNavigation (routing)
│   │   └── ui/theme/            # Material 3 theme
│   └── res/                     # Resources (colors, strings, etc.)
├── backend/                     # PHP REST API
│   ├── admin_*.php              # Admin endpoints (new: admin_restaurants.php, admin_restaurant_action.php)
│   ├── *.php                    # User endpoints (restaurants.php, bookings.php, etc.)
│   ├── db.php                   # Database connection + helpers
│   └── schema.sql               # Database schema
├── build.gradle.kts             # Project-level build config
├── app/build.gradle.kts         # App-level build config
└── gradle/
    └── libs.versions.toml       # Dependency versions
```

---

## 🎯 Luồng Hoạt Động Chính

### User (Customer)
```
┌────────────┐
│   Login    │
└─────┬──────┘
      │
      ▼
┌────────────────────┐
│  Home (Danh sách)  │
│   Nhà hàng         │
└──┬────────┬────────┘
   │        │
   ▼        ▼
┌──────┐  ┌─────────┐
│Detail│  │ History │
└───┬──┘  └────┬────┘
    │         │
    ▼         │
┌─────────┐   │
│ Booking │───┘
└─────────┘
```

### Admin (Manager)
```
┌────────────┐
│   Login    │ (role: admin)
└─────┬──────┘
      │
      ▼
┌──────────────────────┐
│  Admin Home          │
│  (Dashboard)         │
└──┬────────┬──────────┘
   │        │
   ▼        ▼
┌─────────┐ ┌──────────────────┐
│Add Rest │ │Manage Rest (NEW) │
└─────────┘ └──┬────────────┬──┘
               │            │
               ▼            ▼
            ┌────────┐  ┌──────────┐
            │  Edit  │  │ Delete   │
            └────────┘  │ + Status │
                        └──────────┘

   │                │
   └────────┬───────┘
            │
            ▼
    ┌───────────────┐
    │ Manage Orders │
    │ (Bookings)    │
    └───────────────┘
```

---

## 🔄 API Endpoints

### Public (User)
```http
GET    /restaurants.php?district=...&q=...
GET    /restaurant_detail.php?id=...
POST   /bookings.php
GET    /my_bookings.php?user_id=...
POST   /booking_action.php
POST   /login.php
POST   /register.php
```

### Admin (Token Required - Bearer)
```http
GET    /admin_restaurants.php?status=...        [NEW]
POST   /admin_restaurant_action.php              [NEW]
  ├─ action: update (cập nhật)
  ├─ action: delete (xoá)
  └─ action: status (đổi active/inactive)

POST   /admin_add_restaurant.php
GET    /admin_bookings.php?status=...
POST   /admin_booking_action.php
```

---

## 💾 Database Schema

### users
```sql
id              INT PRIMARY KEY AUTO_INCREMENT
full_name       VARCHAR(150) NOT NULL
email           VARCHAR(150) UNIQUE
phone           VARCHAR(30)
password_hash   VARCHAR(255) NOT NULL
role            ENUM('user','admin') DEFAULT 'user'
token           VARCHAR(64)
created_at      DATETIME DEFAULT NOW()
```

### restaurants
```sql
id              INT PRIMARY KEY AUTO_INCREMENT
name            VARCHAR(150) NOT NULL
address         VARCHAR(255) NOT NULL
district        VARCHAR(50) NOT NULL
image_url       VARCHAR(500) NOT NULL
rating          DECIMAL(2,1) DEFAULT 0.0
tables_count    INT DEFAULT 10
status          ENUM('active','inactive') DEFAULT 'active' [NEW]
description     TEXT
phone           VARCHAR(30)
open_time       VARCHAR(10)
close_time      VARCHAR(10)
```

### bookings
```sql
id              INT PRIMARY KEY AUTO_INCREMENT
user_id         INT (nullable)
restaurant_id   INT NOT NULL
customer_name   VARCHAR(150) NOT NULL
customer_phone  VARCHAR(30) NOT NULL
customer_email  VARCHAR(150)
booking_date    DATE NOT NULL
booking_time    TIME NOT NULL
party_size      INT NOT NULL
status          VARCHAR(30) DEFAULT 'pending'
note            TEXT
created_at      DATETIME DEFAULT NOW()
```

---

## 🚀 Setup & Installation

### Prerequisites
- Android Studio (2023.1.1+)
- PHP 7.4+ with MySQL
- MySQL 5.7+
- Kotlin 1.9+

### Backend Setup

1. **Cơ sở dữ liệu:**
```bash
mysql -u root < backend/schema.sql
```

2. **Cấu hình PHP** (backend/db.php):
```php
const DB_HOST = '127.0.0.1';
const DB_NAME = 'appdatban';
const DB_USER = 'root';
const DB_PASS = '';
```

3. **Chạy Apache:**
```bash
# Windows
# Hoặc dùng XAMPP/WAMP control panel
```

4. **Kiểm tra:**
```bash
curl http://localhost/backend/restaurants.php
# Nên trả về JSON array rỗng (hoặc danh sách nhà hàng)
```

### Frontend Setup (Android)

1. **Clone project:**
```bash
git clone https://github.com/your-repo/appdatban.git
cd appdatban
```

2. **Cấu hình IP** (nếu không phải emulator):
   - File: `app/src/main/java/com/example/appdatban/di/AppModule.kt`
   - Đổi IP trong hàm `runtimeBaseUrl()` thành IP của PC
   - Xem `IP_CONFIGURATION_GUIDE.md` để biết chi tiết

3. **Build & Run:**
```bash
./gradlew build
# Hoặc click "Run" trong Android Studio
```

---

## 👤 Demo Accounts

### Admin
- **Email:** `admin@appdatban.com`
- **Password:** `admin123`

### User (tự tạo hoặc dùng)
- **Email:** `user@example.com`
- **Password:** `password123`

**Tạo bằng:**
```bash
curl -X POST http://localhost/backend/register.php \
  -H "Content-Type: application/json" \
  -d '{
    "full_name": "John Doe",
    "email": "john@example.com",
    "password": "secure123"
  }'
```

---

## 🆕 Tính Năng Mới: Quản Lý Nhà Hàng (v1.1)

### ✨ Gì Được Thêm

1. **Admin RestaurantsScreen** - Danh sách nhà hàng với CRUD
2. **Status Column** - Nhà hàng có thể active/inactive
3. **Filter** - Lọc theo trạng thái (Tất cả/Hoạt động/Nghỉ)
4. **Edit Dialog** - Cập nhật thông tin nhà hàng
5. **Delete** - Xoá nhà hàng (cascading delete bookings)
6. **Status Toggle** - Bật/tắt hoạt động ngay trên list

### 🔗 File Liên Quan
- Xem `RESTAURANT_MANAGEMENT_FEATURE.md`
- Xem `CHANGES_SUMMARY.md`

---

## 📖 Documentation

- 📋 **RESTAURANT_MANAGEMENT_FEATURE.md** - Chi tiết chức năng quản lý nhà hàng
- 🌐 **IP_CONFIGURATION_GUIDE.md** - Hướng dẫn cấu hình base URL
- 📝 **CHANGES_SUMMARY.md** - Danh sách tất cả file thay đổi

---

## 🧪 Testing

### Unit Tests
```bash
./gradlew test
```

### Integration Tests
```bash
./gradlew connectedAndroidTest
```

### Manual Testing
1. Chạy emulator hoặc device
2. Đăng nhập bằng admin account
3. Test từng feature (list, edit, delete, status toggle)
4. Đăng xuất và test user flow

---

## 🐛 Known Issues & Limitations

| Issue | Status | Fix |
|-------|--------|-----|
| JSON parsing error saat admin fetch bookings | ✅ FIXED | Ensure proper response wrapper |
| Base URL hardcoded untuk emulator | ✅ FIXED | Dynamic URL based on device type |
| Nhà hàng không dapat bị tạm dừng | ✅ FIXED | Added status column & toggle |

---

## 🔐 Security

✅ **Implemented:**
- Token-based authentication
- Password hashing (bcrypt)
- SQL injection prevention (prepared statements)
- Input validation & sanitization
- CORS headers

⚠️ **Production Recommendations:**
- Use HTTPS instead of HTTP
- Implement rate limiting
- Add request logging & monitoring
- Use environment variables for secrets
- Regular security audits

---

## 📞 Support

Untuk masalah kết nối, baca:
1. `IP_CONFIGURATION_GUIDE.md` - Cấu hình IP
2. Logs di Android Studio (Logcat)
3. Backend logs di Apache/PHP error log

---

## 📄 License

Proprietary - Datban Project

---

## 👥 Contributors

- **Backend:** PHP Team
- **Frontend:** Android Team
- **Database:** DBA Team

---

## 🎉 Status

✅ **Version 1.1 - RELEASE READY**

**Latest Changes:**
- [+] Restaurant management (CRUD)
- [+] Status column (active/inactive)
- [+] Admin filter by status
- [+] Dynamic base URL configuration
- [*] Fixed JSON parsing on bookings list

---

**Last Updated:** May 9, 2026
**Maintained by:** AppDatBan Dev Team


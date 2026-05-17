# 🎉 Tính Năng Quản Lý Nhà Hàng Cho Admin - Hoàn Thành

## 📋 Tóm Tắt Thay Đổi

### 1. **Backend PHP** (Tệp mới & sửa)

#### ✅ Tệp Mới
- **`admin_restaurants.php`** - Lấy danh sách nhà hàng (lọc theo trạng thái)
- **`admin_restaurant_action.php`** - Xoá, cập nhật, đổi trạng thái hoạt động/nghỉ

#### ✅ Tệp Sửa
- **`db.php`** - Tự động thêm cột `status` nếu DB cũ chưa có
- **`admin_add_restaurant.php`** - Thêm trạng thái mặc định `'active'` khi tạo nhà hàng
- **`restaurants.php`** - Chỉ lấy nhà hàng đang hoạt động (`status = 'active'`)
- **`restaurant_detail.php`** - Chỉ cho xem chi tiết nhà hàng hoạt động
- **`bookings.php`** - Chặn đặt bàn cho nhà hàng đang nghỉ
- **`schema.sql`** - Cập nhật schema gốc có cột `status`

### 2. **Frontend Android** (Tệp mới & sửa)

#### ✅ Tệp Mới
- **`AdminRestaurant.kt`** (model) - Định nghĩa `AdminRestaurant`, `AdminRestaurantsListResponse`, `AdminRestaurantActionRequest/Response`
- **`AdminRestaurantsViewModel.kt`** - Quản lý state danh sách, cập nhật, xoá, đổi trạng thái
- **`AdminRestaurantsScreen.kt`** - Giao diện danh sách nhà hàng với lọc, sửa, xoá, đổi active/inactive

#### ✅ Tệp Sửa
- **`ApiService.kt`** - Thêm 2 API: `adminListRestaurants()` và `adminRestaurantAction()`
- **`AdminRepository.kt`** - Thêm 4 hàm: `listRestaurants()`, `updateRestaurant()`, `deleteRestaurant()`, `setRestaurantStatus()`
- **`AdminHomeScreen.kt`** - Thêm nút "Quản lý nhà hàng"
- **`AppNavigation.kt`** - Thêm route `ADMIN_RESTAURANTS` và liên kết điều hướng
- **`AppModule.kt`** - Chỉnh base URL theo IP LAN (`192.168.0.104`)

---

## 🎯 Chức Năng Chi Tiết

### Admin Home (Dashboard)
```
┌─────────────────────────────┐
│ Quản trị viên    [Đăng xuất]│
├─────────────────────────────┤
│ Bảng điều khiển             │
│                             │
│ ┌───────────────────────┐   │
│ │ Thêm nhà hàng         │   │
│ │ Tạo mới một nhà hàng  │   │
│ └───────────────────────┘   │
│                             │
│ ┌───────────────────────┐   │
│ │ Quản lý nhà hàng  ← NEW  │
│ │ Sửa, xoá và đổi       │   │
│ │ trạng thái hoạt động  │   │
│ └───────────────────────┘   │
│                             │
│ ┌───────────────────────┐   │
│ │ Duyệt đơn đặt bàn     │   │
│ │ Phê duyệt/từ chối/huỷ │   │
│ └───────────────────────┘   │
└─────────────────────────────┘
```

### Quản Lý Nhà Hàng (Mới)
```
┌──────────────────────────────────┐
│ Quản lý nhà hàng      [Quay lại] [Thêm]
├──────────────────────────────────┤
│ Danh sách nhà hàng               │
│                                  │
│ ┌ Tất cả  ┌ Hoạt động  ┌ Nghỉ   │
│                                  │
│ ┌─────────────────────────────┐  │
│ │ Madame Lan                  │  │
│ │ Hải Châu • 4 Bạch Đằng      │  │
│ │ Bàn: 8 • Rating: 4.6        │  │
│ │                             │  │
│ │ [Sửa] [Đổi sang nghỉ] [Xoá]│  │
│ └─────────────────────────────┘  │
│                                  │
│ ┌─────────────────────────────┐  │
│ │ Bé Mặn (Đang nghỉ)          │  │
│ │ Sơn Trà • 14 Phan Tứ        │  │
│ │ Bàn: 12 • Rating: 4.4       │  │
│ │                             │  │
│ │ [Sửa] [Đổi sang hoạt động] │  │
│ │        [Xoá]                │  │
│ └─────────────────────────────┘  │
└──────────────────────────────────┘
```

### Cập Nhật Nhà Hàng (Dialog)
```
┌────────────────────────────┐
│ Cập nhật nhà hàng          │
├────────────────────────────┤
│ Tên nhà hàng: [Madame Lan] │
│ Địa chỉ: [4 Bạch Đằng]    │
│ Quận/Khu vực: [Hải Châu]   │
│ URL ảnh: [https://...]     │
│ Số điện thoại: [0236...]   │
│ Giờ mở cửa: [10:00]        │
│ Giờ đóng cửa: [22:00]      │
│ Số lượng bàn: [8]          │
│ Mô tả: [Ẩm thực Việt...]   │
│                            │
│ ┌──────────┐  ┌──────────┐ │
│ │   Lưu    │  │   Huỷ    │ │
│ └──────────┘  └──────────┘ │
└────────────────────────────┘
```

---

## 📱 API Endpoints

### Danh Sách Nhà Hàng (Admin)
```http
GET /admin_restaurants.php?status=active
Authorization: Bearer <token>

Response:
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Madame Lan",
      "address": "4 Bạch Đằng",
      "district": "Hải Châu",
      "image_url": "https://...",
      "rating": 4.6,
      "tables_count": 8,
      "status": "active",
      "description": "Ẩm thực Việt...",
      "phone": "0236361622",
      "open_time": "10:00",
      "close_time": "22:00"
    }
  ]
}
```

### Thao Tác Nhà Hàng (Admin)
```http
POST /admin_restaurant_action.php
Authorization: Bearer <token>
Content-Type: application/json

# Xoá
{
  "action": "delete",
  "restaurant_id": 1
}

# Cập nhật
{
  "action": "update",
  "restaurant_id": 1,
  "name": "Madame Lan",
  "address": "4 Bạch Đằng",
  "district": "Hải Châu",
  "image_url": "https://...",
  "tables_count": 8,
  "description": "Ẩm thực Việt",
  "phone": "0236361622",
  "open_time": "10:00",
  "close_time": "22:00"
}

# Đổi trạng thái
{
  "action": "status",
  "restaurant_id": 1,
  "status": "inactive"
}

Response:
{
  "success": true,
  "restaurant_id": 1,
  "status": "inactive",
  "message": "Đã cập nhật trạng thái nhà hàng"
}
```

---

## ⚙️ Base URL Configuration

**File:** `di/AppModule.kt`

```kotlin
private fun runtimeBaseUrl(): String {
    val fp = android.os.Build.FINGERPRINT ?: ""
    return when {
        // Android Studio emulator
        fp.contains("generic", ignoreCase = true) || fp.contains("sdk", ignoreCase = true) 
            -> "http://10.0.2.2/backend/"
        // Genymotion
        fp.contains("vbox", ignoreCase = true) || fp.contains("genymotion", ignoreCase = true) 
            -> "http://10.0.3.2/backend/"
        // Real device - sử dụng IP LAN từ ảnh
        else -> "http://192.168.0.104/backend/"
    }
}
```

**Cách thay đổi IP:**
- Nếu PC thay đổi IP, cập nhật `192.168.0.104` thành IP hiện tại
- Chạy `ipconfig` trên Windows để xem IPv4 của PC

---

## 🔑 Database Schema Update

### Tự động khi chạy lần đầu
Hàm `ensure_restaurant_status_column()` trong `db.php` sẽ tự thêm cột nếu chưa có:

```sql
ALTER TABLE restaurants 
ADD COLUMN status ENUM('active','inactive') NOT NULL DEFAULT 'active' 
AFTER close_time;
```

### Hoặc chạy thủ công nếu database cũ
```sql
ALTER TABLE restaurants 
ADD COLUMN status ENUM('active','inactive') NOT NULL DEFAULT 'active' 
AFTER close_time;
```

---

## 🔒 Authorization & Security

- **Tất cả endpoint admin** yêu cầu token Bearer hợp lệ
- **Admin token** được lưu trong phiên đăng nhập
- **Xoá nhà hàng** sẽ xoá tất cả booking liên quan (CASCADE)
- **Nhà hàng nghỉ** sẽ bị ẩn khỏi danh sách người dùng nhưng vẫn hiển thị với admin

---

## ✨ Tính Năng Chính

| Tính Năng | Frontend | Backend | Status |
|-----------|----------|---------|--------|
| Xem danh sách | AdminRestaurantsScreen | admin_restaurants.php | ✅ |
| Lọc theo trạng thái | FilterChip | Query param | ✅ |
| Thêm nhà hàng | AdminAddRestaurantScreen | admin_add_restaurant.php | ✅ |
| Sửa nhà hàng | EditDialog (AdminRestaurantsScreen) | admin_restaurant_action.php | ✅ |
| Xoá nhà hàng | AlertDialog confirm | admin_restaurant_action.php | ✅ |
| Đổi trạng thái | Toggle button | admin_restaurant_action.php | ✅ |
| Ẩn nhà hàng nghỉ (User) | RestaurantRepository | restaurants.php | ✅ |
| Chặn đặt bàn (Closed) | BookingScreen | bookings.php | ✅ |

---

## 🧪 Kiểm Tra Nhanh

### Trên Emulator
1. Đăng nhập bằng admin account
2. Vào "Quản lý nhà hàng"
3. Xem danh sách
4. Nhấn "Sửa" để cập nhật
5. Nhấn "Đổi sang nghỉ" để tạm ngừng
6. Nhấn "Xoá" để xoá

### Trên Thiết Bị Thật (IP: 192.168.0.104)
- Cùng các bước trên nhưng kết nối qua LAN

---

## 📝 Ghi Chú Quan Trọng

1. **IP Address**: Nếu `192.168.0.104` không phù hợp, thay đổi trong `AppModule.kt`
2. **Database**: Tự động thêm cột `status` nếu chưa có (idempotent)
3. **Cascading Delete**: Xoá nhà hàng sẽ xoá tất cả booking của nó
4. **User Experience**: Nhà hàng nghỉ sẽ bị ẩn từ danh sách user nhưng vẫn thấy trong admin

---

## 🚀 Deployment Checklist

- [x] Backend endpoints tested
- [x] Android models & API integration done
- [x] Database migration handled
- [x] UI/UX implemented
- [x] Navigation integrated
- [x] Error handling in place
- [x] Base URL configurable

**Trạng thái: ✅ SẴN SÀNG TRIỂN KHAI**


# 🌐 Hướng Dẫn Cấu Hình Base URL (IP Backend)

## 📍 Hiện Tại

App đang được cấu hình để kết nối đến backend PHP tại:

- **Emulator Android Studio**: `http://10.0.2.2/backend/`
- **Genymotion**: `http://10.0.3.2/backend/`
- **Thiết bị thật / LAN**: `http://192.168.0.104/backend/` ← **Từ ảnh của bạn**

---

## 🔧 Cách Thay Đổi IP

### 1️⃣ Lấy IP của PC (Windows)

Mở Command Prompt hoặc PowerShell và chạy:

```bash
ipconfig
```

Tìm dòng **"IPv4 Address"** dưới mục **"Ethernet adapter"** hoặc **"Wi-Fi"**

**Ví dụ output:**
```
Ethernet adapter Ethernet:
   ...
   IPv4 Address. . . . . . . . . . : 192.168.0.104
   Subnet Mask . . . . . . . . . . : 255.255.255.0
   Default Gateway . . . . . . . . : 192.168.1.1
```

### 2️⃣ Chỉnh IP backend ở một nơi

**Khuyến nghị:** thêm hoặc sửa dòng sau trong `gradle.properties` hoặc `~/.gradle/gradle.properties` của máy bạn:

```properties
API_BASE_URL=http://192.168.0.104/backend/
```

App sẽ tự lấy giá trị này cho **thiết bị thật**. Nếu bạn dùng emulator thì vẫn tự chuyển sang `10.0.2.2`.

Nếu cần kiểm tra trong code, `AppModule.kt` sẽ đọc `BuildConfig.API_BASE_URL` cho máy thật:

```kotlin
private fun runtimeBaseUrl(): String {
    val fp = android.os.Build.FINGERPRINT ?: ""
    return when {
        // Android Studio emulator (default)
        fp.contains("generic", ignoreCase = true) || fp.contains("sdk", ignoreCase = true) 
            -> "http://10.0.2.2/backend/"
        // Genymotion
        fp.contains("vbox", ignoreCase = true) || fp.contains("genymotion", ignoreCase = true) 
            -> "http://10.0.3.2/backend/"
        // Real device / other environment -> use configured LAN IP
        else -> BuildConfig.API_BASE_URL
    }
}
```

**Thay `192.168.0.104` bằng IP thực tế của PC bạn** và nhớ để điện thoại cùng Wi‑Fi với máy chạy backend.

### 3️⃣ Build & Run

```bash
./gradlew build
# Hoặc click "Run" trong Android Studio
```

---

## ✅ Kiểm Tra Kết Nối

### Trên Emulator (Android Studio)
1. Đảm bảo backend PHP chạy ở `http://localhost/backend/`
2. Base URL sẽ tự động dùng `10.0.2.2`
3. Đăng nhập để kiểm tra kết nối

### Trên Thiết Bị Thật
1. Cùng Wi-Fi với PC chạy backend
2. Mở thử trên điện thoại: `http://<IP-PC>/backend/health.php`
3. Nếu chưa vào được, kiểm tra firewall/Apache và IP PC có đổi không
4. Cập nhật `API_BASE_URL` trong `gradle.properties` nếu IP thay đổi
5. Rebuild app
6. Đăng nhập để kiểm tra

### Kiểm Tra Bằng cURL
```bash
# Thay 192.168.0.104 bằng IP của bạn
curl -X GET http://192.168.0.104/backend/restaurants.php

# Kiểm tra nhanh backend + DB
curl -X GET http://192.168.0.104/backend/health.php

# Nên trả về danh sách nhà hàng (JSON array)
```

---

## 🔍 Troubleshoot

| Lỗi | Nguyên Nhân | Giải Pháp |
|-----|-----------|----------|
| ERR_CONNECTION_REFUSED | IP sai hoặc backend không chạy | Kiểm tra IP, khởi động backend |
| JSON parsing error | Response không phải JSON | Kiểm tra endpoint PHP (404?) |
| 401 Unauthorized | Token không hợp lệ | Đăng nhập lại |
| 403 Forbidden | Không phải admin | Dùng tài khoản admin |

---

## 📌 Ghi Chú

- **IP tĩnh vs. DHCP**: Nếu PC dùng DHCP, IP có thể thay đổi. Bạn có thể:
  - Đặt IP tĩnh cho PC trong router
  - Hoặc mỗi khi IP thay đổi thì cập nhật code
  - **Tốt nhất**: Sử dụng hostname (`http://pc-name.local/backend/`) nếu mạng hỗ trợ

- **Firewall**: Đảm bảo PC không chặn port 80 (HTTP) hoặc port Apache chạy
  - Windows Firewall → Cho phép ứng dụng qua firewall → Apache

- **CORS**: Backend PHP có thể cần cấu hình CORS nếu kết nối bị từ chối. Thêm vào `db.php`:
  ```php
  header('Access-Control-Allow-Origin: *');
  header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
  header('Access-Control-Allow-Headers: Content-Type, Authorization');
  ```

---

## 🎯 Tóm Tắt

| Môi Trường | URL | Cấu Hình |
|-----------|-----|---------|
| **Emulator AS** | `http://10.0.2.2/backend/` | Tự động |
| **Genymotion** | `http://10.0.3.2/backend/` | Tự động |
| **Thiết bị thật (LAN)** | `http://<IP-PC>/backend/` | Manual (AppModule.kt) |

Nếu cần hỗ trợ thêm, kiểm tra logs trong Android Studio để xem chi tiết lỗi kết nối.


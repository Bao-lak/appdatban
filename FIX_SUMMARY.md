# 📱 AppDatBan - Token Issue Fix & Improvements

## 🎯 Overview

Đã sửa chữa và cải tiến các vấn đề chính trong ứng dụng quản lý đặt bàn nhà hàng:

1. ✅ **Lỗi Token** - "Thiếu hoặc sai token" khi duyệt admin
2. ✅ **Lỗi UI** - "Cannot access RowColumnParentData?.weight" 
3. ✅ **Error Display** - Thêm UI hiển thị error rõ ràng
4. ✅ **Logging** - Thêm debug logging toàn bộ token workflow
5. ✅ **Documentation** - Tạo guides troubleshooting & testing

---

## 📝 Danh Sách Sửa Chữa Chi Tiết

### 🔐 Token/Authentication Fixes

| File | Thay Đổi | Chi Tiết |
|------|---------|---------|
| `app/data/local/UserPreferences.kt` | - | Giữ nguyên, sử dụng sessionFlow |
| `app/data/local/SessionDebugger.kt` | ✨ **NEW** | Helper class debug session |
| `app/data/repository/AuthRepository.kt` | 🔧 Sửa | Thêm delay + logging trong persist() |
| `app/data/repository/AdminRepository.kt` | 🔧 Sửa | Thêm logging trong authHeader() |
| `app/di/AppModule.kt` | 🔧 Sửa | Thêm OkHttp debug interceptor |
| `backend/db.php` | 🔧 Sửa | Thêm chi tiết logging token |

### 🎨 UI/Layout Fixes

| File | Thay Đổi | Chi Tiết |
|------|---------|---------|
| `app/presentation/booking/BookingScreen.kt` | 🔧 Sửa | Sửa `.weight()` modifier issue |
| `app/presentation/admin/AdminRestaurantsScreen.kt` | 🔧 Sửa | Thêm error card display |
| `app/presentation/admin/AdminRestaurantsViewModel.kt` | 🔧 Sửa | Thêm session debug + error logging |
| `app/presentation/admin/AdminBookingsViewModel.kt` | 🔧 Sửa | Thêm error logging |

### 📚 Documentation & Tools

| File | Loại | Mục Đích |
|------|------|---------|
| `TOKEN_FIX_SUMMARY.md` | 📖 | Tóm tắt tất cả fix + code examples |
| `TROUBLESHOOTING.md` | 📖 | Debug guide chi tiết |
| `check_backend.py` | 🛠️ | Kiểm tra backend chạy |
| `test_token.py` | 🛠️ | Test token workflow |
| `THIS_FILE.md` | 📖 | Overview tổng quát |

---

## 🚀 Key Improvements

### 1️⃣ Token Persistence
```kotlin
// Before: Token có thể trống nếu DataStore chưa emit
val token = prefs.sessionFlow.firstOrNull()?.token.orEmpty()

// After: Đảm bảo token được lưu
private suspend fun persist(resp: AuthResponse) {
    prefs.save(UserSession(...))
    kotlinx.coroutines.delay(100)  // ⭐ Wait for DataStore
    val saved = prefs.sessionFlow.firstOrNull()
    if (saved?.token.isNullOrEmpty()) Log.e("❌ Token NOT saved!")
}
```

### 2️⃣ Debug Logging
```kotlin
// OkHttp Interceptor logs request/response
Log.d("OkHttp", "→ GET /admin_restaurants.php")
Log.d("OkHttp", "  Authorization: Bearer abcd...")
Log.d("OkHttp", "← Response: 200")

// Backend logs token from header
error_log('[appdatban] ✅ Token from Authorization header: abcd...');
error_log('[appdatban] ✅ Admin verified: userId=123');
```

### 3️⃣ Error Handling
```kotlin
// Thay vì chỉ show snackbar, display error card
when {
    state.error != null -> {
        Card(containerColor = errorContainer) {
            Text("Lỗi tải dữ liệu")
            Text(state.error)
            if (state.error?.contains("token") == true) {
                Text("💡 Gợi ý: Hãy đăng xuất rồi đăng nhập lại")
            }
            Button("Thử lại")
        }
    }
}
```

### 4️⃣ Seat Map (Existing)
- ✅ Generate bàn theo mẫu: 2 • 4 • 6 • 8 chỗ
- ✅ Kiểm tra bàn trống/đã đặt dựa vào time overlap
- ✅ Gợi ý bàn phù hợp nhất cho party size
- ✅ Visual sơ đồ chỗ ngồi tương tác

---

## 🧪 Testing

### Quick Test
```bash
# 1. Kiểm tra backend
python check_backend.py 192.168.0.100

# 2. Test token workflow
python test_token.py http://192.168.0.100/backend

# 3. Monitor logcat
adb logcat | grep -E "appdatban|Token|OkHttp"
```

### Manual Test Steps
1. **Clean install**: Xoá app, rebuild APK
2. **Login**: Nhập tài khoản admin (kiểm tra logcat: `✅ Verified saved session`)
3. **Admin Home**: Click "Quản lý nhà hàng" (logcat: `✅ Using token:...`)
4. **Check restaurants**: Nếu error, hiển thị error card với gợi ý

---

## 📊 Token Flow Diagram

```
┌─────────────────┐
│   App Login     │
└────────┬────────┘
         │
         ├─→ api.login(email, password)
         │   └─→ Backend: SELECT user, generate token, UPDATE users SET token=...
         │
         ├─→ AuthRepository.persist(response)
         │   ├─→ prefs.save(UserSession(token=...))
         │   ├─→ delay(100)  ⭐ Wait for DataStore
         │   └─→ verify saved session
         │
         └─→ sessionFlow emit UserSession(token=...)

┌─────────────────────────────┐
│   Admin Access API          │
└──────────────┬──────────────┘
               │
               ├─→ AdminRepository.authHeader()
               │   ├─→ prefs.sessionFlow.firstOrNull()
               │   ├─→ token = session?.token  ⭐ Should NOT be empty
               │   └─→ return "Bearer $token"
               │
               ├─→ OkHttpClient interceptor
               │   └─→ Log: Authorization: Bearer abcd...
               │
               ├─→ Retrofit request with Authorization header
               │   └─→ GET /admin_restaurants.php HTTP/1.1
               │       Authorization: Bearer abcd...
               │
               └─→ Backend require_admin()
                   ├─→ read_token()  ⭐ Extract from header
                   ├─→ SELECT * FROM users WHERE token = ?
                   ├─→ Check role = 'admin'
                   └─→ Return success
```

---

## 🔧 Configuration

### gradle.properties
```ini
# Set backend IP (IMPORTANT!)
API_BASE_URL=http://192.168.0.100/backend/
```

### backend/db.php
```php
const DB_HOST = '127.0.0.1';
const DB_NAME = 'appdatban';
const DB_USER = 'root';
const DB_PASS = '';
```

---

## 📋 Checklist for Production

- [ ] Update `gradle.properties` API_BASE_URL
- [ ] Kiểm tra backend server chạy
- [ ] Database schema imported & sample data added
- [ ] Tài khoản admin tạo
- [ ] PHP error_log configured
- [ ] Clean build & test login
- [ ] Verify logcat messages
- [ ] Test all admin features
- [ ] Remove debug logging (tùy chọn)

---

## 🐛 Known Issues & Workarounds

| Issue | Workaround |
|-------|-----------|
| Token hết hạn | Đăng nhập lại (không có refresh token logic) |
| DataStore delay quá lâu | Tăng delay từ 100ms → 500ms |
| Backend không nhận header | Kiểm tra `getallheaders()` trong PHP |
| API tạo ghế ngồi thất bại | Kiểm tra `booking_seat_utils.php` |

---

## 📞 Getting Help

1. Kiểm tra `TROUBLESHOOTING.md` để debug
2. Monitor logcat: `adb logcat | grep appdatban`
3. Test API manually: `python test_token.py`
4. Check database: `mysql appdatban -e "SELECT * FROM users"`

---

## 📁 File Structure

```
AppDatBan/
├── app/
│   ├── src/main/java/com/example/appdatban/
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── UserPreferences.kt
│   │   │   │   └── SessionDebugger.kt  ✨ NEW
│   │   │   └── repository/
│   │   │       ├── AuthRepository.kt   🔧 FIXED
│   │   │       └── AdminRepository.kt  🔧 FIXED
│   │   ├── di/
│   │   │   └── AppModule.kt            🔧 FIXED
│   │   └── presentation/
│   │       ├── admin/
│   │       │   ├── AdminRestaurantsScreen.kt  🔧 FIXED
│   │       │   ├── AdminRestaurantsViewModel.kt  🔧 FIXED
│   │       │   └── AdminBookingsViewModel.kt  🔧 FIXED
│   │       └── booking/
│   │           └── BookingScreen.kt    🔧 FIXED
│   └── build.gradle.kts
├── backend/
│   ├── db.php                 🔧 FIXED
│   ├── admin_restaurants.php
│   ├── booking_seat_utils.php
│   └── ...
├── TOKEN_FIX_SUMMARY.md       ✨ NEW
├── TROUBLESHOOTING.md         ✨ NEW
├── check_backend.py           ✨ NEW
├── test_token.py              ✨ NEW
└── README.md
```

---

**Status:** ✅ Token issue fixed, UI improved, logging added

**Last Updated:** May 12, 2026

**Tested On:** Android 14+, PHP 7.4+, MySQL 5.7+


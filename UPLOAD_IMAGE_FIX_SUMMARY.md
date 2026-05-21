# 📋 SUMMARY: Fix Upload Ảnh - HTTP 401 Unauthorized

## 🎯 Vấn Đề
Khi người dùng chọn ảnh để upload trong màn hình "Thêm nhà hàng", app gửi request nhưng nhận lỗi:
```
HTTP 401 Unauthorized
Thiếu hoặc sai token
```

## 🔍 Nguyên Nhân
1. Hàm `authHeader()` trong `AdminRepository.kt` trả về chuỗi **trống `""`** nếu token không được load kịp từ DataStore
2. Backend nhận header `Authorization: ""` → từ chối request
3. Không có retry mechanism khi token chưa sẵn sàng

## ✅ Giải Pháp (Đã Implement)

### File: `/app/src/main/java/com/example/appdatban/data/repository/AdminRepository.kt`

#### 1. Fix `authHeader()` (Dòng 28-48)
**Thay đổi:**
```kotlin
// ❌ CŨ: Trả về chuỗi trống nếu token trống
return if (token.isBlank()) "" else "Bearer $token"

// ✅ MỚI: Throw exception nếu token trống (rõ ràng hơn)
if (token.isBlank()) {
    throw IllegalStateException("Bạn đã bị đăng xuất. Vui lòng đăng nhập lại.")
}
return "Bearer $token"
```

**Lợi ích:**
- Exception sẽ được bắt bởi `runCatching` trong caller
- Lỗi sẽ được xử lý đúng cách thay vì gửi request không hợp lệ
- Người dùng nhận được thông báo rõ ràng: "Bạn đã bị đăng xuất"

#### 2. Fix `uploadImage()` (Dòng 128-161)
**Thay đổi:**
```kotlin
// ❌ CŨ: Không có retry
return runCatching { ... }.mapCatching { it }

// ✅ MỚI: Thêm retry logic
return runCatching { ... }.recoverCatching { e ->
    // Nếu lỗi do token, chờ 500ms rồi retry 1 lần
    val isAuthError = msg?.contains("Token") == true || ...
    if (isAuthError) {
        delay(500)
        // Retry upload...
    }
    throw ...
}
```

**Lợi ích:**
- Nếu token chưa sẵn sàng lần đầu, sẽ tự động retry sau 500ms
- Tăng tỷ lệ thành công khi user upload liền sau khi đăng nhập
- Xử lý race condition giữa DataStore persistence và network request

## 📊 Impact Analysis

| Component | Trước | Sau |
|-----------|-------|-----|
| **authHeader()** | Trả về `""` | Throw exception |
| **uploadImage()** | 1 lần thử | Tự động retry 1 lần |
| **Error Message** | Mơ hồ | Rõ ràng "Bạn đã bị đăng xuất" |
| **User Experience** | Lỗi 401 confusing | Thông báo rõ + retry tự động |

## 🚀 Cách Test

### Prerequisite
- ✅ IP Backend: `192.168.0.102` (đã cập nhật)
- ✅ Đã build APK mới
- ✅ Cùng Wi-Fi giữa điện thoại & laptop

### Test Steps
1. **Uninstall** app cũ từ điện thoại
2. **Install** APK mới: `app/build/outputs/apk/debug/app-debug.apk`
3. **Đăng nhập** với tài khoản admin:
   - Email: `phubao39@gmail.com`
   - Password: (password của bạn)
4. **Vào "Thêm nhà hàng"** (Quản lý → Thêm nhà hàng)
5. **Nhấn "Chọn ảnh từ máy"**
6. **Chọn ảnh** từ gallery
7. **Kết quả mong đợi:**
   - ✅ Ảnh được hiển thị preview
   - ✅ Không có lỗi 401
   - ✅ Có thể lưu nhà hàng

### Expected Success Response
Backend sẽ trả về:
```json
{
  "success": true,
  "image_url": "http://192.168.0.102/backend/uploads/restaurant_1234567890_abc123.jpg",
  "message": "Ảnh upload thành công"
}
```

## 🐛 Debugging (nếu vẫn lỗi)

### 1. Check Logcat
```bash
adb logcat | grep -E "AdminRepository|uploadImage|401"
```
Tìm:
- `✅ Using token: ...` → token có được gửi
- `❌ Token is empty` → token bị trống
- `isAuthError = true` → trigger retry

### 2. Check Backend Log
Server PHP error log (thường tại `C:\xampp\apache\logs\error.log`):
```
[appdatban] require_admin: token=abc123... (len=40)
[appdatban] ✅ Admin verified: userId=1
```

### 3. Check Network Request
Sử dụng Fiddler/Charles để inspect:
```
POST /backend/admin_upload_image.php HTTP/1.1
Host: 192.168.0.102
Authorization: Bearer <token_here>
Content-Type: multipart/form-data
```

### 4. Check Database
Đảm bảo user có `role = 'admin'`:
```sql
SELECT id, token, role FROM users WHERE email = 'phubao39@gmail.com';
```

## 📦 Files Modified
- ✅ `/app/src/main/java/com/example/appdatban/data/repository/AdminRepository.kt` (sửa)

## 📦 Files Unchanged
- ⏭️ `/backend/admin_upload_image.php` (không cần sửa, đã đúng)
- ⏭️ `/app/src/main/java/com/example/appdatban/data/remote/ApiService.kt` (interface đúng)
- ⏭️ `gradle.properties` (IP đã cập nhật)

## ✅ Checklist
- [x] Fix `authHeader()` throw exception
- [x] Add retry logic to `uploadImage()`
- [x] Build APK successfully
- [x] IP Backend cập nhật: `192.168.0.102`
- [ ] Install APK và test trên thiết bị
- [ ] Verify upload ảnh thành công

## 📝 Notes
- Nếu vẫn gặp lỗi sau test, hãy kiểm tra:
  1. Database user có `role = 'admin'` không?
  2. Token trong database có khớp với token lưu trữ không?
  3. Server PHP có đang chạy không?
  4. Firewall/Antivirus có chặn port 80 không?

---

**Status**: ✅ READY FOR TESTING  
**Build Time**: 2 phút  
**APK Size**: 65 MB


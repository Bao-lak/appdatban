# 🎯 Sửa Lỗi Upload Ảnh (HTTP 401)

## ❌ Vấn đề Ban Đầu
- Khi chọn ảnh trong màn hình "Thêm nhà hàng", app gửi request nhưng nhận lỗi **HTTP 401 Unauthorized**
- Nguyên nhân: Token xác thực không được gửi hoặc bị trống

## ✅ Cách Sửa (Đã Implement)

### 1. AdminRepository.kt
- **Trước**: `authHeader()` trả về `""` (chuỗi trống) nếu token không có
- **Sau**: Throw `IllegalStateException` nếu token trống
  ```kotlin
  if (token.isBlank()) {
      throw IllegalStateException("Bạn đã bị đăng xuất. Vui lòng đăng nhập lại.")
  }
  return "Bearer $token"
  ```

### 2. uploadImage() Retry Logic
- Thêm retry mechanism nếu upload thất bại do token chưa sẵn sàng
- Chờ 500ms rồi retry 1 lần

## 🚀 Cách Test

### Step 1: Build & Install App
```bash
./gradlew build
# Hoặc push APK lên điện thoại
```

### Step 2: Đăng nhập
- Email: `phubao39@gmail.com`
- Password: (password của bạn)
- ✅ Đảm bảo đã đăng nhập thành công

### Step 3: Vào "Thêm nhà hàng"
1. Bottom navigation → (Menu icon) → Quản lý nhà hàng
2. Nhấn "+ Thêm nhà hàng" hoặc button tương tự

### Step 4: Chọn Ảnh
1. Nhấn "Chọn ảnh từ máy" 
2. Chọn ảnh từ gallery
3. Nên hiển thị ảnh preview
4. Nếu có lỗi, sẽ show ở snackbar (dòng thông báo dưới cùng)

## 🐛 Debug

Nếu vẫn bị lỗi, kiểm tra:

### Logcat (Android Studio)
```
adb logcat | grep -i "AdminRepository\|uploadImage\|401"
```
- Tìm dòng `✅ Using token:` để xác nhận token có được gửi
- Tìm `❌ Token is empty` để xem token có bị trống

### Server Log (PHP)
```bash
# Trên laptop (Windows)
tail -f C:\xampp\apache\logs\error.log  # hoặc path của server bạn
# Tìm dòng `[appdatban]` để debug
```

### Network Request (Charles/Fiddler)
1. Inspect request tới `/backend/admin_upload_image.php`
2. Kiểm tra header:
   - `Authorization: Bearer <token>` có tồn tại không
   - `Content-Type: multipart/form-data` 

## 📋 Checklist

- [ ] IP Backend cập nhật (192.168.0.102) ✅ 
- [ ] Đã đăng nhập với role=admin (check database)
- [ ] Token được lưu trong DataStore (SharedPreferences)
- [ ] Điện thoại cùng Wi-Fi với server PHP
- [ ] App rebuilt sau khi sửa code ✅
- [ ] Server PHP đang chạy

## 🔗 Related Files
- `/app/src/main/java/com/example/appdatban/data/repository/AdminRepository.kt` (Sửa)
- `/backend/admin_upload_image.php` (Backend, không cần sửa)
- `/app/src/main/java/com/example/appdatban/data/remote/ApiService.kt` (Interface)

---

**Note**: Nếu upload thành công, sẽ nhận được JSON:
```json
{
  "success": true,
  "image_url": "http://192.168.0.102/backend/uploads/restaurant_1234567890_abc123.jpg",
  "message": "Ảnh upload thành công"
}
```


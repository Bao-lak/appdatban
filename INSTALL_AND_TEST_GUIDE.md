# 📱 Hướng Dẫn Cài Đặt & Test APK Upload Ảnh

## 1️⃣ Chuẩn Bị

### Yêu Cầu
- 📱 Điện thoại Android (cùng Wi-Fi với laptop)
- 💻 Laptop chạy server PHP (Apache/XAMPP)
- 🔌 USB cable (optional, dùng ADB)
- 🌐 Cùng mạng Wi-Fi

### Kiểm Tra Trước
```bash
# Trên laptop
ipconfig
# Tìm IPv4: 192.168.0.102 (hoặc tương tự)

# Kiểm tra server PHP chạy
curl http://192.168.0.102/backend/health.php
# Nên thấy: {"success": true}
```

---

## 2️⃣ Cài Đặt APK

### Option A: Qua USB (Khuyến Nghị)

#### Trên Laptop
```powershell
# 1. Bật Developer Mode + USB Debugging trên điện thoại
# Thiết lập > Về điện thoại > Nhấn "Build number" 7 lần
# Thiết lập > Developer Options > USB Debugging = ON

# 2. Kết nối USB

# 3. Gỡ app cũ
adb uninstall com.example.appdatban

# 4. Cài app mới
adb install D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk

# 5. Kiểm tra
adb shell pm list packages | grep appdatban
# Nên thấy: package:com.example.appdatban
```

### Option B: Qua File Transfer

1. Copy file APK tới điện thoại
   ```powershell
   # Sử dụng Windows Explorer hoặc:
   Copy-Item "D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk" "\\192.168.0.102\share\"
   # (nếu có network share)
   ```

2. Trên điện thoại:
   - Mở file manager → tìm `.apk`
   - Nhấn file → Install

---

## 3️⃣ Test Upload Ảnh

### Bước 1: Mở App
- Chạy app từ Home screen
- Hoặc qua ADB: `adb shell am start -n com.example.appdatban/.MainActivity`

### Bước 2: Đăng Nhập
```
Email: phubao39@gmail.com
Password: (password của bạn)
```
✅ Chờ tới lúc vào Home screen

### Bước 3: Vào Màn Hình Quản Lý
```
Bottom Navigation:
  Duyệt đơn → Nhà hàng → Cài đặt
  
Nhấn "Nhà hàng" (nút giữa)
```

### Bước 4: Thêm Nhà Hàng
```
Trên màn hình danh sách nhà hàng:
  Nhấn nút "+" hoặc "Thêm nhà hàng"
```

### Bước 5: Chọn Ảnh
```
1. Nhấn "Chọn ảnh từ máy"
2. Chọn ảnh từ Gallery
3. Chờ upload (có progress indicator)
```

### Kết Quả Mong Đợi
```
✅ Ảnh được hiển thị preview
✅ Không có lỗi HTTP 401
✅ Upload thành công (snackbar: "✓ Upload ảnh thành công")
```

---

## 4️⃣ Nếu Gặp Lỗi

### Lỗi: "HTTP 401 Unauthorized"
```bash
# Kiểm tra logcat
adb logcat | grep AdminRepository

# Tìm dòng:
# ✅ Using token: abc123... (token có được gửi)
# ❌ Token is empty (token bị trống - cần đăng nhập lại)
```

**Cách sửa:**
1. Đăng xuất → Đăng nhập lại
2. Chờ 2 giây sau khi đăng nhập xong
3. Thử upload lại

### Lỗi: "File không tồn tại"
```
Điều này rất hiếm. Nếu xảy ra:
1. Kiểm tra storage permission
2. Chọn ảnh từ folder khác
```

### Lỗi: "Không nhận được URL ảnh từ server"
```
Kiểm tra:
1. Server PHP có phát sinh file không?
   ls D:\xampp\htdocs\backend\uploads\
2. Folder có write permission không?
3. Disk có đủ dung lượng không?
```

---

## 5️⃣ Kiểm Tra Chi Tiết (Advanced)

### Logcat Real-Time
```bash
# Terminal 1: Tail logcat
adb logcat -c  # Xóa log cũ
adb logcat | grep -E "AdminRepository|uploadImage|401"

# Terminal 2: Thực hiện action trên app
# (Upload ảnh)

# Terminal 1 sẽ hiển thị:
# [AdminRepository] ✅ Using token: abc123...xyz (20 chars)
# [AdminRepository] Uploading image...
# [response] success=true, image_url=http://...
```

### Network Debug (Fiddler/Charles)
```
1. Cài Fiddler trên laptop
2. Configure proxy trên điện thoại:
   Wi-Fi > cấu hình nâng cao > Proxy > Manual
   Proxy Host: 192.168.0.102 (IP laptop)
   Proxy Port: 8888

3. Trên Fiddler, capture request:
   POST /backend/admin_upload_image.php
   
4. Kiểm tra Headers:
   Authorization: Bearer <token>
   Content-Type: multipart/form-data
   
5. Kiểm tra Response:
   HTTP 200 OK
   {
     "success": true,
     "image_url": "http://192.168.0.102/backend/uploads/restaurant_...jpg"
   }
```

### Database Check
```bash
# Trên server PHP
# MySQL command:
mysql> SELECT id, email, token, role FROM users WHERE email='phubao39@gmail.com';

# Kết quả mong đợi:
# id | email           | token             | role
# 1  | phubao39@...    | abc123...xyz(40)  | admin
```

### Server Log
```
File: C:\xampp\apache\logs\error.log
Hoặc: /var/log/apache2/error.log (Linux)

Tìm dòng:
[appdatban] require_admin: token=abc123... (len=40)
[appdatban] ✅ Admin verified: userId=1
[appdatban] Ảnh upload thành công

Hoặc lỗi:
[appdatban] ❌ Token validation failed: empty=yes
[appdatban] ❌ User role is not admin: user
```

---

## 6️⃣ Troubleshooting Checklist

| Vấn Đề | Kiểm Tra | Giải Pháp |
|--------|----------|----------|
| "HTTP 401" | Logcat: Token empty? | Đăng xuất → Đăng nhập lại |
| "Upload thất bại" | Server PHP log | Kiểm tra folder `uploads` write permission |
| "File không tồn tại" | File manager | Chọn ảnh từ folder khác |
| "Không kết nối được backend" | `curl http://192.168.0.102/backend/health.php` | Kiểm tra IP, firewall, server status |
| "Ảnh không hiển thị preview" | Logcat | Kiểm tra image URL format |

---

## 7️⃣ Uninstall & Reinstall

Nếu app bị crash hoặc cần clean slate:
```bash
# Xóa app
adb uninstall com.example.appdatban

# Hoặc qua Settings:
# Thiết lập > Ứng dụng > App quản lý > Đặt bàn Đà Nẵng > Gỡ cài đặt

# Reinstall APK
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 📋 Success Checklist

- [ ] APK được cài đặt thành công
- [ ] App mở được không crash
- [ ] Có thể đăng nhập
- [ ] Có thể mở màn hình "Thêm nhà hàng"
- [ ] Có thể chọn ảnh từ Gallery
- [ ] Upload ảnh thành công (không 401)
- [ ] Ảnh được hiển thị preview
- [ ] Ảnh URL được lưu trữ

---

## 🆘 Cần Giúp?

1. **Kiểm tra logs**: `adb logcat | grep -i "error\|exception"`
2. **Kiểm tra network**: `adb shell ping 192.168.0.102`
3. **Xóa cache & data**: `adb shell pm clear com.example.appdatban`
4. **Kiểm tra server**: `curl -v http://192.168.0.102/backend/health.php`

---

**Last Updated**: 2024-05-20  
**APK Version**: Debug (app-debug.apk)  
**Min SDK**: Android 7.0+ (API 24)  
**Target SDK**: Android 13+ (API 33+)


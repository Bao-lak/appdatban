# 📸 Hướng Dẫn Chọn & Upload Ảnh Khi Thêm Nhà Hàng

## ✅ Đã Triển Khai Thay Đổi

Mình đã **hoàn toàn thay đổi cơ chế** từ nhập link URL sang **chọn ảnh từ máy & tự động upload**.

### Những Gì Đã Thêm/Sửa

#### Backend (PHP)
- ✅ `admin_upload_image.php` - Endpoint upload ảnh (NEW)
- ✅ Tạo thư mục `/backend/uploads/` tự động
- ✅ Validate kích thước (5MB max)
- ✅ Validate loại file (JPEG, PNG, WebP)

#### Frontend (Android)
- ✅ `AdminAddRestaurantScreen.kt` - Thêm nút "Chọn ảnh từ máy"
- ✅ `AdminAddRestaurantViewModel.kt` - Thêm method `uploadImage()`
- ✅ `AdminRepository.kt` - Thêm upload logic
- ✅ `ApiService.kt` - Thêm endpoint upload multipart
- ✅ `AndroidManifest.xml` - Thêm permission đọc ảnh

---

## 🎯 Cách Sử Dụng

### Khi Thêm Nhà Hàng (Admin)

1. **Nhập thông tin cơ bản**
   - Tên nhà hàng
   - Địa chỉ
   - Quận/Khu vực
   - Số điện thoại
   - Giờ mở/đóng cửa
   - Số bàn
   - Mô tả

2. **Chọn Ảnh** ← THAY ĐỔI MỚI
   - Bấm nút **"Chọn ảnh từ máy"** 📸
   - Chọn ảnh từ thư mục điện thoại
   - Ứng dụng sẽ upload ngay → show preview
   - Nếu upload thành công → URL được lưu tự động

3. **Bấm "Lưu nhà hàng"** → Thêm xong

---

## 🔄 Luồng Xử Lý Ảnh

```
User chọn ảnh từ điện thoại
    ↓
Android gửi file đến admin_upload_image.php
    ↓
Server validate (kích thước, loại file)
    ↓
Server lưu vào /backend/uploads/restaurant_TIMESTAMP_HASH.jpg
    ↓
Server trả URL: http://ip-backend/backend/uploads/restaurant_...
    ↓
App hiển thị preview ảnh
    ↓
Khi bấm "Lưu nhà hàng" → gửi URL đó kèm dữ liệu khác
    ↓
Database lưu restaurant với image_url = URL trên
```

---

## 📋 Chi Tiết Kỹ Thuật

### Backend Endpoint: `admin_upload_image.php`
```http
POST /admin_upload_image.php
Authorization: Bearer <token>
Content-Type: multipart/form-data

Body:
  image: <file từ picker>

Response:
{
  "success": true,
  "image_url": "http://ip/backend/uploads/restaurant_123456789_abc123.jpg",
  "message": "Ảnh upload thành công"
}
```

### Android API: `uploadRestaurantImage()`
```kotlin
@Multipart
@POST("admin_upload_image.php")
suspend fun uploadRestaurantImage(
    @Header("Authorization") auth: String,
    @Part image: MultipartBody.Part
): ImageUploadResponse
```

### ViewModel Method: `uploadImage()`
```kotlin
fun uploadImage(filePath: String) {
    // Gọi repo.uploadImage(filePath)
    // Upload xong → set state.selectedImageUrl = URL trả về
}
```

---

## ⚙️ Configuration

### Server Side
- Thư mục `/backend/uploads/` sẽ tự được tạo
- Max file size: **5MB**
- Hỗ trợ: **JPEG, PNG, WebP**
- Files được lưu với tên: `restaurant_TIMESTAMP_HASH.ext`

### Client Side
- Permission đã được thêm vào `AndroidManifest.xml`
- Android 6.0+: Tự động hỏi xin quyền
- Hỗ trợ chọn ảnh từ Gallery, Camera, Files

---

## 🚨 Lưu Ý Quan Trọng

1. **Thư mục uploads phải tồn tại**
   ```bash
   # Trên server, tạo thư mục nếu chưa có:
   mkdir -p /var/www/html/backend/uploads
   chmod 755 /var/www/html/backend/uploads
   ```

2. **Apache cần quyền ghi**
   - Thư mục uploads phải có quyền 755 (rwxr-xr-x)
   - Owner phải là `www-data` (hoặc user Apache)

3. **URL endpoint cần công khai**
   - `http://ip-backend/backend/uploads/` phải accessible từ app
   - Kiểm tra bằng curl:
     ```bash
     curl http://localhost/backend/uploads/test.jpg
     # Phải trả về 404 hoặc file, không phải 403
     ```

4. **Token phải hợp lệ**
   - Upload yêu cầu Authorization header
   - Token phải từ admin account

---

## 🧪 Test Cách

### Test Backend Upload
```bash
# 1. Lấy token đăng nhập
TOKEN=$(curl -X POST http://localhost/backend/login.php \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@appdatban.com","password":"admin123"}' \
  | jq -r '.token')

# 2. Upload ảnh test
curl -X POST http://localhost/backend/admin_upload_image.php \
  -H "Authorization: Bearer $TOKEN" \
  -F "image=@/path/to/image.jpg"

# Response phải có: {"success":true,"image_url":"http://..."}
```

### Test Frontend
1. Build & run app
2. Đăng nhập admin
3. Vào "Thêm nhà hàng"
4. Bấm "Chọn ảnh từ máy"
5. Chọn ảnh → Should upload & show preview
6. Điền thông tin khác → Bấm "Lưu"

---

## ❌ Troubleshoot

| Lỗi | Nguyên Nhân | Giải Pháp |
|-----|-----------|----------|
| "Upload ảnh thất bại" | Server không nhận file | Kiểm tra thư mục `/uploads` tồn tại & có quyền 755 |
| "Ảnh không được vượt quá 5MB" | File quá lớn | Chọn ảnh nhỏ hơn 5MB |
| "Chỉ hỗ trợ JPEG, PNG, WebP" | Format ảnh sai | Chọn file .jpg, .png, hoặc .webp |
| Không thấy ảnh preview | Upload thành công nhưng preview lỗi | Kiểm tra URL server công khai |
| 401 Unauthorized | Token không hợp lệ | Đăng nhập lại admin |
| 403 Forbidden | User không phải admin | Dùng tài khoản admin |

---

## 📝 File Đã Thay Đổi/Thêm

**Backend:**
- ✅ `backend/admin_upload_image.php` (NEW)
- ✅ `backend/uploads/` (folder tự tạo)

**Android:**
- ✅ `AdminAddRestaurantScreen.kt` (sửa)
- ✅ `AdminAddRestaurantViewModel.kt` (sửa)
- ✅ `AdminRepository.kt` (sửa)
- ✅ `ApiService.kt` (sửa)
- ✅ `AndroidManifest.xml` (sửa)

**Documentation:**
- ✅ File này: `IMAGE_UPLOAD_GUIDE.md`

---

## ✨ Tóm Tắt

| Trước | Sau |
|-------|-----|
| Nhập link URL thủ công | Chọn ảnh từ máy 📱 |
| URL có thể sai/hết hạn | URL tạo bởi server ✅ |
| Phải copy-paste link dài | 1 click chọn ảnh |
| Không có preview | Preview ảnh trước khi lưu |

**Status: ✅ HOÀN THÀNH & SẴN DÙNG**


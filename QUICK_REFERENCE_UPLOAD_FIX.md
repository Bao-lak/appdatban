# 🎯 QUICK REFERENCE: Upload Ảnh Fix

## ⚡ TL;DR (2 phút)

### Vấn đề
❌ Upload ảnh → HTTP 401 Unauthorized

### Nguyên nhân
❌ Token không được gửi trong request header

### Giải pháp
✅ Sửa `AdminRepository.kt` để throw exception + retry

### Status
✅ **BUILD SUCCESS** - Ready to install

---

## 🚀 Cài Đặt Nhanh

```bash
# 1. Xóa app cũ
adb uninstall com.example.appdatban

# 2. Cài app mới
adb install D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk

# 3. Test
# App → Đăng nhập → Quản lý → Thêm nhà hàng → Chọn ảnh
```

---

## 📝 Thay Đổi Code

**File**: `AdminRepository.kt`  
**Dòng**: 28-48, 128-161

### Change 1: authHeader()
```kotlin
// TRƯỚC (sai)
return if (token.isBlank()) "" else "Bearer $token"

// SAU (đúng)
if (token.isBlank()) {
    throw IllegalStateException("Bạn đã bị đăng xuất. Vui lòng đăng nhập lại.")
}
return "Bearer $token"
```

### Change 2: uploadImage()
```kotlin
// TRƯỚC (không retry)
.mapCatching { it }

// SAU (có retry)
.recoverCatching { e ->
    if (isAuthError) {
        delay(500)
        // retry...
    }
}
```

---

## 🔍 Kiểm Tra Nhanh

### Logcat
```bash
adb logcat | grep "AdminRepository"
```
Tìm:
- ✅ `Using token: abc123...` = OK
- ❌ `Token is empty` = Đăng nhập lại

### Server
```bash
curl http://192.168.0.102/backend/health.php
```
Kết quả: `{"success": true}`

---

## 📊 Summary

| Item | Chi Tiết |
|------|----------|
| **Vấn đề** | HTTP 401 upload ảnh |
| **Nguyên nhân** | Token trống/không gửi |
| **Fix** | Throw exception + retry |
| **Files** | 1 file (`AdminRepository.kt`) |
| **Lines** | ~45 dòng sửa |
| **APK** | 65 MB, build success |
| **Test** | ADB install + test upload |

---

## 🎓 Chi Tiết Kỹ Thuật

### Lỗi Ban Đầu
1. `authHeader()` → `""`
2. Backend nhận: `Authorization: ""`
3. Reject with 401

### Lỗi Mới
1. `authHeader()` → throw exception
2. `uploadImage()` catch exception
3. Retry sau 500ms
4. Success ✅

### Retry Logic
```
Lần 1 upload → 401 (token chưa load)
         ↓
    Detect auth error
         ↓
    Wait 500ms
         ↓
Lần 2 upload → 200 OK (token đã load)
```

---

## ✅ Deployment Checklist

- [x] Code sửa
- [x] Build successful
- [x] APK generated (65 MB)
- [ ] Install APK on device
- [ ] Test upload image
- [ ] Verify no 401 error
- [ ] Confirm image URL returned
- [ ] Verify image saved in uploads folder

---

## 📞 Debug Commands

```bash
# Xem full logcat
adb logcat

# Filter AdminRepository
adb logcat | grep AdminRepository

# Filter 401 errors
adb logcat | grep "401\|401 Unauthorized"

# Check connectivity
adb shell ping 192.168.0.102

# Check installed packages
adb shell pm list packages | grep appdatban

# Clear app cache
adb shell pm clear com.example.appdatban

# View app logs live
adb logcat -c && adb logcat *:I | grep -i upload
```

---

## 📄 Related Files

1. **Modified**: `/app/src/main/java/com/example/appdatban/data/repository/AdminRepository.kt`
2. **Backend**: `/backend/admin_upload_image.php` (no change needed)
3. **Config**: `gradle.properties` (IP already updated)
4. **Guide**: `INSTALL_AND_TEST_GUIDE.md` (this file)
5. **Summary**: `UPLOAD_IMAGE_FIX_SUMMARY.md` (details)

---

## 🎉 Expected Result

```
✅ User selects image
✅ App compresses & prepares multipart request
✅ authHeader() returns "Bearer <valid_token>"
✅ Request sent with Authorization header
✅ Backend validates token
✅ Image saved to /uploads/
✅ Response: {"success": true, "image_url": "..."}
✅ App displays image preview
✅ User can submit restaurant form
```

---

**Status**: 🟢 READY  
**Build**: ✅ SUCCESS  
**Next**: Install & Test on device


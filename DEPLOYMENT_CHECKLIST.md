# ✅ Deployment & Implementation Checklist

## 📋 Phase 1: Database Setup

- [ ] **Backup database hiện tại** (nếu có)
  ```bash
  mysqldump -u root appdatban > backup.sql
  ```

- [ ] **Chạy schema mới** (tự động hoặc thủ công)
  ```bash
  # Tự động: App sẽ tạo cột status khi kết nối lần đầu
  # Hoặc thủ công:
  mysql -u root appdatban < backend/schema.sql
  ```

- [ ] **Kiểm tra cột status tồn tại**
  ```sql
  SHOW COLUMNS FROM restaurants;
  -- Phải thấy cột: status ENUM('active','inactive')
  ```

- [ ] **Verify data** - Tất cả nhà hàng có status = 'active'
  ```sql
  SELECT id, name, status FROM restaurants;
  ```

---

## 🔧 Phase 2: Backend PHP Configuration

- [ ] **Kiểm tra file PHP mới**
  - [ ] `admin_restaurants.php` tồn tại ✓
  - [ ] `admin_restaurant_action.php` tồn tại ✓

- [ ] **Kiểm tra file PHP sửa**
  - [ ] `db.php` có hàm `ensure_restaurant_status_column()` ✓
  - [ ] `admin_add_restaurant.php` thêm status = 'active' ✓
  - [ ] `restaurants.php` filter status = 'active' ✓
  - [ ] `restaurant_detail.php` filter status = 'active' ✓
  - [ ] `bookings.php` check status = 'active' ✓

- [ ] **Test endpoints (curl hoặc Postman)**
  ```bash
  # Test danh sách nhà hàng admin
  curl -X GET "http://localhost/backend/admin_restaurants.php" \
    -H "Authorization: Bearer <token>"
  
  # Test cập nhật trạng thái
  curl -X POST "http://localhost/backend/admin_restaurant_action.php" \
    -H "Authorization: Bearer <token>" \
    -H "Content-Type: application/json" \
    -d '{
      "action": "status",
      "restaurant_id": 1,
      "status": "inactive"
    }'
  ```

- [ ] **Kiểm tra error handling**
  - [ ] Invalid token → 401 error ✓
  - [ ] Non-admin token → 403 error ✓
  - [ ] Invalid action → 400 error ✓

---

## 📱 Phase 3: Android Frontend Setup

- [ ] **Verify all new Kotlin files**
  - [ ] `AdminRestaurant.kt` ✓
  - [ ] `AdminRestaurantsViewModel.kt` ✓
  - [ ] `AdminRestaurantsScreen.kt` ✓

- [ ] **Verify modified Kotlin files**
  - [ ] `AppModule.kt` - IP LAN updated ✓
  - [ ] `ApiService.kt` - 2 new endpoints added ✓
  - [ ] `AdminRepository.kt` - 4 new methods added ✓
  - [ ] `AdminHomeScreen.kt` - Menu item added ✓
  - [ ] `AppNavigation.kt` - Route added ✓

- [ ] **Build Project**
  ```bash
  ./gradlew clean build
  # ✓ Phải biên dịch thành công không error
  ```

- [ ] **Cấu hình Base URL**
  - [ ] Xác định IP của PC chạy backend
    ```bash
    ipconfig  # Windows
    # Hoặc: ifconfig (Linux/Mac)
    ```
  - [ ] Cập nhật `AppModule.kt`
    ```kotlin
    else -> "http://<IP-PC>/backend/"
    ```

- [ ] **Run trên Emulator**
  ```bash
  ./gradlew installDebug
  # Hoặc click "Run" trong Android Studio
  ```

---

## 🧪 Phase 4: Functional Testing

### 4.1 User Flow (Normal User)
- [ ] **Login**
  - [ ] Đăng nhập thành công
  - [ ] Token được lưu

- [ ] **Browse Restaurants**
  - [ ] Xem danh sách nhà hàng hoạt động
  - [ ] Nhà hàng đang nghỉ (status='inactive') KHÔNG hiển thị
  - [ ] Có thể lọc theo quận

- [ ] **View Restaurant Details**
  - [ ] Chi tiết nhà hàng hiển thị đúng
  - [ ] Nhà hàng nghỉ không thể xem chi tiết

- [ ] **Make Booking**
  - [ ] Đặt bàn cho nhà hàng hoạt động ✓
  - [ ] Cố gắng đặt bàn cho nhà hàng nghỉ → Lỗi: "nhà hàng hiện đang tạm nghỉ" ✓

- [ ] **View My Bookings**
  - [ ] Xem danh sách đặt bàn của mình
  - [ ] Có thể huỷ booking

### 4.2 Admin Flow (Restaurant Management - NEW)
- [ ] **Login as Admin**
  - [ ] Đăng nhập bằng admin account
  - [ ] Redirect tới Admin Home

- [ ] **Admin Dashboard**
  - [ ] Thấy 3 menu item: Thêm nhà hàng, Quản lý nhà hàng, Duyệt đơn đặt bàn
  - [ ] Click "Quản lý nhà hàng" → AdminRestaurantsScreen

- [ ] **List Restaurants (Admin)**
  - [ ] Thấy danh sách tất cả nhà hàng (active + inactive)
  - [ ] Filter "Tất cả" → show tất cả
  - [ ] Filter "Hoạt động" → show chỉ active
  - [ ] Filter "Nghỉ" → show chỉ inactive

- [ ] **Edit Restaurant**
  - [ ] Click "Sửa" → Dialog edit mở
  - [ ] Chỉnh sửa thông tin (name, address, phone, etc.)
  - [ ] Click "Lưu" → Cập nhật thành công
  - [ ] Refresh list → Thông tin mới có hiệu lực

- [ ] **Delete Restaurant**
  - [ ] Click "Xoá" → Confirm dialog
  - [ ] Confirm → Nhà hàng bị xoá
  - [ ] Verify database: Restaurant & bookings của nó bị xoá (CASCADE)

- [ ] **Toggle Status**
  - [ ] Click "Đổi sang nghỉ" (active → inactive)
  - [ ] Status thay đổi thành công
  - [ ] User không thể xem nhà hàng này nữa
  - [ ] Click "Đổi sang hoạt động" (inactive → active)
  - [ ] Nhà hàng lại hiển thị với user

### 4.3 Admin Bookings Management (Existing)
- [ ] **List Bookings**
  - [ ] Xem danh sách đơn đặt bàn
  - [ ] Lọc theo status

- [ ] **Action on Booking**
  - [ ] Approve booking → status = 'approved'
  - [ ] Reject booking → status = 'rejected'
  - [ ] Cancel booking → status = 'cancelled'

---

## 🔍 Phase 5: Edge Cases & Error Handling

- [ ] **Network Errors**
  - [ ] Server không chạy → Lỗi connection hiển thị ✓
  - [ ] Response timeout → Loading dialog ✓

- [ ] **Validation Errors**
  - [ ] Empty name → "Vui lòng điền tên nhà hàng"
  - [ ] Invalid phone → "Số điện thoại không hợp lệ"
  - [ ] Invalid URL → "URL ảnh không hợp lệ"
  - [ ] Invalid tables_count → "Số lượng bàn phải từ 1 đến 30"

- [ ] **Authorization Errors**
  - [ ] Expired token → 401 error
  - [ ] User role → Cannot access admin endpoints
  - [ ] Missing auth header → 401 error

- [ ] **Data Integrity**
  - [ ] Delete restaurant with bookings → All related bookings deleted
  - [ ] Update non-existent restaurant → 404 error
  - [ ] Duplicate restaurant name → Allowed (no unique constraint)

---

## 📊 Phase 6: Performance & Load Testing

- [ ] **Database Performance**
  - [ ] List 100+ restaurants → < 2 seconds
  - [ ] List 100+ bookings → < 2 seconds
  - [ ] Database indexes on status column ✓

- [ ] **Network Performance**
  - [ ] List request < 1 second (good network)
  - [ ] Edit request < 2 seconds
  - [ ] Delete request < 2 seconds

- [ ] **Memory Usage**
  - [ ] App doesn't crash with large lists
  - [ ] Pagination/lazy loading works if needed

---

## 🔐 Phase 7: Security Audit

- [ ] **Authentication**
  - [ ] All admin endpoints require token ✓
  - [ ] Token validation works ✓
  - [ ] Non-admin cannot access admin endpoints ✓

- [ ] **SQL Injection**
  - [ ] All queries use prepared statements ✓
  - [ ] No concatenation of user input ✓

- [ ] **Input Validation**
  - [ ] Strings trimmed and length checked ✓
  - [ ] Phone number validated with regex ✓
  - [ ] Email validated ✓
  - [ ] URL validated ✓

- [ ] **Data Privacy**
  - [ ] Passwords hashed (bcrypt) ✓
  - [ ] No sensitive data in logs ✓

---

## 📝 Phase 8: Documentation

- [ ] **README.md** created ✓
- [ ] **RESTAURANT_MANAGEMENT_FEATURE.md** created ✓
- [ ] **IP_CONFIGURATION_GUIDE.md** created ✓
- [ ] **CHANGES_SUMMARY.md** created ✓
- [ ] **Code comments** in complex functions ✓
- [ ] **API documentation** in code ✓

---

## 🚀 Phase 9: Deployment Preparation

- [ ] **Final Build**
  ```bash
  ./gradlew clean build -x test
  # Phải thành công
  ```

- [ ] **APK Generation**
  ```bash
  ./gradlew assembleRelease
  # Tạo file .apk để distribution
  ```

- [ ] **Version Bump**
  - [ ] Update `versionCode` in `build.gradle.kts`
  - [ ] Update `versionName` to "1.1.0"

- [ ] **Git Commit** (nếu dùng version control)
  ```bash
  git add .
  git commit -m "feat: Add restaurant management for admin"
  git tag v1.1.0
  git push origin main
  ```

- [ ] **Backup & Archive**
  - [ ] Backup current database
  - [ ] Backup current code
  - [ ] Save APK file

---

## ✅ Phase 10: Go-Live

- [ ] **Notify Stakeholders**
  - [ ] Feature ready for testing
  - [ ] Known limitations documented

- [ ] **Release Notes Prepared**
  ```
  v1.1.0 - Restaurant Management
  - Add restaurant CRUD operations
  - Add status toggle (active/inactive)
  - Filter restaurants by status
  - User cannot book at inactive restaurants
  - Fixes: JSON parsing, base URL configuration
  ```

- [ ] **Monitor After Release**
  - [ ] Watch logs for errors
  - [ ] Respond to user feedback
  - [ ] Hotfixes ready if needed

---

## 📞 Rollback Plan (if needed)

1. **Database Rollback**
   ```bash
   mysql -u root appdatban < backup.sql
   ```

2. **Code Rollback**
   ```bash
   git revert <commit-hash>
   # Hoặc restore từ backup code
   ```

3. **App Version Downgrade**
   - Uninstall v1.1 APK
   - Install v1.0 APK

---

## 🎯 Sign-Off

- [ ] **Development Lead**: __________________ Date: __________
- [ ] **QA Lead**: __________________ Date: __________
- [ ] **Product Owner**: __________________ Date: __________

---

**Status**: 🟢 READY FOR DEPLOYMENT

**Last Updated**: May 9, 2026
**Version**: 1.1.0


# 🚀 DEPLOYMENT & VALIDATION GUIDE

## ✅ Checklist Hoàn Chỉnh Trước Deploy

### 1️⃣ Backend Setup

- [ ] **Database Import**
  ```bash
  mysql -u root < backend/schema.sql
  # Hoặc nếu database đã tồn tại
  mysql appdatban < backend/schema.sql
  ```

- [ ] **Verify Database**
  ```bash
  mysql -u root appdatban
  > SHOW TABLES;
  > DESC users;  # Check token column exists
  > SELECT COUNT(*) FROM restaurants;
  ```

- [ ] **Create Admin User**
  ```bash
  mysql appdatban -e "INSERT INTO users 
  (full_name, email, password_hash, role) 
  VALUES 
  ('Admin User', 'admin@test.com', '\$(php -r \"echo password_hash('admin123', PASSWORD_BCRYPT);\"), 'admin');"
  ```

- [ ] **Verify PHP Configuration**
  ```bash
  php -v  # PHP 7.4+
  php -m | grep pdo  # PDO extension
  php -m | grep mysql  # MySQL extension
  ```

- [ ] **Test Backend Health**
  ```bash
  curl http://localhost/backend/health.php
  # Should return success status
  ```

### 2️⃣ Android App Setup

- [ ] **Update gradle.properties**
  ```ini
  API_BASE_URL=http://192.168.0.100/backend/
  # Replace 192.168.0.100 with actual backend IP
  ```

- [ ] **Clean & Rebuild**
  ```bash
  ./gradlew clean
  ./gradlew build
  ```

- [ ] **Check for Compile Errors**
  ```bash
  # Should show: BUILD SUCCESSFUL
  ```

- [ ] **Build Release APK** (Optional)
  ```bash
  ./gradlew assembleRelease
  # APK will be at: app/build/outputs/apk/release/app-release.apk
  ```

### 3️⃣ Network Configuration

- [ ] **Verify Network Connectivity**
  ```bash
  # From Android device
  adb shell
  > ping 192.168.0.100  # Ping backend IP
  > curl http://192.168.0.100/backend/restaurants.php
  ```

- [ ] **Check Firewall**
  ```bash
  # Windows
  netsh advfirewall show allprofiles
  
  # If blocked, allow port 80
  netsh advfirewall firewall add rule name="Allow HTTP" dir=in action=allow protocol=tcp localport=80
  ```

- [ ] **Verify Web Server**
  ```bash
  # Apache/Nginx should be running
  # Test from PC
  curl http://localhost/backend/health.php
  curl http://192.168.0.100/backend/health.php
  ```

---

## 🧪 Testing Workflow

### Phase 1: Backend Testing (20 min)

```bash
# 1. Check backend availability
python check_backend.py 192.168.0.100

# Expected output:
# ✅ Health check... Status: 200
# ✅ Login endpoint... Status: 200/401
# ✅ Admin endpoint... Status: 401 (missing token - correct!)
# ✅ Public endpoint... Status: 200 (got N restaurants)
```

### Phase 2: API Token Testing (15 min)

```bash
# Test complete login + admin access flow
python test_token.py http://192.168.0.100/backend

# Expected output:
# ✅ REGISTER TEST USER - success: true
# ✅ LOGIN - success: true, token: abcd...
# ✅ TRY ADMIN WITHOUT TOKEN - Status: 401 (correct)
# ✅ TRY ADMIN WITH TOKEN - Status: 200 (admin API works!)
# ✅ TRY ADMIN WITH QUERY PARAM - Status: 200
```

### Phase 3: App Testing (30 min)

#### Test 1: Login Flow
```
1. Install APK: adb install app-release.apk
2. Open app → Login Screen
3. Enter credentials:
   - Email: admin@test.com
   - Password: admin123
4. Monitor logcat:
   adb logcat | grep -E "appdatban|Token|Session"
5. Expected logs:
   ✅ Persisting session: userId=X, token=abcd..., role=admin
   ✅ Verified saved session: token=abcd..., role=admin
6. Verify redirect to Admin Home
```

#### Test 2: Admin Features
```
1. From Admin Home → Click "Quản lý nhà hàng"
2. Monitor logcat:
   ✅ SessionDebug: token: abcd...
   ✅ AdminRepository: Using token: abcd... for user 123
   ✅ OkHttp: Authorization: Bearer abcd...
3. Verify restaurants list displays
4. If error, check error card with suggestion
```

#### Test 3: Add Restaurant
```
1. Click "Thêm" button
2. Fill form:
   - Name: Test Restaurant
   - Address: 123 Main St
   - District: District 1
   - Image: Select from gallery
   - Tables: 6
3. Click "Lưu nhà hàng"
4. Verify success message
5. Check database:
   mysql appdatban -e "SELECT * FROM restaurants WHERE name='Test Restaurant';"
```

#### Test 4: Seat Map
```
1. From Home → Click a restaurant
2. Click "Đặt bàn"
3. Fill booking form:
   - Name: Test Customer
   - Phone: 0123456789
   - Date: Today or tomorrow
   - Time: 19:00
   - Party Size: 3
4. Click "Tạo sơ đồ chỗ ngồi"
5. Verify seat map displays with:
   - Tables in pattern: 2, 4, 6, 8 chỗ
   - Available tables (lighter color)
   - Booked tables (darker color)
   - Recommended table highlighted
```

---

## 🔍 Debugging Checklist

If something fails, check in order:

### ❌ Login Fails
```
1. Check logcat for error message
2. Verify database user exists:
   mysql appdatban -e "SELECT * FROM users WHERE email='admin@test.com';"
3. Test password hash:
   php -r "echo password_verify('admin123', 'HASH_FROM_DB') ? 'OK' : 'FAIL';"
4. Check backend error log:
   tail -f /var/log/apache2/error.log
```

### ❌ Admin Access Returns 401 Token Error
```
1. Check token was saved:
   adb logcat | grep "Verified saved session"
   Should see: ✅ Verified saved session: token=...
   
2. If token is empty, check:
   adb logcat | grep "❌ Token is empty"
   → Token not saved in DataStore
   → Increase delay in AuthRepository.persist() from 100ms to 500ms

3. Check Authorization header sent:
   adb logcat | grep "OkHttp"
   Should see: Authorization: Bearer abcd...
   
4. Check backend token reading:
   tail -f /var/log/apache2/error.log
   Should see: [appdatban] ✅ Token from Authorization header: abcd...
```

### ❌ API Returns 500 Server Error
```
1. Check PHP error log:
   tail -f /var/log/php-fpm.log
   OR
   tail -f /var/log/apache2/error.log

2. Test database connection:
   php -r "
   try {
     \$pdo = new PDO('mysql:host=127.0.0.1;dbname=appdatban', 'root', '');
     echo 'Database OK';
   } catch (Exception \$e) {
     echo 'DB Error: ' . \$e->getMessage();
   }
   "

3. Check required columns exist:
   mysql appdatban -e "DESC bookings;" | grep table_number
   If missing, schema migration will add automatically
```

### ❌ Seat Map Not Loading
```
1. Check restaurant exists:
   mysql appdatban -e "SELECT * FROM restaurants WHERE id=1;"
   
2. Check restaurant is active:
   mysql appdatban -e "SELECT status FROM restaurants WHERE id=1;"
   Should be 'active', not 'inactive'
   
3. Test API directly:
   curl "http://192.168.0.100/backend/restaurant_availability.php?restaurant_id=1&booking_date=2026-05-12&booking_time=19:00&party_size=2"
```

---

## 📊 Performance Monitoring

### Monitor Logcat in Real-Time
```bash
adb logcat -c  # Clear logs
adb logcat | grep -E "appdatban|Token|OkHttp|Error"

# Color filter by level
adb logcat *:S appdatban:V  # Verbose only from appdatban
```

### Check Backend Logs
```bash
# Apache error log
tail -f /var/log/apache2/error.log | grep appdatban

# PHP error log
tail -f /var/log/php-fpm.log | grep appdatban

# Database queries (optional, enable in MySQL)
mysql appdatban -e "SET GLOBAL log = 'ON';"
tail -f /var/log/mysql/queries.log
```

### Monitor Network Requests
```bash
# Using Wireshark or tcpdump
tcpdump -i any -n "tcp port 80" | grep -E "GET|POST|Authorization"
```

---

## 🚨 Common Issues & Quick Fixes

| Problem | Solution |
|---------|----------|
| **401 Thiếu token** | Increase delay in AuthRepository from 100ms → 500ms |
| **500 Server Error** | Check error_log, verify database schema migrated |
| **Cannot connect to backend** | Verify IP in gradle.properties, check firewall, test ping |
| **Seat map empty** | Verify restaurants table has data & status='active' |
| **Image upload fails** | Check /backend/uploads/ directory exists & is writable |
| **DataStore not saving** | Clear app cache: `adb shell pm clear com.example.appdatban` |

---

## 📋 Pre-Production Checklist

- [ ] All unit tests pass: `./gradlew test`
- [ ] No lint errors: `./gradlew lint`
- [ ] Logcat shows clean startup (no exceptions)
- [ ] Admin can login & access all features
- [ ] Regular user can book table
- [ ] Seat availability updates correctly
- [ ] No memory leaks (check Android Profiler)
- [ ] App works on target devices (Android 10+)
- [ ] Remove debug logging (optional):
  ```kotlin
  // In AppModule, remove debugInterceptor
  // In backend, comment out error_log() calls
  ```

---

## 🎯 Success Criteria

### ✅ Deployment Success When:

1. **Backend**
   - MySQL database initialized with schema
   - PHP server returning 200 OK for health check
   - Token workflow test passes

2. **Android App**
   - APK builds without errors
   - App installs on device
   - Login works with correct credentials
   - Admin can view restaurants list
   - No token errors in logcat

3. **Features**
   - All admin features work (view, edit, delete restaurants)
   - Booking page shows interactive seat map
   - Seats show available/booked status correctly
   - New bookings saved to database

4. **Logging**
   - Logcat shows `✅` success messages for key operations
   - No `❌` error messages during normal flow

---

## 📞 Support & Troubleshooting

### Quick Command Reference

```bash
# Check everything
python check_backend.py 192.168.0.100
python test_token.py http://192.168.0.100/backend

# Monitor app
adb logcat | grep appdatban

# Test database
mysql appdatban -e "SELECT COUNT(*) FROM users; SELECT COUNT(*) FROM restaurants;"

# View PHP errors
tail -f /var/log/apache2/error.log | grep appdatban

# Rebuild app
./gradlew clean && ./gradlew build

# Install APK
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Files to Check If Issues Arise

| Issue Type | Files to Check |
|-----------|-----------------|
| Token error | `db.php`, `AuthRepository.kt`, `AdminRepository.kt` |
| UI crash | `AdminRestaurantsScreen.kt`, `BookingScreen.kt` |
| Backend error | `backend/db.php`, PHP error log |
| Database error | `schema.sql`, MySQL error log |
| Network error | `AppModule.kt`, `gradle.properties` |

---

## 🎉 Final Notes

- **Token expires?** → User needs to login again (no refresh token logic)
- **Performance** → Monitor with Android Profiler if slow
- **Security** → Disable debug logging in production
- **Scaling** → Consider caching for frequently accessed data
- **Backup** → Regular database backups recommended

---

**Deployment Status:** 🚀 Ready for Production

**Estimated Time to Deploy:** 1-2 hours (with testing)

**Support Channels:** Check TROUBLESHOOTING.md for detailed guides


# 🚨 TROUBLESHOOTING GUIDE

## Lỗi: "Thiếu hoặc sai token"

### 🔍 Cách Debug

#### 1. Kiểm tra Backend Log
```bash
# Xem PHP error log (trên server)
tail -f /var/log/apache2/error.log
# hoặc
tail -f /var/log/php-fpm.log
```

Tìm dòng:
```
[appdatban] ✅ Token from Authorization header: abcd...
```

Nếu thấy:
```
[appdatban] ❌ No Authorization header found
```
→ Token không được gửi từ app

#### 2. Kiểm tra Android Logcat
```bash
# Terminal
adb logcat | grep -E "appdatban|OkHttp|Token"
```

Tìm:
```
✅ Verified saved session: token=abcd...
✅ Using token: abcd... for user 123
```

Nếu thấy:
```
❌ Token is empty! Session: null
```
→ Token không được lưu trong DataStore

#### 3. Test API bằng cURL

```bash
# 1. Login
curl -X POST http://192.168.0.100/backend/login.php \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@test.com","password":"admin123"}' \
  | jq .

# Sẽ nhận: {"success":true,"token":"abcd...","user_id":1}

# 2. Dùng token để access admin API
TOKEN="abcd..."
curl -H "Authorization: Bearer $TOKEN" \
  http://192.168.0.100/backend/admin_restaurants.php \
  | jq .
```

#### 4. Dùng Script Test
```bash
# Kiểm tra backend chạy không
python check_backend.py 192.168.0.100

# Test token workflow
python test_token.py http://192.168.0.100/backend
```

---

## 🐛 Common Issues & Solutions

### ❌ "401 Thiếu hoặc sai token"

**Nguyên nhân 1: Token không được lưu**
```
Solution:
1. Xoá app data: Settings → Apps → AppDatBan → Clear Cache/Storage
2. Đăng nhập lại
3. Kiểm tra logcat có "Verified saved session: token=..."
```

**Nguyên nhân 2: Token trống trong DataStore**
```
Solution:
1. Kiểm tra UserPreferences.sessionFlow có return null không
2. Nếu sessionFlow.map return @map null (vì token null)
3. → Fix: Đảm bảo login response có "token" field

Backend check:
php -r "
\$json = json_decode('{\"token\":null}', true);
echo 'token = ' . (\$json['token'] ?? 'MISSING') . PHP_EOL;
"
```

**Nguyên nhân 3: Authorization header không được gửi**
```
Solution:
1. Kiểm tra AppModule.provideOkHttpClient() có gọi interceptor không
2. Kiểm tra Retrofit method có @Header("Authorization") không

Expected:
GET /admin_restaurants.php HTTP/1.1
Authorization: Bearer <token>
```

**Nguyên nhân 4: IP Backend sai**
```
Solution:
1. Kiểm tra gradle.properties:
   API_BASE_URL=http://192.168.0.100/backend/
   
2. Ping từ điện thoại:
   ping 192.168.0.100
   
3. Nếu không ping được:
   - Điều chỉnh IP
   - Kiểm tra Wi-Fi (điện thoại cùng mạng với PC)
   - Tắt tường lửa Windows tạm thời
```

---

### ❌ "500 Lỗi máy chủ"

**Nguyên nhân: Database không kết nối**
```sql
-- Check trên server
mysql -u root
use appdatban;
select count(*) from users;

-- Nếu lỗi, import schema:
mysql -u root < backend/schema.sql
```

**Nguyên nhân: Cột token không tồn tại**
```sql
-- Check cột token
DESC users;

-- Nếu không có, thêm:
ALTER TABLE users ADD COLUMN token VARCHAR(64) NULL;
CREATE INDEX idx_token ON users(token);
```

---

### ❌ "Chưa có dữ liệu nhà hàng"

**Check:**
```sql
-- Xem có dữ liệu không
SELECT count(*) FROM restaurants;

-- Nếu = 0, import sample data:
INSERT INTO restaurants 
(name, address, district, image_url, rating, description, phone, open_time, close_time) 
VALUES 
('Test Restaurant', '123 Main St', 'District 1', 'https://...', 4.5, 'Test', '0123456789', '10:00', '22:00');
```

---

## 📝 Checklist Khi Deploy

- [ ] Update `gradle.properties` với đúng IP backend
- [ ] Kiểm tra backend chạy: `python check_backend.py <IP>`
- [ ] Database schema imported: `mysql < schema.sql`
- [ ] Tài khoản admin tạo: `INSERT INTO users (full_name, email, password_hash, role) VALUES (..., 'admin')`
- [ ] PHP error logging bật: `error_log()` trong `db.php`
- [ ] Logcat filter thiết lập: `adb logcat | grep appdatban`
- [ ] Clean build & rebuild APK
- [ ] Test login → admin access

---

## 🔗 Liên Quan Files

- Token handling: `data/local/UserPreferences.kt`
- Session debug: `data/local/SessionDebugger.kt`
- Backend token: `backend/db.php` (read_token, require_admin)
- Admin API: `backend/admin_restaurants.php`
- Retrofit: `di/AppModule.kt` (OkHttp interceptor)

---

## 📞 Support

Nếu còn lỗi:
1. Kiểm tra `adb logcat` với keyword: `Token|appdatban|OkHttp`
2. Check `backend/error.log` trên server
3. Test manual bằng `test_token.py`
4. Verify database: `mysql appdatban -e "SELECT * FROM users WHERE role='admin'"`


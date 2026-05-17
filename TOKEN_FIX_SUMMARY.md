# 🔧 Token Issue & UI Fix Summary

## 📋 Vấn đề Chính

### 1. ❌ Lỗi "Thiếu hoặc sai token" khi truy cập Admin
**Nguyên nhân:**
- Token không được lưu/lấy đúng từ UserPreferences (DataStore)
- `sessionFlow.firstOrNull()` có thể được gọi trước khi DataStore emit giá trị
- Khi gọi API, token trong Authorization header bị trống

**Sửa chữa:**
1. **`AuthRepository.persist()`** - Thêm delay 100ms + logging để đảm bảo token được lưu
   ```kotlin
   private suspend fun persist(resp: AuthResponse) {
       prefs.save(UserSession(...))
       kotlinx.coroutines.delay(100)  // Give DataStore time to persist
       val saved = prefs.sessionFlow.firstOrNull()
       if (saved?.token.isNullOrEmpty()) {
           Log.e("❌ Token was NOT saved!")
       }
   }
   ```

2. **`AdminRepository.authHeader()`** - Thêm debug logging
   ```kotlin
   private suspend fun authHeader(): String {
       val session = prefs.sessionFlow.firstOrNull()
       val token = session?.token.orEmpty()
       if (token.isBlank()) {
           Log.e("❌ Token is empty! Session: $session")
       }
       return if (token.isBlank()) "" else "Bearer $token"
   }
   ```

3. **Backend `db.php`** - Thêm chi tiết logging
   ```php
   function read_token(): string {
       $h = $_SERVER['HTTP_AUTHORIZATION'] ?? '';
       if (stripos($h, 'Bearer ') === 0) {
           error_log('✅ Token from Authorization header...');
           return trim(substr($h, 7));
       }
       error_log('❌ No Authorization header found');
       return '';
   }
   ```

4. **OkHttp Interceptor** - Thêm request/response logging
   ```kotlin
   val debugInterceptor = Interceptor { chain ->
       val request = chain.request()
       val authHeader = request.header("Authorization") ?: "MISSING"
       Log.d("OkHttp", "Authorization: ${authHeader.take(20)}...")
       chain.proceed(request)
   }
   ```

5. **Session Debugger** - Helper class để trace session
   ```kotlin
   object SessionDebugger {
       suspend fun logCurrentSession(prefs: UserPreferences) {
           val session = prefs.sessionFlow.firstOrNull()
           Log.d("SessionDebug", "token: ${session?.token?.take(15)}...")
       }
   }
   ```

### 2. ❌ Lỗi "Cannot access 'val RowColumnParentData?.weight: Float'"
**Nguyên nhân:**
- `.weight(1f)` modifier được sử dụng sai cách trong Row/Column

**Sửa chữa:**
- **`BookingScreen.kt`** - Cấu trúc lại SeatMapSection:
  ```kotlin
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      row.forEach { table ->
          TableTile(
              modifier = Modifier
                  .weight(1f)
                  .aspectRatio(1f)
          )
      }
      repeat(4 - row.size) {
          Spacer(modifier = Modifier.weight(1f))
      }
  }
  ```

### 3. ❌ Admin Restaurants Screen - Error không hiển thị rõ
**Sửa chữa:**
- **`AdminRestaurantsScreen.kt`** - Thêm Card hiển thị error prominently:
  ```kotlin
  when {
      state.isLoading -> { /* loading */ }
      state.error != null -> {
          Card(colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.errorContainer
          )) {
              Text(state.error)
              Text("💡 Gợi ý: Hãy đăng xuất rồi đăng nhập lại")
              OutlinedButton(onClick = { viewModel.load() })
          }
      }
      state.restaurants.isEmpty() -> { /* empty */ }
  }
  ```

### 4. ✅ Admin Bookings - Logging improvement
- **`AdminBookingsViewModel.kt`** - Thêm error logging giống AdminRestaurantsViewModel

## 🛠️ Files Đã Sửa

| File | Thay Đổi |
|------|---------|
| `backend/db.php` | Thêm debug logging cho token reading |
| `app/di/AppModule.kt` | Thêm OkHttp debug interceptor |
| `app/data/repository/AuthRepository.kt` | Thêm delay + logging trong persist() |
| `app/data/repository/AdminRepository.kt` | Thêm logging trong authHeader() |
| `app/data/local/SessionDebugger.kt` | Tệp mới - helper debug |
| `app/presentation/admin/AdminRestaurantsViewModel.kt` | Inject UserPreferences + SessionDebugger |
| `app/presentation/admin/AdminRestaurantsScreen.kt` | Thêm error card display |
| `app/presentation/admin/AdminBookingsViewModel.kt` | Thêm error logging |
| `app/presentation/booking/BookingScreen.kt` | Sửa .weight() modifier issue |

## 🚀 Testing Steps

### Token Issue:
1. Đăng nhập → Kiểm tra logcat cho `✅ Verified saved session`
2. Tới Admin → Kiểm tra logcat cho `✅ Using token:...`
3. Request API → Kiểm tra OkHttp log cho Authorization header

### Seat Map:
1. Chọn nhà hàng → Booking Screen
2. Nhập ngày, giờ, số người
3. Click "Tạo sơ đồ chỗ ngồi"
4. Xem bàn trống/đã đặt (màu sắc khác nhau)
5. Click bàn để chọn (gợi ý: bàn đầu tiên sẽ highlight)

## 📱 API Endpoints

### Restaurant Availability (không cần token)
```http
GET /restaurant_availability.php?restaurant_id=1&booking_date=2026-05-12&booking_time=19:00&party_size=2
```

Response:
```json
{
  "success": true,
  "restaurant_id": 1,
  "tables": [
    {
      "table_number": 1,
      "label": "Bàn 1",
      "capacity": 2,
      "available": true
    },
    ...
  ],
  "recommended_table_number": 1,
  "available_table_numbers": [1, 3, 5]
}
```

### Seat Map Logic (Backend)
- Bàn được tạo theo mẫu: **2 • 4 • 6 • 8 chỗ** (lặp lại)
- Kiểm tra conflict: booking window 2 giờ
- Chỉ show bàn có đủ capacity cho party_size

---

## 💡 Lưu ý

1. **Token refresh**: Backend không có logic refresh token. Nếu token hết hạn, user cần đăng nhập lại.
2. **DataStore delay**: 100ms có thể không đủ trên một số thiết bị. Nếu còn lỗi, tăng delay lên 200-500ms.
3. **Log viewer**: Android Studio → Logcat, filter: `appdatban|OkHttp|AdminRepository|SessionDebug`


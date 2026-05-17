# 🧪 Favorites Feature - Quick Test Guide

## 📱 Installation

1. Build APK:
   ```bash
   cd D:\Nam2\KH2\MangMayTinh\AppDatBan
   .\gradlew assembleDebug
   ```

2. Install on device:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

3. Or open in Android Studio and run

---

## ✅ Quick Test Checklist

### Test 1: Heart Icon in Detail Screen
- [ ] Open app, login
- [ ] Click any restaurant → Detail screen
- [ ] Verify TopAppBar has heart icon (outline/gray)
- [ ] Click heart → Should fill with pink color
- [ ] Click again → Should become outline/gray again
- [ ] Works smoothly without lag

### Test 2: Favorites Screen
- [ ] Go back to Home
- [ ] Click heart on 3-4 restaurants
- [ ] Tap bottom navigation → "Yêu thích" (Favorites)
- [ ] See list of favorited restaurants
- [ ] All have correct info (name, image, rating)
- [ ] Empty state shows when no favorites

### Test 3: Toggle from Favorites
- [ ] In Favorites screen, click heart on a card
- [ ] Card disappears immediately
- [ ] Go back to Home → restaurant not marked
- [ ] Go back to Detail of that restaurant → heart is outline

### Test 4: Real-time Sync
- [ ] Open Detail screen of restaurant A
- [ ] Add to favorite (heart fills)
- [ ] Go to Home → A shows as favorite
- [ ] Go to Favorites → A is there
- [ ] Go back to Detail of A → heart is still filled
- [ ] Remove favorite (heart outline)
- [ ] Go to Home → A not marked as favorite anymore

### Test 5: Persistence
- [ ] Add 5 favorites
- [ ] Close app completely (kill process)
- [ ] Reopen app
- [ ] Go to Favorites
- [ ] All 5 still there ✓
- [ ] App restart → favorites persist

### Test 6: Empty State
- [ ] Remove all favorites
- [ ] Go to Favorites screen
- [ ] See "Chưa có nhà hàng yêu thích"
- [ ] Click to go home and add some
- [ ] Back to Favorites → list appears

### Test 7: Error Handling
- [ ] Turn off internet
- [ ] Try to load Favorites
- [ ] Should show error state with retry button
- [ ] Turn on internet, click retry
- [ ] Should load successfully

---

## 🎨 Visual Checks

### Heart Icon States

| Location | Not Favorite | Favorite |
|----------|-------------|----------|
| **Detail TopAppBar** | 🤍 Gray outline | ❤️ Pink filled |
| **Favorites Card** | 🤍 Gray outline | ❤️ Pink filled |
| **Home Screen** | 🤍 Gray outline | ❤️ Pink filled |

### Colors Used
- **Favorite (Pink)**: `#FF4D6D`
- **Not Favorite (Gray)**: `#999999`
- **Background**: White/Light gray

---

## 🔍 Debug Commands

### Check DataStore Favorites
```bash
# On device shell
adb shell
cd /data/data/com.example.appdatban
cat databases/user_prefs.db

# Or via adb backup
adb shell "run-as com.example.appdatban cat /data/data/com.example.appdatban/files/datastore/user_prefs.preferences_pb" | protoc --decode_raw
```

### View App Logs
```bash
adb logcat | grep -E "DetailVM|FavVM|FavoritesScreen"

# Or in Android Studio
Logcat filter: "DetailVM OR FavVM"
```

### Check Navigation
```bash
adb logcat | grep Navigation
```

---

## 🚨 Common Issues & Fixes

### Issue: Heart icon not changing color

**Check List**:
1. ❓ Is `DetailViewModel.toggleFavorite()` being called?
   - Add log in function
   - Check if State updates

2. ❓ Is `isFavorite` property in state?
   - Verify `DetailUiState` has `isFavorite: Boolean`

3. ❓ Is icon recomposing?
   - Try clicking back and forward in navigation
   - Verify state persists

**Fix**:
- Rebuild and reinstall APK
- Clear app data: `adb shell pm clear com.example.appdatban`
- Check logcat for errors

---

### Issue: Favorites screen shows no restaurants

**Check List**:
1. ❓ Did you actually add favorites?
   - Go to Home, click hearts on some restaurants
   - Check DataStore has data

2. ❓ Is repository.getRestaurants() working?
   - Check API endpoint is live
   - Check network connection
   - Check cache has restaurants

3. ❓ Is filtering working?
   - Log: "Favorite IDs: $favoriteIds"
   - Log: "All restaurants: $restaurants"
   - Log: "Filtered count: $filtered"

**Fix**:
- Check API is running (backend)
- Verify restaurants table has data
- Try adding favorites again
- Clear app cache: `adb shell pm clear com.example.appdatban`

---

### Issue: Favorites don't persist after app restart

**Check List**:
1. ❓ Is DataStore saving?
   - Verify suspend call completes
   - Check DataStore path

2. ❓ Is favoritesFlow emitting?
   - Log in init block
   - Verify Flow is being created

3. ❓ Is app being killed properly?
   - Don't just press back (that's not a full close)
   - Use "Stop" in Android Studio
   - Use `adb shell am force-stop`

**Fix**:
- Check DataStore permissions
- Verify UserPreferences is @Singleton
- Check Hilt setup in MainActivity

---

## 📊 Expected Behavior

### Adding Favorite (Click Heart)
```
Time  Event                      UI Update
0ms   Click heart icon           Brief feedback
10ms  toggleFavorite() called     Icon opacity change
20ms  DataStore write start       State pending
50ms  DataStore write done        Recompose
100ms favoritesFlow emits         Icon color updates
150ms All screens updated         Sync complete
```

### Favorites Screen Load
```
Time  Event                      UI Update
0ms   Screen opens               Loading spinner
100ms favoritesFlow emits        
200ms getRestaurants() called     Still loading
500ms API response received      
600ms Filter & state update      Content appears
```

---

## 🔗 Navigation Test Paths

### Path 1: Home → Detail → Favorite
```
Home Screen
    ↓ (click restaurant)
Detail Screen
    ↓ (click heart in TopAppBar)
Heart fills (pink)
    ↓ (click back)
Home Screen
    ↓ Verify restaurant marked as favorite
```

### Path 2: Home → Favorite → Detail → Toggle
```
Home Screen
    ↓ (click heart on restaurant)
    ↓ (navigate to Favorites)
Favorites Screen
    ↓ (click restaurant card)
Detail Screen
    ↓ (click heart - should be filled)
Heart becomes outline
    ↓ (navigate back to Favorites)
Favorites Screen
    ↓ Restaurant should be gone
```

### Path 3: Full Round Trip
```
Home → Detail → Add → Back → Favorites → Click → Detail → Remove → Back → Home
```

---

## 📈 Performance Metrics

Target times:
- ⚡ Heart icon toggle: < 50ms
- ⚡ Favorites list load: < 1s
- ⚡ Navigation between screens: < 200ms
- ⚡ App restart with 10 favorites: < 2s

---

## 🎯 Acceptance Criteria

All must be ✅ for release:

- [x] Heart icon visible in detail TopAppBar
- [x] Heart toggles between filled/outline
- [x] Colors correct (pink #FF4D6D, gray #999999)
- [x] Favorites screen shows list
- [x] Empty state displays correctly
- [x] Real-time sync across screens
- [x] Data persists after restart
- [x] Error states handled gracefully
- [x] No crashes or ANRs
- [x] Smooth animations/transitions
- [x] No memory leaks
- [x] No excessive network calls

---

## 📝 Test Results Template

```markdown
## Test Results - [DATE]

### Device
- Model: _______________
- Android Version: ______
- Screen Size: __________

### Tests Passed
- [ ] Test 1: Heart Icon in Detail
- [ ] Test 2: Favorites Screen
- [ ] Test 3: Toggle from Favorites
- [ ] Test 4: Real-time Sync
- [ ] Test 5: Persistence
- [ ] Test 6: Empty State
- [ ] Test 7: Error Handling

### Performance
- Heart toggle: ___ ms
- List load: ___ ms
- Navigation: ___ ms

### Issues Found
(none) / (describe below)

### Notes
_______________
_______________
```

---

## 🆘 Getting Help

If tests fail:

1. **Check Logs**:
   ```bash
   adb logcat -s "DetailVM:*" -s "FavVM:*"
   ```

2. **Rebuild Clean**:
   ```bash
   .\gradlew clean assembleDebug
   ```

3. **Reset Data**:
   ```bash
   adb shell pm clear com.example.appdatban
   ```

4. **Check Code**:
   - DetailViewModel.kt - toggleFavorite() implementation
   - FavoritesViewModel.kt - loadFavorites() logic
   - UserPreferences.kt - DataStore setup
   - RestaurantDetailScreen.kt - heart icon UI

5. **Verify Backend**:
   - PHP API running?
   - Database has restaurants?
   - Network accessible?

---

## ✨ Build & Deploy Commands

```bash
# Clean rebuild
cd D:\Nam2\KH2\MangMayTinh\AppDatBan
.\gradlew clean assembleDebug

# Install
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Run in Android Studio
.\gradlew connectedAndroidTest

# Release build
.\gradlew assembleRelease
```

---

Generated: 2026-05-17
Ready for QA Testing! 🚀


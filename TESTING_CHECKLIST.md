# ✅ INSTALLATION & TESTING CHECKLIST

**Status**: 🟢 Ready  
**Date**: 2024-05-20  
**APK**: 62.18 MB (app/build/outputs/apk/debug/app-debug.apk)

---

## 📋 PRE-INSTALLATION CHECKLIST

- [ ] Phone connected via USB
- [ ] Developer Mode enabled on phone (Settings > About > Build number)
- [ ] USB Debugging enabled (Settings > Developer Options)
- [ ] ADB installed and working (`adb version` returns version)
- [ ] Server PHP running on laptop
- [ ] Same Wi-Fi network (phone + laptop)
- [ ] IP Backend verified: 192.168.0.102

**Verify IP:**
```bash
# On laptop
ipconfig  # Check IPv4 address
curl http://192.168.0.102/backend/health.php  # Should return JSON
```

---

## 🔧 INSTALLATION STEPS

### Option A: Via ADB (Recommended)

```bash
# Step 1: Remove old app
adb uninstall com.example.appdatban

# Step 2: Install new APK
adb install D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk

# Step 3: Verify installation
adb shell pm list packages | grep appdatban
# Should output: package:com.example.appdatban

# Step 4: Launch app
adb shell am start -n com.example.appdatban/.MainActivity
```

**Expected Output:**
```
Success
```

### Option B: Manual Install

1. Connect phone via USB
2. Enable file transfer mode
3. Copy APK to phone: `D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk`
4. Open file manager → Find APK
5. Tap APK → Install
6. Grant permissions if prompted
7. Open app from home screen

---

## 🧪 TESTING PROCEDURE

### Test 1: App Launch
- [ ] App opens without crashing
- [ ] Splash screen appears
- [ ] Welcome/Login screen shows

### Test 2: Login
```
Email: phubao39@gmail.com
Password: (your admin password)
```
- [ ] Login succeeds
- [ ] No errors shown
- [ ] Home screen displays
- [ ] Restaurant list loads

### Test 3: Navigate to Upload Screen
```
Path: Bottom Navigation → Quản lý (or menu icon)
      → Nhà hàng (restaurants)
      → Button "+" or "Thêm nhà hàng"
```
- [ ] Admin screen opens
- [ ] No permission errors
- [ ] "Thêm nhà hàng" form visible

### Test 4: Image Upload (THE KEY TEST!)

**Steps:**
1. Tap "Chọn ảnh từ máy"
2. Select image from gallery
3. Wait for upload (progress indicator)

**Expected Results:**
- [ ] Image preview displays immediately
- [ ] **NO HTTP 401 ERROR** ⭐ (This was the bug!)
- [ ] Upload completes
- [ ] No red error message
- [ ] Can proceed to fill other fields

### Test 5: Complete Restaurant Form

```
Fill all fields:
- Tên nhà hàng: Test Restaurant
- Địa chỉ: Test Address
- Quận/Khu vực: Hải Châu
- Số điện thoại: 0123456789
- Giờ mở cửa: 10:00
- Giờ đóng cửa: 22:00
- Số lượng bàn: 5
- Mô tả: (optional)
```
- [ ] All fields editable
- [ ] Image still showing
- [ ] No validation errors

### Test 6: Submit Form
- [ ] Tap "Lưu nhà hàng"
- [ ] Loading indicator appears
- [ ] Form submits successfully
- [ ] Success message shown: "Đã thêm nhà hàng"
- [ ] Return to restaurant list
- [ ] New restaurant appears in list

---

## 📊 SUCCESS CRITERIA

All these must be **✅ YES**:

- [ ] APK installed successfully
- [ ] App runs without crashes
- [ ] Can login with admin account
- [ ] Image upload with **NO 401 ERROR**
- [ ] Image preview displays
- [ ] Can complete restaurant form
- [ ] Restaurant added successfully
- [ ] New restaurant visible in list

---

## 🐛 COMMON ISSUES & FIXES

### Issue 1: "App keeps crashing on launch"
```
Fix:
adb shell pm clear com.example.appdatban
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Issue 2: "Can't connect to backend"
```
Check:
1. adb shell ping 192.168.0.102
2. curl http://192.168.0.102/backend/health.php
3. Verify server PHP is running
```

### Issue 3: "HTTP 401 still appearing"
```
Check:
adb logcat | grep AdminRepository
# Look for: "Using token:" (good) or "Token is empty" (bad)
# If empty: Logout → Login again
```

### Issue 4: "Image not uploading after selecting"
```
Check:
1. Are you on same Wi-Fi?
2. Is storage writable on phone?
3. Try different image file
4. Check server uploads folder exists
```

---

## 📱 LOGCAT MONITORING

Open terminal and watch logs in real-time:

```bash
# Watch for upload-related messages
adb logcat | grep -E "uploadImage|AdminRepository|401"

# Expected SUCCESS logs:
# AdminRepository: ✅ Using token: abc123...xyz
# upload response: success=true

# Expected ERROR logs (first attempt):
# AdminRepository: ❌ Token is empty
# Will retry after 500ms...
# (then second attempt succeeds)
```

---

## 📊 TEST RESULTS TEMPLATE

When testing, fill this out:

```
═══════════════════════════════════════════════════
TEST RESULT REPORT
═══════════════════════════════════════════════════

Date: ________
Tester: ______
Device: ______
Android Version: ____

Test 1: App Launch
  Result: [ ] PASS [ ] FAIL
  Notes: _________________

Test 2: Login
  Result: [ ] PASS [ ] FAIL
  Email: phubao39@gmail.com
  Notes: _________________

Test 3: Navigate to Upload
  Result: [ ] PASS [ ] FAIL
  Notes: _________________

Test 4: IMAGE UPLOAD ⭐⭐⭐
  Result: [ ] PASS [ ] FAIL
  HTTP Status: _______
  Error?: [ ] YES [ ] NO
  Notes: _________________

Test 5: Complete Form
  Result: [ ] PASS [ ] FAIL
  Notes: _________________

Test 6: Submit Restaurant
  Result: [ ] PASS [ ] FAIL
  Notes: _________________

═══════════════════════════════════════════════════
OVERALL RESULT:
[ ] ALL TESTS PASSED ✅
[ ] SOME TESTS FAILED ❌

If failed, describe issue:
_____________________________
_____________________________

═══════════════════════════════════════════════════
```

---

## 🆘 DEBUGGING COMMANDS

### View Logs
```bash
# Real-time logs
adb logcat

# Filter by app
adb logcat | grep -i "appdatban\|uploadimage\|401"

# Save logs to file
adb logcat > logs.txt
```

### Test Network
```bash
# Ping server
adb shell ping 192.168.0.102

# Check DNS
adb shell nslookup 192.168.0.102
```

### App Info
```bash
# Check installed version
adb shell dumpsys package com.example.appdatban | grep version

# Get app data
adb shell pm dump com.example.appdatban

# Clear data
adb shell pm clear com.example.appdatban
```

### Screenshot
```bash
# Take screenshot
adb shell screencap /sdcard/Screenshot.png

# Pull to computer
adb pull /sdcard/Screenshot.png .
```

---

## 📞 NEED HELP?

### For Quick Overview
→ Read: `QUICK_REFERENCE_UPLOAD_FIX.md` (2 min)

### For Testing Guide
→ Read: `INSTALL_AND_TEST_GUIDE.md` (10 min)

### For Technical Details
→ Read: `DETAILED_FIX_EXPLANATION.md` (15 min)

### For Troubleshooting
→ Read: `INSTALL_AND_TEST_GUIDE.md` Section 6

---

## ✅ FINAL CHECKLIST

Before declaring "Success":

- [ ] All 6 tests passed
- [ ] No 401 errors
- [ ] Image uploaded successfully
- [ ] Restaurant added to database
- [ ] No crashes or exceptions
- [ ] Logcat shows "✅ Using token" message
- [ ] Ready to deploy to production

---

## 🎉 COMPLETION

Once all tests pass:

1. ✅ Document test results
2. ✅ Take screenshot (optional)
3. ✅ Note any improvements/issues
4. ✅ Ready for production deployment

---

**Status**: 🟢 READY FOR TESTING  
**APK**: Ready at `app/build/outputs/apk/debug/app-debug.apk`  
**Next**: Follow installation steps above

Good luck! 🚀


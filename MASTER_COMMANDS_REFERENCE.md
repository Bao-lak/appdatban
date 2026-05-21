# 🎯 MASTER COMMANDS REFERENCE

**Quick access to all commands you need for testing & debugging**

---

## 📱 INSTALLATION COMMANDS

### Install APK
```bash
# Remove old app
adb uninstall com.example.appdatban

# Install new APK
adb install D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk

# Verify
adb shell pm list packages | grep appdatban
```

### Launch App
```bash
# Start app
adb shell am start -n com.example.appdatban/.MainActivity

# Or just tap icon on phone
```

### Clear & Reinstall
```bash
# Clear all data
adb shell pm clear com.example.appdatban

# Uninstall
adb uninstall com.example.appdatban

# Reinstall
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 📊 LOGGING COMMANDS

### Watch Logs Live
```bash
# All logs (verbose)
adb logcat

# Just app logs
adb logcat | grep -i "appdatban\|uploadimage"

# Token-related logs (KEY!)
adb logcat | grep -i "token\|401\|auth"

# Admin repo logs
adb logcat | grep "AdminRepository"

# With timestamps
adb logcat -v threadtime | grep "AdminRepository"
```

### Save Logs to File
```bash
# Save all logs
adb logcat > logs.txt

# Save for 10 seconds
adb logcat -c && sleep 10 && adb logcat > logs.txt

# Real-time with tail
adb logcat | tee logs.txt
```

### Clear Logs
```bash
adb logcat -c
```

---

## 🌐 NETWORK COMMANDS

### Test Server Connectivity
```bash
# Ping server
adb shell ping 192.168.0.102

# Ping with count (stop after 5)
adb shell ping -c 5 192.168.0.102

# Check DNS
adb shell nslookup 192.168.0.102

# Detailed network info
adb shell ifconfig
```

### Test Backend Endpoint
```bash
# From laptop - test server is up
curl http://192.168.0.102/backend/health.php

# From phone (via adb)
adb shell curl http://192.168.0.102/backend/health.php

# Expected result:
# {"success": true}
```

### Test Image Upload Endpoint
```bash
# Check if upload endpoint exists
curl -X OPTIONS http://192.168.0.102/backend/admin_upload_image.php
```

---

## 💾 FILE COMMANDS

### APK Location
```bash
# Find APK
ls -la D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk

# Check size
ls -lh app\build\outputs\apk\debug\app-debug.apk

# Size in MB
(Get-Item "app\build\outputs\apk\debug\app-debug.apk").Length / 1MB
```

### App Data on Phone
```bash
# List app files
adb shell ls -la /data/data/com.example.appdatban/

# View app preferences
adb shell cat /data/data/com.example.appdatban/shared_prefs/

# Pull files to computer
adb pull /data/data/com.example.appdatban/ ./app_data/
```

### Screenshots
```bash
# Take screenshot on phone
adb shell screencap /sdcard/Screenshot.png

# Pull to computer
adb pull /sdcard/Screenshot.png ./screenshot.png

# Take and save in one command
adb shell screencap -p /sdcard/screen.png; adb pull /sdcard/screen.png ./screen.png
```

---

## 🔍 APP DEBUGGING COMMANDS

### Package Info
```bash
# Get version
adb shell dumpsys package com.example.appdatban | grep version

# Get all package info
adb shell pm dump com.example.appdatban

# Check installation
adb shell pm get-app-link com.example.appdatban
```

### App Management
```bash
# Start app
adb shell am start -n com.example.appdatban/.MainActivity

# Stop app
adb shell am force-stop com.example.appdatban

# Clear cache
adb shell pm clear com.example.appdatban

# Uninstall
adb uninstall com.example.appdatban

# List all installed apps
adb shell pm list packages | grep appdatban
```

### Runtime Info
```bash
# App memory usage
adb shell dumpsys meminfo com.example.appdatban

# App processes
adb shell ps | grep appdatban

# App services
adb shell dumpsys package com.example.appdatban
```

---

## 🛠️ BUILD COMMANDS

### Gradle Commands
```bash
# Clean build
./gradlew clean build

# Build without daemon
./gradlew build --no-daemon

# Build with output
./gradlew build -i

# Check dependencies
./gradlew dependencies

# Task list
./gradlew tasks
```

### APK Output
```bash
# List APK files
ls -la app/build/outputs/apk/

# Find debug APK
find app/build -name "*debug*.apk"

# Find all APKs
find app/build -name "*.apk"
```

---

## 🔐 DATABASE COMMANDS

### Check User in Database
```bash
# On laptop (if MySQL installed)
mysql -u root appdatban
> SELECT id, email, token, role FROM users WHERE email='phubao39@gmail.com';

# Expected output:
# id | email | token | role
# 1  | phubao39@... | abc123...xyz | admin

# Check token length (should be ~40 chars)
> SELECT LENGTH(token) FROM users WHERE email='phubao39@gmail.com';
```

### Check Uploads
```bash
# List uploaded images
ls -la D:\xampp\htdocs\backend\uploads\

# Check folder permissions
icacls D:\xampp\htdocs\backend\uploads\

# Create uploads folder if missing
mkdir D:\xampp\htdocs\backend\uploads\
icacls D:\xampp\htdocs\backend\uploads\ /grant Everyone:F
```

---

## 📝 SERVER LOGS

### Apache Error Log
```bash
# Windows XAMPP
tail -f C:\xampp\apache\logs\error.log

# Watch for [appdatban] entries
tail -f C:\xampp\apache\logs\error.log | grep appdatban
```

### MySQL Log
```bash
# Check MySQL logs
tail -f C:\xampp\mysql\data\
```

---

## 🧪 CURL TESTING

### Health Check
```bash
curl http://192.168.0.102/backend/health.php
```

### List Restaurants
```bash
curl http://192.168.0.102/backend/restaurants.php
```

### Login (Test Token)
```bash
curl -X POST http://192.168.0.102/backend/login.php \
  -H "Content-Type: application/json" \
  -d '{"email":"phubao39@gmail.com","password":"your_password"}'
```

### Upload Image (with token)
```bash
curl -X POST http://192.168.0.102/backend/admin_upload_image.php \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -F "image=@path/to/image.jpg"
```

---

## 🎯 QUICK TROUBLESHOOTING

### "HTTP 401" Error
```bash
# Check if token is being sent
adb logcat | grep "Using token"

# If empty:
# 1. Logout → Login again
# 2. Wait 2 seconds
# 3. Try upload again

# Check server log
tail -f C:\xampp\apache\logs\error.log | grep token
```

### "Can't connect to server"
```bash
# Test network
adb shell ping 192.168.0.102

# Test endpoint
curl http://192.168.0.102/backend/health.php

# Check server running
# On laptop: Start Apache in XAMPP
```

### "App crashes on upload"
```bash
# Check logcat
adb logcat | grep -i "crash\|exception"

# Clear app data
adb shell pm clear com.example.appdatban

# Reinstall APK
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 📊 FULL TEST FLOW

```bash
# 1. Prepare
adb logcat -c
adb shell pm clear com.example.appdatban

# 2. Install
adb uninstall com.example.appdatban
adb install D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk

# 3. Launch
adb shell am start -n com.example.appdatban/.MainActivity

# 4. Monitor
adb logcat | grep -E "AdminRepository|uploadImage|401"

# 5. Test (manually on phone)
# - Login
# - Navigate to add restaurant
# - Select image
# - Check logcat for success

# 6. Verify
# - Check server logs
# - Check uploads folder
# - Verify image saved
```

---

## 🎓 COMMON LOG MESSAGES

### Success ✅
```
AdminRepository: ✅ Using token: abc123...xyz for user 1
upload response: success=true, image_url=http://...
```

### Error ❌
```
AdminRepository: ❌ Token is empty after wait
401 Unauthorized: Thiếu hoặc sai token
```

### Retry 🔄
```
AdminRepository: Retrying upload after token delay...
AdminRepository: ✅ Using token: (second attempt)
```

---

## 📞 COMMAND CHEAT SHEET

| Task | Command |
|------|---------|
| Install APK | `adb install app-debug.apk` |
| View Logs | `adb logcat \| grep AdminRepository` |
| Test Network | `adb shell ping 192.168.0.102` |
| Clear App | `adb shell pm clear com.example.appdatban` |
| Check Version | `adb dumpsys package com.example.appdatban` |
| Take Screenshot | `adb shell screencap -p /sdcard/screen.png` |
| Health Check | `curl http://192.168.0.102/backend/health.php` |
| View Uploads | `ls C:\xampp\htdocs\backend\uploads\` |

---

## 🚀 QUICK START (Copy-Paste)

```bash
# One-line install (PowerShell)
adb uninstall com.example.appdatban; adb install "D:\Nam2\KH2\MangMayTinh\AppDatBan\app\build\outputs\apk\debug\app-debug.apk"

# One-line monitoring
adb logcat -c; adb logcat | grep -E "AdminRepository|401|Using token"

# One-line troubleshoot
adb shell ping 192.168.0.102; curl http://192.168.0.102/backend/health.php
```

---

**Bookmark this file for quick reference during testing!** 📌

Last updated: 2024-05-20


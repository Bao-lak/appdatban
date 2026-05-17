#!/bin/bash
# 🚀 QUICK REFERENCE - Common Commands for AppDatBan

## 📱 ANDROID COMMANDS

# Build APK
./gradlew build

# Build Release APK
./gradlew assembleRelease

# Install on device
adb install app/build/outputs/apk/debug/app-debug.apk

# Uninstall
adb uninstall com.example.appdatban

# Clear app data
adb shell pm clear com.example.appdatban

# View logs
adb logcat | grep appdatban

# Filter by tags
adb logcat | grep -E "Token|OkHttp|AdminRepository"

# Save logs to file
adb logcat | grep appdatban > app_logs.txt

# View live profiling
adb shell am start -n com.example.appdatban/.MainActivity

## 🗄️ DATABASE COMMANDS

# Import schema
mysql -u root < backend/schema.sql

# Verify database
mysql appdatban -e "SHOW TABLES;"

# Check users table
mysql appdatban -e "DESC users;"

# View users
mysql appdatban -e "SELECT id, email, role, token FROM users;"

# View restaurants
mysql appdatban -e "SELECT id, name, status FROM restaurants;"

# View bookings
mysql appdatban -e "SELECT id, customer_name, booking_date, status FROM bookings;"

# Create admin user
mysql appdatban -e "INSERT INTO users (full_name, email, password_hash, role) VALUES ('Admin', 'admin@test.com', '\$(password_hash('admin123', PASSWORD_BCRYPT))', 'admin');"

# Backup database
mysqldump -u root appdatban > backup.sql

# Restore database
mysql -u root appdatban < backup.sql

## 🧪 TESTING COMMANDS

# Check backend
python check_backend.py 192.168.0.100

# Test token workflow
python test_token.py http://192.168.0.100/backend

# Test API with curl
curl http://192.168.0.100/backend/health.php
curl http://192.168.0.100/backend/restaurants.php | jq .

# Test login
curl -X POST http://192.168.0.100/backend/login.php \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@test.com","password":"admin123"}' | jq .

# Test admin API with token
TOKEN="<token_from_login>"
curl -H "Authorization: Bearer $TOKEN" \
  http://192.168.0.100/backend/admin_restaurants.php | jq .

# Test with query param
curl "http://192.168.0.100/backend/admin_restaurants.php?token=$TOKEN" | jq .

## 🔍 DEBUGGING COMMANDS

# Check PHP version
php -v

# Check PHP extensions
php -m | grep -E "pdo|mysql|curl"

# Test database connection
php -r "
try {
  \$pdo = new PDO('mysql:host=127.0.0.1;dbname=appdatban', 'root', '');
  echo 'Database connection OK';
} catch (Exception \$e) {
  echo 'Error: ' . \$e->getMessage();
}
"

# Check Apache status
sudo service apache2 status
sudo service apache2 restart

# Check PHP-FPM status
sudo service php-fpm status

# View Apache error log
tail -f /var/log/apache2/error.log | grep appdatban

# View PHP error log
tail -f /var/log/php-fpm.log | grep appdatban

# Test network connectivity
ping 192.168.0.100
curl -v http://192.168.0.100/backend/health.php

## 🛠️ BUILD & DEPLOY

# Full clean build
./gradlew clean && ./gradlew build

# Build specific variant
./gradlew assembleDebug
./gradlew assembleRelease

# Check build errors
./gradlew build 2>&1 | grep -E "error|warning"

# Run tests
./gradlew test

# Lint check
./gradlew lint

# Generate APK signature
jarsigner -verify -verbose app-release.apk

## 📊 MONITORING

# Real-time logcat with colors
adb logcat -v color | grep appdatban

# Logcat with timestamps
adb logcat -v time | grep appdatban

# Monitor specific process
adb logcat | grep "com.example.appdatban"

# Check app memory usage
adb shell dumpsys meminfo com.example.appdatban

# Monitor network traffic
adb shell netstat | grep 192.168

## 🔐 SECURITY

# Generate secure password hash
php -r "echo password_hash('password123', PASSWORD_BCRYPT);"

# Verify password
php -r "
\$hash = 'HASH_FROM_DB';
\$password = 'password123';
echo password_verify(\$password, \$hash) ? 'Valid' : 'Invalid';
"

# Generate random token
php -r "echo bin2hex(random_bytes(24));"

## 📁 FILE MANAGEMENT

# List APK files
ls -lh app/build/outputs/apk/debug/
ls -lh app/build/outputs/apk/release/

# Find build files
find app/build -name "*.apk" -type f

# Clean build artifacts
rm -rf app/build/

# Remove unused files
./gradlew clean

# Check file sizes
du -sh app/build/outputs/apk/debug/app-debug.apk

## 💡 USEFUL ALIASES

# Add to ~/.bashrc or ~/.zshrc
alias build-apk='./gradlew build && adb install -r app/build/outputs/apk/debug/app-debug.apk'
alias logs='adb logcat | grep appdatban'
alias test-backend='python check_backend.py 192.168.0.100'
alias test-token='python test_token.py http://192.168.0.100/backend'
alias db='mysql appdatban'
alias mysql-status='mysql -e "SELECT VERSION();"'

## 🚨 QUICK FIXES

# App crashes on startup
adb shell pm clear com.example.appdatban

# Token always invalid
# Check: AuthRepository line ~52 has delay(100)
# Check: logcat shows "Verified saved session: token=..."

# Admin access 401 error
# Check: gradle.properties has correct API_BASE_URL
# Check: logcat shows "Using token:..."
# Check: backend error log for token validation

# Database connection error
mysql appdatban -e "SELECT 1;"

# Backend not responding
curl http://192.168.0.100/backend/health.php

# Build fails with gradle error
./gradlew clean
rm -rf .gradle/
./gradlew build

---

## 📖 Documentation Files

Quick Links:
- FIX_SUMMARY.md - Overview of all fixes
- TOKEN_FIX_SUMMARY.md - Token fix details
- TROUBLESHOOTING.md - Debug guide
- DEPLOYMENT_GUIDE.md - Setup checklist
- README_COMPLETE.md - Project status

## 🎯 Common Workflows

### First Time Setup
1. mysql -u root < backend/schema.sql
2. Create admin user (see DATABASE COMMANDS)
3. Update gradle.properties with IP
4. ./gradlew build
5. adb install app/build/outputs/apk/debug/app-debug.apk
6. Test with: python test_token.py http://<IP>/backend

### Daily Development
1. adb logcat | grep appdatban    (watch logs)
2. ./gradlew build                 (build)
3. adb install -r app-debug.apk   (deploy)
4. Test features in app

### Before Production Deploy
1. ./gradlew assembleRelease       (build release)
2. Test all features thoroughly
3. python test_token.py            (verify API)
4. Check database backup
5. Remove debug logging (optional)
6. Deploy app-release.apk

---

**Last Updated:** May 12, 2026
**Status:** Ready for Production

For detailed help, see documentation files in project root.


#!/usr/bin/env python3
"""
Script kiểm tra kết nối tới backend API
Sử dụng: python check_backend.py <IP_ADDRESS>
Ví dụ: python check_backend.py 192.168.0.100
"""

import sys
import requests
import json
from typing import Optional

def check_backend(ip: str, port: int = 80) -> bool:
    """Kiểm tra xem backend có chạy không"""
    base_url = f"http://{ip}:{port}/backend"

    print(f"🔍 Checking backend at {base_url}...")

    try:
        # 1. Check health endpoint
        print("\n1️⃣  Health check...")
        resp = requests.get(f"{base_url}/health.php", timeout=5)
        print(f"   Status: {resp.status_code}")
        print(f"   Response: {resp.text[:200]}")

        if resp.status_code != 200:
            print("   ❌ Health check failed!")
            return False

        # 2. Test login with invalid creds (should return 401, not 500)
        print("\n2️⃣  Login endpoint test...")
        resp = requests.post(
            f"{base_url}/login.php",
            json={"email": "test@test.com", "password": "wrong"},
            timeout=5
        )
        print(f"   Status: {resp.status_code}")
        print(f"   Response: {resp.json()}")

        if resp.status_code not in [200, 401]:
            print(f"   ⚠️  Unexpected status {resp.status_code}")

        # 3. Test admin endpoint (should fail with 401 token error, not 500)
        print("\n3️⃣  Admin restaurants endpoint test...")
        resp = requests.get(
            f"{base_url}/admin_restaurants.php",
            timeout=5
        )
        print(f"   Status: {resp.status_code}")
        print(f"   Response: {resp.json()}")

        if resp.status_code == 401:
            print("   ✅ Correctly returns 401 (missing token)")
        elif resp.status_code == 500:
            print("   ❌ Returns 500 (internal server error)")

        # 4. Test restaurants endpoint (public, should work)
        print("\n4️⃣  Public restaurants endpoint test...")
        resp = requests.get(
            f"{base_url}/restaurants.php",
            timeout=5
        )
        print(f"   Status: {resp.status_code}")
        data = resp.json()
        if isinstance(data, list):
            print(f"   ✅ Got {len(data)} restaurants")
        else:
            print(f"   Response: {str(data)[:200]}")

        print("\n✅ Backend is working!")
        return True

    except requests.ConnectionError:
        print(f"❌ Cannot connect to {base_url}")
        print("   Make sure:")
        print("   - Backend server is running")
        print("   - IP address is correct")
        print("   - Firewall allows HTTP (port 80)")
        return False
    except requests.Timeout:
        print(f"❌ Timeout connecting to {base_url}")
        return False
    except Exception as e:
        print(f"❌ Error: {e}")
        return False

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python check_backend.py <IP_ADDRESS> [PORT]")
        print("Example: python check_backend.py 192.168.0.100")
        print("         python check_backend.py 192.168.0.100 8080")
        sys.exit(1)

    ip = sys.argv[1]
    port = int(sys.argv[2]) if len(sys.argv) > 2 else 80

    success = check_backend(ip, port)
    sys.exit(0 if success else 1)


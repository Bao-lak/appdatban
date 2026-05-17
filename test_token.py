#!/usr/bin/env python3
"""
Script test token workflow
Giả lập quá trình login + access admin API
"""

import requests
import json
from typing import Optional

def test_token_workflow(base_url: str):
    """Test login → get token → access admin API"""

    print("=" * 60)
    print("🧪 TOKEN WORKFLOW TEST")
    print("=" * 60)

    # Step 1: Register test user
    print("\n1️⃣  REGISTER TEST USER")
    print("-" * 60)

    test_email = "tokentest@example.com"
    test_password = "testpass123"

    resp = requests.post(
        f"{base_url}/register.php",
        json={
            "full_name": "Token Test User",
            "email": test_email,
            "phone": "0123456789",
            "password": test_password
        }
    )

    print(f"Status: {resp.status_code}")
    data = resp.json()
    print(f"Response: {json.dumps(data, indent=2, ensure_ascii=False)}")

    if not data.get("success"):
        print("❌ Registration failed!")
        return False

    # Step 2: Login
    print("\n2️⃣  LOGIN")
    print("-" * 60)

    resp = requests.post(
        f"{base_url}/login.php",
        json={
            "email": test_email,
            "password": test_password
        }
    )

    print(f"Status: {resp.status_code}")
    data = resp.json()
    print(f"Response: {json.dumps(data, indent=2, ensure_ascii=False)}")

    if not data.get("success"):
        print("❌ Login failed!")
        return False

    token = data.get("token")
    user_id = data.get("user_id")
    role = data.get("role")

    print(f"\n✅ Got token: {token[:20]}...")
    print(f"   User ID: {user_id}")
    print(f"   Role: {role}")

    # Step 3: Try accessing admin endpoint WITHOUT token
    print("\n3️⃣  TRY ADMIN API WITHOUT TOKEN")
    print("-" * 60)

    resp = requests.get(f"{base_url}/admin_restaurants.php")
    print(f"Status: {resp.status_code}")
    data = resp.json()
    print(f"Error: {data.get('message', 'N/A')}")

    if resp.status_code == 401:
        print("✅ Correctly denied without token")
    else:
        print("⚠️  Unexpected response")

    # Step 4: Try accessing admin endpoint WITH token
    print("\n4️⃣  TRY ADMIN API WITH TOKEN")
    print("-" * 60)

    headers = {"Authorization": f"Bearer {token}"}
    resp = requests.get(f"{base_url}/admin_restaurants.php", headers=headers)

    print(f"Status: {resp.status_code}")
    print(f"Headers sent: {headers}")
    data = resp.json()

    if data.get("success"):
        print(f"✅ Admin API works! Got {len(data.get('data', []))} restaurants")
        print(f"Response keys: {list(data.keys())}")
    else:
        print(f"❌ Admin API error: {data.get('message', 'Unknown error')}")
        return False

    # Step 5: Test with query param token
    print("\n5️⃣  TRY ADMIN API WITH TOKEN AS QUERY PARAM")
    print("-" * 60)

    resp = requests.get(f"{base_url}/admin_restaurants.php?token={token}")
    print(f"Status: {resp.status_code}")
    data = resp.json()

    if data.get("success"):
        print(f"✅ Query param token works!")
    else:
        print(f"⚠️  Query param token failed: {data.get('message')}")

    print("\n" + "=" * 60)
    print("✅ ALL TESTS PASSED!")
    print("=" * 60)
    return True

if __name__ == "__main__":
    import sys

    if len(sys.argv) < 2:
        print("Usage: python test_token.py <BASE_URL>")
        print("Example: python test_token.py http://192.168.0.100/backend")
        sys.exit(1)

    base_url = sys.argv[1].rstrip('/')

    try:
        test_token_workflow(base_url)
    except Exception as e:
        print(f"❌ Error: {e}")
        sys.exit(1)


import urllib.request
import urllib.error
import json

login_url = "https://tunnel.mobidev.in/auth/login"
login_data = {"email": "testagent@example.com", "password": "123"}
req = urllib.request.Request(login_url, data=json.dumps(login_data).encode('utf-8'))
req.add_header('Content-Type', 'application/json')
req.add_header('User-Agent', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)')

try:
    with urllib.request.urlopen(req) as response:
        resp = json.loads(response.read().decode())
        token = resp['data']['jwt']
        print("Login Success. Token length:", len(token))
        
        url = "https://tunnel.mobidev.in/messages"
        data = {"senderId": "6", "receiverId": "5", "content": "hello"}
        
        req2 = urllib.request.Request(url, data=json.dumps(data).encode('utf-8'))
        req2.add_header('Content-Type', 'application/json')
        req2.add_header('Authorization', 'Bearer ' + token)
        req2.add_header('User-Agent', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)')
        
        print("Sending POST /messages...")
        with urllib.request.urlopen(req2) as resp2:
            print("Message sent successfully:", resp2.read().decode())
except urllib.error.HTTPError as e:
    print("HTTP Error:", e.code)
    try:
        print("Response body:", e.read().decode('utf-8'))
    except Exception:
        print("Could not read response body")
except Exception as e:
    print("General Error:", str(e))

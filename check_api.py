import urllib.request
import traceback

try:
    resp = urllib.request.urlopen('http://localhost:8080/api/report/test-org', timeout=10)
    print('status:', resp.status)
    print(resp.read().decode())
except Exception:
    traceback.print_exc()

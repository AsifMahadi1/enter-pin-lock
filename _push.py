import re, json, urllib.request, base64, subprocess, sys

cred = open('_cred.txt').read().strip()
m = re.match(r'https://([^:]+):([^@]+)@github\.com', cred)
token = m.group(2)
REPO = "AsifMahadi1/enter-pin-lock"
BASE = "https://api.github.com/repos/" + REPO
HDR = {'Authorization': 'token ' + token, 'User-Agent': 'pico', 'Content-Type': 'application/json'}

def api(path, method='GET', body=None):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, method=method, headers=HDR)
    try:
        r = urllib.request.urlopen(req, timeout=60)
        return r.status, json.load(r)
    except Exception as e:
        try:
            return e.code, json.load(e)
        except Exception:
            return getattr(e, 'code', '?'), str(e)

# 1. Create repo
body = json.dumps({"name": "enter-pin-lock", "private": True, "auto_init": False}).encode()
req = urllib.request.Request('https://api.github.com/user/repos', data=body, method='POST',
    headers={'Authorization': 'token ' + token, 'User-Agent': 'pico', 'Content-Type': 'application/json'})
try:
    r = urllib.request.urlopen(req, timeout=30)
    print("repo created:", json.load(r)['full_name'])
except Exception as e:
    print("repo create:", e, getattr(e, 'code', ''))

# 2. Push files via Contents API
files = subprocess.check_output(['git', 'ls-tree', '-r', '--name-only', 'HEAD']).decode().splitlines()
print("files:", len(files))
ok = 0
for f in files:
    content = subprocess.check_output(['git', 'show', 'HEAD:' + f])
    b64 = base64.b64encode(content).decode()
    body = {"message": "add " + f, "content": b64}
    st, rb = api('/contents/' + urllib.request.quote(f), 'PUT', body)
    if st not in (200, 201):
        print("FAIL", f, st, rb)
        sys.exit(1)
    ok += 1
print("pushed:", ok, "/", len(files))
print("DONE")

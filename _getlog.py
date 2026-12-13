import re, json, urllib.request, base64

cred = open('_cred.txt').read().strip()
m = re.match(r'https://([^:]+):([^@]+)@github\.com', cred)
token = m.group(2)
REPO = "AsifMahadi1/enter-pin-lock"
HDR = {'Authorization': 'token ' + token, 'User-Agent': 'pico'}

def api(p):
    req = urllib.request.Request('https://api.github.com/repos/' + REPO + p, headers=HDR)
    return json.load(urllib.request.urlopen(req, timeout=60))

# look for build.log in the repo
try:
    r = api('/contents/build.log')
    data = base64.b64decode(r['content'])
    open('build.log', 'wb').write(data)
    print('build.log found, size', len(data))
except Exception as e:
    print('no build.log in repo:', e)

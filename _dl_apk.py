import re, json, urllib.request

cred = open('_cred.txt').read().strip()
m = re.match(r'https://([^:]+):([^@]+)@github\.com', cred)
token = m.group(2)
REPO = "AsifMahadi1/enter-pin-lock"
HDR = {'Authorization': 'token ' + token, 'User-Agent': 'pico'}

def api(p):
    req = urllib.request.Request('https://api.github.com/repos/' + REPO + p, headers=HDR)
    return json.load(urllib.request.urlopen(req, timeout=60))

rels = api('/releases?per_page=20')
print('recent releases:')
for r in rels:
    names = [a['name'] for a in r['assets']]
    print(' ', r['tag_name'], '->', names)

# find the newest build-* release with an apk
for r in rels:
    if r['tag_name'].startswith('build-'):
        apk = [a for a in r['assets'] if a['name'].endswith('.apk')]
        if apk:
            a = apk[0]
            print('picking', r['tag_name'], a['name'], a['size'])
            req = urllib.request.Request(a['url'], headers={
                'Authorization': 'token ' + token, 'User-Agent': 'pico',
                'Accept': 'application/octet-stream'})
            data = urllib.request.urlopen(req, timeout=180).read()
            open('HUSH-v8.apk', 'wb').write(data)
            print('downloaded', len(data), 'bytes')
            break

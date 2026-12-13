import re, json, urllib.request, zipfile, io

cred = open('_cred.txt').read().strip()
m = re.match(r'https://([^:]+):([^@]+)@github\.com', cred)
token = m.group(2)
REPO = "AsifMahadi1/enter-pin-lock"
HDR = {'Authorization': 'token ' + token, 'User-Agent': 'pico'}

def api(p):
    req = urllib.request.Request('https://api.github.com/repos/' + REPO + p, headers=HDR)
    return json.load(urllib.request.urlopen(req, timeout=60))

runs = api('/actions/runs?per_page=1')['workflow_runs'][0]
rid = runs['id']
jobs = api('/actions/runs/%d/jobs' % rid)['jobs']
jid = jobs[0]['id']
req = urllib.request.Request(
    'https://api.github.com/repos/%s/actions/jobs/%d/logs' % (REPO, jid), headers=HDR)
data = urllib.request.urlopen(req, timeout=120).read()
open('/tmp/joblog.zip', 'wb').write(data)
z = zipfile.ZipFile(io.BytesIO(data))
txt = ''
for n in z.namelist():
    txt += z.read(n).decode('utf-8', 'replace')
lines = txt.splitlines()
# print lines around errors
for i, l in enumerate(lines):
    if re.search(r'(?i)\b(error|e: |FAILURE|failed|what went wrong|Execution failed)', l):
        print(l[:300])

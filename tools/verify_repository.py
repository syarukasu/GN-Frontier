"""Check staged sources and all reachable history before uploading."""
import json
import re
import subprocess
from pathlib import PurePosixPath
from project import ROOT, check
from inventory import inventory

check()
inventory()
git = ['git', '-C', str(ROOT)]
objects = {}
files = []
for row in subprocess.check_output(git + ['ls-files', '--stage', '-z']).split(b'\0'):
    if not row:
        continue
    metadata, name = row.split(b'\t', 1)
    _, oid, stage = metadata.split()
    if stage != b'0':
        raise SystemExit('Resolve merge conflicts before uploading')
    name = name.decode('utf-8')
    objects[oid.decode()] = name
    files.append(name)
for row in subprocess.check_output(git + ['rev-list', '--objects', '--all']).splitlines():
    parts = row.split(b' ', 1)
    if len(parts) == 2:
        objects.setdefault(parts[0].decode(), parts[1].decode('utf-8'))
findings = []
credential = re.compile(r'gh[pousr]_[A-Za-z0-9]{25,}|github_pat_[A-Za-z0-9_]{25,}|-----BEGIN [A-Z ]*PRIVATE KEY-----|(?:accessToken|refreshToken)\s*[=:]\s*"[A-Za-z0-9]{20,}')
personal_path = re.compile(r'(?i)(?:[A-Z]:[/\\]+|/)(?:Users[/\\]+|home/(?!runner\b))[^/\\\s"\']+')
process = subprocess.Popen(git + ['cat-file', '--batch'], stdin=subprocess.PIPE, stdout=subprocess.PIPE)
blobs = 0
for oid, name in objects.items():
    process.stdin.write((oid + '\n').encode())
    process.stdin.flush()
    header = process.stdout.readline().split()
    data = process.stdout.read(int(header[2]))
    process.stdout.read(1)
    if header[1] != b'blob':
        continue
    blobs += 1
    path = PurePosixPath(name)
    if any(part in {'saves', 'logs', 'backups', 'revisions', '.cache'} for part in path.parts):
        findings.append((name, 'private/generated directory'))
    if path.name in {'accounts.json', 'servers.dat', 'session.lock'} or path.name.startswith('.env'):
        findings.append((name, 'private file'))
    if len(data) > 10 * 1024 * 1024:
        findings.append((name, 'large generated file'))
    if path.suffix in {'.jar', '.png', '.nbt'}:
        continue
    text = data.decode('utf-8-sig', errors='replace')
    if credential.search(text):
        findings.append((name, 'possible credential in source/history'))
    if personal_path.search(text):
        findings.append((name, 'personal filesystem path in source/history'))
process.stdin.close()
process.wait()
if findings:
    raise SystemExit(json.dumps(sorted(set(findings)), ensure_ascii=False))
ledger = json.loads((ROOT / 'pack/modification-id-register.json').read_text('utf-8'))
ids = [row['id'] for row in ledger['entries']]
assert len(ids) == len(set(ids))
assert ledger['next_sequence'] == 1 + max(int(value.removeprefix('GN-')) for value in ids)

for row in ledger['entries']:
    references = row.get('implementation', []) + [row[key] for key in ('source_evidence', 'verification', 'implementation_plan') if key in row]
    for reference in references:
        path, _, fragment = reference.partition('#')
        target = ROOT / path
        assert target.is_file() and target.resolve().is_relative_to(ROOT), (row['id'], reference)
        if fragment:
            body = target.read_text('utf-8')
            if re.fullmatch(r'L[1-9]\d*', fragment):
                assert int(fragment[1:]) <= len(body.splitlines()), (row['id'], reference)
            else:
                assert f'id="{fragment}"' in body, (row['id'], reference)

# GN-082: Compare the audited set with the original ledger, independent of subsequent reclassification.
review = ledger['part5_review']
assert len(review['ids']) == 72
if subprocess.check_output(git + ['rev-parse', '--is-shallow-repository']).strip() == b'false':
    base = json.loads(subprocess.check_output(git + ['show', review['commit'] + ':pack/modification-id-register.json']))
    assert review['ids'] == [row['id'] for row in base['entries'] if row['coverage'] == 'partial']
    followup = review['source_followup']
    previous = json.loads(subprocess.check_output(git + ['show', followup['commit'] + ':pack/modification-id-register.json']))
    unresolved = [r['id'] for r in previous['entries'] if r.get('source_match', {}).get('status') == 'provider_unknown']
    assert list(followup['items']) == unresolved, 'The 0.5.5 follow-up must account for each original entry exactly once'
for issue in review['issues']:
    file, anchor = issue['source_evidence'].split('#')
    assert file == 'docs/STATUS.md' and f'id="{anchor}"' in (ROOT / file).read_text('utf-8')
    assert issue['ids'] and issue['previous_gap'] and issue['result'] and issue['evidence']

# Prevent old evidence tables from sending readers to a different GN change after an edit.
links = {row['id']: set(row.get('implementation', [])) for row in ledger['entries']}
status = (ROOT / 'docs/STATUS.md').read_text('utf-8')
for key, target in re.findall(r'\[(GN-\d+)\]\(\.\./([^()]+#L\d+)\)', status):
    assert target in links[key], (key, 'Update the source link in docs/STATUS.md', target)

print('REPOSITORY_OK', len(files), 'tracked files;', blobs, 'historical blobs checked; no credential or personal-path pattern found')

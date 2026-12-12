"""GN-082: Rebuild the public change inventory from the ledger and source comments."""
import argparse
from collections import Counter, defaultdict
from functools import lru_cache
import json
from pathlib import Path
import re
from urllib.parse import quote

from project import ROOT, version

REGISTER = ROOT / 'pack/modification-id-register.json'
REPORT = ROOT / 'docs/INVENTORY.md'
LABELS = {'implemented': '実装', 'partial': '一部・暫定', 'research': '調査中', 'maintenance': '環境・保守'}
SECTIONS = {
    1: '序盤の製作と工業', 12: '都市・戦利品', 20: '生存・復帰・操作', 30: 'PDA・勢力・環境',
    40: '外観・旧仕様と調査課題', 60: '画面・任務・互換対応', 80: '配布・装備・都市と処理負荷',
    96: '挙動・進行と表示', 114: 'Part 3以降の追加と再確認'
}


@lru_cache(maxsize=None)
def lines(path):
    return (ROOT / path).read_text('utf-8-sig').splitlines()


def code_references():
    result = defaultdict(list)
    files = list((ROOT / 'addon/src/main/java').rglob('*.java'))
    files += list((ROOT / 'overlay/kubejs').rglob('*.js'))
    files += list((ROOT / 'overlay').rglob('*.toml'))
    files += [ROOT / 'tools' / name for name in ('project.py', 'build_release.py', 'verify_advancement_locales.py', 'prism_local.py')]
    for file in sorted(files, key=lambda f: f.relative_to(ROOT).as_posix()):
        path = file.relative_to(ROOT).as_posix()
        for number, line in enumerate(lines(path), 1):
            if not line.lstrip().startswith(('//', '#', '/*', '*', '"""')):
                continue
            for key in re.findall(r'\bGN-\d{3,}\b', line):
                result[key].append(f'{path}#L{number}')
    return result


def data_reference(source):
    path, _, marker = source.partition('#')
    file = (ROOT / path).resolve()
    if not file.is_relative_to(ROOT) or not file.is_file():
        raise ValueError(f'Unknown data source {source}')
    if not marker:
        return path
    matches = [i for i, line in enumerate(lines(path), 1) if marker in line]
    if len(matches) != 1:
        raise ValueError(f'Expected a unique key in {source}, found {len(matches)}')
    return f'{path}#L{matches[0]}'


def link(reference):
    path, _, number = reference.partition('#L')
    file = Path(path)
    name = file.name
    if file.parent.name == 'lang':
        name = file.parent.parent.name + '/' + name
    elif file.parent.name.endswith('_scripts'):
        name = file.parent.name.removesuffix('_scripts') + '/' + name
    if name == 'runtime.lock.json' and number:
        entry = lines(path)[int(number) - 1].strip().removesuffix(',')
        name = Path(json.loads('{' + entry + '}')['path']).name
    elif number:
        name += ' L' + number
    name = name.replace('[', '［').replace(']', '］')
    return f'[{name}](../{quote(reference, safe="/#")})'


def implementation_links(references):
    groups = defaultdict(list)
    for ref in references:
        if ref.startswith('addon/'):
            group = '専用MOD'
        elif ref.startswith('overlay/kubejs/'):
            group = 'KubeJS'
        elif ref.startswith('pack/runtime.lock.json'):
            group = '原版'
        elif ref.startswith(('tools/', '.github/')):
            group = 'ツール'
        else:
            group = '設定'
        groups[group].append(link(ref))
    return [f'**{name}** ' + ' · '.join(links) for name, links in groups.items()]


def report(rows):
    counts = Counter(row['coverage'] for row in rows)
    totals = '、'.join(f'{label} {counts[key]}件' for key, label in LABELS.items())
    output = [f'# GN Frontier {version()} の改変一覧', '',
              f'全{len(rows)}件。{totals}。番号は登録時のままです。', '',
              '「実装」は記載した機能がある項目です。「一部・暫定」は代替実装や未確定の数値を含みます。'
              '「調査中」は元の仕様や提供元の特定を含む課題です。「環境・保守」は配布、互換対応、性能などを扱います。', '',
              '各行の「照合」はソース・設定の確認です。「実機等」のリンク先には実測した範囲を記載しています。'
              '全項目の実機確認や動画の構成との完全一致を意味しません。', '',
              '[Part 5の時刻と根拠](STATUS.md#ep05-status) · [Part 1〜4の比較](STATUS.md#ep01-04-status) · '
              '[提供元が未確定の要素](STATUS.md#video-uncertainties) · [ID台帳](../pack/modification-id-register.json)', '',
              'この一覧は台帳とソースコメントから生成します。[更新手順](DEVELOPMENT.md#inventory)', '',
              '調査中の項目へ移動　' + ' · '.join(f'[{r["id"]}](#{r["id"].lower()})'
                                          for r in rows if r['coverage'] == 'research')]
    for row in rows:
        number = int(row['id'][3:])
        if number in SECTIONS:
            output.extend(['', '## ' + SECTIONS[number], '',
                           '| ID・項目 | 状態 | 現在の内容 | 残る確認 | 参照先 |', '| --- | --- | --- | --- | --- |'])
        verification = row['verification']
        label = '照合' if verification.endswith('#inventory-check') else '実機等'
        refs = [f'[{label}](../{verification})']
        if 'source_evidence' in row:
            refs.append(f'[根拠](../{row["source_evidence"]})')
        if 'implementation_plan' in row:
            refs.append(f'[分担](../{row["implementation_plan"]})')
        files = implementation_links(row.get('implementation', []))
        title = f'<a id="{row["id"].lower()}"></a>**{row["id"]}** {row["initial_title"]}'
        cells = [title, LABELS[row['coverage']], row['current_change'],
                 row.get('pending', '—'), '<br>'.join([' · '.join(refs), *files])]
        output.append('| ' + ' | '.join(c.replace('|', r'\|').replace('\n', ' ') for c in cells) + ' |')
    return '\n'.join(output) + '\n'


def inventory(write=False):
    ledger = json.loads(REGISTER.read_text('utf-8'))
    rows = ledger['entries']
    code = code_references()
    stale = []
    for row in rows:
        key = row['id']
        state = row['coverage']
        if state not in LABELS or not row['current_change'] or not row['verification']:
            raise ValueError(f'{key} needs coverage, change and verification')
        if state in ('partial', 'research') and not row.get('pending'):
            raise ValueError(f'{key} needs a specific open question')
        refs = code.pop(key, []) + [data_reference(src) for src in row.get('data_sources', [])]
        investigating = state == 'research'
        if investigating != (row['state'] == 'investigating') or (not refs) != investigating:
            raise ValueError(f'{key} must distinguish investigation from implementation')
        if refs != row.get('implementation', []):
            stale.append(key)
        if refs:
            row['implementation'] = refs
        else:
            row.pop('implementation', None)
    if code:
        raise ValueError(f'Unregistered GN comments: {sorted(code)}')
    body = report(rows)
    if write:
        data = json.dumps(ledger, ensure_ascii=False, indent=2)
        data = re.sub(r'\[\n        "[^\n]+(?:,\n        "[^\n]+)*\n      \]',
                      lambda m: json.dumps(json.loads(m[0]), ensure_ascii=False), data)
        REGISTER.write_text(data + '\n', 'utf-8', newline='\n')
        REPORT.write_text(body, 'utf-8', newline='\n')
    elif stale or not REPORT.exists() or REPORT.read_text('utf-8') != body:
        raise ValueError(f'Run python tools/inventory.py --write to refresh INVENTORY.md and GN links: {stale}')
    print('INVENTORY_OK', len(rows), dict(Counter(r['coverage'] for r in rows)),
          'links', sum(len(r.get('implementation', [])) for r in rows))


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--write', action='store_true')
    inventory(parser.parse_args().write)

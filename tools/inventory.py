"""GN-082: Rebuild the public change inventory from the ledger and source comments."""
import argparse
from collections import Counter, defaultdict
from functools import lru_cache
import json
from pathlib import Path
import re
from urllib.parse import quote

from project import ROOT, version
from verify_originals import REPORT as ORIGINS, source_report

REGISTER = ROOT / 'pack/modification-id-register.json'
REPORT = ROOT / 'docs/INVENTORY.md'
GAPS = ROOT / 'docs/PART5_GAPS.md'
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
    files += [ROOT / 'tools' / name for name in ('project.py', 'build_release.py', 'verify_advancement_locales.py',
                                                'prism_local.py', 'verify_originals.py', 'video_evidence.py', 'screen_ocr.ps1')]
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
              '[28件の再確認と続報待ち](PART5_SOURCES.md#review-056) · [52件の元MODと原版照合](PART5_SOURCES.md) · [0.5.1の一部・暫定72件を分類](PART5_GAPS.md) · [Part 5の時刻と根拠](STATUS.md#ep05-status) · [Part 1〜4の比較](STATUS.md#ep01-04-status) · '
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
        if 'source_match' in row and not row.get('source_evidence', '').startswith('docs/PART5_SOURCES.md'):
            refs.append(f'[原版照合](PART5_SOURCES.md#{row["id"].lower()})')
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


def gap_report(rows, review):
    """GN-082: Keep a stable baseline even when current coverage changes."""
    entries = {row['id']: row for row in rows}
    baseline = set(review['ids'])
    local = set(review['local_limits'])
    issues = review['issues']
    known = {key for issue in issues for key in issue['ids']}
    unknown = baseline - known - local
    if len(baseline) != len(review['ids']) or not baseline <= entries.keys() or known & local or not (known | local) <= baseline:
        raise ValueError('Invalid baseline or overlapping review groups')
    states = {'implemented': '反映済み', 'blocked': '条件待ち', 'deferred': '続報待ち'}
    counts = Counter(i['status'] for i in issues)
    output = [
        '# Part 5までの「一部・暫定」を分けて確認', '',
        f'[{review["baseline"]}時点の台帳](https://github.com/syarukasu/GN-Frontier/blob/{review["commit"]}/docs/INVENTORY.md)で'
        f'一部・暫定だった{len(baseline)}件を対象に、{review["reviewed_in"]}で確認しました。'
        '番号を押すと、[改変一覧](INVENTORY.md)のソース・設定・原版に移動できます。', '',
        f'**{version()}の追跡結果**　[本家の仕様確認を残した52件の分類と原版照合](PART5_SOURCES.md)。'
        'この表の分類は0.5.2時点で固定し、各番号の残件は現在の台帳に合わせています。', '',
        '| 分類 | GN番号の数 | 読み方 |', '| --- | ---: | --- |',
        f'| [確認できた動作が欠けていた](#known) | {len(known)} | 下の対応表に修正前と現在の差を掲載。同じ番号でも、数値や元MODが分からない部分は分けて残します。 |',
        f'| [本家の仕様確認が中心](#unknown) | {len(unknown)} | 0.5.2時点で追加すべき動作の特定に至らなかった項目です。[元MOD別に見る](PART5_SOURCES.md) |',
        f'| [GN側の制約・測定範囲](#limits) | {len(local)} | 既存ワールドへの適用範囲や統計上の制約です。 |', '',
        '## 確認できた動作と対応', '',
        f'以下は機能単位で{len(issues)}件。' + '、'.join(f'{title} {counts[key]}件' for key, title in states.items()) +
        'です。複数の番号にまたがる変更は1件にまとめています。反映済みの行にも、GNで仮に決めた数値があります。', '',
        '| 状態 | 根拠と検査 | 該当ID | 0.5.1で足りなかったこと | 今回の対応 |', '| --- | --- | --- | --- | --- |']
    def ref(key):
        return f'[{key}](INVENTORY.md#{key.lower()})'
    for issue in issues:
        src = issue['source_evidence'].removeprefix('docs/')
        ids = '・'.join(map(ref, issue['ids']))
        output.append(f'| {states[issue["status"]]} | [{issue["evidence"]}]({src}) | {ids} | '
                      f'{issue["previous_gap"]} | {issue["result"]} |')
    for anchor, heading, group in [('known', '実装漏れがあった番号に残る確認', known),
                                   ('unknown', '本家の仕様確認が中心の番号', unknown),
                                   ('limits', 'GN側の制約と測定範囲', local)]:
        output.extend(['', f'<a id="{anchor}"></a>', '', f'## {heading}（{len(group)}件）', '',
                       '| GN番号 | 項目 | 残っていること |', '| --- | --- | --- |'])
        for key in sorted(group):
            row = entries[key]
            pending = row.get('pending', '確認済み')
            output.append(f'| {ref(key)} | {row["initial_title"]} | {pending} |')
    output.extend(['', '[検証手順と実測](STATUS.md#audit-052) · [台帳の更新方法](DEVELOPMENT.md#inventory)'])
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
    gaps = gap_report(rows, ledger['part5_review'])
    documents = [(REPORT, body), (GAPS, gaps), (ORIGINS, source_report(ledger))]
    if write:
        data = json.dumps(ledger, ensure_ascii=False, indent=2)
        data = re.sub(r'\[\n        "[^\n]+(?:,\n        "[^\n]+)*\n      \]',
                      lambda m: json.dumps(json.loads(m[0]), ensure_ascii=False), data)
        REGISTER.write_text(data + '\n', 'utf-8', newline='\n')
        for path, content in documents:
            path.write_text(content, 'utf-8', newline='\n')
    elif stale or any(not path.exists() or path.read_text('utf-8') != content for path, content in documents):
        raise ValueError(f'Run python tools/inventory.py --write to refresh inventory, gaps and GN links: {stale}')
    print('INVENTORY_OK', len(rows), dict(Counter(r['coverage'] for r in rows)),
          'links', sum(len(r.get('implementation', [])) for r in rows))


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--write', action='store_true')
    inventory(parser.parse_args().write)

"""GN-082: Verify the supporting original files and render the two groups of Part 5 questions."""
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import re
import zipfile

from project import ROOT
from video_evidence import load_status

PROOFS = ROOT / 'pack/part5-originals.json'
REPORT = ROOT / 'docs/PART5_SOURCES.md'
GROUPS = {'provider_unknown': '元MODの特定が必要', 'base_matched': '元MODを絞れて改変・設定の確認が必要'}


def read(path):
    return path.read_text('utf-8-sig')


def files_by_id():
    locked = {row['path']: row for row in json.loads(read(ROOT / 'pack/runtime.lock.json'))['files']}
    sources = json.loads(read(PROOFS))['archives']
    result = {}
    for key, proof in sources.items():
        if 'candidate' in proof or 'local_prism' in proof:
            name = Path(proof.get('candidate') or proof['local_prism']).name
            if any(Path(path).name == name for path in locked):
                raise ValueError(f'{key} is now installed. Revisit the source comparison.')
            row = proof
        else:
            row = locked[proof['path']]
            if row['sha256'] != proof['sha256']:
                raise ValueError(f'{key} changed. Check the original again before updating the reference hash.')
        if not row['page'].startswith('https://') or not proof['members']:
            raise ValueError(f'Missing reference for {key}')
        result[key] = {**proof, 'name': row['name'], 'page': row['page']}
    return result


def scene_link(episodes, code):
    part, timestamp = code.split('@')
    minute, second = timestamp.split(':')
    if not re.fullmatch(r'\d+:[0-5]\d(?:\.\d{1,3})?', timestamp):
        raise ValueError(f'Invalid scene time {code}')
    offset = int(minute) * 60 + int(second.split('.')[0])
    return f'[Part {part} {timestamp}](https://www.youtube.com/watch?v={episodes[int(part)]}&t={offset}s)'


def followup_report(review, rows):
    """GN-082: Preserve the 0.5.5 cohort when a provider moves to the matched group."""
    items = review['items']
    groups = {'record': ('record-check', '既存の記録と原版で詰めた項目', '今回分かったこと・対応'),
              'follow_up': ('awaiting', '本家の続報待ち', '今の資料だけでは決められない理由')}
    counts = Counter(v['group'] for v in items.values())
    if len(items) != 28 or not items.keys() <= rows.keys() or counts.keys() != groups.keys():
        raise ValueError('Review the 28 unresolved entries from 0.5.5')
    out = ['', '<a id="review-056"></a>', '', '## 0.5.5で元MODが未特定だった28件', '',
           f'**[記録と原版で詰めた{counts["record"]}件](#record-check)** と **[本家の続報待ち{counts["follow_up"]}件](#awaiting)** に分けました。'
           '前者には、実装を直した項目、現状の動作を確認した項目、候補を見送る理由が分かった項目を含めています。', '',
           '元MODの判定が進んだのは[GN-073](#gn-073)のバンディットとスリザーの相互敵対です。'
           'GN-016の紙幣、GN-025の取り落としなどは、部品の出所と連携の実装を分けています。'
           '番号から時刻・原版と差分へ、その先の番号から実装行へ移動できます。'
           '[0.5.6の映像根拠と実機試験](STATUS.md#sources-056)']
    for group, (anchor, title, column) in groups.items():
        out.extend(['', f'<a id="{anchor}"></a>', '', f'### {title}（{counts[group]}件）', '',
                    f'| GN番号 | {column} | 次に確認したいこと |', '| --- | --- | --- |'])
        for uid, item in items.items():
            if item['group'] != group:
                continue
            row = rows[uid]
            if not item['result'] or not row.get('pending') or (group == 'record' and not row['source_match']['scenes']):
                raise ValueError(f'Incomplete follow-up for {uid}')
            cells = [f'[{uid}](#{uid.lower()})', item['result'], row['pending']]
            out.append('| ' + ' | '.join(c.replace('|', r'\|').replace('\n', ' ') for c in cells) + ' |')
    return out


def source_report(ledger):
    review = ledger['part5_review']
    assigned = {k for issue in review['issues'] for k in issue['ids']}
    expected = set(review['ids']) - assigned - set(review['local_limits'])
    rows = {r['id']: r for r in ledger['entries'] if 'source_match' in r}
    if expected != rows.keys() or len(expected) != 52:
        raise ValueError(f'Part 5 source coverage changed: {sorted(expected ^ rows.keys())}')
    files = files_by_id()
    check_loft()
    counts = Counter(r['source_match']['status'] for r in rows.values())
    used = {key for row in rows.values() for key in row['source_match']['archives']}
    if used != files.keys() or counts.keys() != GROUPS.keys():
        raise ValueError(f'Check source grouping and unused or missing archives: {sorted(used ^ files.keys())}')
    episodes, _ = load_status()
    matched = [uid for uid, row in rows.items() if row['source_match'].get('matched_in') == '0.5.5']
    additions = ' · '.join(f'[{uid}](#{uid.lower()})' for uid in matched)
    out = ['# Part 5までの元MOD照合　52件', '',
           '[0.5.1の一部・暫定72件](PART5_GAPS.md)のうち、0.5.2で本家の仕様確認を残した52件を0.5.3で再調査し、0.5.4でGN-027をKick!採用に更新しました。'
           '1つの番号に複数の機能があるときは、主な再現対象で一度だけ数えています。', '',
           '**[0.5.6で残り28件を再確認](#review-056)**　[既存の記録で詰めた項目](#record-check) · [続報待ちと次の確認点](#awaiting)', '',
           f'**0.5.5で絞れた{len(matched)}件**　{additions}。'
           '[実機検証と次に必要な証拠](STATUS.md#sources-055)を参照してください。', '',
           '| 区分 | 件数 | 判断の基準 |', '| --- | ---: | --- |',
           f'| [元MODの特定が必要](#provider-unknown) | {counts["provider_unknown"]} | すでに採用中の候補でも、一意に結び付く表示・挙動を確認できない。 |',
           f'| [元MODを絞れて改変・設定の確認が必要](#base-matched) | {counts["base_matched"]} | 特徴的な品名、配置、画面、動作の組み合わせが原版と一致する。追加処理の提供元や版は個別に保留。 |', '',
           '元MODには外観を提供するリソースパックも含みます。本家の採用版まで確定したものではありません。数値は「動画で見えた値」「照合した原版の既定値」「GNで有効な値」を分けています。'
           '「時刻未記録」の行には推測の秒数を付けていません。', '',
           'GN番号から実装行へ、原版欄のリンクから配布ページへ移動できます。'
           '[0.5.4の蹴り実測](STATUS.md#kick-054) · [0.5.3の修正と実測](STATUS.md#sources-053) · [照合ファイルの一覧](#originals) · [再検査手順](DEVELOPMENT.md#source-checks)']
    out.extend(followup_report(review['source_followup'], rows))
    for group, title in GROUPS.items():
        out.extend(['', f'<a id="{group.replace("_", "-")}"></a>', '', f'## {title}（{counts[group]}件）', '',
                    '| GN番号・対象 | 元MOD・候補 | 映像・記録 | 原版とGNの差 | 残る確認 |', '| --- | --- | --- | --- | --- |'])
        for uid, row in rows.items():
            match = row['source_match']
            if match['status'] != group:
                continue
            if group == 'base_matched' and (not match['scenes'] or not match['archives']):
                raise ValueError(f'{uid} needs both a recorded scene and an original')
            if any(not match.get(k) for k in ('comparison', 'observation', 'provider')):
                raise ValueError(f'Incomplete source record {uid}')
            time = ' · '.join(scene_link(episodes, code) for code in match['scenes']) or '時刻未記録'
            refs = ' · '.join(f'[{key}]({files[key]["page"]})' for key in match['archives'])
            first = f'<a id="{uid.lower()}"></a>[{uid}](INVENTORY.md#{uid.lower()})　{row["initial_title"]}'
            cells = [first, match['provider'] + ('<br>' + refs if refs else ''), time + '<br>' + match['observation'],
                     match['comparison'], row['pending']]
            out.append('| ' + ' | '.join(c.replace('|', r'\|').replace('\n', ' ') for c in cells) + ' |')
    out.extend(['', '<a id="originals"></a>', '', '## 照合した原版', '',
                '対象は根拠に使ったファイルのみです。「比較のみ」は今回のパックに入れていません。'
                'ファイル名は[照合した内部パスとSHA-256](../pack/part5-originals.json)の該当行にリンクしています。', '',
                '| 参照名 | 区分 | 照合ファイル |', '| --- | --- | --- |'])
    lines = read(PROOFS).splitlines()
    for key, source in files.items():
        line = lines.index(f'    "{key}": {{') + 1
        name = Path(source.get('path') or source.get('local_prism') or source['candidate']).name
        state = '比較のみ' if 'candidate' in source else '導入済み'
        if 'local_prism' in source:
            state = '手元のPrism限定'
        out.append(f'| [{key}]({source["page"]}) | {state} | [`{name}`](../pack/part5-originals.json#L{line}) |')
    return '\n'.join(out) + '\n'


def check_fintastic(archive):
    # GN-126: Keep both challenges, their rewards and all original conditions except the invalid item references.
    for key, missing, registered in [('insaniquarium', 'coelacanth_bucket', 'baby_coelacanth_bucket'),
                                      ('green_aquatic_thumb', 'amazon_swords', 'amazon_sword')]:
        path = f'data/fintastic/advancements/fintastic/{key}.json'
        original = archive.read(path).decode('utf-8-sig')
        target = json.loads(read(ROOT / 'overlay/kubejs' / path))
        old = f'"fintastic:{missing}"'
        if original.count(old) != 1 or json.loads(original.replace(old, f'"fintastic:{registered}"')) != target:
            raise ValueError(f'Unexpected Fintastic advancement change: {key}')
        archive.getinfo(f'assets/fintastic/models/item/{registered}.json')
    path = 'assets/fintastic/blockstates/anubias.json'
    base = json.loads(archive.read(path))['variants']
    extra = json.loads(read(ROOT / 'overlay/kubejs' / path))['variants']
    if set(base) & set(extra) or set(extra) != {f'face=ceiling,facing={d}' for d in ['east', 'west', 'north', 'south']}:
        raise ValueError('Recheck the Anubias ceiling variants')
    for ref in extra.values():
        archive.getinfo('assets/fintastic/models/' + ref['model'].split(':')[1] + '.json')


def check_room(name, part, expected):
    palette = {e['char']: e.get('block', '').split('[')[0] for e in part['palette']['palette']}
    for (x, y, z), block in expected.items():
        actual = palette[part['slices'][y][z][x]]
        if actual != block:
            raise ValueError(f'Recheck {name} at {(x, y, z)}: {actual} instead of {block}')


def check_structures(archive):
    # GN-024: The two bed models and their surroundings identify the room, not the hygiene rule.
    parts = 'data/lostcities/lostcities/parts/'
    room = json.loads(archive.read(parts + 'subhousel3ya_3_6_7_8_9_structurebundel_3_2_0.json'))
    check_room('Part 1 3:35', room, {
        (1, 2, 4): 'doomsday_decoration:bed', (2, 2, 4): 'doomsday_decoration:bed',
        (0, 2, 3): 'refurbished_furniture:oak_drawer', (3, 2, 3): 'refurbished_furniture:oak_drawer',
        (0, 3, 3): 'doomsday_decoration:bookpile_2', (3, 3, 3): 'doomsday_decoration:bottle',
        (2, 2, 6): 'doomsday_decoration:bookpile', (1, 2, 2): 'minecraft:pink_terracotta',
    })
    # GN-014, GN-007: The temporary base is a different structure from the copper roof.
    tower = archive.read(parts + 'skyscraper_1_1_14.json')
    if b'T. Cabel' not in tower:
        raise ValueError('Recheck Part 2 tower sign')
    check_room('Part 2 7:01', json.loads(tower), {
        (6, 2, 5): 'minecraft:furnace', (6, 2, 6): 'minecraft:furnace', (6, 3, 7): 'minecraft:brewing_stand',
    })


def check_loft():
    # GN-014: Local coordinates from the original 45 x 15 x 31 factory_2, split into 16 x 6 x 16 parts.
    prefix = ROOT / 'addon/src/main/resources/data/gnfrontier/lostcities/parts'
    points = {(37, 10, 6): 'ladder', (37, 12, 5): 'lantern', (39, 11, 7): 'polished_andesite',
              (35, 11, 5): 'chest', (35, 11, 6): 'chest', (35, 11, 7): 'chest',
              (35, 11, 8): 'barrel', (39, 11, 8): 'barrel', (37, 13, 9): 'waxed_weathered_cut_copper_slab'}
    for floor in (1, 2):
        part = json.loads(read(prefix / f'industrial_green_factory_2_0_{floor}.json'))
        check_room('Part 2 0:54', part, {(x % 16, y % 6, z): 'minecraft:' + block
                                       for (x, y, z), block in points.items() if y // 6 == floor})


def check_archives(cache, candidates):
    verified = members = external = local = 0
    for key, proof in files_by_id().items():
        if 'candidate' in proof:
            if not candidates:
                continue
            file = candidates / proof['candidate']
            external += 1
        elif 'local_prism' in proof:
            file = cache / proof['local_prism']
            if not file.exists():
                print('Optional Prism original not present:', file.name)
                continue
            local += 1
        else:
            file = cache / proof['path']
        with file.open('rb') as handle:
            if hashlib.file_digest(handle, 'sha256').hexdigest() != proof['sha256']:
                raise ValueError(f'Changed original: {file.name}')
        with zipfile.ZipFile(file) as archive:
            for member in proof['members']:
                archive.getinfo(member)
                members += 1
            if key == 'tacz_attributes_addon':
                # GN-028: Match the Japanese rarity label and the next section, not just the text colour.
                labels = json.loads(archive.read('assets/tacz_attributes_addon/lang/ja_jp.json'))
                observed = {'rarity': 'レアリティ: %s', 'rarity.rare': 'レア', 'modifiers': 'ランダム属性:'}
                if any(labels['tooltip.tacz_attributes_addon.' + k] != v for k, v in observed.items()):
                    raise ValueError('Review the Part 2 rarity tooltip')
            if key in {'survival_instinct', 'si_100', 'si_101'}:
                # GN-008: A leftover texture or a recipe for an absent item cannot supply torch crafting.
                wrapped = 'data/survival_instinct/recipes/stick_with_cloth_recipe.json'
                items = archive.read('net/mcreator/survivalinstinct/init/SurvivalInstinctModItems.class')
                if (wrapped in archive.namelist()) != (key != 'survival_instinct') or b'stick_with_cloth' in items.lower():
                    raise ValueError('Recheck the wrapped stick and ignition route: ' + key)
                if wrapped in archive.namelist():
                    recipe = json.loads(archive.read(wrapped))
                    if recipe['result']['item'] != 'survival_instinct:sword_stick_with_cloth':
                        raise ValueError('Review the legacy wrapped stick output')
            if key == 'subwild':
                # GN-018: Check the upstream language keys and the shapes used as evidence in Parts 3 and 5.
                english = json.loads(archive.read('assets/subwild/lang/en_us.json'))
                japanese = json.loads(read(ROOT / 'overlay/kubejs/assets/subwild/lang/ja_jp.json'))
                if english.keys() != japanese.keys() or not all(japanese.values()):
                    raise ValueError('Review SubWild language keys against the original')
                for model, size in [('sandstone_pebble', [4, 1, 4]), ('base/tinted_puddle', [16, 1, 16])]:
                    shape = json.loads(archive.read(f'assets/subwild/models/block/{model}.json'))['elements'][0]
                    if [a - b for a, b in zip(shape['to'], shape['from'])] != size:
                        raise ValueError('Recheck the SubWild model: ' + model)
            if key == 'kick':
                # GN-027, GN-106: Translate every key present in the actual installed release.
                english = json.loads(archive.read('assets/melee_attack/lang/en_us.json'))
                japanese = json.loads(read(ROOT / 'overlay/kubejs/assets/melee_attack/lang/ja_jp.json'))
                if english.keys() != japanese.keys() or not all(japanese.values()):
                    raise ValueError('Review Kick! language keys against the original')
            if key == 'chaoszpack':
                check_structures(archive)
            if key == 'fintastic':
                check_fintastic(archive)
        verified += 1
    print(f'ORIGINAL_FILES_OK installed={verified - external - local} local_prism={local} comparison_only={external} members={members}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--cache', type=Path, required=True, help='Game directory containing the originals')
    parser.add_argument('--candidates', type=Path, help='Optional separate directory of research-only downloads')
    args = parser.parse_args()
    check_archives(args.cache, args.candidates)

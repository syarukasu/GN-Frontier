"""Find previously recorded scenes and narrow down new ones using local captions."""
import argparse
import html
import re
import subprocess
import tempfile
from pathlib import Path
from urllib.parse import parse_qs, urlparse

from project import ROOT


LINK = re.compile(r'\[([^\[\]]+)\]\((https://(?:www\.)?(?:youtube\.com|youtu\.be)/[^)]+)\)')
EPISODE = re.compile(r'^Part\s+(\d+)$', re.IGNORECASE)
CUE = re.compile(r'(?m)^(\d{2}:\d{2}(?::\d{2})?[.,]\d+)\s+-->[^\n]*\n(.+(?:\n[^\n]+)*)')


def youtube(url):
    parsed = urlparse(url)
    params = parse_qs(parsed.query)
    if parsed.hostname in {'youtube.com', 'www.youtube.com'} and parsed.path == '/watch':
        video = params.get('v', [''])[0]
    elif parsed.hostname == 'youtu.be':
        video = parsed.path.removeprefix('/')
    else:
        video = ''
    if parsed.scheme != 'https' or not re.fullmatch(r'[\w-]{11}', video, re.ASCII):
        raise ValueError('YouTube動画のURLを指定してください')
    timestamp = params.get('t', ['0'])[0].removesuffix('s')
    return video, int(timestamp)


def time_seconds(text):
    values = text.replace(',', '.').split(':')
    return sum(float(value) * 60 ** index for index, value in enumerate(reversed(values)))


def subtitle_cues(path):
    previous = ''
    for timestamp, body in CUE.findall(path.read_text('utf-8-sig')):
        lines = [html.unescape(re.sub(r'<[^>]*>', '', line)).strip() for line in body.splitlines()]
        for line in dict.fromkeys(lines):
            if line and line != previous:
                yield time_seconds(timestamp), line
                previous = line


def load_status(include_comparisons=False):
    episodes, scenes = {}, {}
    docs = ['docs/STATUS.md']
    if include_comparisons:
        docs.append('docs/PART5_SOURCES.md')
    for doc in docs:
        for line_number, line in enumerate((ROOT / doc).read_text('utf-8').splitlines(), 1):
            for label, url in LINK.findall(line):
                video, sec = youtube(url)
                part = EPISODE.fullmatch(label)
                if part and not sec:
                    episodes[int(part[1])] = video
                    continue
                exact = re.fullmatch(r'Part \d+ (\d+:\d\d\.\d+)', label)
                if exact:
                    sec = time_seconds(exact[1])
                summary = re.sub(r'\[([^\]]+)\]\([^)]+\)', r'\1', line).replace('**', '')
                summary = re.sub(r'<a id="[^"]+"></a>|<br>', ' ', summary)
                scenes.setdefault(video, {}).setdefault(sec, []).append((f'{doc}:{line_number}', summary.strip(' |')))
    return episodes, scenes


def matches(text, terms):
    return not terms or any(term.casefold() in text.casefold() for term in terms)


def excerpt(text, terms, length=200):
    offsets = [text.casefold().find(term.casefold()) for term in terms]
    start = max(0, min((offset for offset in offsets if offset >= 0), default=0) - 35)
    return ('…' if start else '') + text[start:start + length] + ('…' if len(text) > start + length else '')


def scene_link(video, sec):
    whole, millis = divmod(round(sec * 1000), 1000)
    minute, second = divmod(whole, 60)
    suffix = f'.{millis:03}' if millis else ''
    return f'{minute}:{second:02}{suffix} https://www.youtube.com/watch?v={video}&t={whole}s'


def extract_frames(ffmpeg, media, video, times):
    info = media.stat()
    folder = ROOT / 'local/video-evidence' / video / f'{info.st_size}-{info.st_mtime_ns}'
    folder.mkdir(parents=True, exist_ok=True)
    # GN-082: Preserve sub-second observations, keeping the existing cache for whole seconds.
    for ms in sorted({round(time * 1000) for time in times}):
        seconds, fraction = divmod(ms, 1000)
        sec = f'{seconds}.{fraction:03}' if fraction else str(seconds)
        path = folder / (f'{seconds:05}.{fraction:03}.jpg' if fraction else f'{seconds:05}.jpg')
        if not path.exists():
            with tempfile.TemporaryDirectory(dir=folder) as temporary:
                frame = Path(temporary) / path.name
                subprocess.run([ffmpeg, '-nostdin', '-v', 'error', '-ss', str(sec), '-i', str(media),
                                '-frames:v', '1', '-update', '1', str(frame)], check=True)
                if frame.is_file():
                    frame.replace(path)
        if path.exists():
            print(f'  {sec}s {path.relative_to(ROOT)}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    source = parser.add_mutually_exclusive_group(required=True)
    source.add_argument('--part', type=int, help='docs/STATUS.md に登録済みの回')
    source.add_argument('--url', help='新しい回などのYouTube URL')
    parser.add_argument('--find', nargs='+', default=[], metavar='TERM', help='いずれかの語句を含む記録を表示')
    parser.add_argument('--at', type=time_seconds, metavar='MM:SS', help='前後12秒の記録を表示')
    parser.add_argument('--limit', type=int, default=10, help='記録・字幕それぞれの最大表示数')
    parser.add_argument('--captions', type=Path, help='手元のVTT/SRTファイル')
    parser.add_argument('--media', type=Path, help='選んだ時刻の静止画を切り出す手元の動画ファイル')
    parser.add_argument('--ffmpeg', default='ffmpeg', help='静止画の切り出しに使うffmpeg')
    args = parser.parse_args()
    if args.limit < 1 or (args.at is not None and args.at < 0):
        parser.error('--limitは1以上、--atは0秒以上にしてください')
    episodes, scenes = load_status(include_comparisons=True)
    try:
        video, linked_time = youtube(args.url) if args.url else (episodes[args.part], 0)
    except KeyError:
        parser.error('未登録の回は --url を使ってください')
    except ValueError as error:
        parser.error(str(error))
    if args.at is None and linked_time:
        args.at = linked_time

    def relevant(sec, text):
        return (args.at is None or abs(sec - args.at) <= 12) and matches(text, args.find)

    captions = args.captions or ROOT / 'local/video-evidence' / f'{video}.vtt'
    records = []
    seen_lines = set()
    for sec, items in sorted(scenes.get(video, {}).items()):
        for location, text in items:
            if location not in seen_lines and relevant(sec, text):
                records.append((sec, location, text))
                seen_lines.add(location)
    cues = [(sec, line) for sec, line in subtitle_cues(captions) if relevant(sec, line)] if captions.is_file() else []
    if args.captions and not captions.is_file():
        parser.error(f'字幕ファイルがありません: {captions}')
    print(f'記録 {len(records)}件・字幕 {len(cues)}件（各{args.limit}件まで表示）')
    for sec, location, text in records[:args.limit]:
        print(f'記録 {scene_link(video, sec)} {location}\n  {excerpt(text, args.find)}')
    for sec, line in cues[:args.limit]:
        print(f'字幕 {scene_link(video, sec)}\n  {excerpt(line, args.find)}')
    if args.media:
        times = [item[0] for item in records[:args.limit] + cues[:args.limit]]
        extract_frames(args.ffmpeg, args.media, video, times if args.at is None else [args.at])


if __name__ == '__main__':
    main()

"""GN-083: Assemble a private Prism import from verified local originals. Never a release asset."""
import argparse
import hashlib
import json
import zipfile
from pathlib import Path

from build_release import json_bytes, read, safe_path
from project import check, version


def digest(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


# GN-002: Preserve the upstream pack intact and opt in to its older pack format on this instance only.
def workbench_options(options, filename):
    lines = options.decode('utf-8').splitlines(keepends=True)
    for key in ('resourcePacks', 'incompatibleResourcePacks'):
        i, = [i for i, line in enumerate(lines) if line.startswith(key + ':')]
        original = lines[i].split(':', 1)[1].strip()
        enabled = json.loads(original)
        if 'file/' + filename not in enabled:
            enabled.append('file/' + filename)
            updated = json.dumps(enabled, ensure_ascii=False, separators=(',', ':'))
            lines[i] = lines[i].replace(original, updated, 1)
    return ''.join(lines).encode('utf-8')


def create(release, cache, output):
    value = version()
    project = read('pack/project.json')
    jar = release / f'gn-frontier-{value}.jar'
    check(jar)
    rows = read('pack/runtime.lock.json')['files']
    # The cache supplies only the exact allow-listed upstream files, never options, saves or review helpers.
    downloads = {safe_path(row['path']): row['sha256'] for row in rows}
    downloads['mods/' + jar.name] = digest(jar)
    release_lock = json.loads((release / 'downloads.lock.json').read_text('utf-8'))
    manifest = {r['path']: r['sha256'] for r in release_lock['files']}
    if release_lock['version'] != value or manifest != downloads or len(manifest) != len(release_lock['files']):
        raise ValueError('Build the matching release first')
    # GN-002: Only the private Prism import can use this optional local download.
    original = read('pack/part5-originals.json')['archives']['workbenches']
    pack = safe_path(original['local_prism'])
    if (cache / pack).is_file():
        if digest(cache / pack) != original['sha256']:
            raise ValueError('Unexpected Uniform Workbenches archive')
        downloads[pack] = original['sha256']
    output.mkdir(parents=True, exist_ok=True)
    target = output / f'GN-Frontier-{value}-Prism-Local.zip'
    temporary = target.with_suffix('.zip.part')
    if target.exists() or temporary.exists():
        raise FileExistsError('Select an empty output location')
    meta = {'formatVersion': 1, 'components': [
        {'uid': 'org.lwjgl3', 'version': '3.3.1', 'dependencyOnly': True},
        {'uid': 'net.minecraft', 'version': project['minecraft'], 'important': True},
        {'uid': 'net.minecraftforge', 'version': project['forge']}]}
    settings = (f'[General]\nInstanceType=OneSix\nname=GN Frontier {value}\niconKey=default\n'
                'OverrideMemory=true\nMinMemAlloc=1024\nMaxMemAlloc=8192\n')
    try:
        with zipfile.ZipFile(release / f'GN-Frontier-{value}.mrpack') as source, \
                zipfile.ZipFile(temporary, 'x', compression=zipfile.ZIP_DEFLATED, compresslevel=5) as out:
            index = json.loads(source.read('modrinth.index.json'))
            declared = {r['path']: r['hashes']['sha512'] for r in index['files']}
            expected = {r['path']: r['sha512'] for r in release_lock['files']}
            if index['versionId'] != value or declared != expected or len(declared) != len(index['files']):
                raise ValueError('Unexpected client manifest')
            out.writestr('mmc-pack.json', json_bytes(meta))
            out.writestr('instance.cfg', settings)
            for name in source.namelist():
                if not name.startswith(('overrides/', 'client-overrides/')) or name.endswith('/'):
                    continue
                rel = safe_path(name.split('/', 1)[1])
                if rel == f'mods/.index/{jar.stem}.pw.toml':
                    # A local build has no published download URL for the core.
                    continue
                if rel == 'options.txt' and pack in downloads:
                    out.writestr('minecraft/' + rel, workbench_options(source.read(name), Path(pack).name))
                elif rel == 'GN-Frontier-Docs/INSTALL.md':
                    out.writestr('minecraft/' + rel, f'# GN Frontier {value}\n\n手元専用。原版MODを含むため再配布しないでください。Prism LauncherでJava 17を使用します。\n')
                else:
                    out.writestr('minecraft/' + rel, source.read(name))
            for path in downloads:
                src = jar if path == 'mods/' + jar.name else cache / path
                out.write(src, 'minecraft/' + path, compress_type=zipfile.ZIP_STORED)
        with zipfile.ZipFile(temporary) as archive:
            names = archive.namelist()
            if len(set(n.casefold() for n in names)) != len(names):
                raise ValueError('Duplicate archive entries')
            # Reading each entry checks its CRC. Hash the pinned binaries in the same pass.
            remaining = {'minecraft/' + path: sha for path, sha in downloads.items()}
            for name in names:
                with archive.open(name) as stream:
                    if name in remaining:
                        if hashlib.file_digest(stream, 'sha256').hexdigest() != remaining.pop(name):
                            raise ValueError('Local file differs from lock: ' + name)
                    else:
                        stream.read()
            if remaining:
                raise ValueError('Missing files: ' + ', '.join(remaining))
        temporary.rename(target)
    finally:
        temporary.unlink(missing_ok=True)
    sha = digest(target)
    target.with_suffix('.zip.sha256').write_text(f'{sha}  {target.name}\n', 'utf-8')
    print('PRISM_LOCAL_OK', len(downloads), 'verified files', target, sha)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    for option in ('release', 'cache', 'output'):
        parser.add_argument('--' + option, type=Path, required=True)
    create(**vars(parser.parse_args()))

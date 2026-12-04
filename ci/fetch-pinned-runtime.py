#!/usr/bin/env python3
"""Reuse unchanged ARM64 libraries from a checksum-pinned public release.
Full native source builds remain available through the workflow's full_native input.
Nothing from the source APK other than the seven verified libraries is retained.
"""
import argparse
import hashlib
import json
from pathlib import Path
import tempfile
import urllib.request
import zipfile

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('destination', type=Path)
parser.add_argument('--apk', type=Path, help='Use an already downloaded pinned APK')
args = parser.parse_args()
lock = json.loads(Path(__file__).with_name('runtime-lock.json').read_text())
with tempfile.TemporaryDirectory(prefix='pfd-native-') as work:
    apk = args.apk or Path(work) / 'runtime.apk'
    if args.apk is None:
        with urllib.request.urlopen(lock['url'], timeout=60) as source, apk.open('wb') as target:
            total = 0
            while chunk := source.read(1024 * 1024):
                total += len(chunk)
                if total > 256 * 1024 * 1024:
                    raise RuntimeError('Runtime download exceeded its limit')
                target.write(chunk)
    if hashlib.sha256(apk.read_bytes()).hexdigest() != lock['sha256']:
        raise RuntimeError('Pinned runtime APK checksum mismatch')
    verified = {}
    with zipfile.ZipFile(apk) as archive:
        for name, expected in lock['libraries'].items():
            data = archive.read('lib/arm64-v8a/' + name)
            if hashlib.sha256(data).hexdigest() != expected:
                raise RuntimeError('Runtime library checksum mismatch: ' + name)
            verified[name] = data
    destination = args.destination / 'arm64-v8a'
    destination.mkdir(parents=True, exist_ok=True)
    for name, data in verified.items():
        (destination / name).write_bytes(data)
    print(f'Verified {len(verified)} unchanged ARM64 libraries from {lock["release"]}')

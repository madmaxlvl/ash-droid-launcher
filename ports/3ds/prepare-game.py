#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-2.0-or-later
"""Prepare a user's extracted Infinite Fusion game for experimental 3DS testing."""
import argparse
import configparser
import json
from pathlib import Path
import subprocess
import sys

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--game', required=True, type=Path)
    parser.add_argument('--out', required=True, type=Path)
    parser.add_argument('--converter-root', required=True, type=Path)
    parser.add_argument('--runtime', type=Path)
    parser.add_argument('--edition', choices=('kanto', 'hoenn'), default='kanto')
    parser.add_argument('--ruby', default='ruby')
    parser.add_argument('--dry-run', action='store_true')
    args = parser.parse_args()
    base = Path(__file__).resolve().parent
    lock = json.loads((base / 'runtime-lock.json').read_text())
    converter = args.converter_root.resolve()
    revision = subprocess.check_output(['git', '-C', str(converter), 'rev-parse', 'HEAD'], text=True).strip()
    if revision != lock['converter_commit']:
        parser.error('converter checkout does not match runtime-lock.json')
    game = args.game.resolve()
    config = configparser.ConfigParser()
    ini = game / 'Game.ini'
    if not ini.is_file():
        parser.error('select an extracted game containing Game.ini')
    config.read(ini, encoding='utf-8-sig')
    title = config.get('Game', 'Title', fallback='').lower().replace(' ', '')
    if 'infinitefusion' not in title:
        parser.error('this profile requires an Infinite Fusion game')
    settings = game / 'Data' / 'Scripts' / '001_Settings.rb'
    if not settings.is_file():
        parser.error('this initial profile requires the loose Data/Scripts game layout')
    command = [args.ruby, str(base / 'convert.rb'), '--converter-root', str(converter), '--game', str(game),
               '--out', str(args.out.resolve()), '--id', 'pokefusion-' + args.edition,
               '--height', '384', '--patch-set', str(base / 'preload')]
    if args.runtime:
        command += ['--runtime', str(args.runtime.resolve())]
    if args.dry_run:
        command.append('--dry-run')
    result = subprocess.run(command)
    if result.returncode:
        return result.returncode
    print('Prepared for compatibility testing. Infinite Fusion playability is not verified.')
    return 0

if __name__ == '__main__':
    sys.exit(main())

#!/usr/bin/env python3
"""Download only pinned public game scripts for build checks; never package them."""
import pathlib, sys, urllib.request, urllib.parse, time
root = pathlib.Path(sys.argv[1])
revisions = {"kanto": ("infinitefusion-e18", "1538db07819155fa5157543bf5ff5e5828456114"), "hoenn": ("infinitefusion-hoenn-public", "b2e2c3eee95e7b4f93638bed20a2fd3375a07527")}
paths = ["003_Game processing/002_Scene_Map.rb", "016_UI/001_UI_PauseMenu.rb", "016_UI/024_UI_TextEntry.rb", "016_UI/005_UI_Party.rb", "016_UI/007_UI_Bag.rb", "011_Battle/005_Battle scene/008_Scene_Commands.rb", "052_InfiniteFusion/System/Spped Up.rb"]
for game, (repo, revision) in revisions.items():
    target = root / game
    target.mkdir(parents=True, exist_ok=True)
    for path in paths:
        url = f"https://raw.githubusercontent.com/infinitefusion/{repo}/{revision}/Data/Scripts/" + urllib.parse.quote(path)
        for attempt in range(3):
            try:
                with urllib.request.urlopen(url, timeout=30) as response:
                    data = response.read(2 * 1024 * 1024)
                (target / pathlib.Path(path).name).write_bytes(data)
                break
            except Exception:
                if attempt == 2: raise
                time.sleep(2)
    print(game, revision, "7 source files fetched for checks")

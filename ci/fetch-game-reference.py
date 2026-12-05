#!/usr/bin/env python3
"""Download only pinned public game scripts for build checks; never package them."""
import pathlib, sys, urllib.request, urllib.parse, time
root = pathlib.Path(sys.argv[1])
revisions = {"kanto": ("infinitefusion-e18", "1538db07819155fa5157543bf5ff5e5828456114"), "hoenn": ("infinitefusion-hoenn-public", "b2e2c3eee95e7b4f93638bed20a2fd3375a07527")}
paths = ["003_Game processing/002_Scene_Map.rb", "016_UI/001_UI_PauseMenu.rb", "016_UI/024_UI_TextEntry.rb", "016_UI/005_UI_Party.rb", "016_UI/007_UI_Bag.rb", "011_Battle/005_Battle scene/008_Scene_Commands.rb", "052_InfiniteFusion/System/Spped Up.rb", "007_Objects and windows/011_Messages.rb", "016_UI/015_UI_Options.rb", "016_UI/013_UI_Load.rb", "052_InfiniteFusion/System/UnrealTime.rb", "019_Utilities/001_Utilities.rb", "011_Battle/001_Battler/001_PokeBattle_Battler.rb", "011_Battle/001_Battler/006_Battler_AbilityAndItem.rb", "011_Battle/002_Move/001_PokeBattle_Move.rb", "010_Data/002_PBS data/004_Ability.rb", "010_Data/002_PBS data/005_Move.rb", "016_UI/012_UI_TrainerCard.rb", "016_UI/014_UI_Save.rb"]
paths += ['016_UI/Pokedex/003_UI_Pokedex_Main.rb', '016_UI/Pokedex/004_UI_Pokedex_Entry.rb', '052_InfiniteFusion/Gameplay/Quests/QuestsLogUI.rb', '052_InfiniteFusion/Gameplay/Items/New Items effects.rb']
paths += ['007_Objects and windows/002_MessageConfig.rb','007_Objects and windows/004_SpriteWindow.rb','007_Objects and windows/005_SpriteWindow_text.rb','007_Objects and windows/010_DrawText.rb']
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
    print(game, revision, f"{len(paths)} source files fetched for checks")

# Font fixtures validate the metric repair; these game assets are never packaged.
font_target=root/'kanto'/'Fonts'
font_target.mkdir(parents=True,exist_ok=True)
for name in ('power green.ttf','power clear.ttf','power green small.ttf','power green narrow.ttf'):
    repo,revision=revisions['kanto']
    url=f'https://raw.githubusercontent.com/infinitefusion/{repo}/{revision}/Fonts/'+urllib.parse.quote(name)
    with urllib.request.urlopen(url,timeout=30) as response:
        (font_target/name).write_bytes(response.read(1024*1024))
print('Four pinned font fixtures fetched for metric/checksum checks')

# Original skin pixels exercise native text-window contrast and border retention.
for game,(repo,revision) in revisions.items():
    target=root/game/'Windowskins';target.mkdir(exist_ok=True)
    for name in ('001-Blue01.png','speech hgss 1.png','speech frlg.png','default_opaque.png'):
        url=f'https://raw.githubusercontent.com/infinitefusion/{repo}/{revision}/Graphics/Windowskins/'+urllib.parse.quote(name)
        with urllib.request.urlopen(url,timeout=30) as response:
            (target/name).write_bytes(response.read(1024*1024))
print('Eight pinned windowskins fetched for native contrast checks; never packaged')

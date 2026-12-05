# Kanto illustrated controls

`kanto-icons.png` contains twelve original illustrations generated for this project from the approved Kanto menu concept. It is a transparent 1448×1086 atlas: four columns, three rows, 362×362 pixels per cell. No text is baked into the artwork.

Row 1: electronic Pokédex, backpack, Trainer ID, floppy Save icon.
Row 2: settings gear, Game Menu grid, Game Options tools, Quest Log journal.
Row 3: closed Poké Ball, crossed swords, right-facing sneaker, open INFO book.

`KantoArt` reads the individual source rectangles without making per-frame bitmap copies. Runtime motion respects the existing animation setting. Native vector artwork remains the fallback for unsupported symbols or an unavailable atlas.

# Menu illustrations

`kanto-icons.png` is the existing detailed primary menu atlas: four columns by three rows. It remains byte-identical to the previous release. `KantoArt` maps the slots to game actions and flips the running sneaker to face left while drawing.

`utility-icons.png` is an original generated illustration atlas created for PokéFusionDS on December 6, 2026. Its twelve transparent cells match the primary atlas's painted anime/cel material style. It is not official Infinite Fusion or Pokémon artwork. Row-major slot order:

1. Speed stopwatch; display panels; motion film strip; headphones.
2. Controller; resume badge; exit doorway; wake alarm clock.
3. Vibration motor; diagnostics magnifier/circuit board; report clipboard; download folder.

Both atlases contain artwork only. Labels, saturated option colors, fixed touch geometry, clipping, disabled treatment and runtime motion are implemented in Android code. No raster sheet is sliced into guessed moving object parts. Simple vector artwork remains a fallback if an atlas cannot be decoded.

Character illustrations under `companions/` retain their separate source/provenance and attribution. Pokémon character designs remain the property of their respective owners. PokéFusionDS is an independent fan project and is not affiliated with or endorsed by the Infinite Fusion development team or Pokémon rights holders.

package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Reversible adapters for Kanto and Hoenn. Saves and game rules are never rewritten here. */
public final class FusionSceneBridge {
  private static final String MARK = "# PFD_SCENE_025", PREFIX = "# PFD_SCENE_0";
  private static final String[] PATHS = {
    "Data/Scripts/003_Game processing/002_Scene_Map.rb",
    "Data/Scripts/016_UI/001_UI_PauseMenu.rb",
    "Data/Scripts/016_UI/024_UI_TextEntry.rb",
    "Data/Scripts/016_UI/005_UI_Party.rb",
    "Data/Scripts/016_UI/007_UI_Bag.rb"
  };

  private FusionSceneBridge() {}

  public static boolean enabled(Context c) {
    return !new File(GameInstaller.gameDir(c), ".pfd-disable").exists();
  }

  public static void setEnabled(Context c, boolean enabled) throws IOException {
    File file = new File(GameInstaller.gameDir(c), ".pfd-disable");
    if (enabled) {
      if (file.exists() && !file.delete()) throw new IOException("Cannot enable DS menus");
    } else if (!file.exists() && !file.createNewFile())
      throw new IOException("Cannot disable DS menus");
  }

  private static void write(File file, String value) throws IOException {
    AtomicFile atomic = new AtomicFile(file);
    FileOutputStream out = atomic.startWrite();
    try {
      out.write(value.getBytes(StandardCharsets.UTF_8));
      atomic.finishWrite(out);
    } catch (IOException e) {
      atomic.failWrite(out);
      throw e;
    }
  }

  private static File backup(File root, int i) {
    return new File(new File(root, ".pfd-original"), i + ".txt");
  }

  private static String asset(Context c, String name) throws IOException {
    try (InputStream in = c.getAssets().open(name)) {
      return Util.readText(in);
    }
  }

  public static void prepare(Context c) throws IOException {
    File root = GameInstaller.gameDir(c);
    String title = GameInstaller.gameTitle(c).toLowerCase(Locale.ROOT).replace(" ", "");
    if (!title.contains("infinitefusion")) return;
    StringBuilder status =
        new StringBuilder("PFD025 adapter: ")
            .append(title.contains("hoenn") ? "hoenn" : "kanto")
            .append('\n');
    String[] current = new String[PATHS.length], original = new String[PATHS.length];
    boolean on = enabled(c);
    for (int i = 0; i < PATHS.length; i++) {
      File file = new File(root, PATHS[i]);
      if (!file.isFile()) {
        if (i < 3) {
          Log.w("PokeFusionDS", "Unsupported DS scene: " + PATHS[i]);
          return;
        }
        continue;
      }
      current[i] = Util.readText(file);
      if (current[i].contains(PREFIX)) {
        File copy = backup(root, i);
        if (!copy.isFile())
          throw new IOException("Missing original DS script backup: " + file.getName());
        original[i] = Util.readText(copy);
        if (original[i].contains(PREFIX))
          throw new IOException("Invalid DS script backup: " + file.getName());
      } else original[i] = current[i];
    }
    String[] next = original.clone();
    if (on) {
      try {
        next[0] = GameScriptHooks.map(original[0]);
        if (!original[1].contains("class PokemonPauseMenu_Scene")
            || !original[1].contains("def pbShowCommands(commands)"))
          throw new IOException("Unsupported pause menu");
        next[1] = original[1] + "\n" + asset(c, "pfd_bridge.rb");
        next[2] = GameScriptHooks.naming(original[2]) + "\n" + asset(c, "adapters/naming.rb");
        status.append("Field/menu/naming: installed\n");
      } catch (IOException unsupported) {
        next = original.clone();
        on = false;
        status.append("Original scripts active: ").append(unsupported.getMessage()).append('\n');
      }
      if (on)
        for (int i = 3; i < PATHS.length; i++) {
          if (original[i] == null) {
            status.append(i == 3 ? "Party" : "Bag").append(": native UI (script unavailable)\n");
            continue;
          }
          try {
            next[i] =
                (i == 3 ? GameScriptHooks.party(original[i]) : GameScriptHooks.bag(original[i]))
                    + "\n"
                    + asset(c, i == 3 ? "adapters/party.rb" : "adapters/bag.rb");
            status.append(i == 3 ? "Party" : "Bag").append(": installed\n");
          } catch (IOException unsupported) {
            next[i] = original[i];
            status.append(i == 3 ? "Party" : "Bag").append(": native UI (unsupported revision)\n");
          }
        }
      if (on)
        for (int i = 0; i < next.length; i++)
          if (next[i] != null && !next[i].equals(original[i])) next[i] += "\n" + MARK + "\n";
    } else status.append("DS menus disabled; original scripts active\n");
    File copies = new File(root, ".pfd-original");
    if (on && !copies.isDirectory() && !copies.mkdirs())
      throw new IOException("Cannot create original script backups");
    try {
      for (int i = 0; i < PATHS.length; i++) {
        if (next[i] == null || next[i].equals(current[i])) continue;
        if (next[i].contains(MARK) && !current[i].contains(PREFIX))
          write(backup(root, i), original[i]);
        write(new File(root, PATHS[i]), next[i]);
      }
    } catch (IOException failure) {
      for (int i = 0; i < PATHS.length; i++)
        if (current[i] != null)
          try {
            write(new File(root, PATHS[i]), current[i]);
          } catch (IOException ignored) {
          }
      throw failure;
    }
    write(new File(root, ".pfd-adapter-status"), status.toString());
    Log.i("PokeFusionDS", status.toString());
  }
}

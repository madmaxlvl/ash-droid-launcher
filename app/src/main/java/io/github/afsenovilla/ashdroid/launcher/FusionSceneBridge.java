package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Reversible adapters; backups preserve the user's exact original bytes and line endings. */
public final class FusionSceneBridge {
  private static final String MARK = "# PFD_SCENE_030", PREFIX = "# PFD_SCENE_0";
  private static final String[] PATHS = {
    "Data/Scripts/003_Game processing/002_Scene_Map.rb",
    "Data/Scripts/016_UI/001_UI_PauseMenu.rb",
    "Data/Scripts/016_UI/024_UI_TextEntry.rb",
    "Data/Scripts/016_UI/005_UI_Party.rb",
    "Data/Scripts/016_UI/007_UI_Bag.rb",
    "Data/Scripts/011_Battle/005_Battle scene/008_Scene_Commands.rb",
    "Data/Scripts/052_InfiniteFusion/System/Spped Up.rb",
    "Data/Scripts/007_Objects and windows/011_Messages.rb",
    "Data/Scripts/016_UI/015_UI_Options.rb",
    "Data/Scripts/016_UI/013_UI_Load.rb"
  };
  private static final String[] LABELS = {"Overworld", "Pause", "Keyboard", "Party", "Bag", "Battle", "Speed", "Choices", "Options", "Load menu"};
  private FusionSceneBridge() {}
  public static boolean enabled(Context c) { return !new File(GameInstaller.gameDir(c), ".pfd-disable").exists(); }
  public static void setEnabled(Context c, boolean enabled) throws IOException {
    File file = new File(GameInstaller.gameDir(c), ".pfd-disable");
    if (enabled) { if (file.exists() && !file.delete()) throw new IOException("Cannot enable DS menus"); }
    else if (!file.exists() && !file.createNewFile()) throw new IOException("Cannot disable DS menus");
  }
  private static void write(File file, String value) throws IOException {
    AtomicFile atomic = new AtomicFile(file);
    FileOutputStream out = atomic.startWrite();
    try { out.write(value.getBytes(StandardCharsets.UTF_8)); atomic.finishWrite(out); }
    catch (IOException e) { atomic.failWrite(out); throw e; }
  }
  private static File backup(File root, int i) { return new File(new File(root, ".pfd-original"), i + ".txt"); }
  private static String asset(Context c, String name) throws IOException {
    try (InputStream in = c.getAssets().open(name)) { return Util.readText(in); }
  }
  public static String status(Context c) {
    try { return Util.readText(new File(GameInstaller.gameDir(c), ".pfd-adapter-status")); }
    catch (IOException e) { return "DS adapters have not been prepared. Close the game and launch again."; }
  }
  private static String raw(File file) throws IOException {
    try (InputStream in = new FileInputStream(file); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      byte[] buffer = new byte[8192]; int count;
      while ((count = in.read(buffer)) != -1) {
        if (out.size() + count > 8 * 1024 * 1024) throw new IOException("Game script too large");
        out.write(buffer, 0, count);
      }
      return StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(out.toByteArray())).toString();
    }
  }
  private static void matches(File dir, String basename, List<File> result, int depth) {
    if (depth > 9 || result.size() > 1) return;
    File[] children = dir.listFiles();
    if (children == null) return;
    for (File child : children) {
      if (child.isDirectory()) matches(child, basename, result, depth + 1);
      else if (child.getName().equals(basename)) result.add(child);
      if (result.size() > 1) return;
    }
  }
  private static File locate(File root, String path) throws IOException {
    File exact = new File(root, path);
    if (exact.isFile()) return exact;
    ArrayList<File> found = new ArrayList<>();
    matches(new File(root, "Data/Scripts"), new File(path).getName(), found, 0);
    if (found.size() > 1) throw new IOException("Multiple copies of " + new File(path).getName());
    return found.isEmpty() ? null : found.get(0);
  }
  public static void prepare(Context c) throws IOException { prepare(c, enabled(c)); }
  public static void prepare(Context c, boolean integrate) throws IOException {
    File root = GameInstaller.gameDir(c);
    String title = GameInstaller.gameTitle(c).toLowerCase(Locale.ROOT).replaceAll("\\s", "");
    String slot = GameLibrary.active(c);
    if (!title.contains("infinitefusion") && !slot.equals("kanto") && !slot.equals("hoenn")) return;
    StringBuilder report = new StringBuilder("PFD030 ").append(slot).append(" · JNI scene bridge\n");
    File[] files = new File[PATHS.length];
    String[] current = new String[PATHS.length], original = new String[PATHS.length];
    for (int i = 0; i < PATHS.length; i++) {
      try { files[i] = locate(root, PATHS[i]); }
      catch (IOException e) { report.append(LABELS[i]).append(": native UI — ").append(e.getMessage()).append('\n'); }
      if (files[i] == null) continue;
      current[i] = raw(files[i]);
      if (current[i].contains(PREFIX)) {
        if (!backup(root, i).isFile()) throw new IOException("Missing original script backup: " + files[i].getName());
        original[i] = raw(backup(root, i));
        if (original[i].contains(PREFIX)) throw new IOException("Invalid original script backup: " + files[i].getName());
      } else original[i] = current[i];
    }
    String[] next = original.clone();
    boolean on = integrate, core = on && original[0] != null && original[1] != null;
    if (core) {
      try {
        next[0] = GameScriptHooks.map(original[0]);
        if (!original[1].contains("class PokemonPauseMenu_Scene") || !original[1].contains("def pbShowCommands(commands)")) throw new IOException("Unsupported pause menu");
        next[1] = original[1] + "\n" + asset(c, "pfd_bridge.rb");
        report.append("Overworld / pause: installed\n");
      } catch (IOException e) {
        core = false; next = original.clone();
        report.append("DS core unavailable: ").append(e.getMessage()).append('\n');
      }
    } else report.append(on ? "DS core unavailable: missing map or pause script. Original game UI active.\n" : "DS menus disabled; original game UI active.\n");
    if (core) {
      for (int i = 2; i < PATHS.length; i++) {
        if (original[i] == null) { report.append(LABELS[i]).append(": native UI (script unavailable)\n"); continue; }
        try {
          String script, adapter;
          switch (i) {
            case 2: script = GameScriptHooks.naming(original[i]); adapter = "naming"; break;
            case 3: script = GameScriptHooks.party(original[i]); adapter = "party"; break;
            case 4: script = GameScriptHooks.bag(original[i]); adapter = "bag"; break;
            case 5: script = GameScriptHooks.battle(original[i]); adapter = "battle"; break;
            case 7: script = GameScriptHooks.messages(original[i]); adapter = null; break;
            case 8: script = GameScriptHooks.options(original[i]); adapter = "options"; break;
            case 9: script = GameScriptHooks.loadMenu(original[i]); adapter = null; break;
            default:
              if (!original[i].contains("alias fast_forward_update update") || !original[i].contains("$CanToggle")) throw new IOException("Unsupported game speed adapter");
              script = original[i]; adapter = "speed"; break;
          }
          next[i] = script + (adapter == null ? "" : "\n" + asset(c, "adapters/" + adapter + ".rb"));
          report.append(LABELS[i]).append(": installed\n");
        } catch (IOException e) { report.append(LABELS[i]).append(": native UI — ").append(e.getMessage()).append('\n'); }
      }
      for (int i = 0; i < next.length; i++) if (next[i] != null && !next[i].equals(original[i])) next[i] += "\n" + MARK + "\n";
    }
    File copies = new File(root, ".pfd-original");
    if (core && !copies.isDirectory() && !copies.mkdirs()) throw new IOException("Cannot back up original game scripts");
    try {
      for (int i = 0; i < PATHS.length; i++) {
        if (next[i] == null || next[i].equals(current[i])) continue;
        if (next[i].contains(MARK) && !current[i].contains(PREFIX)) write(backup(root, i), original[i]);
        write(files[i], next[i]);
      }
    } catch (IOException failure) {
      for (int i = 0; i < PATHS.length; i++) if (current[i] != null) try { write(files[i], current[i]); } catch (IOException ignored) { }
      throw failure;
    }
    write(new File(root, ".pfd-adapter-status"), report.toString());
    Log.i("PokeFusionDS", report.toString());
  }
}

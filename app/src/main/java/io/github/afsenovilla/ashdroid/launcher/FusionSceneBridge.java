package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Reversible adapters; backups preserve the user's exact original bytes and line endings. */
public final class FusionSceneBridge {
  private static final String MARK = "# PFD_SCENE_0313", PREFIX = "# PFD_SCENE_0";
  private static final String[] PATHS = {"Data/Scripts/003_Game processing/002_Scene_Map.rb", "Data/Scripts/016_UI/001_UI_PauseMenu.rb", "Data/Scripts/016_UI/024_UI_TextEntry.rb", "Data/Scripts/016_UI/005_UI_Party.rb", "Data/Scripts/016_UI/007_UI_Bag.rb", "Data/Scripts/011_Battle/005_Battle scene/008_Scene_Commands.rb", "Data/Scripts/052_InfiniteFusion/System/Spped Up.rb", "Data/Scripts/007_Objects and windows/011_Messages.rb", "Data/Scripts/016_UI/015_UI_Options.rb", "Data/Scripts/016_UI/013_UI_Load.rb", "Data/Scripts/004_Game classes/010_Game_Player_Visuals.rb", "Data/Scripts/007_Objects and windows/002_MessageConfig.rb", "Data/Scripts/011_Battle/003_Battle/003_Battle_StartAndEnd.rb", "Data/Scripts/011_Battle/003_Battle/001_PokeBattle_BattleCommon.rb", "Data/Scripts/011_Battle/001_Battler/003_Battler_ChangeSelf.rb", "Data/Scripts/014_Pokemon/001_Pokemon.rb", "Data/Scripts/011_Battle/003_Battle/004_Battle_ExpAndMoveLearning.rb", "Data/Scripts/012_Overworld/002_Battle triggering/003_Overworld_WildEncounters.rb", "Data/Scripts/013_Items/001_Item_Utilities.rb", "Data/Scripts/012_Overworld/002_Battle triggering/004_Overworld_EncounterModifiers.rb", "Data/Scripts/011_Battle/003_Battle/007_Battle_Action_UseItem.rb", "Data/Scripts/052_InfiniteFusion/Fusion/Fusing_Unfusing/Unfusing.rb", "Data/Scripts/016_UI/PokemonStorage/PokemonStorageScreen_Fusing.rb", "Data/Scripts/016_UI/012_UI_TrainerCard.rb", "Data/Scripts/016_UI/014_UI_Save.rb", "Data/Scripts/016_UI/Pokedex/003_UI_Pokedex_Main.rb", "Data/Scripts/016_UI/Pokedex/004_UI_Pokedex_Entry.rb", "Data/Scripts/052_InfiniteFusion/Gameplay/Quests/QuestsLogUI.rb", "Data/Scripts/007_Objects and windows/004_SpriteWindow.rb", "Data/Scripts/007_Objects and windows/005_SpriteWindow_text.rb"};
  private static final String[] LABELS = {"Overworld", "Pause", "Keyboard", "Party", "Bag", "Battle", "Speed", "Choices", "Options", "Load menu", "Auto-run", "Text contrast", "Run battles", "Run catches", "Run faints", "Run HP", "EXP Share / caps", "Encounter control", "Reusable machines", "Shiny boost", "Catch validation", "Unfusion protection", "PC fusion protection", "Trainer Card", "Save before exit", "Pokédex list", "Pokédex entry", "Quest Log", "Readable windows", "Readable window colors"};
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
  public static void prepare(Context c,boolean enabled)throws IOException {
    File root=GameInstaller.gameDir(c);String title=GameInstaller.gameTitle(c).toLowerCase(Locale.ROOT).replaceAll("\\s","");
    String edition=GameLibrary.active(c);if(!title.contains("infinitefusion")&&!edition.equals("kanto")&&!edition.equals("hoenn"))return;
    StringBuilder status=new StringBuilder("PFD0313 "+edition+" · JNI scene bridge\n");
    File[] files=new File[PATHS.length];String[] current=new String[PATHS.length],original=new String[PATHS.length];
    for(int i=0;i<PATHS.length;i++){
      try{files[i]=locate(root,PATHS[i]);}catch(IOException e){status.append(LABELS[i]).append(": native UI — ").append(e.getMessage()).append('\n');}
      if(files[i]==null)continue;current[i]=raw(files[i]);original[i]=current[i];
      if(current[i].contains(PREFIX)){
        if(!backup(root,i).isFile())throw new IOException("Missing original script backup: "+files[i].getName());
        original[i]=raw(backup(root,i));if(original[i].contains(PREFIX))throw new IOException("Invalid original script backup: "+files[i].getName());
      }
    }
    String[] next=original.clone();boolean core=enabled&&original[0]!=null&&original[1]!=null;
    if(core){try{
      next[0]=GameScriptHooks.map(original[0]);
      if(!original[1].contains("class PokemonPauseMenu_Scene")||!original[1].contains("def pbShowCommands(commands)"))throw new IOException("Unsupported pause menu");
      next[1]=original[1]+"\n"+asset(c,"pfd_bridge.rb");status.append("Overworld / pause: installed\n");
    }catch(IOException e){next=original.clone();core=false;status.append("DS core unavailable: ").append(e.getMessage()).append('\n');}}
    else status.append(enabled?"DS core unavailable: missing map or pause script. Original game UI active.\n":"DS menus disabled; original game UI active.\n");
    if(core)for(int i=2;i<PATHS.length;i++){
      if(i>=10&&i<=22&&i!=11){if(original[i]!=null)status.append(LABELS[i]).append(": original game behavior restored\n");continue;}
      if(original[i]==null){status.append(LABELS[i]).append(": native UI (script unavailable)\n");continue;}
      try{
        String transformed,adapter=null;
        switch(i){
          case 2:transformed=GameScriptHooks.naming(original[i]);adapter="naming";break;
          case 3:transformed=GameScriptHooks.party(original[i]);adapter="party";break;
          case 4:transformed=GameScriptHooks.bag(original[i]);adapter="bag";break;
          case 5:transformed=GameScriptHooks.battle(original[i]);adapter="battle";break;
          case 7:transformed=GameScriptHooks.messages(original[i]);break;
          case 8:transformed=GameScriptHooks.options(original[i]);adapter="options";break;
          case 9:transformed=GameScriptHooks.loadMenu(original[i]);adapter="load_ui";break;
          case 11:transformed=GameScriptHooks.textContrast(original[i]);adapter="readability";break;
          case 28:transformed=GameScriptHooks.textWindows(original[i]);break;
          case 29:transformed=GameScriptHooks.textWindowColors(original[i]);break;
          case 23:transformed=GameScriptHooks.trainerCard(original[i]);adapter="trainer";break;
          case 24:transformed=GameScriptHooks.safeSave(original[i]);adapter="save_exit";break;
          case 25:transformed=GameScriptHooks.pokedex(original[i]);adapter="pokedex";break;
          case 26:transformed=GameScriptHooks.pokedexEntry(original[i]);adapter="pokedex";break;
          case 27:transformed=GameScriptHooks.quests(original[i]);adapter="quests";break;
          default:if(!original[i].contains("alias fast_forward_update update")||!original[i].contains("$CanToggle"))throw new IOException("Unsupported game speed adapter");transformed=original[i];adapter="speed";
        }
        next[i]=transformed+(adapter==null?"":"\n"+asset(c,"adapters/"+adapter+".rb"));status.append(LABELS[i]).append(": installed\n");
      }catch(IOException e){status.append(LABELS[i]).append(": native UI — ").append(e.getMessage()).append('\n');}
    }
    if(core)for(int i=0;i<next.length;i++)if(next[i]!=null&&!next[i].equals(original[i]))next[i]+="\n"+MARK+"\n";
    File directory=new File(root,".pfd-original");if(core&&!directory.isDirectory()&&!directory.mkdirs())throw new IOException("Cannot back up original game scripts");
    try{for(int i=0;i<PATHS.length;i++)if(next[i]!=null&&!next[i].equals(current[i])){
      if(next[i].contains(MARK)&&!current[i].contains(PREFIX))write(backup(root,i),original[i]);write(files[i],next[i]);
    }}catch(IOException e){for(int i=0;i<PATHS.length;i++)if(current[i]!=null)try{write(files[i],current[i]);}catch(IOException ignored){}throw e;}
    write(new File(root,".pfd-adapter-status"),status.toString());Log.i("PokeFusionDS",status.toString());
  }
}

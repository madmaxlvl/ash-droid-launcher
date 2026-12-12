package org.libsdl.app;

import static org.junit.Assert.*;

import android.content.Context;
import io.github.afsenovilla.ashdroid.launcher.FusionSceneBridge;
import io.github.afsenovilla.ashdroid.launcher.GameInstaller;
import java.nio.file.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class FusionSceneBridgeTest {
  private Context context;
  private Path root;
  private final String[] paths = {
    "003_Game processing/002_Scene_Map.rb",
    "016_UI/001_UI_PauseMenu.rb",
    "016_UI/024_UI_TextEntry.rb",
    "016_UI/005_UI_Party.rb",
    "016_UI/007_UI_Bag.rb"
  };
  private final String[] originals = {
    "class Scene_Map\n  def update\n  end\nend\n",
    "class PokemonPauseMenu_Scene\n  def pbShowCommands(commands)\n  end\nend\n",
    "class PokemonEntryScene2\n  def pbEntry\n    loop do\n      pbUpdate\n    end\n    return ret\n  end\n  def pbEndScene\n  end\nend\n  if ($PokemonSystem.textinput==1 rescue false)   # Keyboard\n",
    "      self.update\n      oldsel = @activecmd\n",
    "        pbUpdate\n"
        + "        if itemwindow.sorting && itemwindow.index>=thispocket.length\n"
        + "          if Input.trigger?(Input::LEFT)\n"
        + "            newpocket = itemwindow.pocket\n"
        + "          elsif Input.trigger?(Input::RIGHT)\n"
        + "            newpocket = itemwindow.pocket\n"
  };

  @Before
  public void setup() throws Exception {
    context = RuntimeEnvironment.getApplication();
    root = GameInstaller.gameDir(context).toPath();
    Files.createDirectories(root);
    Files.write(root.resolve("Game.ini"), "[Game]\nTitle=infinitefusion\n".getBytes("UTF-8"));
    for (int i = 0; i < paths.length; i++) {
      Path file = script(i);
      Files.createDirectories(file.getParent());
      Files.write(file, originals[i].getBytes("UTF-8"));
    }
    Files.write(root.resolve("FixtureSave.rxdata"), new byte[] {1, 2, 3, 4});
  }

  private Path script(int i) {
    return root.resolve("Data/Scripts/" + paths[i]);
  }

  private String read(Path path) throws Exception {
    return new String(Files.readAllBytes(path), "UTF-8");
  }
  @Test public void controlsNeverInstallHooks() throws Exception {
    for(boolean enabled:new boolean[]{true,false,true}){
      FusionSceneBridge.setEnabled(context,enabled);
      FusionSceneBridge.prepare(context);
      for(int i=0;i<paths.length;i++)assertEquals(originals[i],read(script(i)));
    }
    assertArrayEquals(new byte[]{1,2,3,4},Files.readAllBytes(root.resolve("FixtureSave.rxdata")));
  }

  @Test public void migrateOnlyMarkedScripts() throws Exception {
    Path backups=Files.createDirectories(root.resolve(".pfd-original"));
    byte[] original="Pokémon\r\n".getBytes("UTF-8");
    Files.write(backups.resolve("1.txt"),original);
    Files.write(script(1),"patched\n# PFD_SCENE_0313\n".getBytes("UTF-8"));
    Files.write(backups.resolve("0.txt"),original);
    FusionSceneBridge.prepare(context);
    FusionSceneBridge.prepare(context);
    assertArrayEquals(original,Files.readAllBytes(script(1)));
    assertEquals(originals[0],read(script(0)));
  }

  @Test public void validateBeforeRestoring() throws Exception {
    Path backups=Files.createDirectories(root.resolve(".pfd-original"));
    Files.write(backups.resolve("0.txt"),originals[0].getBytes("UTF-8"));
    Files.deleteIfExists(backups.resolve("1.txt"));
    byte[] patched="# PFD_SCENE_0313\n".getBytes("UTF-8");
    Files.write(script(0),patched);
    Files.write(script(1),patched);
    try { FusionSceneBridge.prepare(context); fail("Missing backup"); }
    catch(java.io.IOException expected){assertTrue(expected.getMessage().contains("Missing original"));}
    assertArrayEquals(patched,Files.readAllBytes(script(0)));
  }
}

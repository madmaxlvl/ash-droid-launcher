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

  @Test
  public void installationIsIdempotentAndDisableRestoresExactOriginals() throws Exception {
    FusionSceneBridge.prepare(context);
    String[] once = new String[paths.length];
    for (int i = 0; i < paths.length; i++) {
      once[i] = read(script(i));
      assertTrue(once[i].contains("# PFD_SCENE_0313"));
      assertEquals(originals[i], read(root.resolve(".pfd-original/" + i + ".txt")));
    }
    FusionSceneBridge.prepare(context);
    for (int i = 0; i < paths.length; i++) assertEquals(once[i], read(script(i)));
    FusionSceneBridge.setEnabled(context, false);
    FusionSceneBridge.prepare(context);
    for (int i = 0; i < paths.length; i++) assertEquals(originals[i], read(script(i)));
    assertArrayEquals(
        new byte[] {1, 2, 3, 4}, Files.readAllBytes(root.resolve("FixtureSave.rxdata")));
  }

  @Test
  public void unsupportedCoreRevisionKeepsOriginalGameplayScripts() throws Exception {
    Files.write(script(0), "# Unsupported map revision\n".getBytes("UTF-8"));
    FusionSceneBridge.prepare(context);
    assertEquals("# Unsupported map revision\n", read(script(0)));
    for (int i = 1; i < paths.length; i++) assertEquals(originals[i], read(script(i)));
    assertTrue(read(root.resolve(".pfd-adapter-status")).contains("DS core unavailable"));
  }

  @Test
  public void unsupportedOptionalPartyAdapterRetainsNativeParty() throws Exception {
    Files.write(script(3), "# Unsupported party revision\n".getBytes("UTF-8"));
    FusionSceneBridge.prepare(context);
    assertEquals("# Unsupported party revision\n", read(script(3)));
    assertTrue(read(script(1)).contains("# PFD_SCENE_0313"));
    assertTrue(read(root.resolve(".pfd-adapter-status")).contains("Party: native UI"));
  }
  @Test
  public void windowsLineEndingsAndBomRestoreByteForByte() throws Exception {
    byte[][] expected = new byte[paths.length][];
    for (int i = 0; i < paths.length; i++) {
      expected[i] = ("\ufeff" + originals[i].replace("\n", "\r\n")).getBytes("UTF-8");
      Files.write(script(i), expected[i]);
    }
    FusionSceneBridge.prepare(context);
    for (int i = 0; i < paths.length; i++) assertTrue(read(script(i)).contains("# PFD_SCENE_0313"));
    FusionSceneBridge.setEnabled(context, false);
    FusionSceneBridge.prepare(context);
    for (int i = 0; i < paths.length; i++) assertArrayEquals(expected[i], Files.readAllBytes(script(i)));
  }

  @Test
  public void unsupportedKeyboardDoesNotDisableOverworldAndBag() throws Exception {
    Files.write(script(2), "# Unsupported naming version".getBytes("UTF-8"));
    FusionSceneBridge.prepare(context);
    assertTrue(read(script(0)).contains("# PFD_SCENE_0313"));
    assertTrue(read(script(4)).contains("# PFD_SCENE_0313"));
    assertEquals("# Unsupported naming version", read(script(2)));
    assertTrue(FusionSceneBridge.status(context).contains("Keyboard: native UI"));
  }

  @Test
  public void upgradeReplaces027HooksFromOriginalBackupsAndRetainsSaves() throws Exception {
    Path copies = root.resolve(".pfd-original");
    Files.createDirectories(copies);
    for (int i = 0; i < paths.length; i++) {
      Files.write(copies.resolve(i + ".txt"), originals[i].getBytes("UTF-8"));
      Files.write(script(i), (originals[i] + "\n# PFD_SCENE_027\n# PFDField026 legacy hook\n").getBytes("UTF-8"));
    }
    FusionSceneBridge.prepare(context);
    assertFalse(read(script(0)).contains("PFDField026"));
    assertFalse(read(script(0)).contains("prepend"));
    assertTrue(read(script(0)).contains("PFD map notification"));
    for (int i = 0; i < paths.length; i++) {
      assertTrue(read(script(i)).contains("# PFD_SCENE_0313"));
      assertEquals(originals[i], read(copies.resolve(i + ".txt")));
    }
    assertArrayEquals(new byte[]{1,2,3,4}, Files.readAllBytes(root.resolve("FixtureSave.rxdata")));
    FusionSceneBridge.setEnabled(context, false);
    FusionSceneBridge.prepare(context);
    for (int i = 0; i < paths.length; i++) assertEquals(originals[i], read(script(i)));
  }
  @Test
  public void upgradeReplaces028And029HooksWithoutDuplicatingBackups() throws Exception {
    Path copies = root.resolve(".pfd-original");
    Files.createDirectories(copies);
    for (int i = 0; i < paths.length; i++) {
      Files.write(copies.resolve(i + ".txt"), originals[i].getBytes("UTF-8"));
      Files.write(script(i), (originals[i] + "\n# PFD_SCENE_028\n# PFDField026 legacy hook\n").getBytes("UTF-8"));
    }
    FusionSceneBridge.prepare(context);
    assertFalse(read(script(0)).contains("PFDField026"));
    assertFalse(read(script(0)).contains("prepend"));
    assertTrue(read(script(0)).contains("PFD map notification"));
    for (int i = 0; i < paths.length; i++) {
      assertTrue(read(script(i)).contains("# PFD_SCENE_0313"));
      assertEquals(originals[i], read(copies.resolve(i + ".txt")));
    }
    assertArrayEquals(new byte[]{1,2,3,4}, Files.readAllBytes(root.resolve("FixtureSave.rxdata")));
    FusionSceneBridge.setEnabled(context, false);
    FusionSceneBridge.prepare(context);
    for (int i = 0; i < paths.length; i++) assertEquals(originals[i], read(script(i)));
  }

  @Test public void safeLaunchRestoresScriptsWithoutChangingDsPreference() throws Exception {
    FusionSceneBridge.prepare(context);
    FusionSceneBridge.prepare(context,false);
    assertTrue(FusionSceneBridge.enabled(context));
    for(int i=0;i<paths.length;i++)assertEquals(originals[i],read(script(i)));
    FusionSceneBridge.prepare(context);
    assertTrue(read(script(0)).contains("# PFD_SCENE_0313"));
  }

  @Test public void nativeTextWindowUpgradeInstallsFromOriginalsAndRestoresThemExactly()throws Exception {
    String reference=System.getenv("PFD_REFERENCE_ROOT");assertNotNull("Pinned game fixtures are required",reference);
    String[] names={"002_MessageConfig.rb","004_SpriteWindow.rb","005_SpriteWindow_text.rb"};
    for(String edition:new String[]{"kanto","hoenn"}) {
      String[] original=new String[names.length];
      FusionSceneBridge.prepare(context,false);
      for(int i=0;i<names.length;i++) {
        Path path=root.resolve("Data/Scripts/007_Objects and windows/"+names[i]);Files.createDirectories(path.getParent());
        original[i]=read(Paths.get(reference,edition,names[i]));Files.write(path,original[i].getBytes("UTF-8"));
      }
      FusionSceneBridge.prepare(context,true);
      for(int i=0;i<names.length;i++) {
        String patched=read(root.resolve("Data/Scripts/007_Objects and windows/"+names[i]));
        assertTrue(patched.contains("PFDReadability0313"));assertTrue(patched.contains("# PFD_SCENE_0313"));
      }
      assertTrue(FusionSceneBridge.status(context).contains("Readable windows: installed"));
      FusionSceneBridge.prepare(context,false);
      for(int i=0;i<names.length;i++)assertEquals(original[i],read(root.resolve("Data/Scripts/007_Objects and windows/"+names[i])));
      assertArrayEquals(new byte[]{1,2,3,4},Files.readAllBytes(root.resolve("FixtureSave.rxdata")));
    }
  }
}

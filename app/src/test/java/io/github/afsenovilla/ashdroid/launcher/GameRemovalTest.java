package io.github.afsenovilla.ashdroid.launcher;
import static org.junit.Assert.*;
import android.content.Context;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
@RunWith(RobolectricTestRunner.class) @Config(sdk=33)
public class GameRemovalTest {
  private Context context;private File root,game;
  private void put(File f,String data)throws Exception{f.getParentFile().mkdirs();Files.write(f.toPath(),data.getBytes("UTF-8"));}
  private String read(File f)throws Exception{return new String(Files.readAllBytes(f.toPath()),"UTF-8");}
  @Before public void setup()throws Exception{
    context=RuntimeEnvironment.getApplication();context.getSharedPreferences("pfd-storage",0).edit().clear().commit();
    root=Files.createTempDirectory("pfd-removal").toFile();game=new File(root,"game");
    put(new File(game,".ashdroid_installed"),"");put(new File(game,"Data/Scripts.rxdata"),"asset");
  }
  private void remove()throws Exception{GameRemoval.remove(root,game,text->{});}
  @Test public void uninstallRetainsPrimaryConflictingSavesAndBackupTrees()throws Exception{
    put(new File(root,"saves/Game.rxdata"),"current");put(new File(game,"Game.rxdata"),"older-conflict");put(new File(game,"Save Files/Other.rxdata"),"nested");put(new File(game,"backups/session/Game.rxdata"),"backup");
    remove();assertFalse(game.exists());assertEquals("current",read(new File(root,"saves/Game.rxdata")));assertEquals("nested",read(new File(root,"saves/Other.rxdata")));
    File[] retained=new File(root,".pfd-retained-saves").listFiles();assertEquals(1,retained.length);assertEquals("older-conflict",read(new File(retained[0],"Game.rxdata")));assertEquals("backup",read(new File(retained[0],"backups/session/Game.rxdata")));
    // Reinstall save adoption keeps the edition's current progress.
    put(new File(game,"Game.rxdata"),"new-game-default");SaveFiles.seed(game,new File(root,"saves"));assertEquals("current",read(new File(root,"saves/Game.rxdata")));
  }
  @Test public void unmarkedOrMismatchedOrUnavailableFoldersAreNeverDeleted()throws Exception{
    assertThrows(IOException.class,()->GameRemoval.remove(root,new File(root,"elsewhere"),text->{}));assertTrue(game.exists());
    assertTrue(new File(game,".ashdroid_installed").delete());assertThrows(IOException.class,()->remove());assertEquals("asset",read(new File(game,"Data/Scripts.rxdata")));
    File missing=new File(root,"missing");assertThrows(IOException.class,()->GameRemoval.remove(missing,new File(missing,"game"),text->{}));
  }
  @Test public void recoveryDirectoryFailureStopsBeforeRemovingAssets()throws Exception{
    put(new File(game,"Game.rxdata"),"keep");put(new File(root,".pfd-retained-saves"),"blocking file");assertThrows(IOException.class,()->remove());
    assertEquals("asset",read(new File(game,"Data/Scripts.rxdata")));assertEquals("keep",read(new File(game,"Game.rxdata")));
  }
  @Test public void assetSymlinksDoNotDeleteExternalTargetsAndLinkedRootIsRejected()throws Exception{
    File outside=Files.createTempDirectory("pfd-external").toFile();put(new File(outside,"keep.txt"),"external");Files.createSymbolicLink(new File(game,"extra").toPath(),outside.toPath());
    remove();assertEquals("external",read(new File(outside,"keep.txt")));
    Files.createSymbolicLink(game.toPath(),outside.toPath());assertThrows(IOException.class,()->remove());assertTrue(outside.exists());
  }
  @Test public void uninstallingInactiveEditionDoesNotChangeTheSelectedGame()throws Exception{
    context.getSharedPreferences("pfd-storage",0).edit().putString("hoenn",root.getPath()).commit();GameLibrary.select(context,"kanto");
    File active=GameLibrary.gameFolder(context,GameLibrary.Game.KANTO);put(new File(active,"keep.txt"),"active");
    GameLibrary.uninstall(context,GameLibrary.Game.HOENN,game,text->{});assertEquals("kanto",GameLibrary.active(context));assertEquals("active",read(new File(active,"keep.txt")));assertFalse(game.exists());
  }
  @Test public void linkedExternalGameIsDetachedWithoutDeletingItsFiles()throws Exception{
    context.getSharedPreferences("pfd-storage",0).edit().putString("direct-hoenn",game.getCanonicalPath()).commit();
    GameLibrary.uninstall(context,GameLibrary.Game.HOENN,game,text->{});assertFalse(GameLibrary.linked(context,GameLibrary.Game.HOENN));assertEquals("asset",read(new File(game,"Data/Scripts.rxdata")));
  }
  @Test public void activeRuntimeLeaseBlocksRemoval()throws Exception{
    context.getSharedPreferences("pfd-storage",0).edit().putString("hoenn",root.getPath()).commit();GameLibrary.beginRuntime(context);
    try{assertThrows(IOException.class,()->GameLibrary.uninstall(context,GameLibrary.Game.HOENN,game,text->{}));assertTrue(game.exists());}finally{GameLibrary.endRuntime();}
  }
  @Test public void savedLocationInsideAssetsRequiresExportBeforeRemoval()throws Exception{
    context.getSharedPreferences("pfd-storage",0).edit().putString("hoenn",root.getPath()).putString("saves-hoenn",new File(game,"my-progress").getPath()).commit();
    assertThrows(IOException.class,()->GameLibrary.uninstall(context,GameLibrary.Game.HOENN,game,text->{}));assertTrue(game.exists());
  }
}

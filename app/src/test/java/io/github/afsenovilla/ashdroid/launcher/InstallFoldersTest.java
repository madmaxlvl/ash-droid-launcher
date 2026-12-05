package io.github.afsenovilla.ashdroid.launcher;

import static org.junit.Assert.*;
import android.content.Context;
import android.net.Uri;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33)
public class InstallFoldersTest {
    private Context c;private File storage;
    @Before public void setup()throws Exception {
        c=RuntimeEnvironment.getApplication();GameLibrary.endRuntime();c.getSharedPreferences("pfd-storage",0).edit().clear().commit();
        storage=Files.createTempDirectory("adventure-storage-").toFile();
    }
    private void put(File f,String s)throws Exception{f.getParentFile().mkdirs();Files.write(f.toPath(),s.getBytes("UTF-8"));}
    @Test public void newFoldersSupportUnicodeWithoutReplacingAnExistingDirectory()throws Exception {
        File target=InstallFolders.createChild(storage,storage,"  PokéFusion Kanto  ");
        assertEquals(new File(storage,"PokéFusion Kanto").getCanonicalFile(),target);assertTrue(target.isDirectory());
        put(new File(target,"keep.txt"),"keep");assertThrows(IOException.class,()->InstallFolders.createChild(storage,storage,"PokéFusion Kanto"));
        assertEquals("keep",new String(Files.readAllBytes(new File(target,"keep.txt").toPath()),"UTF-8"));
    }
    @Test public void traversalControlNamesAndEscapingSymlinksAreRejected()throws Exception {
        for(String name:new String[]{"",".","..","../outside","nested/folder","a\\b",".hidden","bad\nname"})
            assertThrows(name,IOException.class,()->InstallFolders.createChild(storage,storage,name));
        File outside=Files.createTempDirectory("outside-storage-").toFile();
        File shortcut=new File(storage,"shortcut");Files.createSymbolicLink(shortcut.toPath(),outside.toPath());
        assertThrows(IOException.class,()->InstallFolders.createChild(storage,shortcut,"escape"));assertFalse(new File(outside,"escape").exists());
    }
    @Test public void reviewingDoesNotChangePreferencesAndExactDestinationIsUsed()throws Exception {
        File target=InstallFolders.createChild(storage,storage,"My Adventure");File before=GameLibrary.slot(c,"kanto");
        assertEquals(target,InstallFolders.review(c,"kanto",target));assertEquals(before,GameLibrary.slot(c,"kanto"));
        GameLibrary.setInstallDestination(c,"kanto",target);assertEquals(target,GameLibrary.slot(c,"kanto"));
        assertFalse(new File(target,"PokéFusionDS").exists());assertFalse(new File(target,"game").exists());
    }
    @Test public void editionLocationsNonemptyFoldersAndRetainedSavesAreProtected()throws Exception {
        File kanto=InstallFolders.createChild(storage,storage,"Kanto");GameLibrary.setInstallDestination(c,"kanto",kanto);
        File inside=InstallFolders.createChild(storage,kanto,"Hoenn");
        assertThrows(IOException.class,()->GameLibrary.setInstallDestination(c,"hoenn",inside));
        File occupied=InstallFolders.createChild(storage,storage,"Occupied");put(new File(occupied,"keep.txt"),"keep");
        assertThrows(IOException.class,()->GameLibrary.setInstallDestination(c,"hoenn",occupied));
        put(new File(kanto,"saves/Game.rxdata"),"progress");File replacement=InstallFolders.createChild(storage,storage,"Replacement");
        assertThrows(IOException.class,()->GameLibrary.setInstallDestination(c,"kanto",replacement));
        assertEquals(kanto,InstallFolders.review(c,"kanto",kanto));assertTrue(new File(kanto,"saves/Game.rxdata").isFile());
    }
    @Test public void runtimeAndLinkedGamesPreventChangingInstallationPaths()throws Exception {
        File destination=InstallFolders.createChild(storage,storage,"Kanto");GameLibrary.beginRuntime(c);
        try{assertThrows(IOException.class,()->GameLibrary.setInstallDestination(c,"kanto",destination));}
        finally{GameLibrary.endRuntime();}
        c.getSharedPreferences("pfd-storage",0).edit().putString("direct-kanto",new File(storage,"Original").getPath()).commit();
        assertThrows(IOException.class,()->GameLibrary.setInstallDestination(c,"kanto",destination));
    }
    @Test public void wrongEditionZipIsRejectedBeforeReplacingExistingGameOrSaves()throws Exception {
        File target=InstallFolders.createChild(storage,storage,"Kanto");GameLibrary.setInstallDestination(c,"kanto",target);GameLibrary.select(c,"kanto");
        put(new File(target,"game/Game.ini"),"[Game]\nTitle=infinitefusion\n");put(new File(target,"game/Data/Scripts.rxdata"),"original scripts");put(new File(target,"game/.ashdroid_installed"),"");
        put(new File(target,"saves/Game.rxdata"),"original save");
        File archive=new File(storage,"hoenn.zip");
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(archive))) {
            for(String name:new String[]{"Game.ini","Data/Scripts.rxdata","Graphics/","Audio/"}) {
                zip.putNextEntry(new ZipEntry(name));if(!name.endsWith("/"))zip.write((name.equals("Game.ini")?"[Game]\nTitle=infinitefusion-hoenn\n":"other scripts").getBytes("UTF-8"));zip.closeEntry();
            }
        }
        assertThrows(IOException.class,()->GameInstaller.importZip(c,Uri.fromFile(archive),(done,total,file)->{}));
        assertEquals("original scripts",new String(Files.readAllBytes(new File(target,"game/Data/Scripts.rxdata").toPath()),"UTF-8"));
        assertEquals("original save",new String(Files.readAllBytes(new File(target,"saves/Game.rxdata").toPath()),"UTF-8"));
        assertFalse(new File(target,"game_import").exists());
    }
    @Test public void interruptedCopiesKeepTheSourceAndDoNotCommitAnInstallation()throws Exception {
        File source=new File(storage,"source");put(new File(source,"Game.ini"),"[Game]\nTitle=infinitefusion\n");put(new File(source,"Data/Scripts.rxdata"),"source scripts");new File(source,"Graphics").mkdir();new File(source,"Audio").mkdir();
        File target=InstallFolders.createChild(storage,storage,"target");GameLibrary.setInstallDestination(c,"kanto",target);
        Thread.currentThread().interrupt();
        try{assertThrows(InterruptedIOException.class,()->GameLibrary.importFolder(c,GameLibrary.Game.KANTO,source,s->{}));}
        finally{Thread.interrupted();}
        assertTrue(new File(source,"Data/Scripts.rxdata").isFile());assertFalse(new File(target,"game").exists());
        assertEquals(0,target.list().length);
    }
    @Test public void validZipInstallsIntoTheReviewedFolderAndRetainsExistingProgress()throws Exception {
        File target=InstallFolders.createChild(storage,storage,"Chosen Kanto");GameLibrary.setInstallDestination(c,"kanto",target);GameLibrary.select(c,"kanto");
        put(new File(target,"game/Game.ini"),"[Game]\nTitle=infinitefusion\n");put(new File(target,"game/Data/Scripts.rxdata"),"old scripts");put(new File(target,"game/.ashdroid_installed"),"");
        put(new File(target,"saves/Game.rxdata"),"current progress");
        File archive=new File(storage,"kanto.zip");
        try(ZipOutputStream zip=new ZipOutputStream(new FileOutputStream(archive))) {
            for(String name:new String[]{"Game.ini","Data/Scripts.rxdata","Graphics/","Audio/"}) {
                zip.putNextEntry(new ZipEntry(name));if(!name.endsWith("/"))zip.write((name.equals("Game.ini")?"[Game]\nTitle=infinitefusion\n":"new scripts").getBytes("UTF-8"));zip.closeEntry();
            }
        }
        GameInstaller.importZip(c,Uri.fromFile(archive),(done,total,file)->{});
        assertEquals("new scripts",Util.readText(new File(target,"game/Data/Scripts.rxdata")));assertTrue(GameLibrary.installed(c,GameLibrary.Game.KANTO));
        assertEquals("current progress",Util.readText(new File(target,"saves/Game.rxdata")));assertFalse(new File(target,"game_import").exists());
        assertTrue(archive.isFile());assertEquals(target,GameLibrary.slot(c,"kanto"));
    }
}

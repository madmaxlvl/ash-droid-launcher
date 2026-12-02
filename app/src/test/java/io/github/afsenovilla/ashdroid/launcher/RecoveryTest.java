package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import java.io.*;
import java.nio.file.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
public class RecoveryTest {
    Context c; File root,game;
    @Before public void setup() throws Exception {
        c=RuntimeEnvironment.getApplication();c.getSharedPreferences("pfd-storage",0).edit().clear().commit();
        root=Files.createTempDirectory("pfd-recovery").toFile();game=new File(root,"kanto/game");
        new File(game,"Data").mkdirs();new File(game,"Graphics").mkdirs();new File(game,"Audio").mkdirs();
        put(new File(game,"Game.ini"),"[Game]\nTitle=infinitefusion\n");put(new File(game,"Data/Scripts.rxdata"),"script archive fixture");
        GameLibrary.select(c,"kanto");
        File old=new File(GameLibrary.root(c),"saves");if(old.exists())Util.deleteRecursive(old);
        GameLibrary.link(c,GameLibrary.Game.KANTO,game);
    }
    static void put(File f,String text)throws Exception{f.getParentFile().mkdirs();Files.write(f.toPath(),text.getBytes("UTF-8"));}
    @Test public void linkedManagedLayoutRediscoversSiblingSaves() throws Exception {
        File save=new File(root,"kanto/saves/Game.rxdata");put(save,"external-progress");
        GameInstaller.prepareSaves(c);assertEquals(save.getParentFile().getCanonicalFile(),GameInstaller.saveDir(c).getCanonicalFile());
        c.getSharedPreferences("pfd-storage",0).edit().clear().commit();
        GameLibrary.link(c,GameLibrary.Game.KANTO,game);
        assertEquals("external-progress",Util.readText(new File(GameInstaller.saveDir(c),"Game.rxdata")));
    }
    @Test public void privateProgressIsCopiedAndRetained()throws Exception {
        File old=new File(GameLibrary.root(c),"saves/Game.rxdata");put(old,"private-progress");
        GameInstaller.prepareSaves(c);
        assertEquals("private-progress",Util.readText(new File(GameInstaller.saveDir(c),"Game.rxdata")));
        assertEquals(new File(root,"kanto/saves").getCanonicalFile(),GameInstaller.saveDir(c).getCanonicalFile());
        assertTrue(old.isFile());
    }
    @Test public void differentExistingSavesAreNeverAutomaticallyReplaced()throws Exception {
        File old=new File(GameLibrary.root(c),"saves/Game.rxdata"),external=new File(root,"kanto/saves/Game.rxdata");
        put(old,"current-private");put(external,"different-external");GameInstaller.prepareSaves(c);
        assertEquals(old.getParentFile().getCanonicalFile(),GameInstaller.saveDir(c).getCanonicalFile());
        assertEquals("different-external",Util.readText(external));assertEquals("current-private",Util.readText(old));
    }
    @Test public void snapshotsDeduplicateAndRestoreWithCollisionBackup()throws Exception {
        GameInstaller.prepareSaves(c);File save=new File(GameInstaller.saveDir(c),"Game.rxdata");put(save,"first");
        SaveBackups.snapshot(c);File[] backups=SaveBackups.list(c);assertEquals(1,backups.length);
        SaveBackups.snapshot(c);assertEquals(1,SaveBackups.list(c).length);
        put(save,"second");put(new File(GameInstaller.saveDir(c),"Other.rxdata"),"keep-other");
        SaveBackups.restore(c,backups[0]);assertEquals("first",Util.readText(save));
        assertEquals("keep-other",Util.readText(new File(GameInstaller.saveDir(c),"Other.rxdata")));
        File[] saved=SaveBackups.root(c).listFiles(f->f.getName().startsWith("before-restore-"));
        assertEquals("second",Util.readText(new File(saved[0],"Game.rxdata")));
    }
    @Test public void corruptSnapshotCannotReplaceProgress()throws Exception {
        GameInstaller.prepareSaves(c);File save=new File(GameInstaller.saveDir(c),"Game.rxdata");put(save,"first");SaveBackups.snapshot(c);
        File backup=SaveBackups.list(c)[0];put(new File(backup,"Game.rxdata"),"tampered");put(save,"current");
        try{SaveBackups.restore(c,backup);fail();}catch(IOException expected){}
        assertEquals("current",Util.readText(save));
    }
    @Test public void snapshotRetentionLeavesPrimaryAndUnrelatedFoldersAlone()throws Exception {
        GameInstaller.prepareSaves(c);File save=new File(GameInstaller.saveDir(c),"Game.rxdata");
        File unrelated=new File(SaveBackups.root(c),"my-folder/Game.rxdata");put(unrelated,"keep");
        for(int i=0;i<13;i++){put(save,"version-"+i);SaveBackups.snapshot(c);}
        assertEquals(10,SaveBackups.list(c).length);assertEquals("keep",Util.readText(unrelated));assertEquals("version-12",Util.readText(save));
    }
    @Test public void prepExceptionIsRecordedBeforeNativeActivity()throws Exception {
        String token=StartupReport.prepare(c,false);StartupReport.failure(c,"test preparation",new SecurityException("fixture permission"));
        String report=StartupReport.read(c,false);assertTrue(report.contains("Attempt "+token));assertTrue(report.contains("SecurityException: fixture permission"));
        StartupReport.prepare(c,true);assertTrue(StartupReport.read(c,true).contains("test preparation"));assertTrue(StartupReport.read(c,false).contains("Safe launch true"));
    }
    @Test public void failedBackupDoesNotChangePrimary()throws Exception {
        File saves=new File(root,"test-saves");put(new File(saves,"Game.rxdata"),"keep");File bad=new File(root,"blocked");put(bad,"file");
        try{SaveBackups.snapshot(saves,bad);fail();}catch(IOException expected){}
        assertEquals("keep",Util.readText(new File(saves,"Game.rxdata")));
    }
    @Test public void exportedZipIncludesSnapshotsButImportSelectsCurrentProgress()throws Exception {
        GameInstaller.prepareSaves(c);File save=new File(GameInstaller.saveDir(c),"Game.rxdata");put(save,"older");SaveBackups.snapshot(c);
        put(save,"current");SaveBackups.snapshot(c);
        File archive=new File(root,"export.zip");GameInstaller.exportSaves(c,android.net.Uri.fromFile(archive));
        try(java.util.zip.ZipFile zip=new java.util.zip.ZipFile(archive)) {
            assertNotNull(zip.getEntry("pfd-current/Game.rxdata"));
            int snapshots=0;java.util.Enumeration<? extends java.util.zip.ZipEntry> entries=zip.entries();
            while(entries.hasMoreElements()){String name=entries.nextElement().getName();if(name.startsWith("automatic-backups/")&&name.endsWith("/Game.rxdata"))snapshots++;}
            assertEquals(2,snapshots);
        }
        put(save,"replace me");GameInstaller.importSaves(c,android.net.Uri.fromFile(archive));
        assertEquals("current",Util.readText(save));
    }
}

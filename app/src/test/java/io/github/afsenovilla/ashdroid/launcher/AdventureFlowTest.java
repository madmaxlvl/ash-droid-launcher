package io.github.afsenovilla.ashdroid.launcher;

import static org.junit.Assert.*;
import android.app.AlertDialog;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.Files;
import java.util.concurrent.atomic.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class AdventureFlowTest {
    private LauncherActivity activity;
    @Before public void setup() {
        RuntimeEnvironment.setQualifiers("w620dp-h540dp-land-xhdpi");
        io.github.afsenovilla.ashdroid.ui.UiMotion.set(RuntimeEnvironment.getApplication(),0);
        activity=Robolectric.buildActivity(LauncherActivity.class).create().get();
    }
    private Object call(String name,Class<?>[] types,Object...args)throws Exception {
        Method m=LauncherActivity.class.getDeclaredMethod(name,types);m.setAccessible(true);Object result=m.invoke(activity,args);Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();return result;
    }
    private String allText(View view) {
        StringBuilder s=new StringBuilder();if(view instanceof TextView)s.append(((TextView)view).getText()).append('\n');
        if(view.getContentDescription()!=null)s.append(view.getContentDescription()).append('\n');
        if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)s.append(allText(((ViewGroup)view).getChildAt(i)));
        return s.toString();
    }
    private <T> T first(View view,Class<T> type) {
        if(type.isInstance(view))return type.cast(view);
        if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){T result=first(((ViewGroup)view).getChildAt(i),type);if(result!=null)return result;}
        return null;
    }
    private void save(String name,View view,int width,int height)throws Exception {
        view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));view.layout(0,0,width,height);
        Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);view.draw(new Canvas(b));
        File file=new File("build/reports/ds-ui046/"+name);file.getParentFile().mkdirs();try(OutputStream out=new FileOutputStream(file)){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}b.recycle();
    }
    @Test public void launcherIsAnEditionLibraryAndOptionsAreSeparate()throws Exception {
        call("render",new Class<?>[0]);View root=activity.getWindow().getDecorView();String copy=allText(root);
        assertTrue(copy.contains("KANTO"));assertTrue(copy.contains("HOENN"));assertTrue(copy.contains("App Options"));
        assertFalse(copy.contains("Opponent Details"));assertFalse(copy.contains("DS touch menus"));
        save("adventure-library-thor.png",root,1240,1080);
        call("showFusionGame",new Class<?>[]{GameLibrary.Game.class},GameLibrary.Game.KANTO);copy=allText(root);
        assertTrue(copy.contains("Download official game"));assertTrue(copy.contains("Choose the install folder before downloading"));assertTrue(copy.contains("Use an existing game folder"));
        save("adventure-kanto-setup.png",root,1240,1080);
        activity.onBackPressed();assertTrue(allText(root).contains("Select a game"));
    }
    @Test public void downloadPromptsForLocationBeforeStartingWorkAndCancelChangesNothing()throws Exception {
        activity.getSharedPreferences(CommunityNotice.PREFS,0).edit().putBoolean(CommunityNotice.key("kanto",false),true).commit();
        String before=GameLibrary.active(activity);File target=GameLibrary.slot(activity,"kanto");
        call("installFusionGame",new Class<?>[]{GameLibrary.Game.class},GameLibrary.Game.KANTO);
        AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();assertTrue(dialog.isShowing());
        String copy=allText(dialog.getWindow().getDecorView());assertTrue(copy.contains("Where should Kanto be installed?"));assertTrue(copy.contains("Shared storage / SD card"));
        Field f=LauncherActivity.class.getDeclaredField("mBusy");f.setAccessible(true);assertFalse(f.getBoolean(activity));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();assertEquals(before,GameLibrary.active(activity));assertEquals(target,GameLibrary.slot(activity,"kanto"));
    }
    @Test public void reviewedLocationCommitsOnlyAfterExplicitInstallAction()throws Exception {
        File destination=Files.createTempDirectory("review-install-").toFile();AtomicInteger began=new AtomicInteger();
        call("reviewInstallLocation",new Class<?>[]{String.class,File.class,String.class,Runnable.class},"hoenn",destination,"Install ZIP",(Runnable)began::incrementAndGet);
        AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();String copy=allText(dialog.getWindow().getDecorView());
        assertTrue(copy.contains(new File(destination,"game").getPath()));assertTrue(copy.contains(new File(destination,"saves").getPath()));assertEquals(0,began.get());
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();assertEquals(1,began.get());assertEquals("hoenn",GameLibrary.active(activity));assertEquals(destination,GameLibrary.slot(activity,"hoenn"));
    }
    @Test public void creatingAFolderDoesNotSelectItUntilUseFolderIsPressed()throws Exception {
        File storage=Files.createTempDirectory("folder-picker-").toFile();AtomicReference<File> selected=new AtomicReference<>();
        call("createInstallFolder",new Class<?>[]{File.class,File.class,java.util.function.Consumer.class},storage,storage,(java.util.function.Consumer<File>)selected::set);
        AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();EditText input=first(dialog.getWindow().getDecorView(),EditText.class);assertNotNull(input);
        input.setText("My Kanto");dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        File created=new File(storage,"My Kanto");assertTrue(created.isDirectory());assertNull(selected.get());
        AlertDialog browser=ShadowAlertDialog.getLatestAlertDialog();assertTrue(allText(browser.getWindow().getDecorView()).contains(created.getPath()));
        save("adventure-folder-picker.png",browser.getWindow().getDecorView(),1080,920);
        browser.getButton(AlertDialog.BUTTON_POSITIVE).performClick();Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();assertEquals(created.getCanonicalFile(),selected.get().getCanonicalFile());
    }
    @Test public void installationProgressShowsRealPercentAndSelectedStorage()throws Exception {
        File target=Files.createTempDirectory("install-progress-").toFile();InstallationProgress progress=new InstallationProgress(activity,"Kanto",target);
        progress.update("Download: 42%\n128 / 300 MiB · 4 MiB/s · 43 s left");
        String copy=allText(progress);assertTrue(copy.contains("42%"));assertTrue(copy.contains("4 MiB/s"));assertTrue(copy.contains(target.getPath()));
        save("adventure-download.png",progress,1080,950);
        progress.update("Installing: 73%\n12500 archive entries");assertTrue(allText(progress).contains("Unpacking your adventure"));
        progress.stopping();assertTrue(allText(progress).contains("Stopping installation"));
    }
    @Test public void appOptionsHaveThreePagesAndShoulderNavigation()throws Exception {
        Field page=LauncherActivity.class.getDeclaredField("libraryPage");page.setAccessible(true);page.setInt(activity,1);
        call("render",new Class<?>[0]);View root=activity.getWindow().getDecorView();assertTrue(allText(root).contains("PAGE 1 / 3"));
        activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_BUTTON_R1));assertTrue(allText(root).contains("PAGE 2 / 3"));assertEquals(0,first(root,ScrollView.class).getScrollY());
        save("adventure-app-options.png",root,1240,1080);
        activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_BUTTON_R1));assertTrue(allText(root).contains("PAGE 3 / 3"));
        assertTrue(allText(root).contains("Artwork & credits"));activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_BUTTON_R1));assertTrue(allText(root).contains("PAGE 3 / 3"));
        activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_BUTTON_L1));assertTrue(allText(root).contains("PAGE 2 / 3"));
    }
    @Test public void captureActualAdventureLibraryMotion()throws Exception {
        io.github.afsenovilla.ashdroid.ui.UiMotion.set(activity,2);call("render",new Class<?>[0]);View root=activity.getWindow().getDecorView();
        for(int frame=0;frame<64;frame++) {
            save(String.format(java.util.Locale.ROOT,"adventure-library-motion/frame-%03d.png",frame),root,1240,1080);
            org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50));
        }
    }
    @Test public void largeFolderListsUseBoundedPages()throws Exception {
        File storage=Files.createTempDirectory("many-folders-").toFile();for(int i=0;i<70;i++)assertTrue(new File(storage,String.format(java.util.Locale.ROOT,"Folder %02d",i)).mkdir());
        call("browseFusionFolder",new Class<?>[]{File.class,File.class,java.util.function.Consumer.class},storage,storage,(java.util.function.Consumer<File>)f->{});
        AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();String copy=allText(dialog.getWindow().getDecorView());
        assertTrue(copy.contains("Folders 1–32 of 70"));assertTrue(copy.contains("Folder 00"));assertFalse(copy.contains("Folder 40"));assertTrue(copy.contains("More folders"));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    }
}

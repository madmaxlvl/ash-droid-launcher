package io.github.afsenovilla.ashdroid.launcher;

import static org.junit.Assert.*;
import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CommunityNoticeTest {
    private Activity activity;private CommunityNotice notice;
    @Before public void setup(){RuntimeEnvironment.setQualifiers("w620dp-h540dp-land-xhdpi");io.github.afsenovilla.ashdroid.ui.UiMotion.set(RuntimeEnvironment.getApplication(),0);activity=Robolectric.buildActivity(Activity.class).setup().get();activity.getSharedPreferences(CommunityNotice.PREFS,0).edit().clear().commit();notice=new CommunityNotice(activity);}
    @After public void cleanup(){notice.dismiss();}
    private AlertDialog dialog(){return ShadowAlertDialog.getLatestAlertDialog();}
    private void click(int which){dialog().getButton(which).performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private String copy(View view){String text=view instanceof TextView?((TextView)view).getText().toString():"";if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++)text+='\n'+copy(((ViewGroup)view).getChildAt(i));return text;}
    private void capture(String file)throws Exception{View view=dialog().getWindow().getDecorView();int w=1080,h=900;view.measure(View.MeasureSpec.makeMeasureSpec(w,1073741824),View.MeasureSpec.makeMeasureSpec(h,1073741824));view.layout(0,0,w,h);Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);view.draw(new Canvas(b));File out=new File("build/reports/ds-ui044/"+file+".png");out.getParentFile().mkdirs();try(OutputStream stream=new FileOutputStream(out)){b.compress(Bitmap.CompressFormat.PNG,100,stream);}b.recycle();}
    @Test public void cancellingDoesNotAcknowledgeOrStartAnything() {
        AtomicInteger actions=new AtomicInteger();assertTrue(notice.intercept("kanto",false,actions::incrementAndGet));click(AlertDialog.BUTTON_NEGATIVE);
        assertEquals(0,actions.get());assertFalse(activity.getSharedPreferences(CommunityNotice.PREFS,0).getBoolean(CommunityNotice.key("kanto",false),false));
        assertTrue(notice.intercept("kanto",false,actions::incrementAndGet));assertTrue(dialog().isShowing());
    }
    @Test public void acknowledgementIsOncePerEditionAndSeparateFromFirstPlay() {
        AtomicInteger actions=new AtomicInteger();assertTrue(notice.intercept("kanto",false,actions::incrementAndGet));Button submit=dialog().getButton(AlertDialog.BUTTON_POSITIVE);submit.performClick();submit.performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1,actions.get());assertFalse(notice.intercept("kanto",false,actions::incrementAndGet));assertTrue(notice.intercept("kanto",true,actions::incrementAndGet));click(AlertDialog.BUTTON_POSITIVE);
        assertEquals(2,actions.get());assertTrue(notice.intercept("hoenn",true,actions::incrementAndGet));click(AlertDialog.BUTTON_NEGATIVE);
        assertFalse(notice.intercept("legacy",false,actions::incrementAndGet));
    }
    @Test public void redOfficialLinkRequiresATapAndDoesNotDismissOrAcknowledge()throws Exception {
        AtomicInteger actions=new AtomicInteger();notice.intercept("kanto",true,actions::incrementAndGet);
        assertNull(Shadows.shadowOf(activity).getNextStartedActivity());String text=copy(dialog().getWindow().getDecorView());
        assertTrue(text.contains("not affiliated"));assertTrue(text.contains("original source of your game files"));assertTrue(text.contains("Joining is optional"));
        TextView link=dialog().findViewById(android.R.id.content).getRootView().findViewWithTag("pfd-official-discord");assertNotNull(link);assertEquals(CommunityNotice.LINK_RED,link.getCurrentTextColor());assertTrue(link.isFocusable());
        link.performClick();Intent intent=Shadows.shadowOf(activity).getNextStartedActivity();assertEquals(Intent.ACTION_VIEW,intent.getAction());assertEquals(CommunityNotice.DISCORD_URL,intent.getDataString());assertEquals(0,actions.get());assertTrue(dialog().isShowing());capture("community-first-play");
    }
    @Test public void repeatedTapsCannotStackNoticesOrReplaceTheCapturedAction() {
        AtomicInteger first=new AtomicInteger(),second=new AtomicInteger();notice.intercept("kanto",false,first::incrementAndGet);AlertDialog original=dialog();
        notice.intercept("hoenn",false,second::incrementAndGet);assertSame(original,dialog());click(AlertDialog.BUTTON_POSITIVE);assertEquals(1,first.get());assertEquals(0,second.get());
    }
    @Test public void guidanceCanBeReopenedAfterAcknowledgement()throws Exception {
        notice.intercept("hoenn",false,()->{});click(AlertDialog.BUTTON_POSITIVE);notice.guide();assertTrue(copy(dialog().getWindow().getDecorView()).contains(CommunityNotice.DISCORD_URL));capture("community-guide");
    }
    @Test public void manuallyImportedFusionGetsFirstPlayGuidanceButOtherGamesDoNot()throws Exception {
        GameLibrary.select(activity,"legacy");File game=GameLibrary.activeGame(activity);assertTrue(game.mkdirs()||game.isDirectory());
        File ini=new File(game,"Game.ini");java.nio.file.Files.write(ini.toPath(),"[Game]\nTitle=infinitefusion-hoenn\n".getBytes("UTF-8"));
        AtomicInteger actions=new AtomicInteger();assertTrue(notice.intercept("legacy",true,actions::incrementAndGet));click(AlertDialog.BUTTON_POSITIVE);
        assertEquals(1,actions.get());assertTrue(activity.getSharedPreferences(CommunityNotice.PREFS,0).getBoolean(CommunityNotice.key("hoenn",true),false));
        java.nio.file.Files.write(ini.toPath(),"[Game]\nTitle=Another game\n".getBytes("UTF-8"));assertFalse(notice.intercept("legacy",true,actions::incrementAndGet));
    }
    @Test public void everyFusionSetupRouteAndFirstPlayStopBeforeWorkOrFolderSelection()throws Exception {
        LauncherActivity launcher=Robolectric.buildActivity(LauncherActivity.class).create().get();String active=GameLibrary.active(launcher);
        for(String method:new String[]{"installFusionGame","linkFusionGame","chooseFusionSource","pickZipFor","playEdition"}) {
            Class<?> arg=method.equals("pickZipFor")?String.class:GameLibrary.Game.class;Method m=LauncherActivity.class.getDeclaredMethod(method,arg);m.setAccessible(true);m.invoke(launcher,method.equals("pickZipFor")?"kanto":GameLibrary.Game.KANTO);Shadows.shadowOf(Looper.getMainLooper()).idle();
            String text=copy(dialog().getWindow().getDecorView());assertTrue(method,text.contains(CommunityNotice.DISCORD_URL));assertFalse(text.contains("Where should Kanto"));
            for(String flag:new String[]{"mBusy","mStarting"}){Field f=LauncherActivity.class.getDeclaredField(flag);f.setAccessible(true);assertFalse(method+" started work",f.getBoolean(launcher));}
            assertEquals(active,GameLibrary.active(launcher));click(AlertDialog.BUTTON_NEGATIVE);
        }
    }
}

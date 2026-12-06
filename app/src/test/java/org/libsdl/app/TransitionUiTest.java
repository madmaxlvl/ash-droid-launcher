package org.libsdl.app;

import static org.junit.Assert.*;
import android.app.AlertDialog;
import android.graphics.*;
import android.os.*;
import android.view.*;
import io.github.afsenovilla.ashdroid.launcher.*;
import io.github.afsenovilla.ashdroid.ui.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.Files;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TransitionUiTest {
    private final List<String> commands=new ArrayList<>();
    private DsMenuView view;
    @Before public void setup(){RuntimeEnvironment.setQualifiers("w620dp-h540dp-land-xhdpi");UiMotion.set(RuntimeEnvironment.getApplication(),0);view=new DsMenuView(RuntimeEnvironment.getApplication());view.listener(new DsMenuView.Listener(){public void command(String op,String arg){commands.add(op+":"+arg);}public Bitmap icon(String id){return null;}});}
    private Object get(Object target,String field)throws Exception{Field f=target.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(target);}
    private Bitmap draw(View v,int w,int h){v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));v.layout(0,0,w,h);Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));return b;}
    private void save(String name,View v)throws Exception{Bitmap b=draw(v,1240,1080);File out=new File("build/reports/ds-ui047/"+name+".png");out.getParentFile().mkdirs();try(OutputStream stream=new FileOutputStream(out)){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,stream));}b.recycle();}
    private void call(Object target,String name,Class<?>[] types,Object...args)throws Exception{Method m=target.getClass().getDeclaredMethod(name,types);m.setAccessible(true);m.invoke(target,args);Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private void tap(String op,String arg)throws Exception {
        for(Object hit:(List<?>)get(view,"hits"))if(op.equals(get(hit,"op"))&&arg.equals(get(hit,"arg"))){float s=(Float)get(view,"scale"),x=(Float)get(hit,"focusX")*s,y=(Float)get(hit,"focusY")*s;long t=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(t,t,0,x,y,0),up=MotionEvent.obtain(t,t,1,x,y,0);view.onTouchEvent(down);view.onTouchEvent(up);down.recycle();up.recycle();return;}fail("Missing control "+op+":"+arg);
    }
    @Test public void orderedChoicesTargetOriginalCommandsAcrossSizes()throws Exception {
        for(int count=1;count<=6;count++)for(int[] size:new int[][]{{720,480},{1240,1080},{720,1280}}) {
            String[] fields=new String[count+3];fields[0]="0";fields[1]="Choose your adventure";fields[2]="0";for(int i=0;i<count;i++)fields[i+3]="Action "+i;
            view.update(new DsMenuState("prompt","size-"+count+"-"+size[1],fields));draw(view,size[0],size[1]).recycle();
            for(int i=0;i<count;i++){commands.clear();tap("choose",""+i);assertEquals(Collections.singletonList("choose:"+i),commands);view.busy(false);draw(view,size[0],size[1]).recycle();}
            commands.clear();view.controller(KeyEvent.KEYCODE_BUTTON_B,0);assertTrue(commands.isEmpty());
        }
    }
    @Test public void pagingRetainsGlobalIndicesAndNeverAddsBlankChoices()throws Exception {
        String[] fields={"8","Language","1","English","Français","Español","Deutsch","日本語","한국어","Português","Italiano","简体中文","Polski"};
        view.update(new DsMenuState("prompt","paged",fields));draw(view,1240,1080).recycle();
        assertEquals(1,get(view,"page"));tap("choose","8");assertEquals(Collections.singletonList("choose:8"),commands);
        view.busy(false);commands.clear();draw(view,1240,1080).recycle();tap("localpage","previous");draw(view,1240,1080).recycle();tap("choose","0");assertEquals(Collections.singletonList("choose:0"),commands);
    }
    @Test public void runtimeAndPreparationUseTheSameCanvasAndOnlyReportRealStage()throws Exception {
        JourneyProgressView preparation=new JourneyProgressView(RuntimeEnvironment.getApplication());preparation.setState("Preparing saves and backups",3500);
        view.loadingState("Preparing saves and backups",3500,true);
        Bitmap a=draw(preparation,1240,1080),b=draw(view,1240,1080);assertTrue("Loading handoff changed its presentation",a.sameAs(b));a.recycle();b.recycle();
        assertTrue(preparation.getContentDescription().toString().contains("saves and backups"));assertFalse(preparation.getContentDescription().toString().contains("%"));
        assertTrue(((List<?>)get(view,"hits")).isEmpty());
        save("transition-preparation",preparation);view.loadingState("Loading game scripts and data",8000,true);save("transition-runtime",view);
    }
    @Test public void captureContinueLanguageDifficultyAndInstalledLibrary()throws Exception {
        view.update(new DsMenuState("load","continue",new String[]{"0","","0","Continue","New Game","System Options","Language"}));save("transition-continue",view);tap("load-options","1");save("transition-game-options",view);
        view.update(new DsMenuState("prompt","language",new String[]{"1","Choose your language","0","English","Français","Español","Deutsch"}));save("transition-language",view);
        view.update(new DsMenuState("prompt","difficulty",new String[]{"1","Choose difficulty","1","Easy","Normal","Hard"}));save("transition-difficulty",view);
        LauncherActivity a=Robolectric.buildActivity(LauncherActivity.class).create().get();
        File game=new File(GameLibrary.slot(a,"kanto"),"game");new File(game,"Data").mkdirs();new File(game,"Graphics").mkdirs();new File(game,"Audio").mkdirs();
        Files.write(new File(game,"Game.ini").toPath(),"[Game]\nTitle=infinitefusion\n".getBytes("UTF-8"));Files.write(new File(game,".ashdroid_installed").toPath(),new byte[]{1});
        GameLibrary.select(a,"kanto");call(a,"render",new Class<?>[0]);save("transition-library",a.getWindow().getDecorView());
        call(a,"showFusionGame",new Class<?>[]{GameLibrary.Game.class},GameLibrary.Game.KANTO);save("transition-ready",a.getWindow().getDecorView());
        AlertDialog dialog=new AdventureDialog.Builder(a).setTitle("Your adventure is ready").setMessage("Your game is installed. Saves and backups stay with this adventure.").setPositiveButton("Play now",null).setNegativeButton("Game Library",null).show();save("transition-ready-dialog",dialog.getWindow().getDecorView());dialog.dismiss();
    }
    @Test public void initialTitleAndNarrowLauncherExposeMoreOptionsWithoutExtraActivation()throws Exception {
        view.update(new DsMenuState("load","hint",new String[]{"0","","0","Continue","New Game","System Options","Language"}));
        save("title-more-options",view);
        assertEquals("Continue. Down arrow opens game options.",view.getContentDescription().toString());
        android.graphics.RectF continueBounds=null,arrowBounds=null;
        for(Object hit:(List<?>)get(view,"hits")) {
            if(get(hit,"op").equals("choose"))continueBounds=(android.graphics.RectF)get(hit,"r");
            if(get(hit,"op").equals("load-options"))arrowBounds=(android.graphics.RectF)get(hit,"r");
        }
        assertNotNull(continueBounds);assertNotNull(arrowBounds);
        assertTrue(arrowBounds.height()>=50 && arrowBounds.width()>=120);
        assertFalse("Arrow covers Continue",android.graphics.RectF.intersects(continueBounds,arrowBounds));
        tap("load-options","1");assertEquals(Collections.singletonList("load-page:1"),commands);
        assertEquals("Game options. Back returns to Continue.",view.getContentDescription().toString());
        RuntimeEnvironment.setQualifiers("w360dp-h540dp-port-xhdpi");LauncherActivity a=Robolectric.buildActivity(LauncherActivity.class).create().get();
        call(a,"showFusionGame",new Class<?>[]{GameLibrary.Game.class},GameLibrary.Game.KANTO);View root=a.getWindow().getDecorView();
        Bitmap image=draw(root,720,1080);File out=new File("build/reports/ds-ui047/launcher-more-options.png");out.getParentFile().mkdirs();try(OutputStream stream=new FileOutputStream(out)){image.compress(Bitmap.CompressFormat.PNG,100,stream);}image.recycle();
        android.widget.TextView hint=root.findViewWithTag("pfd-scroll-hint");assertNotNull(hint);assertEquals(View.VISIBLE,hint.getVisibility());assertTrue(hint.getText().toString().contains("more options"));
    }
    @Test public void captureMotionWithoutMovingLabelsOrTouchTargets()throws Exception {
        UiMotion.set(RuntimeEnvironment.getApplication(),2);view.update(new DsMenuState("load","motion",new String[]{"0","","0","Continue","New Game","System Options","Language"}));
        for(int i=0;i<48;i++){save(String.format(Locale.ROOT,"transition-motion/frame-%03d",i),view);org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50));}
    }
    private android.graphics.RectF titleArrowBounds()throws Exception {
        for(Object hit:(List<?>)get(view,"hits"))if(get(hit,"op").equals("load-options"))return new android.graphics.RectF((android.graphics.RectF)get(hit,"r"));
        throw new AssertionError("Missing title arrow");
    }
    private Bitmap titleArrowPixels()throws Exception {
        Bitmap image=draw(view,1240,1080);android.graphics.RectF box=titleArrowBounds();float scale=(Float)get(view,"scale");
        Bitmap arrow=Bitmap.createBitmap(image,Math.round(box.left*scale),Math.round(box.top*scale),Math.round(box.width()*scale),Math.round(box.height()*scale));image.recycle();return arrow;
    }
    @Test public void titleArrowsAnimateWithoutMovingTheirHitAreaAndStopInStillMode()throws Exception {
        UiMotion.set(RuntimeEnvironment.getApplication(),2);view.update(new DsMenuState("load","animated-arrow",new String[]{"0","","0","Continue","New Game","System Options"}));
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(1100-SystemClock.uptimeMillis()%1100));
        Bitmap first=titleArrowPixels();android.graphics.RectF target=titleArrowBounds();
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(275));Bitmap second=titleArrowPixels();
        assertFalse("Title chevrons are not animated",first.sameAs(second));assertEquals(target,titleArrowBounds());assertTrue(commands.isEmpty());first.recycle();second.recycle();
        UiMotion.set(RuntimeEnvironment.getApplication(),0);first=titleArrowPixels();
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(275));second=titleArrowPixels();
        assertTrue("Still mode animated the title arrow",first.sameAs(second));assertEquals(target,titleArrowBounds());first.recycle();second.recycle();
        UiMotion.set(RuntimeEnvironment.getApplication(),2);
    }
    @Test public void nativeContinueHasOneActionAndSecondaryCommandsLiveOnTheirOwnPage()throws Exception {
        String[] fields={"0","","0","Continue","New Game","System Options","Language"};
        view.update(new DsMenuState("load","123-500",fields));draw(view,1240,1080).recycle();
        int count=0;for(Object hit:(List<?>)get(view,"hits"))if(get(hit,"op").equals("choose")){count++;assertEquals("0",get(hit,"arg"));assertNotNull(get(hit,"cardSegment"));}assertEquals(1,count);
        tap("choose","0");assertEquals(Collections.singletonList("choose:0"),commands);commands.clear();
        tap("load-options","1");assertEquals(Collections.singletonList("load-page:1"),commands);commands.clear();draw(view,1240,1080).recycle();
        count=0;for(Object hit:(List<?>)get(view,"hits"))if(get(hit,"op").equals("choose")){count++;assertNotEquals("0",get(hit,"arg"));}assertEquals(3,count);
        tap("game-menu","");draw(view,1240,1080).recycle();tap("tools-close","");draw(view,1240,1080).recycle();assertTrue(commands.stream().noneMatch(v->v.startsWith("choose:")));commands.clear();
        tap("choose","2");assertEquals(Collections.singletonList("choose:2"),commands);commands.clear();
        tap("load-options","0");assertEquals(Collections.singletonList("load-page:0"),commands);commands.clear();
        view.controller(KeyEvent.KEYCODE_BUTTON_A,0);assertEquals(Collections.singletonList("choose:0"),commands);
        fields[0]="3";view.update(new DsMenuState("load","123-500",fields));draw(view,1240,1080).recycle();assertEquals(true,get(view,"loadOptions"));
        commands.clear();view.controller(KeyEvent.KEYCODE_BUTTON_B,0);assertEquals(Collections.singletonList("load-page:0"),commands);
    }
    @Test public void circularContinueTouchRegionRejectsCornersAndCancelledDrags()throws Exception {
        android.app.Activity a=Robolectric.buildActivity(android.app.Activity.class).setup().get();CircularContinueButton b=new CircularContinueButton(a);android.widget.FrameLayout root=new android.widget.FrameLayout(a);root.addView(b,new android.widget.FrameLayout.LayoutParams(400,400));a.setContentView(root);Shadows.shadowOf(Looper.getMainLooper()).idle();draw(root,1240,1080).recycle();
        java.util.concurrent.atomic.AtomicInteger clicks=new java.util.concurrent.atomic.AtomicInteger();b.setOnClickListener(v->clicks.incrementAndGet());long t=SystemClock.uptimeMillis();
        MotionEvent corner=MotionEvent.obtain(t,t,0,5,5,0);assertFalse(b.onTouchEvent(corner));corner.recycle();
        for(float[] sequence:new float[][]{{200,200,5,5},{200,200,200,200}}){MotionEvent down=MotionEvent.obtain(t,t,0,sequence[0],sequence[1],0),up=MotionEvent.obtain(t,t,1,sequence[2],sequence[3],0);b.onTouchEvent(down);b.onTouchEvent(up);down.recycle();up.recycle();Shadows.shadowOf(Looper.getMainLooper()).idle();}
        assertEquals(1,clicks.get());
    }
    private String text(View v){String s=v instanceof android.widget.TextView?((android.widget.TextView)v).getText().toString():"";if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)s+='\n'+text(((ViewGroup)v).getChildAt(i));return s;}
    @Test public void launcherContinueIsSeparateFromManagement()throws Exception {
        LauncherActivity a=Robolectric.buildActivity(LauncherActivity.class).create().get();File game=new File(GameLibrary.slot(a,"kanto"),"game");game.mkdirs();Files.write(new File(game,".ashdroid_installed").toPath(),new byte[]{1});
        call(a,"showFusionGame",new Class<?>[]{GameLibrary.Game.class},GameLibrary.Game.KANTO);String copy=text(a.getWindow().getDecorView());assertTrue(copy.contains("Continue"));assertFalse(copy.contains("Uninstall"));assertFalse(copy.contains("Save files"));assertFalse(copy.contains("Check game"));
        call(a,"chooseManagedGame",new Class<?>[0]);android.app.AlertDialog d=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();assertTrue(d.isShowing());
        d.getListView().performItemClick(d.getListView().getChildAt(0),0,0);Shadows.shadowOf(Looper.getMainLooper()).idle();copy=text(a.getWindow().getDecorView());assertTrue(copy.contains("Uninstall game"));assertTrue(copy.contains("Save files"));
    }
    @Test public void importedLegacyGameRemainsReachableWithoutChangingTheActiveEdition()throws Exception {
        LauncherActivity a=Robolectric.buildActivity(LauncherActivity.class).create().get();File game=new File(GameLibrary.slot(a,"legacy"),"game");game.mkdirs();Files.write(new File(game,".ashdroid_installed").toPath(),new byte[]{1});GameLibrary.select(a,"kanto");call(a,"render",new Class<?>[0]);assertTrue(text(a.getWindow().getDecorView()).contains("Imported game"));assertEquals("kanto",GameLibrary.active(a));
    }
    @Test public void cartoonDialogActionsKeepNativeClickAndDismissSemantics() {
        android.app.Activity a=Robolectric.buildActivity(android.app.Activity.class).setup().get();
        java.util.concurrent.atomic.AtomicInteger confirmed=new java.util.concurrent.atomic.AtomicInteger();
        AlertDialog dialog=new AdventureDialog.Builder(a).setTitle("Ready").setMessage("Sample confirmation")
            .setPositiveButton("Continue",(d,w)->confirmed.incrementAndGet()).setNegativeButton("Back",null).show();
        android.widget.Button button=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        assertEquals(KantoTheme.INK,button.getCurrentTextColor());assertTrue(button.getBackground() instanceof FusionChrome.Surface);
        assertEquals("Continue",button.getText().toString());button.performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1,confirmed.get());assertFalse(dialog.isShowing());
    }
}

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
    private void save(String name,View v)throws Exception{Bitmap b=draw(v,1240,1080);File out=new File("build/reports/ds-ui041/"+name+".png");out.getParentFile().mkdirs();try(OutputStream stream=new FileOutputStream(out)){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,stream));}b.recycle();}
    private void call(Object target,String name,Class<?>[] types,Object...args)throws Exception{Method m=target.getClass().getDeclaredMethod(name,types);m.setAccessible(true);m.invoke(target,args);Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private void tap(String op,String arg)throws Exception {
        for(Object hit:(List<?>)get(view,"hits"))if(op.equals(get(hit,"op"))&&arg.equals(get(hit,"arg"))){float s=(Float)get(view,"scale"),x=(Float)get(hit,"focusX")*s,y=(Float)get(hit,"focusY")*s;long t=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(t,t,0,x,y,0),up=MotionEvent.obtain(t,t,1,x,y,0);view.onTouchEvent(down);view.onTouchEvent(up);down.recycle();up.recycle();return;}fail("Missing control "+op+":"+arg);
    }
    @Test public void everyCurvedChoiceTargetsItsOriginalCommandAcrossSizes()throws Exception {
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
        view.update(new DsMenuState("prompt","continue",new String[]{"0","","0","Continue","New Game","System Options","Language"}));save("transition-continue",view);
        view.update(new DsMenuState("prompt","language",new String[]{"1","Choose your language","0","English","Français","Español","Deutsch"}));save("transition-language",view);
        view.update(new DsMenuState("prompt","difficulty",new String[]{"1","Choose difficulty","1","Easy","Normal","Hard"}));save("transition-difficulty",view);
        LauncherActivity a=Robolectric.buildActivity(LauncherActivity.class).create().get();
        File game=new File(GameLibrary.slot(a,"kanto"),"game");new File(game,"Data").mkdirs();new File(game,"Graphics").mkdirs();new File(game,"Audio").mkdirs();
        Files.write(new File(game,"Game.ini").toPath(),"[Game]\nTitle=infinitefusion\n".getBytes("UTF-8"));Files.write(new File(game,".ashdroid_installed").toPath(),new byte[]{1});
        GameLibrary.select(a,"kanto");call(a,"render",new Class<?>[0]);save("transition-library",a.getWindow().getDecorView());
        call(a,"showFusionGame",new Class<?>[]{GameLibrary.Game.class},GameLibrary.Game.KANTO);save("transition-ready",a.getWindow().getDecorView());
        AlertDialog dialog=new AdventureDialog.Builder(a).setTitle("Your adventure is ready").setMessage("Your game is installed. Saves and backups stay with this adventure.").setPositiveButton("Play now",null).setNegativeButton("Game Library",null).show();save("transition-ready-dialog",dialog.getWindow().getDecorView());dialog.dismiss();
    }
    @Test public void captureMotionWithoutMovingLabelsOrTouchTargets()throws Exception {
        UiMotion.set(RuntimeEnvironment.getApplication(),2);view.update(new DsMenuState("prompt","motion",new String[]{"0","","0","Continue","New Game","System Options","Language"}));
        for(int i=0;i<48;i++){save(String.format(Locale.ROOT,"transition-motion/frame-%03d",i),view);org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50));}
    }
}

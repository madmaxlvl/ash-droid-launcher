package org.libsdl.app;
import static org.junit.Assert.*;
import android.app.Activity;
import android.graphics.*;
import android.os.*;
import android.util.Base64;
import android.view.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FusionSceneSurfaceTest {
  private Object get(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
  private String packet(String token,String ctx,String mode,String...fields){
    StringBuilder b=new StringBuilder();
    for(String s:new String[]{token,"2",mode,ctx,""+System.currentTimeMillis()}) b.append(Base64.encodeToString(s.getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP)).append('\n');
    for(String s:fields)b.append(Base64.encodeToString(s.getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP)).append('\n');
    return b.toString();
  }
  private void set(Object o,String name,Object value)throws Exception {Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,value);}
  private void invoke(Object o,String name)throws Exception {Method m=o.getClass().getDeclaredMethod(name);m.setAccessible(true);m.invoke(o);}
  @Test public void slowGameFrameKeepsTheDisplayedMenuAndRejectsStaleTapsUntilHeartbeatReturns()throws Exception {
    Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
    FusionSceneSurface surface=new FusionSceneSurface(activity,activity,action->{});
    set(surface,"running",true);String token=(String)get(surface,"token");
    PfdRuntime.listen(token,surface);
    String message=packet(token,"123-7","field","BAG|Bag","SAVE|Save");
    assertTrue(PfdRuntime.publish(message));Shadows.shadowOf(Looper.getMainLooper()).idle();
    DsMenuView view=(DsMenuView)get(surface,"view");
    set(surface,"heartbeat",SystemClock.elapsedRealtime()-4000);invoke(surface,"tick");Shadows.shadowOf(Looper.getMainLooper()).idle();
    assertEquals("field",((DsMenuState)get(view,"state")).mode);
    assertEquals("123-7",((DsMenuState)get(surface,"displayed")).context);
    assertEquals(true,get(view,"loading"));
    Method send=surface.getClass().getDeclaredMethod("send",String.class,String.class);send.setAccessible(true);send.invoke(surface,"open","SAVE");
    assertEquals("",PfdRuntime.take("123-7"));
    assertTrue(PfdRuntime.publish(message));Shadows.shadowOf(Looper.getMainLooper()).idle();
    assertEquals(false,get(view,"loading"));
    surface.stop();activity.finish();
  }
  @Test public void queuedSnapshotsDrawOnlyTheLatestAuthoritativeSelection()throws Exception {
    Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
    FusionSceneSurface surface=new FusionSceneSurface(activity,activity,action->{});set(surface,"running",true);
    String token=(String)get(surface,"token");PfdRuntime.listen(token,surface);
    for(int i=0;i<50;i++)assertTrue(PfdRuntime.publish(packet(token,"123-8","menu",""+(i%3),"BAG|Bag","SAVE|Save","OPTIONS|Options")));
    assertTrue(((java.util.concurrent.atomic.AtomicBoolean)get(surface,"drawScheduled")).get());
    Shadows.shadowOf(Looper.getMainLooper()).idle();
    DsMenuView view=(DsMenuView)get(surface,"view");
    assertEquals(1,((DsMenuState)get(view,"state")).number(0,-1));
    assertFalse(((java.util.concurrent.atomic.AtomicBoolean)get(surface,"drawScheduled")).get());surface.stop();activity.finish();
  }

  @Test public void homeUnwindsOncePerLiveContextAndStopsAtTheActualRoot()throws Exception {
    Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
    FusionSceneSurface surface=new FusionSceneSurface(activity,activity,action->{});set(surface,"running",true);
    String token=(String)get(surface,"token");PfdRuntime.listen(token,surface);
    PfdRuntime.publish(packet(token,"123-70","choices","0","Party action","Summary","Cancel"));Shadows.shadowOf(Looper.getMainLooper()).idle();
    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(300));
    invoke(surface,"beginHome");String first=PfdRuntime.take("123-70");assertTrue(first.startsWith("YmFjaw==\n"));
    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(700));
    invoke(surface,"tick");Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(200));
    assertEquals("",PfdRuntime.take("123-70")); // Never repeat cancel within the same scene.
    PfdRuntime.publish(packet(token,"123-71","party","0","Fixture\t5\t8\t12\tNONE\t\t0\t"));Shadows.shadowOf(Looper.getMainLooper()).idle();
    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(200));assertTrue(PfdRuntime.take("123-71").startsWith("YmFjaw==\n"));
    PfdRuntime.publish(packet(token,"123-72","field","BAG|Bag"));Shadows.shadowOf(Looper.getMainLooper()).idle();
    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(200));assertEquals(false,get(surface,"homeWanted"));assertEquals("",PfdRuntime.take("123-72"));
    surface.stop();activity.finish();
  }

  @Test public void homeCannotSkipForcedChoicesOrAnActiveTurnAndBattleInfoIsAlwaysAvailable()throws Exception {
    Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
    FusionSceneSurface surface=new FusionSceneSurface(activity,activity,action->{});set(surface,"running",true);
    String token=(String)get(surface,"token");PfdRuntime.listen(token,surface);
    PfdRuntime.publish(packet(token,"123-80","prompt","0","Language","0","English","Français"));Shadows.shadowOf(Looper.getMainLooper()).idle();invoke(surface,"beginHome");
    assertEquals(false,get(surface,"homeWanted"));assertEquals("",PfdRuntime.take("123-80"));
    PfdRuntime.publish(packet(token,"123-81","battle_wait"));Shadows.shadowOf(Looper.getMainLooper()).idle();invoke(surface,"beginHome");
    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(3000));assertEquals("",PfdRuntime.take("123-81"));assertEquals(false,get(surface,"homeWanted"));
    io.github.afsenovilla.ashdroid.ui.BattlePrefs.set(activity,false);
    PfdRuntime.publish(packet(token,"123-82","battle","0","Choose","0","Fight","Bag","Pokémon","Run"));Shadows.shadowOf(Looper.getMainLooper()).idle();
    String flag=PfdRuntime.take("123-82");assertEquals("b3Bwb25lbnQtc3RhdHM=\nMQ==\n",flag);assertEquals(false,get(surface,"blocked"));
    assertTrue(PfdRuntime.send(token,"123-82","choose","1"));assertTrue(PfdRuntime.take("123-82").startsWith("Y2hvb3Nl\n"));
    surface.stop();activity.finish();
  }
  @Test public void titleReturnRequiresALiveFieldAndDoesNotCloseTheAndroidActivity()throws Exception {
    Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
    FusionSceneSurface surface=new FusionSceneSurface(activity,activity,action->{});set(surface,"running",true);
    String token=(String)get(surface,"token");PfdRuntime.listen(token,surface);
    PfdRuntime.publish(packet(token,"123-110","field","RETURN_TITLE|Return to Title"));Shadows.shadowOf(Looper.getMainLooper()).idle();
    surface.beginTitleReturn(true);assertEquals("",PfdRuntime.take("123-110"));
    surface.beginTitleReturn(false);assertTrue(PfdRuntime.take("123-110").startsWith("cmV0dXJuLXRpdGxl\n"));
    String nonce=(String)get(surface,"saveExitNonce");surface.handleSaveResult("wrong-nonce","saved");assertFalse(activity.isFinishing());
    surface.handleSaveResult(nonce,"title");assertFalse(activity.isFinishing());assertEquals(false,get(surface,"blocked"));
    set(surface,"stalled",true);surface.beginTitleReturn(false);assertEquals("",PfdRuntime.take("123-110"));set(surface,"stalled",false);
    PfdRuntime.publish(packet(token,"123-111","battle","0","Choose","0","Fight","Bag","Pokémon","Run"));Shadows.shadowOf(Looper.getMainLooper()).idle();
    PfdRuntime.take("123-111");surface.beginTitleReturn(false);assertEquals("",PfdRuntime.take("123-111"));
    surface.stop();activity.finish();
  }

  @Test public void dexAndQuestPacketsReachTheRealSurfaceAndKeepBackNavigation()throws Exception {
    Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
    FusionSceneSurface surface=new FusionSceneSurface(activity,activity,action->{});set(surface,"running",true);
    String token=(String)get(surface,"token");PfdRuntime.listen(token,surface);
    String[][] states={{"pokedex","0","1","0","Pokédex","0\t1\tBulbasaur\t1\t1\t1"},{"dex-entry","0","1","1","Bulbasaur","1","1"},{"quests","0","0","1","0","Quest Log","0\tSide Quests\t2"}};
    for(int i=0;i<states.length;i++){
      String[] fields=java.util.Arrays.copyOfRange(states[i],1,states[i].length);
      assertTrue(PfdRuntime.publish(packet(token,"123-"+(150+i),states[i][0],fields)));Shadows.shadowOf(Looper.getMainLooper()).idle();
      DsMenuState displayed=(DsMenuState)get(surface,"displayed");assertEquals(states[i][0],displayed.mode);assertTrue(MenuNavigation.canBack(displayed));
    }
    surface.stop();activity.finish();
  }

  @Test public void tapOnOldVisibleMenuCannotExecuteInNewNotYetDrawnScene()throws Exception{
    Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
    FusionSceneSurface surface=new FusionSceneSurface(activity,activity,action->{});
    Field running=surface.getClass().getDeclaredField("running");running.setAccessible(true);running.set(surface,true);
    String token=(String)get(surface,"token");
    DsMenuView view=(DsMenuView)get(surface,"view");
    PfdRuntime.listen(token,surface);
    assertTrue(PfdRuntime.publish(packet(token,"123-1","menu","0","BAG|Bag","SAVE|Save")));
    Shadows.shadowOf(Looper.getMainLooper()).idle();
    view.measure(View.MeasureSpec.makeMeasureSpec(720,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(480,View.MeasureSpec.EXACTLY));
    view.layout(0,0,720,480);view.draw(new Canvas(Bitmap.createBitmap(720,480,Bitmap.Config.ARGB_8888)));
    // Native state advances before Android consumes the posted redraw.
    assertTrue(PfdRuntime.publish(packet(token,"123-2","choices","0","Really save?","Yes","No")));
    long time=SystemClock.uptimeMillis();
    for(int action:new int[]{MotionEvent.ACTION_DOWN,MotionEvent.ACTION_UP}){
      MotionEvent event=MotionEvent.obtain(time,time,action,140,138,0);view.onTouchEvent(event);event.recycle();
    }
    assertEquals("",PfdRuntime.take("123-2"));
    surface.stop();activity.finish();
  }
}

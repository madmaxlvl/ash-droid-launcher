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

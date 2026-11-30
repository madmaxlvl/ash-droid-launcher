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

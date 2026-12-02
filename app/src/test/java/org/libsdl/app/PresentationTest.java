package org.libsdl.app;

import static org.junit.Assert.*;
import android.app.Activity;
import android.os.Looper;
import android.widget.LinearLayout;
import io.github.afsenovilla.ashdroid.ui.*;
import java.lang.reflect.Field;
import java.nio.file.Files;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
@LooperMode(LooperMode.Mode.PAUSED)
public class PresentationTest {
  private boolean scheduled(DsMenuView view)throws Exception{Field f=DsMenuView.class.getDeclaredField("ambientScheduled");f.setAccessible(true);return f.getBoolean(view);}
  @Test public void ambientWorkStopsWhenMotionIsDisabledOrDisplayViewIsDetached()throws Exception {
    org.robolectric.android.controller.ActivityController<Activity> controller=Robolectric.buildActivity(Activity.class).setup().visible();
    Activity activity=controller.get();UiMotion.set(activity,2);
    LinearLayout root=new LinearLayout(activity);activity.setContentView(root);
    DsMenuView view=new DsMenuView(activity);root.addView(view);controller.visible().windowFocusChanged(true);
    // The host has no real display/window manager. Supply its visibility signal;
    // attachment, hierarchy visibility, preference callbacks and timers stay real.
    Object attached=org.robolectric.util.ReflectionHelpers.getField(view,"mAttachInfo");
    org.robolectric.util.ReflectionHelpers.setField(attached,"mWindowVisibility",android.view.View.VISIBLE);
    view.dispatchWindowVisibilityChanged(android.view.View.VISIBLE);
    Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50));
    assertTrue("Attached visible menu should animate: attached="+view.isAttachedToWindow()+", shown="+view.isShown()+", window="+view.getWindowVisibility()+", motion="+UiMotion.enabled(),scheduled(view));
    UiMotion.set(activity,0);Shadows.shadowOf(Looper.getMainLooper()).idle();assertFalse(scheduled(view));
    UiMotion.set(activity,2);Shadows.shadowOf(Looper.getMainLooper()).idle();assertTrue(scheduled(view));
    root.setVisibility(android.view.View.GONE);Shadows.shadowOf(Looper.getMainLooper()).idle();assertFalse(scheduled(view));
    root.setVisibility(android.view.View.VISIBLE);Shadows.shadowOf(Looper.getMainLooper()).idle();assertTrue(scheduled(view));
    root.removeView(view);assertFalse(scheduled(view));activity.finish();
  }
  @Test public void opponentDetailsStayOptInAndSeparateForKantoAndHoenn()throws Exception {
    android.content.Context c=RuntimeEnvironment.getApplication();java.nio.file.Path active=c.getFilesDir().toPath().resolve("fusion-active");
    Files.write(active,"kanto".getBytes("UTF-8"));assertFalse(BattlePrefs.allowed(c));BattlePrefs.set(c,true);assertTrue(BattlePrefs.allowed(c));
    Files.write(active,"hoenn".getBytes("UTF-8"));assertFalse(BattlePrefs.allowed(c));BattlePrefs.set(c,true);
    Files.write(active,"kanto".getBytes("UTF-8"));BattlePrefs.set(c,false);assertFalse(BattlePrefs.allowed(c));
    Files.write(active,"hoenn".getBytes("UTF-8"));assertTrue(BattlePrefs.allowed(c));
  }
}

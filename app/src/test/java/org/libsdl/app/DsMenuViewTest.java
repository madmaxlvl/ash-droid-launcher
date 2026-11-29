package org.libsdl.app;

import static org.junit.Assert.*;

import android.app.Activity;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import java.io.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DsMenuViewTest {
  private final List<String> commands = new ArrayList<>();
  private DsMenuView view;

  @Before
  public void setup() {
    view = new DsMenuView(RuntimeEnvironment.getApplication());
    view.listener(
        new DsMenuView.Listener() {
          public void command(String op, String arg) {
            commands.add(op + ":" + arg);
          }

          public Bitmap icon(String id) {
            return null;
          }
        });
    view.edition("LAYOUT PREVIEW");
  }

  private Bitmap draw(int width, int height) {
    view.measure(
        View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
    view.layout(0, 0, width, height);
    Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    view.draw(new Canvas(image));
    return image;
  }

  private void event(int action, float x, float y) {
    long t = SystemClock.uptimeMillis();
    MotionEvent e = MotionEvent.obtain(t, t, action, x, y, 0);
    view.onTouchEvent(e);
    e.recycle();
  }

  private void tap(float x, float y) {
    event(MotionEvent.ACTION_DOWN, x, y);
    event(MotionEvent.ACTION_UP, x, y);
  }

  private void field() {
    view.update(
        new DsMenuState(
            "field",
            "123-1",
            new String[] {
              "POKEMON|Pokémon",
              "BAG|Bag",
              "PLAYER|Trainer",
              "SAVE|Save",
              "OPTIONS|Options",
              "MENU|More"
            }));
    draw(720, 480);
  }

  @Test
  public void tapsDoNotDuplicateAndDisabledFeaturesStayLocked() {
    field();
    tap(140, 138);
    assertEquals(Collections.singletonList("open:POKEMON"), commands);
    event(MotionEvent.ACTION_UP, 140, 138);
    assertEquals(1, commands.size());
    tap(574, 138);
    assertEquals(1, commands.size());
  }

  @Test
  public void draggingAndSceneChangesCancelPendingTouch() {
    field();
    event(MotionEvent.ACTION_DOWN, 140, 138);
    event(MotionEvent.ACTION_MOVE, 710, 470);
    event(MotionEvent.ACTION_UP, 710, 470);
    assertTrue(commands.isEmpty());
    event(MotionEvent.ACTION_DOWN, 140, 138);
    view.update(
        new DsMenuState(
            "choices", "123-2", new String[] {"0", "Choose an action", "Use", "Cancel"}));
    event(MotionEvent.ACTION_UP, 140, 138);
    assertTrue(commands.isEmpty());
  }

  @Test
  public void pocketChangesCancelATouchOnTheOldItems() {
    view.update(
        new DsMenuState(
            "bag", "123-4", new String[] {"0", "Items", "1", "8", "1", "0", "Fixture item\t1\t"}));
    draw(720, 480);
    event(MotionEvent.ACTION_DOWN, 300, 164);
    view.update(
        new DsMenuState(
            "bag",
            "123-4",
            new String[] {"0", "Medicine", "2", "8", "1", "0", "Different item\t1\t"}));
    draw(720, 480);
    event(MotionEvent.ACTION_UP, 300, 164);
    assertTrue(commands.isEmpty());
  }

  @Test
  public void partyAndBagUseGameProvidedIndices() {
    view.update(
        new DsMenuState(
            "party",
            "123-3",
            new String[] {
              "0", "TEST A\t12\t20\t36\tNONE\t\t0\t", "TEST B\t8\t9\t25\tPARALYSIS\tBerry\t0\t"
            }));
    draw(720, 480);
    tap(524, 132);
    assertEquals("choose:1", commands.get(0));
    commands.clear();
    view.update(
        new DsMenuState(
            "bag",
            "123-4",
            new String[] {"6", "Medicine", "2", "8", "10", "6", "Potion\t3\t", "Antidote\t2\t"}));
    draw(720, 480);
    tap(300, 164);
    assertEquals("choose:6", commands.get(0));
  }

  @Test
  public void keyboardDeliversCaseAndEnforcesTheReportedLimit() {
    String allowed = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz ";
    view.update(new DsMenuState("name", "123-5", new String[] {"Name", "M", "1", "3", allowed}));
    draw(720, 480);
    tap(68, 180);
    assertEquals("char:Q", commands.get(0));
    tap(90, 390);
    draw(720, 480);
    tap(68, 180);
    assertEquals("char:q", commands.get(1));
    view.update(new DsMenuState("name", "123-5", new String[] {"Name", "Max", "1", "3", allowed}));
    draw(720, 480);
    tap(68, 180);
    assertEquals(2, commands.size());
    tap(615, 390);
    assertEquals("done:", commands.get(2));
  }

  private void save(String name, Bitmap image) throws IOException {
    File dir = new File("build/reports/ds-ui");
    dir.mkdirs();
    try (OutputStream out = new FileOutputStream(new File(dir, name))) {
      assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
    }
  }

  @Test
  public void renderBothDisplayShapes() throws Exception {
    field();
    save("field-landscape.png", draw(1080, 720));
    save("field-square.png", draw(1080, 1240));
    view.update(
        new DsMenuState(
            "party",
            "123-7",
            new String[] {
              "1",
              "TEST A\t12\t20\t36\tNONE\t\t0\t",
              "TEST B\t8\t9\t25\tPARALYSIS\tBerry\t0\t",
              "EGG\t1\t1\t1\tNONE\t\t1\t"
            }));
    save("party-square.png", draw(1080, 1240));
    save("party-landscape.png", draw(1080, 720));
    view.update(
        new DsMenuState(
            "bag",
            "123-8",
            new String[] {
              "0",
              "Medicine",
              "2",
              "8",
              "4",
              "0",
              "Potion\t3\t",
              "Antidote\t2\t",
              "Awakening\t1\t",
              "Paralyze Heal\t4\t"
            }));
    save("bag-square.png", draw(1080, 1240));
    save("bag-landscape.png", draw(1080, 720));
    view.update(
        new DsMenuState(
            "name",
            "123-9",
            new String[] {
              "Your name?",
              "Max",
              "1",
              "12",
              "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 "
            }));
    save("keyboard-square.png", draw(1080, 1240));
  }

  @Test
  public void launcherCanLayOutOnWideAndCompactScreens() throws Exception {
    Activity activity =
        Robolectric.buildActivity(io.github.afsenovilla.ashdroid.launcher.LauncherActivity.class)
            .create()
            .get();
    java.lang.reflect.Method render = activity.getClass().getDeclaredMethod("render");
    render.setAccessible(true);
    render.invoke(activity);
    View root = activity.getWindow().getDecorView();
    for (int[] size : new int[][] {{1920, 1080}, {1080, 1240}}) {
      root.measure(
          View.MeasureSpec.makeMeasureSpec(size[0], View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(size[1], View.MeasureSpec.EXACTLY));
      root.layout(0, 0, size[0], size[1]);
      Bitmap image = Bitmap.createBitmap(size[0], size[1], Bitmap.Config.ARGB_8888);
      root.draw(new Canvas(image));
      save("launcher-" + size[0] + ".png", image);
    }
    assertNotNull(root);
  }
}

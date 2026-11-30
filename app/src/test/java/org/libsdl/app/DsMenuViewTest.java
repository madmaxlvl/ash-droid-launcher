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
    tap(61, 265);
    assertEquals("char:Q", commands.get(0));
    tap(230, 208);
    draw(720, 480);
    tap(61, 265);
    assertEquals("char:q", commands.get(1));
    view.update(new DsMenuState("name", "123-5", new String[] {"Name", "Max", "1", "3", allowed}));
    draw(720, 480);
    tap(61, 265);
    assertEquals(2, commands.size());
    tap(620, 365);
    assertEquals("done:", commands.get(2));
  }

  @Test
  public void physicalNamingUsesTopCursorUnlessTouchPadNavigationIsChosen() {
    view.update(new DsMenuState("name","123-41",new String[]{"Name","M","1","12","ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz ","Q"}));
    Bitmap image=draw(720,480);
    assertFalse(view.controller(KeyEvent.KEYCODE_BUTTON_A,0));
    assertTrue(commands.isEmpty());
    tap(360,450);draw(720,480); // Switch PAD: TOP to PAD: TOUCH.
    assertTrue(view.controller(KeyEvent.KEYCODE_BUTTON_A,0));
    // First touch-pad control is the ABC tab; physical handling cannot type twice.
    assertTrue(commands.isEmpty());
  }

  @Test
  public void battleMoveAndTargetControlsUseActualGameIndices() {
    view.update(new DsMenuState("battle", "123-10", new String[] {"0", "Choose", "0", "Fight", "Bag", "Pokémon", "Run"}));
    draw(720,480); tap(510,160);
    assertEquals("choose:1",commands.get(0)); commands.clear();
    view.update(new DsMenuState("moves", "123-11", new String[] {"1", "TEST", "0", "0", "Empty\tFIRE\t0\t10\t0", "Ready\tWATER\t2\t15\t1"}));
    draw(720,480); tap(150,160); assertTrue(commands.isEmpty());
    tap(510,160); assertEquals("choose:1",commands.get(0));commands.clear();
    tap(360,395); assertTrue(commands.isEmpty()); // Mega locked by the game.
    view.update(new DsMenuState("targets", "123-12", new String[] {"1", "0", "1\tEnemy A", "3\tEnemy B"}));
    draw(720,480); tap(360,225);assertEquals("choose:3",commands.get(0));
  }

  @Test
  public void pendingActionKeepsTheSelectionColorAndRuntimeControlsWork() {
    field();
    view.runtimeSettings(100,0,true);draw(720,480);
    tap(110,450);assertEquals("runtime-speed:",commands.get(0));commands.clear();
    tap(620,450);assertEquals("runtime-fit:",commands.get(0));commands.clear();
    view.busy(true);draw(720,480);tap(140,138);assertTrue(commands.isEmpty());
    view.busy(false);draw(720,480);tap(140,138);assertEquals("open:POKEMON",commands.get(0));
  }

  @Test
  public void onlyOneHoveredOrGameSelectedFrameIsHighlighted() {
    field();
    long time=SystemClock.uptimeMillis();
    MotionEvent hover=MotionEvent.obtain(time,time,MotionEvent.ACTION_HOVER_MOVE,140,138,0);
    view.onHoverEvent(hover);hover.recycle();
    Bitmap first=draw(720,480);
    assertEquals(0xffee586b,first.getPixel(40,110));
    assertNotEquals(0xffee586b,first.getPixel(258,110));
    hover=MotionEvent.obtain(time,time,MotionEvent.ACTION_HOVER_MOVE,350,138,0);
    view.onHoverEvent(hover);hover.recycle();
    Bitmap second=draw(720,480);
    assertNotEquals(0xffee586b,second.getPixel(40,110));
    assertEquals(0xffee586b,second.getPixel(258,110));
    view.update(new DsMenuState("menu","123-2",new String[]{"2","POKEMON|Pokémon","BAG|Bag","OPTIONS|Options"}));
    Bitmap actual=draw(720,480);
    assertNotEquals(0xffee586b,actual.getPixel(40,110));
    assertNotEquals(0xffee586b,actual.getPixel(258,110));
    assertEquals(0xffee586b,actual.getPixel(476,110));
  }

  @Test
  public void gameSelectionBeyondFirstPageRemainsVisibleAndRoutesCorrectly() {
    String[] items = new String[11]; items[0] = "9";
    for (int i=0;i<10;i++) items[i+1] = "MENU|Option " + i;
    view.update(new DsMenuState("menu","123-20",items));
    draw(720,480); tap(140,138);
    assertEquals(Collections.singletonList("choose:9"),commands);
    commands.clear(); items[0]="0";
    view.update(new DsMenuState("menu","123-20",items));
    draw(720,480);tap(140,138);
    assertEquals(Collections.singletonList("choose:0"),commands);
  }

  @Test
  public void languageAndDifficultyPromptsUseBottomChoicesAndRespectCancelRules() {
    view.update(new DsMenuState("prompt","123-30",new String[]{"1","Choose language","0","English","Français","Español"}));
    Bitmap initial = draw(720,480);
    assertEquals(0xffee586b, initial.getPixel(50,210));
    tap(360,210);
    assertEquals(Collections.singletonList("choose:1"),commands);
    commands.clear();tap(360,395);assertTrue(commands.isEmpty());
    view.update(new DsMenuState("prompt","123-31",new String[]{"2","Difficulty","1","Easy","Normal","Hard"}));
    draw(720,480);tap(360,270);
    assertEquals(Collections.singletonList("choose:2"),commands);
    commands.clear();tap(360,395);assertEquals(Collections.singletonList("back:"),commands);
  }

  @Test
  public void actualOptionRowsAdjustValuesOpenSubmenusAndKeepBoundsDisabled() {
    view.update(new DsMenuState("settings","123-32",new String[]{"0","Options","3","0","Choose difficulty","0\tDifficulty\tNormal\tvalue\t1\t1","1\tSystem & Audio\t\tbutton\t0\t0","2\tConfirm\t\tdone\t0\t0"}));
    draw(720,480);tap(650,145);
    assertEquals(Collections.singletonList("option-right:0"),commands);commands.clear();
    tap(300,210);assertEquals(Collections.singletonList("option-open:1"),commands);commands.clear();
    view.update(new DsMenuState("settings","123-32",new String[]{"0","Options","2","0","Lower bound","0\tDifficulty\tEasy\tvalue\t0\t1","1\tConfirm\t\tdone\t0\t0"}));
    Bitmap before=draw(720,480);tap(590,145);assertTrue(commands.isEmpty());
    view.busy(true);Bitmap pending=draw(720,480);
    assertEquals(before.getPixel(45,145),pending.getPixel(45,145));
    view.busy(false);draw(720,480);tap(300,210);
    assertEquals(Collections.singletonList("option-open:1"),commands);
  }

  @Test
  public void optionPagesRetainActualIndicesAndIdleHasNoGameMenuShortcut() {
    view.update(new DsMenuState("settings","123-33",new String[]{"9","Options","11","8","Value from the game","8\tOption eight\tOne\tvalue\t0\t1","9\tOption nine\tTwo\tvalue\t1\t1","10\tConfirm\t\tdone\t0\t0"}));
    draw(720,480);tap(650,210);
    assertEquals(Collections.singletonList("option-right:9"),commands);commands.clear();
    view.update(DsMenuState.idle());draw(720,480);tap(600,395);
    assertEquals(Collections.singletonList("input:confirm"),commands);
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
    save("keyboard-landscape.png", draw(1080, 720));
    view.update(new DsMenuState("battle", "123-10", new String[] {"0", "What will TEST do?", "0", "Fight", "Bag", "Pokémon", "Run"}));
    save("battle-square.png", draw(1080, 1240));
    save("battle-landscape.png", draw(1080, 720));
    view.update(new DsMenuState("moves", "123-11", new String[] {"1", "TEST", "1", "0", "Ember\tFIRE\t0\t25\t0", "Water Gun\tWATER\t12\t25\t1", "Growl\tNORMAL\t18\t40\t1", "Tackle\tNORMAL\t15\t35\t1"}));
    save("moves-square.png", draw(1080, 1240));
    save("moves-landscape.png", draw(1080, 720));
    view.update(new DsMenuState("settings","123-32",new String[]{"0","Options","5","0","Choose the game's difficulty","0\tDifficulty\tNormal\tvalue\t1\t1","1\tVolume\t70\tvalue\t1\t1","2\tSystem & Audio\t\tbutton\t0\t0","3\tGameplay\t\tbutton\t0\t0"}));
    save("settings-square.png",draw(1080,1240));
    save("settings-landscape.png",draw(1080,720));
    view.update(new DsMenuState("prompt","123-34",new String[]{"1","Choose language","0","English","Français","Español"}));
    save("language-square.png",draw(1080,1240));
    save("language-landscape.png",draw(1080,720));
  }

  @Test
  public void launcherCanLayOutOnWideAndCompactScreens() throws Exception {
    for (int[] size : new int[][] {{1920,1080},{1080,1240}}) {
      RuntimeEnvironment.setQualifiers(size[0]>size[1]?"w960dp-h540dp-land":"w540dp-h620dp-port");
      Activity activity=Robolectric.buildActivity(io.github.afsenovilla.ashdroid.launcher.LauncherActivity.class).create().get();
      java.lang.reflect.Method render=activity.getClass().getDeclaredMethod("render");render.setAccessible(true);render.invoke(activity);
      View root=activity.getWindow().getDecorView();
      root.measure(View.MeasureSpec.makeMeasureSpec(size[0],View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(size[1],View.MeasureSpec.EXACTLY));
      root.layout(0,0,size[0],size[1]);Bitmap image=Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888);root.draw(new Canvas(image));
      save("launcher-"+size[0]+".png",image);assertNotNull(root);activity.finish();
    }
  }
}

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
    io.github.afsenovilla.ashdroid.ui.UiMotion.set(RuntimeEnvironment.getApplication(),2);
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


  private Object value(Object object,String name) throws Exception {
    java.lang.reflect.Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
  }
  private Object control(String op,String arg) throws Exception {
    for(Object h:(List<?>)value(view,"hits"))if(op.equals(value(h,"op"))&&arg.equals(value(h,"arg")))return h;
    throw new AssertionError("Missing control: "+op+":"+arg);
  }
  private float[] point(String op,String arg) throws Exception {
    Object h=control(op,arg);float scale=(Float)value(view,"scale");
    return new float[]{(Float)value(h,"focusX")*scale,(Float)value(h,"focusY")*scale};
  }
  private void tapControl(String op,String arg) throws Exception {
    draw(720,480);float[] p=point(op,arg);tap(p[0],p[1]);
  }


  static String[] nativeNameFields(String text,int min,int max,int tab,int cursor){
    String upper="ABCDEFGHIJ ,."+"KLMNOPQRST '-"+"UVWXYZ     ♂♀"+"             "+"0123456789   ";
    String lower=upper.toLowerCase(Locale.ROOT),accents="ÀÁÂÄÃàáâäã Ææ",other=",.'\":;!?¡¿ ♂♀";
    return new String[]{"Name",text,""+min,""+max,upper+lower+accents+other,"",NamingKeyboard.MARKER,""+tab,""+cursor,""+text.codePointCount(0,text.length()),"13","5","4","UPPER",upper,"lower",lower,"accents",accents,"other",other};
  }
  private DsMenuState name(String text,int min,int max,int tab,int cursor){return new DsMenuState("name","123-5",nativeNameFields(text,min,max,tab,cursor));}
  private int controlCount(String op,String arg)throws Exception{
    int count=0;for(Object hit:(List<?>)value(view,"hits"))if(op.equals(value(hit,"op"))&&arg.equals(value(hit,"arg")))count++;return count;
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
              "MENU|Game Menu"
            }));
    draw(720, 480);
  }

  @Test
  public void tapsDoNotDuplicateAndDisabledFeaturesStayLocked() throws Exception {
    field();float[] center=point("open","POKEMON");tap(center[0],center[1]);
    assertEquals(Collections.singletonList("open:POKEMON"),commands);
    event(MotionEvent.ACTION_UP,center[0],center[1]);assertEquals(1,commands.size());
    tapControl("open","POKEDEX");assertEquals(1,commands.size());
  }

  @Test
  public void draggingAndSceneChangesCancelPendingTouch() throws Exception {
    field();
    float[] center=point("open","POKEMON");
    event(MotionEvent.ACTION_DOWN, center[0], center[1]);
    event(MotionEvent.ACTION_MOVE, 710, 470);
    event(MotionEvent.ACTION_UP, 710, 470);
    assertTrue(commands.isEmpty());
    event(MotionEvent.ACTION_DOWN, center[0], center[1]);
    view.update(
        new DsMenuState(
            "choices", "123-2", new String[] {"0", "Choose an action", "Use", "Cancel"}));
    event(MotionEvent.ACTION_UP, center[0], center[1]);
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
  public void partyAndBagUseGameProvidedIndices() throws Exception {
    view.update(
        new DsMenuState(
            "party",
            "123-3",
            new String[] {
              "0", "TEST A\t12\t20\t36\tNONE\t\t0\t", "TEST B\t8\t9\t25\tPARALYSIS\tBerry\t0\t"
            }));
    draw(720, 480);
    tapControl("choose","1");
    assertEquals("choose:1", commands.get(0));
    commands.clear();
    view.update(
        new DsMenuState(
            "bag",
            "123-4",
            new String[] {"6", "Medicine", "2", "8", "10", "6", "Potion\t3\t", "Antidote\t2\t"}));
    draw(720, 480);
    tapControl("choose","6");
    assertEquals("choose:6", commands.get(0));
  }

  @Test
  public void keyboardUsesNativeTablesAndWaitsForTheGamesTabAcknowledgement() throws Exception {
    view.update(name("M",1,3,0,0));tapControl("name-key","0:0");assertEquals(Collections.singletonList("name-key:0:0"),commands);commands.clear();
    tapControl("name-tab","1");assertEquals(Collections.singletonList("name-tab:1"),commands);draw(720,480);
    assertEquals(0,((DsMenuState)value(view,"state")).keyboard.tab);assertNotNull(control("name-key","0:0"));commands.clear();
    view.update(name("Ma",1,3,1,-5));tapControl("name-key","1:0");assertEquals(Collections.singletonList("name-key:1:0"),commands);commands.clear();
    view.update(name("Max",1,3,1,-1));tapControl("done","");assertEquals(Collections.singletonList("done:"),commands);
    save("keyboard-synchronized.png",draw(1080,720));
  }

  @Test
  public void physicalNamingUsesOneNativeCursorAndHasNoIndependentPadMode() throws Exception {
    view.update(name("M",1,12,0,1));Bitmap image=draw(720,480);
    for(int key:new int[]{KeyEvent.KEYCODE_DPAD_RIGHT,KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_BUTTON_B,KeyEvent.KEYCODE_BUTTON_R1})assertFalse(view.controller(key,0));
    assertEquals(0,controlCount("keyboard-pad",""));assertEquals(0,controlCount("keytab","1"));assertTrue(commands.isEmpty());
    for(int i=0;i<3;i++){
      Object hit=control("name-key","0:"+i);RectF box=(RectF)value(hit,"r");float scale=(Float)value(view,"scale");
      boolean highlighted=mint(image,(int)(box.left*scale),(int)(box.top*scale),(int)(box.right*scale),(int)(box.bottom*scale));
      assertEquals("Exactly the native selected key should be highlighted",i==1,highlighted);
    }
    view.update(name("M",1,12,1,0));draw(720,480);assertEquals("a",((DsMenuState)value(view,"state")).keyboard.key(0));
  }

  @Test
  public void battleMoveAndTargetControlsUseActualGameIndices() throws Exception {
    view.update(new DsMenuState("battle", "123-10", new String[] {"0", "Choose", "0", "Fight", "Bag", "Pokémon", "Run"}));
    draw(720,480); tapControl("choose","1");
    assertEquals("choose:1",commands.get(0)); commands.clear();
    view.update(new DsMenuState("moves", "123-11", new String[] {"1", "TEST", "0", "0", "Empty\tFIRE\t0\t10\t0", "Ready\tWATER\t2\t15\t1"}));
    draw(720,480); tapControl("choose","0"); assertTrue(commands.isEmpty());
    tapControl("choose","1"); assertEquals("choose:1",commands.get(0));commands.clear();
    tapControl("mega",""); assertTrue(commands.isEmpty()); // Mega locked by the game.
    view.update(new DsMenuState("targets", "123-12", new String[] {"1", "0", "1\tEnemy A", "3\tEnemy B"}));
    draw(720,480); tapControl("choose","3");assertEquals("choose:3",commands.get(0));
  }

  @Test
  public void pendingActionKeepsTheSelectionColorAndRuntimeControlsWork() throws Exception {
    field();view.runtimeSettings(100,0,true);tapControl("game-menu","");
    assertEquals(Collections.singletonList("runtime-refresh:"),commands);commands.clear();
    tapControl("runtime-speed","");assertEquals(Collections.singletonList("runtime-speed:"),commands);commands.clear();
    tapControl("runtime-fit","");assertEquals(Collections.singletonList("runtime-fit:"),commands);commands.clear();
    save("app-options-1-landscape.png",draw(1080,720));save("app-options-1-portrait.png",draw(720,1080));
    tapControl("tools-page","1");save("app-options-2.png",draw(1080,720));
    tapControl("tools-page","1");save("app-options-3.png",draw(1080,720));
    assertEquals(2,value(view,"toolsPage"));tapControl("tools-page","1");assertEquals(2,value(view,"toolsPage"));
    tapControl("tools-close","");view.busy(true);tapControl("open","POKEMON");assertTrue(commands.isEmpty());
    view.busy(false);tapControl("open","POKEMON");assertEquals(Collections.singletonList("open:POKEMON"),commands);
  }

  @Test
  public void asymmetricBattleButtonsKeepTheirNativeIndicesAndLocalInfoDoesNotChooseATurn() throws Exception {
    view.update(new DsMenuState("battle","123-50",new String[]{"0","Choose an action","0","Fight","Bag","Pokémon","Run",BattleDetails.MARKER,
      "1\tPREVIEW FOE\t19\t23\t53\tBURN\t71\t49\t83\t62\t46\tFIRE / FLYING\tPreview ability",
      "3\tSECOND FOE\t17\t36\t51\tNONE\t61\t48\t72\t58\t53\tWATER\tPreview ability"}));
    draw(720,480);float[] fight=point("choose","0"),bag=point("choose","1"),party=point("choose","2"),run=point("choose","3"),info=point("local-info","");
    assertTrue(bag[0]<fight[0]&&party[0]>fight[0]&&info[1]<fight[1]&&run[1]>fight[1]);
    for(int i=0;i<4;i++)tapControl("choose",""+i);
    assertEquals(Arrays.asList("choose:0","choose:1","choose:2","choose:3"),commands);commands.clear();
    tapControl("local-info","");draw(720,480);assertEquals(true,value(view,"infoOpen"));assertTrue(commands.isEmpty());
    save("battle-info-landscape.png",draw(1080,720));save("battle-info-portrait.png",draw(720,1080));
    tapControl("info-page","");draw(720,480);assertEquals(1,value(view,"opponentPage"));
    tapControl("local-close","");draw(720,480);assertEquals(false,value(view,"infoOpen"));assertTrue(commands.isEmpty());
    // Header-free battle root has five actions; HOME remains available inside INFO.
    tapControl("local-info","");tapControl("home","");assertEquals(Collections.singletonList("home:"),commands);
  }

  @Test public void enemyMovesAndAbilityPagesNeverEmitGameplayCommands() throws Exception {
    view.update(new DsMenuState("battle","123-52",new String[]{"0","Choose","0","Fight","Bag","Pokémon","Run",BattleDetails.MARKER,
      "1\tENEMY\t19\t23\t53\tNONE\t71\t49\t83\t62\t46\tFIRE\tBlaze",
      "A\t1\tPowers up Fire-type moves when HP is low.\tCharcoal\ttrue",
      "M\t1\t0\tEmber\tFIRE\t7\t25\t40\t100\t1\t0\tMay burn the target."}));
    tapControl("local-info","");tapControl("info-tab","1");save("enemy-moves.png",draw(1080,720));
    tapControl("info-move","1:0");save("enemy-move-detail.png",draw(1080,720));assertEquals(0,value(view,"moveDetail"));
    tapControl("move-list","");tapControl("info-tab","2");save("enemy-ability.png",draw(1080,720));assertTrue(commands.isEmpty());
  }
  @Test public void appOptionsOpensLocallyAndGameMenuOpensNativePauseMenu() throws Exception {
    field();float[] app=point("game-menu",""),game=point("native-menu",""),options=point("open","OPTIONS");
    assertTrue(app[0]<game[0]&&game[0]<options[0]);
    tapControl("game-menu","");draw(720,480);assertEquals(Collections.singletonList("runtime-refresh:"),commands);
    assertEquals(true,value(view,"gameMenu"));tapControl("tools-close","");commands.clear();
    tapControl("native-menu","");assertEquals(Collections.singletonList("open:MENU"),commands);
  }
  @Test public void gameMenuKeepsAndroidVolumeKeysAndUsesSystemBackLocally() throws Exception {
    field();tapControl("game-menu","");draw(720,480);commands.clear();
    for(int key:new int[]{KeyEvent.KEYCODE_VOLUME_UP,KeyEvent.KEYCODE_VOLUME_DOWN,KeyEvent.KEYCODE_VOLUME_MUTE,KeyEvent.KEYCODE_HEADSETHOOK})assertFalse(view.controller(key,0));
    assertTrue(view.controller(KeyEvent.KEYCODE_BACK,0));assertTrue(commands.isEmpty());
    java.lang.reflect.Field panel=DsMenuView.class.getDeclaredField("gameMenu");panel.setAccessible(true);assertFalse(panel.getBoolean(view));
  }
  @Test public void gameMenuControllerBackAndExitNeedExplicitSelection() throws Exception {
    field();tapControl("game-menu","");commands.clear();draw(720,480);
    assertTrue(view.controller(KeyEvent.KEYCODE_BUTTON_START,0));assertTrue(commands.isEmpty());
    assertTrue(view.controller(KeyEvent.KEYCODE_W,0));draw(720,480);assertEquals(1,value(view,"toolsPage"));
    assertTrue(view.controller(KeyEvent.KEYCODE_Q,0));draw(720,480);assertEquals(0,value(view,"toolsPage"));
    assertTrue(view.controller(KeyEvent.KEYCODE_X,0));draw(720,480);assertTrue(commands.isEmpty());
    tapControl("game-menu","");commands.clear();tapControl("tools-exit","");draw(720,480);
    assertEquals(false,value(control("save-exit",""),"enabled"));assertFalse(commands.contains("runtime-exit:"));
    tapControl("exit-cancel","");draw(720,480);assertFalse(commands.contains("runtime-exit:"));
    tapControl("tools-exit","");tapControl("exit-confirm","");assertEquals(Collections.singletonList("runtime-exit:"),commands);
  }

  @Test
  public void footerBackAndHomeRespectForcedPrompts() throws Exception {
    view.update(new DsMenuState("prompt","123-60",new String[]{"0","Choose language","0","English","Français"}));
    draw(720,480);assertEquals(0,controlCount("back",""));assertEquals(0,controlCount("home",""));view.controller(KeyEvent.KEYCODE_BUTTON_B,0);assertTrue(commands.isEmpty());
    view.update(new DsMenuState("prompt","123-61",new String[]{"0","Optional choice","1","Yes","No"}));
    draw(720,480);tapControl("back","");tapControl("home","");assertEquals(Arrays.asList("back:","home:"),commands);
  }

  @Test
  public void animationMovesArtworkWithoutMovingButtonsOrGeneratingGameCommandsAndStillModeStopsIt() throws Exception {
    field();Bitmap first=draw(720,480);
    org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(700));
    Bitmap next=draw(720,480);assertFalse(first.sameAs(next));assertTrue(commands.isEmpty());
    tapControl("open","POKEMON");assertEquals(Collections.singletonList("open:POKEMON"),commands);commands.clear();
    io.github.afsenovilla.ashdroid.ui.UiMotion.set(RuntimeEnvironment.getApplication(),0);
    Bitmap still=draw(720,480);org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(700));
    assertTrue(still.sameAs(draw(720,480)));assertTrue(commands.isEmpty());
    io.github.afsenovilla.ashdroid.ui.UiMotion.set(RuntimeEnvironment.getApplication(),2);
    view.update(new DsMenuState("battle","123-62",new String[]{"0","UI ANIMATION PREVIEW","0","Fight","Bag","Pokémon","Run"}));
    for(int i=0;i<24;i++) {save(String.format(Locale.ROOT,"motion/frame-%03d.png",i),draw(720,480));org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(100));}
  }

  private boolean mint(Bitmap image,int left,int top,int right,int bottom){
    for(int x=left;x<right;x++)for(int y=top;y<bottom;y++)if(image.getPixel(x,y)==io.github.afsenovilla.ashdroid.ui.KantoTheme.RED)return true;return false;
  }
  @Test
  public void hoverSelectsOneCircularControlAndNativeMenuMirrorsTheRealCommandList() throws Exception {
    field();long time=SystemClock.uptimeMillis();int last=-1;
    for(String key:new String[]{"POKEMON","BAG"}){
      float[] p=point("open",key);MotionEvent e=MotionEvent.obtain(time,time,MotionEvent.ACTION_HOVER_MOVE,p[0],p[1],0);view.onHoverEvent(e);e.recycle();draw(720,480);
      int index=(Integer)value(view,"hover");assertTrue(index>=0);assertNotEquals(last,index);last=index;assertEquals(key,value(((List<?>)value(view,"hits")).get(index),"arg"));
    }
    view.update(new DsMenuState("menu","123-2",new String[]{"1","POKEMON|Pokémon","BAG|Bag","CUSTOM|Quest log","OPTIONS|Options"}));draw(720,480);
    assertEquals(0,controlCount("native-menu",""));assertEquals(1,controlCount("choose","2"));tapControl("choose","2");assertEquals(Collections.singletonList("choose:2"),commands);
    save("native-game-menu.png",draw(1080,720));
  }

  @Test
  public void gameSelectionBeyondFirstPageRemainsVisibleAndRoutesCorrectly() throws Exception {
    String[] items=new String[11];items[0]="9";for(int i=0;i<10;i++)items[i+1]=(i==9?"POKENAV":"CUSTOM")+"|Option "+i;
    view.update(new DsMenuState("menu","123-20",items));draw(720,480);
    assertEquals(1,value(view,"page"));tapControl("choose","9");assertEquals(Collections.singletonList("choose:9"),commands);commands.clear();
    items[0]="0";view.update(new DsMenuState("menu","123-20",items));tapControl("choose","0");assertEquals(Collections.singletonList("choose:0"),commands);commands.clear();
    tapControl("localpage","next");tapControl("choose","9");assertEquals(Collections.singletonList("choose:9"),commands);
  }

  @Test
  public void languageAndDifficultyPromptsUseBottomChoicesAndRespectCancelRules() throws Exception {
    view.update(new DsMenuState("prompt","123-30",new String[]{"1","Choose language","0","English","Français","Español"}));
    Bitmap initial = draw(720,480);
    RectF selected=(RectF)value(control("choose","1"),"r");float scale=(Float)value(view,"scale");
    assertTrue(mint(initial,(int)(selected.left*scale),(int)(selected.top*scale),(int)(selected.right*scale),(int)(selected.bottom*scale)));
    tapControl("choose","1");
    assertEquals(Collections.singletonList("choose:1"),commands);
    commands.clear();assertEquals(0,controlCount("back",""));view.controller(KeyEvent.KEYCODE_BUTTON_B,0);assertTrue(commands.isEmpty());
    view.update(new DsMenuState("prompt","123-31",new String[]{"2","Difficulty","1","Easy","Normal","Hard"}));
    draw(720,480);tapControl("choose","2");
    assertEquals(Collections.singletonList("choose:2"),commands);
    commands.clear();tapControl("back","");assertEquals(Collections.singletonList("back:"),commands);
  }

  @Test
  public void actualOptionRowsAdjustValuesOpenSubmenusAndKeepBoundsDisabled() throws Exception {
    view.update(new DsMenuState("settings","123-32",new String[]{"0","Options","3","0","Choose difficulty","0\tDifficulty\tNormal\tvalue\t1\t1","1\tSystem & Audio\t\tbutton\t0\t0","2\tConfirm\t\tdone\t0\t0"}));
    draw(720,480);tapControl("option-right","0");
    assertEquals(Collections.singletonList("option-right:0"),commands);commands.clear();
    tapControl("option-open","1");assertEquals(Collections.singletonList("option-open:1"),commands);commands.clear();
    view.update(new DsMenuState("settings","123-32",new String[]{"0","Options","2","0","Lower bound","0\tDifficulty\tEasy\tvalue\t0\t1","1\tConfirm\t\tdone\t0\t0"}));
    Bitmap before=draw(720,480);tapControl("option-left","0");assertTrue(commands.isEmpty());
    view.busy(true);Bitmap pending=draw(720,480);
    assertEquals(before.getPixel(45,145),pending.getPixel(45,145));
    view.busy(false);draw(720,480);tapControl("option-open","1");
    assertEquals(Collections.singletonList("option-open:1"),commands);
  }

  @Test
  public void optionPagesRetainActualIndicesAndIdleHasNoGameMenuShortcut() throws Exception {
    view.update(new DsMenuState("settings","123-33",new String[]{"9","Options","11","8","Value from the game","8\tOption eight\tOne\tvalue\t0\t1","9\tOption nine\tTwo\tvalue\t1\t1","10\tConfirm\t\tdone\t0\t0"}));
    draw(720,480);tapControl("option-right","9");
    assertEquals(Collections.singletonList("option-right:9"),commands);commands.clear();
    view.update(DsMenuState.idle());draw(720,480);assertEquals(0,controlCount("game-menu",""));tapControl("input","confirm");
    assertEquals(Collections.singletonList("input:confirm"),commands);
  }


  private DsMenuState statusFixture(boolean changed){
    return new DsMenuState("battle","123-90",new String[]{"0","Choose an action","0","Fight","Bag","Pokémon","Run",BattleDetails.MARKER,
      "U\t0","B\t0\tally\tALLY\t20\t40\t55\t"+(changed?"PARALYSIS":"NONE")+"\t50\t40\t60\t55\t80\tELECTRIC\tStatic\t",
      "B\t1\tfoe\tFOE\t22\t35\t60\t"+(changed?"BURN":"NONE")+"\t60\t45\t70\t40\t65\tFIRE\tBlaze\t",
      "S\t0\t"+(changed?"2\t-1\t3\t-2\t1\t-3\t4":"0\t0\t0\t0\t0\t0\t0"),
      "S\t1\t"+(changed?"-2\t1\t-3\t2\t-1\t3\t-4":"0\t0\t0\t0\t0\t0\t0"),
      "V\t0\t"+(changed?"CONFUSION":""),"V\t1\t"+(changed?"TOXIC":"")});
  }
  @Test public void statusAndAllSevenStageChangesRenderOnlyInsideInfo() throws Exception {
    io.github.afsenovilla.ashdroid.ui.UiMotion.set(RuntimeEnvironment.getApplication(),0);
    view.update(statusFixture(false));Bitmap plain=draw(720,480);view.update(statusFixture(true));Bitmap changed=draw(720,480);
    assertTrue("Battle command page must not expose status or stage badges",plain.sameAs(changed));
    tapControl("local-info","");draw(720,480);org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(800));
    Bitmap affected=draw(720,480);assertEquals(1,statusFixture(true).battle.allies.size());assertEquals(1,statusFixture(true).battle.opponents.size());
    for(int i=0;i<7;i++){assertFalse(statusFixture(true).battle.allies.get(0).stage(i).isEmpty());assertFalse(statusFixture(true).battle.opponents.get(0).stage(i).isEmpty());}
    save("info-status-and-stages.png",affected);view.update(statusFixture(false));assertFalse("INFO must render status and stage changes for both sides",affected.sameAs(draw(720,480)));assertTrue(commands.isEmpty());
  }
  @Test public void trainerCardHasItsOwnBackControl() throws Exception {
    view.update(new DsMenuState("trainer","123-91",new String[]{"Max","12345","2","10:20","1000","Kanto","Male","0","8"}));
    save("trainer-card.png",draw(720,480));tapControl("back","");assertEquals(Collections.singletonList("back:"),commands);
  }


  @Test public void appOptionsAndBattleInfoControlsAppearOnlyOnce() throws Exception {
    field();assertEquals(1,controlCount("game-menu",""));tapControl("game-menu","");draw(720,480);assertEquals(0,controlCount("game-menu",""));tapControl("tools-close","");
    view.update(statusFixture(true));draw(720,480);assertEquals(1,controlCount("local-info",""));assertEquals(0,controlCount("game-menu",""));
    tapControl("local-info","");draw(720,480);assertEquals(0,controlCount("local-info",""));assertEquals(1,controlCount("info-tab","3"));
    assertEquals(1,controlCount("game-menu",""));
    tapControl("info-tab","3");draw(720,480);assertEquals(1,controlCount("info-tab","3"));save("battle-symbol-key.png",draw(1080,720));
  }
  @Test public void missingOrInvalidNativeLayoutNeverInventsAnotherKeyboard() throws Exception {
    view.update(new DsMenuState("name","123-5",new String[]{"Name","Max","1","12","ABC","A"}));draw(720,480);
    assertEquals(0,controlCount("char","A"));assertEquals(0,controlCount("keytab","1"));assertFalse(view.controller(KeyEvent.KEYCODE_BUTTON_A,0));
    String[] fields=nativeNameFields("Max",1,12,0,0);fields[10]="1000000";view.update(new DsMenuState("name","123-5",fields));draw(720,480);assertNull(((DsMenuState)value(view,"state")).keyboard);
  }

  private DsMenuState menuField(boolean save) {
    return new DsMenuState("field","123-411",new String[]{"POKEMON|Pokémon","POKEDEX|Pokédex","BAG|Bag","PLAYER|Trainer",
        "SAVE|Save","OPTIONS|Options","MENU|Game Menu","RETURN_TITLE|Return to Title","QUESTS|Quest Log",save?"SAVE_EXIT|Save & Exit":"", "LAST_SAVE|"+(System.currentTimeMillis()/1000-480)});
  }

  @Test public void circularMenusContainArtworkLabelsAndHaveNonOverlappingTouchPaths() throws Exception {
    view.update(menuField(true));
    for(int[] size:new int[][]{{1240,1080},{720,480},{720,1080}}) {
      draw(size[0],size[1]);List<?> hits=(List<?>)value(view,"hits");assertEquals(9,hits.size());
      for(int i=0;i<hits.size();i++) {
        Object hit=hits.get(i);
        io.github.afsenovilla.ashdroid.ui.KantoMenu.Segment shape=(io.github.afsenovilla.ashdroid.ui.KantoMenu.Segment)value(hit,"cardSegment");
        assertTrue(shape.contains(shape.focusX,shape.focusY));
        assertTrue(shape.containsBox(shape.labelBounds));assertTrue(shape.containsBox(shape.artworkBounds));
        assertFalse("An icon must never extend beneath a label",RectF.intersects(shape.artworkBounds,shape.labelBounds));
        for(int j=i+1;j<hits.size();j++){
          io.github.afsenovilla.ashdroid.ui.KantoMenu.Segment other=(io.github.afsenovilla.ashdroid.ui.KantoMenu.Segment)value(hits.get(j),"cardSegment");
          Path overlap=new Path(shape.path);assertTrue(overlap.op(other.path,Path.Op.INTERSECT));assertTrue("Curved buttons must not share touch areas",overlap.isEmpty());
        }
      }
      Object center=control("open","POKEMON");assertEquals(size[0]/(Float)value(view,"scale")/2,(Float)value(center,"focusX"),.1f);
    }
    save("kanto-main-thor.png",draw(1240,1080));
  }

  @Test public void titleReminderHasOnlyThreeActionsAndCancelNeverLeavesTheGame() throws Exception {
    view.update(menuField(true));tapControl("game-menu","");commands.clear();tapControl("title-open","");draw(1240,1080);
    assertEquals(3,((List<?>)value(view,"hits")).size());assertTrue(commands.isEmpty());
    save("kanto-return-thor.png",draw(1240,1080));
    assertTrue(view.controller(KeyEvent.KEYCODE_BUTTON_B,0));assertEquals(false,value(view,"titleConfirm"));assertTrue(commands.isEmpty());
    tapControl("game-menu","");commands.clear();tapControl("title-open","");tapControl("title-save","");assertEquals(Collections.singletonList("runtime-save-title:"),commands);
    commands.clear();view.update(menuField(false));tapControl("game-menu","");commands.clear();tapControl("title-open","");draw(720,480);
    assertEquals(false,value(control("title-save",""),"enabled"));
    tapControl("title-return","");assertEquals(Collections.singletonList("runtime-return-title:"),commands);
  }

  @Test public void cardBattleHasOneInfoButtonAndUsesNativeCommandIndices() throws Exception {
    view.update(new DsMenuState("battle","123-412",new String[]{"0","Choose","0","Fight","Bag","Pokémon","Run"}));
    draw(1240,1080);assertEquals(5,((List<?>)value(view,"hits")).size());assertEquals(1,controlCount("local-info",""));
    save("kanto-battle-thor.png",draw(1240,1080));
    for(int command=0;command<4;command++){commands.clear();tapControl("choose",""+command);assertEquals(Collections.singletonList("choose:"+command),commands);}
  }

  @Test public void namingHasOneLabeledSpaceAndNoEmptyOrWhitespaceKeyCaps()throws Exception {
    view.update(name("Max",1,12,0,10));draw(1240,1080);
    NamingKeyboard keys=((DsMenuState)value(view,"state")).keyboard;int spaces=0;
    for(Object hit:(List<?>)value(view,"hits"))if(value(hit,"op").equals("name-key")) {
      int slot=Integer.parseInt(((String)value(hit,"arg")).split(":")[1]);String glyph=keys.key(slot);
      assertFalse(glyph.isEmpty());if(glyph.equals(" "))spaces++;
    }
    assertEquals(1,spaces);assertTrue(keys.focused("name-key","0:"+keys.spaceSlot()));
    save("kanto-keyboard-thor.png",draw(1240,1080));
    tapControl("name-key","0:"+keys.spaceSlot());assertEquals(Collections.singletonList("name-key:0:"+keys.spaceSlot()),commands);
  }

  @Test public void pokedexUsesNativeIndicesAndSwipeCannotChooseARowOrCrossAScene()throws Exception {
    view.update(new DsMenuState("pokedex","123-450",new String[]{"8","30","7","Pokédex","7\t1\tBulbasaur\t1\t1\t1","8\t2\tIvysaur\t2\t0\t1","9\t3\tVenusaur\t3\t0\t1"}));
    draw(1240,1080);save("kanto-pokedex-thor.png",draw(1240,1080));
    tapControl("choose","8");assertEquals(Collections.singletonList("choose:8"),commands);commands.clear();
    draw(720,480);event(MotionEvent.ACTION_DOWN,300,180);event(MotionEvent.ACTION_MOVE,300,100);event(MotionEvent.ACTION_UP,300,100);
    assertEquals(1,commands.size());assertTrue(commands.get(0).startsWith("scroll:"));commands.clear();
    event(MotionEvent.ACTION_DOWN,300,180);event(MotionEvent.ACTION_MOVE,300,100);
    view.update(new DsMenuState("field","123-451",new String[]{"BAG|Bag"}));event(MotionEvent.ACTION_UP,300,100);assertTrue(commands.isEmpty());
  }

  @Test public void questLogShowsLiveCategoriesAndReadablePaginatedDescriptions()throws Exception {
    view.update(new DsMenuState("quests","123-460",new String[]{"0","0","2","0","Quest Log","0\tSide Quests\t8","1\tCompleted\t3"}));
    save("kanto-quests-thor.png",draw(1240,1080));tapControl("choose","1");assertEquals(Collections.singletonList("choose:1"),commands);commands.clear();
    String description=String.join(" ",Collections.nCopies(80,"A game-provided quest description with readable details."));
    view.update(new DsMenuState("quests","123-461",new String[]{"2","1","8","0","Side Quests","Find the missing Pokémon",description,"Cerulean City"}));
    save("kanto-quest-detail-thor.png",draw(1240,1080));tapControl("localpage","next");draw(720,480);assertEquals(1,value(view,"page"));assertTrue(commands.isEmpty());
  }

  private void save(String name, Bitmap image) throws IOException {
    File dir = new File("build/reports/ds-ui045");
    dir.mkdirs();
    new File(dir,name).getParentFile().mkdirs();
    try (OutputStream out = new FileOutputStream(new File(dir, name))) {
      assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, out));
    }
  }

  @Test
  public void captureCircularMotionAndKeepTouchTargetsFixed() throws Exception {
    view.update(new DsMenuState("field","123-500",new String[]{"POKEMON|Pokémon","POKEDEX|Pokédex","BAG|Bag","PLAYER|Trainer ID","SAVE|Save","OPTIONS|Game Options","MENU|Game Menu","QUESTS|Quest Log"}));
    draw(1240,1080);
    float[] bagPoint=point("open","BAG");
    for(int frame=0;frame<72;frame++) {
      if(frame==18)event(MotionEvent.ACTION_HOVER_MOVE,bagPoint[0],bagPoint[1]);
      if(frame==30)event(MotionEvent.ACTION_DOWN,bagPoint[0],bagPoint[1]);
      if(frame==35)event(MotionEvent.ACTION_CANCEL,bagPoint[0],bagPoint[1]);
      save(String.format(Locale.ROOT,"circular-main/frame-%03d.png",frame),draw(1240,1080));
      assertArrayEquals(bagPoint,point("open","BAG"),0);
      org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50));
    }
    assertTrue("Animation and cancellation must not activate game commands",commands.isEmpty());
    view.update(new DsMenuState("battle","123-501",new String[]{"0","What will TEST do?","0","Fight","Bag","Pokémon","Run"}));
    for(int frame=0;frame<72;frame++) {
      if(frame==22)view.controller(KeyEvent.KEYCODE_DPAD_RIGHT,0);
      save(String.format(Locale.ROOT,"circular-battle/frame-%03d.png",frame),draw(1240,1080));
      org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50));
    }
    assertTrue(commands.isEmpty());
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
    view.update(name("Max",1,12,0,0));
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
      RuntimeEnvironment.setQualifiers(size[0]>size[1]?"w960dp-h540dp-land-xhdpi":"w540dp-h620dp-port-xhdpi");
      Activity activity=Robolectric.buildActivity(io.github.afsenovilla.ashdroid.launcher.LauncherActivity.class).create().get();
      java.lang.reflect.Method render=activity.getClass().getDeclaredMethod("render");render.setAccessible(true);render.invoke(activity);
      View root=activity.getWindow().getDecorView();
      root.measure(View.MeasureSpec.makeMeasureSpec(size[0],View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(size[1],View.MeasureSpec.EXACTLY));
      root.layout(0,0,size[0],size[1]);Bitmap image=Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888);root.draw(new Canvas(image));
      save("launcher-"+size[0]+".png",image);assertNotNull(root);activity.finish();
    }
  }
}

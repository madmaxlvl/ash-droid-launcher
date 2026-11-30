package org.libsdl.app;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.os.SystemClock;
import java.util.*;

/**
 * Original DS-style artwork, kept alive across selection updates. No game state is invented here.
 */
public final class DsMenuView extends View {
  public interface Listener {
    void command(String op, String value);

    Bitmap icon(String id);
  }

  private static final int INK = 0xff22354e, BLUE = 0xff177d9b, RED = 0xffee586b, EDGE = 0xff9db7c9;
  private final Paint p = new Paint();
  private final Matrix gradientMatrix = new Matrix();
  private final LinearGradient pearl = new LinearGradient(0,0,0,1,new int[]{0xffffffff,0xffedf5fc},null,Shader.TileMode.CLAMP);
  private final LinearGradient selected = new LinearGradient(0,0,0,1,new int[]{0xffe4fbff,0xffcce8f5},null,Shader.TileMode.CLAMP);
  private final LinearGradient disabled = new LinearGradient(0,0,0,1,new int[]{0xffe5edf3,0xffd8e3ed},null,Shader.TileMode.CLAMP);
  private final LinearGradient header = new LinearGradient(0,0,1,1,new int[]{0xff172d49,0xff285578},null,Shader.TileMode.CLAMP);
  private final LinearGradient backdrop = new LinearGradient(0,0,1,1,new int[]{0xffeaf4fb,0xffcddfe9},null,Shader.TileMode.CLAMP);
  private final LinearGradient[] commandTints = {
    new LinearGradient(0,0,0,1,new int[]{0xfffff8f8,0xfffce4e9},null,Shader.TileMode.CLAMP),
    new LinearGradient(0,0,0,1,new int[]{0xfffffcf2,0xfff8ebce},null,Shader.TileMode.CLAMP),
    new LinearGradient(0,0,0,1,new int[]{0xfff5fffc,0xffd8f2e9},null,Shader.TileMode.CLAMP),
    new LinearGradient(0,0,0,1,new int[]{0xfff6fbff,0xffdcebf8},null,Shader.TileMode.CLAMP)
  };
  private final RectF rippleBounds = new RectF();
  private long rippleStart = -1000, sceneStart = -1000;
  private final ArrayList<Hit> hits = new ArrayList<>();
  private final Typeface font;
  private Listener listener;
  private DsMenuState state = DsMenuState.idle();
  private float scale = 1;
  private int pressed = -1, hover = -1, pointer = -1, keyFocus, page;
  private boolean upper = true, symbols, busy, loading, keyboardController;
  private int keyboardTab, extraPage, speedPercent = 100, fitMode;
  private boolean speedAvailable;
  private String diagnostic = "Start or load a game to connect the menus";
  private String edition = "POKÉFUSIONDS";

  private static final class Hit {
    final RectF r;
    final String op, arg;
    final boolean enabled;

    Hit(RectF r, String op, String arg, boolean enabled) {
      this.r = r;
      this.op = op;
      this.arg = arg;
      this.enabled = enabled;
    }
  }

  public DsMenuView(Context c) {
    super(c);
    Typeface f;
    try {
      f = Typeface.createFromAsset(c.getAssets(), "fonts/PixelifySans.ttf");
    } catch (RuntimeException e) {
      f = Typeface.MONOSPACE;
    }
    font = f;
    setClickable(true);
    setFocusable(false);
  }

  public void listener(Listener l) {
    listener = l;
  }

  public void edition(String name) {
    edition = name;
    invalidate();
  }

  public boolean naming() {
    return state.mode.equals("name");
  }

  public void diagnostics(String value) { diagnostic = value; invalidate(); }
  public void runtimeSettings(int speed, int fit, boolean available) {
    speedPercent = speed; fitMode = fit; speedAvailable = available; invalidate();
  }

  public void busy(boolean value) {
    busy = value;
    invalidate();
  }
  public void loading(boolean value) { loading = value; invalidate(); }

  public void update(DsMenuState next) {
    if (!state.context.equals(next.context) || !state.mode.equals(next.mode)) {
      sceneStart = SystemClock.uptimeMillis();
      hits.clear();
      pressed = hover = -1;
      pointer = -1;
      keyFocus = page = 0;
      busy = false;
    } else if (!Arrays.equals(state.fields, next.fields)) {
      hits.clear();
      pressed = hover = -1;
      pointer = -1;
    }
    if (!naming() && next.mode.equals("name")) {
      upper = true;
      symbols = false;
      keyboardTab = extraPage = 0;
    }
    if ((next.mode.equals("menu") || next.mode.equals("choices") || next.mode.equals("prompt"))
        && (!state.context.equals(next.context) || state.number(0,-1) != next.number(0,-1))) {
      page = Math.max(0, next.number(0,0)) / (next.mode.equals("menu") ? 9 : 6);
    }
    state = next;
    setContentDescription("PokéFusionDS " + state.mode + " menu");
    invalidate();
  }

  private void rect(Canvas c, RectF r, int color, float radius) {
    p.setStyle(Paint.Style.FILL);
    p.setColor(color);
    p.setAntiAlias(true);
    c.drawRoundRect(r, radius, radius, p);
  }

  private void text(Canvas c, String s, float x, float y, float size, int color, boolean center) {
    p.setTypeface(font);
    p.setTextSize(size);
    p.setColor(color);
    p.setAntiAlias(false);
    p.setTextAlign(center ? Paint.Align.CENTER : Paint.Align.LEFT);
    c.drawText(s, x, y, p);
  }

  private void gradient(Canvas c, RectF r, LinearGradient shader, float radius) {
    gradientMatrix.setScale(r.width(),r.height());
    gradientMatrix.postTranslate(r.left,r.top);
    shader.setLocalMatrix(gradientMatrix);
    p.setStyle(Paint.Style.FILL); p.setAlpha(255); p.setAntiAlias(true); p.setShader(shader);
    c.drawRoundRect(r,radius,radius,p); p.setShader(null);
  }

  private void frame(Canvas c, RectF r, boolean active, boolean enabled) {
    rect(c,new RectF(r.left,r.top+2,r.right,r.bottom+3),0x20708aa6,8);
    rect(c,r,active ? BLUE : 0xffb3c9d9,8);
    gradient(c,new RectF(r.left+1,r.top+1,r.right-1,r.bottom-1),enabled ? active ? selected : pearl : disabled,7);
    rect(c,new RectF(r.left+8,r.top+2,r.right-8,r.top+3),0xccffffff,1);
    if (active) {
      rect(c,new RectF(r.left+2,r.top+6,r.left+5,r.bottom-6),RED,1);
      rect(c,new RectF(r.right-5,r.top+6,r.right-2,r.bottom-6),RED,1);
    }
  }

  private void motion(Canvas c) {
    long now=SystemClock.uptimeMillis();
    float age=(now-rippleStart)/220f;
    if(age>=0 && age<1) {
      c.save();c.clipRect(rippleBounds);
      p.setColor(0xff2baec4);p.setAlpha((int)(45*(1-age)));p.setStyle(Paint.Style.FILL);
      c.drawCircle(rippleBounds.centerX(),rippleBounds.centerY(),rippleBounds.width()*.7f*age,p);
      p.setAlpha(255);c.restore();postInvalidateOnAnimation();
    }
    float scene=(now-sceneStart)/260f;
    if(scene>=0 && scene<1) {
      float width=getWidth()/scale;
      rect(c,new RectF(15,35,15+(width-30)*scene,36),0xff28b8c9,1);
      postInvalidateOnAnimation();
    }
  }

  private boolean active(int index, int actual) {
    return index == (pressed >= 0 ? pressed : hover >= 0 ? hover : naming() && keyboardController ? keyFocus : actual);
  }

  private void button(
      Canvas c, RectF r, String label, String op, String arg, boolean enabled, int actual) {
    int i = hits.size();
    hits.add(new Hit(r, op, arg, enabled));
    if (naming() && !keyboardController && state.fields.length > 5)
      actual = (op.equals("char") ? arg.equals(state.fields[5]) : op.equals(state.fields[5])) ? i : -1;
    frame(c, r, active(i, actual), enabled || (busy && !op.equals("runtime-speed")));
    float size = Math.min(14, (r.width() - 10) / Math.max(1, label.length()) * 1.65f);
    text(c, label, r.centerX(), r.centerY() + size * .33f, size, enabled || (busy && !op.equals("runtime-speed")) ? INK : 0xff67788b, true);
  }

  private void ball(Canvas c, float x, float y, float r) {
    p.setColor(INK);
    c.drawCircle(x, y, r, p);
    p.setColor(Color.WHITE);
    c.drawCircle(x, y, r - 1, p);
    p.setColor(RED);
    c.drawArc(x - r + 1, y - r + 1, x + r - 1, y + r - 1, 180, 180, true, p);
    rect(c, new RectF(x - r, y - 1, x + r, y + 2), INK, 0);
    p.setColor(INK);
    c.drawCircle(x, y, r * .32f, p);
    p.setColor(Color.WHITE);
    c.drawCircle(x, y, r * .18f, p);
  }

  private void icon(Canvas c, String id, float x, float y, float size, boolean enabled) {
    Bitmap b = listener == null ? null : listener.icon(id);
    p.setAlpha(enabled ? 255 : 140);
    p.setFilterBitmap(false);
    if (b != null && !b.isRecycled()) {
      int edge = b.getWidth() >= b.getHeight() * 2 ? b.getHeight() : b.getWidth();
      c.drawBitmap(
          b,
          new Rect(0, 0, edge, b.getHeight()),
          new RectF(x - size / 2, y - size / 2, x + size / 2, y + size / 2),
          p);
    } else {
      p.setAlpha(255);
      int color = enabled ? BLUE : EDGE;
      if (id.equals("FIGHT")) {
        p.setColor(RED);
        Path slash = new Path();
        slash.moveTo(x - size * .42f, y + size * .3f);
        slash.lineTo(x + size * .25f, y - size * .42f);
        slash.lineTo(x + size * .05f, y + size * .03f);
        slash.lineTo(x + size * .42f, y - size * .2f);
        slash.lineTo(x - size * .12f, y + size * .43f);
        slash.close(); c.drawPath(slash, p);
      } else if (id.equals("RUN")) {
        p.setColor(BLUE); Path arrow = new Path();
        arrow.moveTo(x - size * .4f, y - size * .13f);
        arrow.lineTo(x + size * .1f, y - size * .13f);
        arrow.lineTo(x + size * .1f, y - size * .38f);
        arrow.lineTo(x + size * .43f, y);
        arrow.lineTo(x + size * .1f, y + size * .38f);
        arrow.lineTo(x + size * .1f, y + size * .13f);
        arrow.lineTo(x - size * .4f, y + size * .13f);
        arrow.close(); c.drawPath(arrow, p);
      } else if (id.equals("POKEMON")) ball(c, x, y, size * .4f);
      else if (id.equals("BAG")) {
        rect(
            c,
            new RectF(x - size * .3f, y - size * .22f, x + size * .3f, y + size * .4f),
            0xffbb8b55,
            3);
        rect(
            c,
            new RectF(x - size * .19f, y - size * .4f, x + size * .19f, y - size * .1f),
            color,
            2);
        rect(
            c,
            new RectF(x - size * .11f, y - size * .3f, x + size * .11f, y - size * .16f),
            0xffeef2f7,
            1);
        rect(c,new RectF(x-size*.3f,y-size*.22f,x+size*.3f,y+size*.02f),0xffd2a16b,3);
        rect(c,new RectF(x-size*.18f,y+size*.12f,x+size*.18f,y+size*.32f),0xff9b6e40,2);
        rect(c,new RectF(x-size*.035f,y-size*.13f,x+size*.035f,y+size*.07f),0xffffe0a9,1);
      } else if (id.equals("POKEDEX")) {
        rect(c, new RectF(x - size * .3f, y - size * .4f, x + size * .3f, y + size * .4f), RED, 3);
        rect(
            c,
            new RectF(x - size * .18f, y - size * .2f, x + size * .18f, y + size * .13f),
            0xffc9e0f1,
            1);
        rect(c,new RectF(x-size*.18f,y+size*.22f,x+size*.04f,y+size*.26f),0xffa3354a,1);
        p.setColor(0xfff6fcff);c.drawCircle(x-size*.13f,y-size*.30f,size*.055f,p);
        p.setColor(0xff52bdde);c.drawCircle(x-size*.13f,y-size*.30f,size*.032f,p);
      } else if (id.equals("SAVE")) {
        rect(
            c,
            new RectF(x - size * .34f, y - size * .38f, x + size * .34f, y + size * .38f),
            color,
            2);
        rect(
            c,
            new RectF(x - size * .2f, y - size * .35f, x + size * .2f, y - size * .06f),
            Color.WHITE,
            0);
        rect(
            c,
            new RectF(x - size * .22f, y + size * .08f, x + size * .22f, y + size * .34f),
            0xffbfd1e6,
            0);
      } else if (id.equals("PLAYER")) {
        rect(
            c,
            new RectF(x - size * .43f, y - size * .3f, x + size * .43f, y + size * .3f),
            color,
            3);
        p.setColor(Color.WHITE);
        c.drawCircle(x - size * .2f, y - size * .03f, size * .13f, p);
        for (int i = 0; i < 3; i++)
          rect(
              c,
              new RectF(x, y - size * .15f + i * 5, x + size * .32f, y - size * .1f + i * 5),
              Color.WHITE,
              0);
      } else if (id.equals("POKENAV")) {
        rect(
            c, new RectF(x - size * .3f, y - size * .4f, x + size * .3f, y + size * .4f), color, 4);
        rect(
            c,
            new RectF(x - size * .2f, y - size * .26f, x + size * .2f, y + size * .12f),
            0xffc7dfb9,
            1);
      } else if (id.equals("OPTIONS")) {
        for (int i = 0; i < 3; i++) {
          rect(
              c,
              new RectF(
                  x - size * .35f,
                  y - size * .25f + i * size * .24f,
                  x + size * .35f,
                  y - size * .19f + i * size * .24f),
              color,
              0);
          rect(
              c,
              new RectF(
                  x + (i % 2 == 0 ? -size * .2f : size * .1f),
                  y - size * .3f + i * size * .24f,
                  x + (i % 2 == 0 ? -size * .04f : size * .26f),
                  y - size * .14f + i * size * .24f),
              RED,
              1);
        }
      } else
        for (int i = 0; i < 4; i++)
          rect(
              c,
              new RectF(
                  x - size * .3f + i % 2 * size * .36f,
                  y - size * .3f + i / 2 * size * .36f,
                  x - size * .05f + i % 2 * size * .36f,
                  y - size * .05f + i / 2 * size * .36f),
              color,
              2);
    }
    p.setAlpha(255);
  }

  @Override
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    hits.clear();
    c.drawColor(0xffd8e8f1);
    scale = Math.max(.01f, Math.min(getWidth() / 360f, getHeight() / 240f));
    c.save();
    c.scale(scale, scale);
    float w = getWidth() / scale, h = getHeight() / scale;
    gradient(c,new RectF(0,0,w,h),backdrop,0);
    p.setColor(0x14658fab);p.setStrokeWidth(.5f);
    for(float x=-h;x<w;x+=22)c.drawLine(x,0,x+h,h,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setColor(0x1a699db6);
    c.drawCircle(w-50,h*.60f,72,p);c.drawCircle(w-50,h*.60f,51,p);p.setStyle(Paint.Style.FILL);
    rect(c,new RectF(6,7,w-6,h-4),0x1855738b,12);
    rect(c,new RectF(6,6,w-6,h-6),0xbfeef5fa,11);
    gradient(c,new RectF(6,6,w-6,35),header,10);
    rect(c,new RectF(6,25,w-6,35),0xff21435f,0);
    ball(c,24,21,9);
    text(c,edition,40,26,17,0xfff4fbff,false);
    rect(c,new RectF(w-77,12,w-12,30),0xff31617c,8);
    text(
        c,
        naming()
            ? "KEYBOARD"
            : state.mode.equals("settings") ? "OPTIONS" : state.mode.equals("party") ? "PARTY" : state.mode.equals("bag") ? "BAG" : state.mode.equals("moves") ? "MOVES" : state.mode.startsWith("battle") ? "BATTLE" : state.mode.equals("targets") ? "TARGET" : "TOUCH",
        w - 42,
        24,
        11,
        0xffb8f2f6,
        true);
    rect(c, new RectF(15, 35, w - 15, 36), 0xffbbcbdc, 0);
    if (naming()) keyboard(c, w, h);
    else if (state.mode.equals("party")) party(c, w, h);
    else if (state.mode.equals("bag")) bag(c, w, h);
    else if (state.mode.equals("choices") || state.mode.equals("prompt")) choices(c, w, h);
    else if (state.mode.equals("settings")) settings(c, w, h);
    else if (state.mode.equals("battle") || state.mode.equals("moves") || state.mode.equals("targets") || state.mode.equals("battle_wait")) battle(c, w, h);
    else if (state.mode.equals("field") || state.mode.equals("menu")) home(c, w, h);
    else {
      ball(c, w / 2, h * .32f, 19);
      text(c, "YOUR ADVENTURE", w / 2, h * .48f, 17, BLUE, true);
      String[] lines = diagnostic.split("\n");
      for (int i = 0; i < Math.min(3, lines.length); i++)
        text(c, lines[i].length() > 54 ? lines[i].substring(0, 53) + "…" : lines[i], w / 2, h * .48f + 18 + i * 14, 10, INK, true);
      button(c, new RectF(20, h - 62, w - 20, h - 30), "CONTINUE", "input", "confirm", true, -1);
    }
    rect(c, new RectF(15, h - 25, w - 15, h - 24), 0xffbbcbdc, 0);
    button(c, new RectF(16, h - 23, 105, h - 5), "SPEED " + (speedPercent == 150 ? "1.5" : "" + speedPercent / 100) + "x", "runtime-speed", "", speedAvailable, -1);
    button(c, new RectF(w - 105, h - 23, w - 16, h - 5), fitMode == 0 ? "FIT SCREEN" : "STRETCH", "runtime-fit", "", true, -1);
    if (naming()) button(c, new RectF(110,h-23,w-110,h-5),keyboardController ? "PAD: TOUCH" : "PAD: TOP","keyboard-pad","",true,-1);
    else text(c, loading ? "GAME LOADING" : busy ? "CONFIRMING" : "TOUCH MENU", w / 2, h - 11, 9, 0xff5d728a, true);
    motion(c);
    c.restore();
  }

  private void home(Canvas c, float w, float h) {
    boolean menu = state.mode.equals("menu");
    ArrayList<String[]> items = new ArrayList<>();
    int selected = menu ? state.number(0, -1) : -1;
    if (menu) {
      for (int i = 1; i < state.fields.length; i++) {
        String[] a = state.fields[i].split("\\|", 2);
        items.add(new String[] {a[0], a.length > 1 ? a[1] : a[0], "" + (i - 1), "1"});
      }
    } else {
      String[][] slots = {
        {"POKEMON", "Pokémon"},
        {"BAG", "Bag"},
        {"POKEDEX", "Pokédex"},
        {"PLAYER", "Trainer"},
        {"SAVE", "Save"},
        {"OPTIONS", "Options"},
        {"POKENAV", "Pokégear"},
        {"MENU", "More"}
      };
      for (String[] slot : slots) {
        String title = slot[1];
        boolean enabled = false;
        for (String field : state.fields) {
          String[] a = field.split("\\|", 2);
          if (a[0].equals(slot[0])) {
            title = a.length > 1 ? a[1] : title;
            enabled = true;
          }
        }
        items.add(new String[] {slot[0], title, slot[0], enabled ? "1" : "0"});
      }
    }
    int start = Math.min(page * 9, Math.max(0, (items.size() - 1) / 9 * 9)),
        count = Math.min(9, items.size() - start),
        cols = h > w * .9f ? 2 : 3,
        rows = (count + cols - 1) / cols;
    float bottom = menu ? h - 59 : h - 32,
        cw = (w - 34) / cols,
        ch = (bottom - 43) / Math.max(1, rows);
    for (int i = 0; i < count; i++) {
      String[] item = items.get(start + i);
      RectF r =
          new RectF(
              17 + i % cols * cw,
              43 + i / cols * ch,
              13 + (i % cols + 1) * cw,
              39 + (i / cols + 1) * ch);
      boolean enabled = item[3].equals("1");
      int n = hits.size();
      hits.add(new Hit(r, menu ? "choose" : "open", item[2], enabled && !busy));
      frame(c, r, active(n, selected - start), enabled);
      float size = Math.min(31, r.height() * .47f);
      icon(c, item[0], r.centerX(), r.top + 8 + size / 2, size, enabled);
      String label = item[1].length() > 17 ? item[1].substring(0, 16) + "…" : item[1];
      text(
          c,
          label,
          r.centerX(),
          r.bottom - 9,
          Math.min(14, (r.width() - 10) / Math.max(1, label.length()) * 1.65f),
          enabled ? INK : 0xff687b8f,
          true);
    }
    if (menu) {
      if (items.size() > 9) {
        button(c, new RectF(17, h - 54, 84, h - 29), "PREV", "localpage", "previous", page > 0, -1);
        button(c, new RectF(90, h - 54, w - 90, h - 29), "BACK", "back", "", !busy, -1);
        button(
            c,
            new RectF(w - 84, h - 54, w - 17, h - 29),
            "NEXT",
            "localpage",
            "next",
            start + 9 < items.size(),
            -1);
      } else button(c, new RectF(17, h - 54, w - 17, h - 29), "BACK", "back", "", !busy, -1);
    }
  }

  private void keyboard(Canvas c, float w, float h) {
    if (state.fields.length < 4) return;
    String value = state.fields[1], allowed = state.fields.length > 4 ? state.fields[4] : "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 !?.";
    int len = value.codePointCount(0, value.length()), max = state.number(3, 12), min = state.number(2, 0);
    String help = state.fields[0];
    text(c, help.length() > 48 ? help.substring(0, 47) + "…" : help, w / 2, 48, 11, INK, true);
    rect(c, new RectF(18, 54, w - 18, 89), 0xffbac7d2, 2);
    rect(c, new RectF(19, 55, w - 19, 88), Color.WHITE, 1);
    text(c, value.isEmpty() ? "Enter a name" : value, 26, 76, 18, value.isEmpty() ? EDGE : INK, false);
    text(c, len + "/" + max, w - 41, 79, 10, BLUE, true);
    float tabW = (w - 36) / 5;
    String[] tabs = {"ABC", "abc", "123", "?!", "+"};
    for (int i = 0; i < tabs.length; i++)
      button(c, new RectF(18 + i * tabW, 95, 15 + (i + 1) * tabW, 115), tabs[i], "keytab", "" + i, true, keyboardTab);
    String[] rows;
    if (keyboardTab < 2) {
      rows = new String[] {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};
      if (keyboardTab == 1) for (int i = 0; i < rows.length; i++) rows[i] = rows[i].toLowerCase(Locale.ROOT);
    } else if (keyboardTab == 2) rows = new String[] {"1234567890", "+-=/()[]", ".,:;!?"};
    else if (keyboardTab == 3) rows = new String[] {".,!?'\":;()", "@#&$%+-/", "★☆♪♥♂♀"};
    else {
      String standard = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789.,!?'\":;()@#&$%+-/=[] ★☆♪♥♂♀";
      StringBuilder extra = new StringBuilder();
      allowed.codePoints().distinct().filter(cp -> standard.indexOf(cp) < 0 && !Character.isISOControl(cp)).forEach(cp -> extra.appendCodePoint(cp));
      int[] chars = extra.toString().codePoints().toArray();
      int pages = Math.max(1, (chars.length + 29) / 30);
      extraPage %= pages;
      rows = new String[] {"", "", ""};
      for (int i = extraPage * 30; i < Math.min(chars.length, extraPage * 30 + 30); i++) rows[(i % 30) / 10] += new String(Character.toChars(chars[i]));
    }
    float kh = (h - 163) / 3, kw = (w - 110) / 10;
    for (int row = 0; row < 3; row++) {
      int[] chars = rows[row].codePoints().toArray();
      float left = 18 + (10 - chars.length) * kw / 2;
      for (int col = 0; col < chars.length; col++) {
        String ch = new String(Character.toChars(chars[col]));
        button(c, new RectF(left + col * kw, 121 + row * kh, left + (col + 1) * kw - 2, 119 + (row + 1) * kh), ch, "char", ch, allowed.contains(ch) && len < max, -1);
      }
    }
    button(c, new RectF(w - 82, 121, w - 18, 120 + kh * 1.5f), "DELETE", "delete", "", len > 0, -1);
    button(c, new RectF(w - 82, 123 + kh * 1.5f, w - 18, h - 43), "OK", "done", "", len >= min, -1);
    button(c, new RectF(18, h - 40, 82, h - 29), "CANCEL", "cancel", "", min == 0, -1);
    button(c, new RectF(88, h - 40, w - 89, h - 29), "SPACE", "char", " ", allowed.contains(" ") && len < max, -1);
    button(c, new RectF(w - 82, h - 40, w - 18, h - 29), keyboardTab == 4 ? "NEXT" : "SHIFT", keyboardTab == 4 ? "extra" : "keytab", keyboardTab == 0 ? "1" : "0", true, -1);
  }

  private void battle(Canvas c, float w, float h) {
    if (state.mode.equals("battle_wait")) {
      text(c, "BATTLE IN PROGRESS", w / 2, 55, 16, BLUE, true);
      text(c, "Follow the action on the top screen", w / 2, 74, 11, INK, true);
      String[] commands = {"Fight", "Bag", "Pokémon", "Run"};
      float cw = (w - 38) / 2, ch = (h - 127) / 2;
      for (int i = 0; i < 4; i++) button(c, new RectF(19 + i % 2 * cw, 86 + i / 2 * ch, 15 + (i % 2 + 1) * cw, 82 + (i / 2 + 1) * ch), commands[i], "choose", "" + i, false, -1);
    } else if (state.mode.equals("battle") && state.fields.length >= 4) {
      String prompt = state.fields[1].replace('\n', ' ');
      text(c, prompt.length() > 44 ? prompt.substring(0, 43) + "…" : prompt, w / 2, 53, 14, INK, true);
      int total = Math.min(8, state.fields.length - 3);
      boolean regular = total == 4 && state.number(2, 0) <= 2;
      float end = state.number(2, 0) == 1 ? h - 60 : h - 34;
      for (int i = 0; i < total; i++) {
        RectF r;
        int rows = (total + 1) / 2;
        float cw = (w - 38) / 2, ch = (end - 64) / rows;
        // Match the game's physical command grid: Fight/Bag above Pokémon/Run.
        r = new RectF(19 + i % 2 * cw, 64 + i / 2 * ch, 15 + (i % 2 + 1) * cw, 60 + (i / 2 + 1) * ch);
        int n = hits.size();
        hits.add(new Hit(r, "choose", "" + i, !busy));
        boolean chosen=active(n,state.number(0,-1));
        frame(c,r,chosen,true);
        int accent=new int[]{RED,0xffbd903e,0xff319878,BLUE}[i%4];
        gradient(c,new RectF(r.left+6,r.top+4,r.right-6,r.bottom-7),commandTints[i%4],6);
        c.save();c.clipRect(r.left+6,r.top+4,r.right-6,r.bottom-7);
        float ring=Math.min(r.width(),r.height())*.45f;
        p.setColor((accent&0x00ffffff)|0x18000000);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);
        c.drawCircle(r.right-8,r.top+8,ring,p);c.drawCircle(r.right-8,r.top+8,ring*.7f,p);
        p.setStyle(Paint.Style.FILL);c.restore();
        float size=Math.min(regular?54:32,r.height()*.48f);
        String id = !regular ? "MENU" : i == 0 ? "FIGHT" : i == 1 ? "BAG" : i == 2 ? "POKEMON" : "RUN";
        icon(c, id, r.centerX(), r.centerY() - 10, size, true);
        String label = state.fields[i + 3];
        text(c, label, r.centerX(), r.bottom - 12, Math.min(18, (r.width() - 12) / Math.max(1, label.length()) * 1.65f), INK, true);
        rect(c, new RectF(r.left + 8, r.bottom - 6, r.right - 8, r.bottom - 4), accent, 0);
      }
      if (state.number(2, 0) == 1) button(c, new RectF(19, h - 52, w - 19, h - 30), "BACK", "back", "", !busy, -1);
    } else if (state.mode.equals("moves") && state.fields.length >= 4) {
      text(c, state.fields[1] + " · SELECT A MOVE", w / 2, 53, 13, INK, true);
      float cw = (w - 38) / 2, ch = (h - 124) / 2;
      for (int i = 0; i < 4; i++) {
        String[] move = i + 4 < state.fields.length ? state.fields[i + 4].split("\t", -1) : new String[0];
        if (move.length < 5) continue;
        RectF r = new RectF(19 + i % 2 * cw, 65 + i / 2 * ch, 15 + (i % 2 + 1) * cw, 61 + (i / 2 + 1) * ch);
        int n = hits.size();
        boolean usable = move[4].equals("1");
        hits.add(new Hit(r, "choose", "" + i, usable && !busy));
        // Missing move slots must not shift the game's selected move index.
        boolean selected = pressed >= 0 || hover >= 0 ? active(n, -1) : state.number(0, -1) == i;
        frame(c, r, selected, usable);
        text(c, move[0].length() > 20 ? move[0].substring(0, 19) + "…" : move[0], r.centerX(), r.top + 21, 14, usable ? INK : EDGE, true);
        int type=typeColor(move[1]);
        rect(c,new RectF(r.left+9,r.bottom-24,r.left+Math.min(69,r.width()*.43f),r.bottom-8),usable?type:EDGE,7);
        text(c,move[1],r.left+Math.min(39,r.width()*.24f),r.bottom-13,8,Color.WHITE,true);
        String pp="PP "+move[2]+"/"+move[3];
        text(c,pp,r.right-11-pp.length()*5,r.bottom-13,10,usable?BLUE:EDGE,false);
      }
      float bw = (w - 38) / 3;
      button(c, new RectF(19, h - 54, 15 + bw, h - 30), "BACK", "back", "", !busy, -1);
      button(c, new RectF(19 + bw, h - 54, 15 + 2 * bw, h - 30), state.number(2, 0) == 2 ? "MEGA ON" : "MEGA", "mega", "", !busy && state.number(2, 0) > 0, -1);
      button(c, new RectF(19 + 2 * bw, h - 54, w - 19, h - 30), "SHIFT", "shift", "", !busy && state.number(3, 0) == 1, -1);
    } else if (state.mode.equals("targets") && state.fields.length >= 2) {
      text(c, state.number(1, 0) == 0 ? "CHOOSE A TARGET" : "CONFIRM TARGETS", w / 2, 54, 14, INK, true);
      float rh = Math.min(38, (h - 119) / Math.max(1, state.fields.length - 2));
      for (int i = 2; i < state.fields.length; i++) {
        String[] a = state.fields[i].split("\t", 2);
        if (a.length < 2) continue;
        boolean allowed = state.number(1, 0) == 0 || parse(a[0], -2) == state.number(0, -1);
        button(c, new RectF(23, 66 + (i - 2) * rh, w - 23, 63 + (i - 1) * rh), a[1], "choose", a[0], allowed && !busy, parse(a[0], -2) == state.number(0, -1) ? hits.size() : -1);
      }
      button(c, new RectF(23, h - 54, w - 23, h - 30), "BACK", "back", "", !busy, -1);
    }
  }

  private void party(Canvas c, float w, float h) {
    for (int i = 1; i < state.fields.length && i <= 6; i++) {
      String[] a = state.fields[i].split("\t", -1);
      if (a.length < 8) continue;
      int slot = i - 1;
      float cw = (w - 36) / 2, ch = (h - 98) / 3;
      RectF r =
          new RectF(
              18 + slot % 2 * cw,
              43 + slot / 2 * ch,
              14 + (slot % 2 + 1) * cw,
              39 + (slot / 2 + 1) * ch);
      int n = hits.size();
      hits.add(new Hit(r, "choose", "" + slot, !busy));
      frame(c, r, active(n, state.number(0, -1)), true);
      boolean compact = r.height() < 64;
      icon(c, a[7].isEmpty() ? "POKEMON" : a[7], r.left + 21, r.centerY(), 30, true);
      text(
          c,
          a[0].length() > 14 ? a[0].substring(0, 13) + "…" : a[0],
          r.left + 41,
          r.top + (compact ? 13 : 16),
          compact ? 11 : 12,
          INK,
          false);
      if (a[6].equals("1")) {
        text(c, "EGG", r.left + 42, r.bottom - 12, 12, BLUE, false);
        continue;
      }
      text(
          c,
          "Lv " + a[1],
          compact ? r.left + 42 : r.right - 28,
          r.top + (compact ? 24 : 28),
          compact ? 9 : 10,
          BLUE,
          !compact);
      int hp = parse(a[2], 0), max = Math.max(1, parse(a[3], 1));
      float fraction = Math.max(0, Math.min(1, hp / (float) max));
      float hpTop = r.bottom - (compact ? 14 : 20), hpHeight = compact ? 4 : 6;
      float hpRight = r.right - (compact ? 47 : 8);
      rect(c, new RectF(r.left + 42, hpTop, hpRight, hpTop + hpHeight), 0xff6b7b8d, 2);
      rect(
          c,
          new RectF(
              r.left + 43,
              hpTop + 1,
              r.left + 43 + (hpRight - r.left - 44) * fraction,
              hpTop + hpHeight - 1),
          fraction > .5 ? 0xff58b981 : fraction > .2 ? 0xffdfb34f : RED,
          1);
      text(
          c,
          hp + "/" + max,
          compact ? r.right - 26 : r.left + 43,
          compact ? hpTop + 4 : r.bottom - 4,
          compact ? 7 : 9,
          INK,
          compact);
      if (!a[4].equals("NONE"))
        text(
            c,
            compact ? a[4].substring(0, Math.min(3, a[4].length())) : a[4],
            compact ? r.right - 14 : r.left + 42,
            r.top + (compact ? 24 : 29),
            9,
            RED,
            compact);
      if (!a[5].isEmpty()) text(c, "◆", r.right - 11, r.top + 13, 10, BLUE, true);
    }
    button(c, new RectF(18, h - 54, w - 18, h - 30), "BACK", "back", "", !busy, -1);
  }

  private void bag(Canvas c, float w, float h) {
    if (state.fields.length < 6) return;
    button(c, new RectF(18, 42, 60, 66), "<", "pocket", "left", !busy, -1);
    text(c, state.fields[1], w / 2, 59, 15, BLUE, true);
    button(c, new RectF(w - 60, 42, w - 18, 66), ">", "pocket", "right", !busy, -1);
    int offset = state.number(5, 0);
    float rh = (h - 131) / 6;
    for (int i = 6; i < state.fields.length; i++) {
      String[] a = state.fields[i].split("\t", -1);
      if (a.length < 2) continue;
      RectF r = new RectF(18, 74 + (i - 6) * rh, w - 18, 71 + (i - 5) * rh);
      int n = hits.size();
      hits.add(new Hit(r, "choose", "" + (offset + i - 6), !busy));
      frame(c, r, active(n, state.number(0, -1) - offset + 2), true);
      if (a.length > 2) icon(c, a[2], r.left + 17, r.centerY(), Math.min(23, rh - 5), true);
      text(
          c,
          a[0].length() > 30 ? a[0].substring(0, 29) + "…" : a[0],
          r.left + 34,
          r.centerY() + 4,
          12,
          INK,
          false);
      text(c, "×" + a[1], r.right - 25, r.centerY() + 4, 12, BLUE, true);
    }
    if (state.fields.length == 6) text(c, "THIS POCKET IS EMPTY", w / 2, h / 2, 14, EDGE, true);
    float bw = (w - 36) / 3;
    button(c, new RectF(18, h - 54, 15 + bw, h - 30), "PREV", "page", "previous", !busy, -1);
    button(c, new RectF(18 + bw, h - 54, 15 + 2 * bw, h - 30), "BACK", "back", "", !busy, -1);
    button(c, new RectF(18 + 2 * bw, h - 54, w - 18, h - 30), "NEXT", "page", "next", !busy, -1);
  }

  private void choices(Canvas c, float w, float h) {
    int fields = state.mode.equals("prompt") ? 3 : 2;
    if (state.fields.length < fields) return;
    boolean cancel = fields == 2 || state.fields[2].equals("1");
    String help = state.fields[1];
    text(c, help.length() > 44 ? help.substring(0, 43) + "…" : help, w / 2, 52, 12, BLUE, true);
    int total = state.fields.length - fields,
        start = Math.min(page * 6, Math.max(0, (total - 1) / 6 * 6)),
        count = Math.min(6, total - start);
    float rh = Math.min(32, (h - 119) / Math.max(1, count));
    for (int i = 0; i < count; i++)
      button(
          c,
          new RectF(23, 63 + i * rh, w - 23, 60 + (i + 1) * rh),
          state.fields[fields + start + i],
          "choose",
          "" + (start + i),
          !busy,
          state.number(0, -1) - start);
    if (total > 6) {
      button(c, new RectF(23, h - 54, 85, h - 30), "PREV", "localpage", "previous", page > 0, -1);
      button(c, new RectF(91, h - 54, w - 91, h - 30), "BACK", "back", "", cancel && !busy, -1);
      button(
          c,
          new RectF(w - 85, h - 54, w - 23, h - 30),
          "NEXT",
          "localpage",
          "next",
          start + 6 < total,
          -1);
    } else button(c, new RectF(23, h - 54, w - 23, h - 30), "BACK", "back", "", cancel && !busy, -1);
  }

  private void settings(Canvas c, float w, float h) {
    if (state.fields.length < 5) return;
    text(c, state.fields[1], w / 2, 51, 14, BLUE, true);
    int rows = Math.min(4, state.fields.length - 5);
    float rh = Math.min(31, (h - 132) / Math.max(1, rows));
    for (int i = 0; i < rows; i++) {
      String[] a = state.fields[i + 5].split("\t", -1);
      if (a.length < 6) continue;
      int index = parse(a[0], -1), hit = hits.size();
      boolean value = a[3].equals("value"), enabled = !a[3].equals("locked");
      RectF r = new RectF(20, 60 + i * rh, w - (value ? 82 : 20), 57 + (i + 1) * rh);
      hits.add(new Hit(r, value ? "option-select" : "option-open", a[0], enabled && !busy));
      frame(c, r, active(hit, state.number(0, -1) == index ? hit : -1), enabled);
      text(c, a[1], r.left + 8, r.centerY() + 4, Math.min(12, 195f / Math.max(1, a[1].length())), INK, false);
      if (value) {
        text(c, a[2], r.right - 40, r.centerY() + 4, Math.min(12, 100f / Math.max(1, a[2].length())), BLUE, true);
        optionArrow(c, new RectF(w - 78, r.top, w - 51, r.bottom), "‹", "option-left", a[0], a[4].equals("1"));
        optionArrow(c, new RectF(w - 47, r.top, w - 20, r.bottom), "›", "option-right", a[0], a[5].equals("1"));
      }
    }
    String description = state.fields[4];
    text(c, description.length() > 58 ? description.substring(0, 57) + "…" : description, w / 2, h - 63, 10, INK, true);
    int offset = state.number(3, 0), total = state.number(2, 0);
    optionArrow(c, new RectF(20, h - 54, 86, h - 30), "PREV", "option-page", "previous", offset > 0);
    optionArrow(c, new RectF(92, h - 54, w - 92, h - 30), "BACK", "back", "", true);
    optionArrow(c, new RectF(w - 86, h - 54, w - 20, h - 30), "NEXT", "option-page", "next", offset + 4 < total);
  }

  private void optionArrow(Canvas c, RectF r, String label, String op, String arg, boolean enabled) {
    int i = hits.size();
    hits.add(new Hit(r, op, arg, enabled && !busy));
    frame(c, r, active(i, -1), enabled);
    text(c, label, r.centerX(), r.centerY() + 4, 12, enabled ? BLUE : EDGE, true);
  }

  private int typeColor(String type) {
    switch(type.toUpperCase(Locale.ROOT)) {
      case "FIRE":return 0xffd76d45;case "WATER":return 0xff4b8fc6;
      case "GRASS":return 0xff6b9d54;case "ELECTRIC":return 0xffb99a32;
      case "ICE":return 0xff57a7ae;case "FIGHTING":return 0xffb75a53;
      case "POISON":return 0xff9660a2;case "GROUND":return 0xffaa8d55;
      case "FLYING":return 0xff8b83ba;case "PSYCHIC":return 0xffd06789;
      case "BUG":return 0xff8e9d42;case "ROCK":return 0xff9b8c57;
      case "GHOST":return 0xff776590;case "DRAGON":return 0xff7461bc;
      case "DARK":return 0xff6f655e;case "STEEL":return 0xff7f929f;
      case "FAIRY":return 0xffbb7fa7;default:return 0xff8896a4;
    }
  }

  private int parse(String s, int fallback) {
    try {
      return Integer.parseInt(s);
    } catch (NumberFormatException e) {
      return fallback;
    }
  }

  private int hit(float x, float y) {
    for (int i = 0; i < hits.size(); i++)
      if (hits.get(i).enabled && hits.get(i).r.contains(x / scale, y / scale)) return i;
    return -1;
  }

  private void activate(int i) {
    if (i < 0 || i >= hits.size() || !hits.get(i).enabled) return;
    Hit h = hits.get(i);
    rippleBounds.set(h.r); rippleStart=SystemClock.uptimeMillis();
    if (h.op.equals("keytab")) { keyboardTab = parse(h.arg, 0); extraPage = 0; hover = pressed = -1; hits.clear(); }
    else if (h.op.equals("keyboard-pad")) keyboardController = !keyboardController;
    else if (h.op.equals("extra")) { extraPage++; hover = pressed = -1; hits.clear(); }
    else if (h.op.equals("case")) upper = !upper;
    else if (h.op.equals("symbols")) symbols = !symbols;
    else if (h.op.equals("localpage")) {
      page = Math.max(0, page + (h.arg.equals("next") ? 1 : -1));
      hover = pressed = -1;
      hits.clear();
    } else if (listener != null) listener.command(h.op, h.arg);
    invalidate();
  }

  @Override
  public boolean performClick() {
    super.performClick();
    return true;
  }

  @Override
  public boolean onTouchEvent(MotionEvent e) {
    switch (e.getActionMasked()) {
      case MotionEvent.ACTION_DOWN:
        pointer = e.getPointerId(0);
        pressed = hit(e.getX(), e.getY());
        hover = -1;
        invalidate();
        return true;
      case MotionEvent.ACTION_MOVE:
        if (pressed >= 0
            && (pressed >= hits.size()
                || !hits.get(pressed).r.contains(e.getX() / scale, e.getY() / scale))) {
          pressed = -1;
          invalidate();
        }
        return true;
      case MotionEvent.ACTION_UP:
        int index = pressed;
        boolean same = pointer == e.getPointerId(0) && index == hit(e.getX(), e.getY());
        pointer = -1;
        pressed = -1;
        if (same) {
          performClick();
          activate(index);
        }
        invalidate();
        return true;
      case MotionEvent.ACTION_CANCEL:
        pointer = pressed = -1;
        invalidate();
        return true;
      default:
        return true;
    }
  }

  @Override
  public boolean onHoverEvent(MotionEvent e) {
    hover = e.getActionMasked() == MotionEvent.ACTION_HOVER_EXIT ? -1 : hit(e.getX(), e.getY());
    invalidate();
    return true;
  }

  public boolean controller(int key, int repeat) {
    if (!naming() || !keyboardController) return false;
    if (key >= KeyEvent.KEYCODE_DPAD_UP && key <= KeyEvent.KEYCODE_DPAD_RIGHT) {
      if (!hits.isEmpty()) {
        int from = Math.min(keyFocus, hits.size() - 1), best = from;
        float score = Float.MAX_VALUE;
        RectF r = hits.get(from).r;
        for (int i = 0; i < hits.size(); i++) {
          Hit h = hits.get(i);
          if (!h.enabled) continue;
          float dx = h.r.centerX() - r.centerX(), dy = h.r.centerY() - r.centerY();
          boolean hor = key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT;
          float major = hor ? dx : dy, minor = hor ? dy : dx;
          if ((key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_UP)
              ? major >= -1
              : major <= 1) continue;
          float value = Math.abs(major) + 2.5f * Math.abs(minor);
          if (value < score) {
            score = value;
            best = i;
          }
        }
        keyFocus = best;
      }
    } else if (key == KeyEvent.KEYCODE_BUTTON_A
        || key == KeyEvent.KEYCODE_C
        || key == KeyEvent.KEYCODE_ENTER) {
      if (repeat == 0) activate(keyFocus);
    } else if (key == KeyEvent.KEYCODE_BUTTON_B
        || key == KeyEvent.KEYCODE_DEL
        || key == KeyEvent.KEYCODE_X) {
      if (repeat == 0 && listener != null) listener.command("delete", "");
    } else if (key == KeyEvent.KEYCODE_BUTTON_START) {
      if (repeat == 0 && listener != null) listener.command("done", "");
    } else if (key == KeyEvent.KEYCODE_BUTTON_L1 || key == KeyEvent.KEYCODE_BUTTON_R1) {
      if (repeat == 0) keyboardTab = keyboardTab == 0 ? 1 : 0;
    } else return false;
    invalidate();
    return true;
  }
}

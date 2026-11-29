package org.libsdl.app;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import java.util.*;

/**
 * Original DS-style artwork, kept alive across selection updates. No game state is invented here.
 */
public final class DsMenuView extends View {
  public interface Listener {
    void command(String op, String value);

    Bitmap icon(String id);
  }

  private static final int INK = 0xff2a3d52, BLUE = 0xff245c9f, RED = 0xffd34e5b, EDGE = 0xff899bac;
  private final Paint p = new Paint();
  private final ArrayList<Hit> hits = new ArrayList<>();
  private final Typeface font;
  private Listener listener;
  private DsMenuState state = DsMenuState.idle();
  private float scale = 1;
  private int pressed = -1, hover = -1, pointer = -1, keyFocus, page;
  private boolean upper = true, symbols, busy;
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

  public void busy(boolean value) {
    busy = value;
    invalidate();
  }

  public void update(DsMenuState next) {
    if (!state.context.equals(next.context) || !state.mode.equals(next.mode)) {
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
    }
    state = next;
    setContentDescription("PokéFusionDS " + state.mode + " menu");
    invalidate();
  }

  private void rect(Canvas c, RectF r, int color, float radius) {
    p.setStyle(Paint.Style.FILL);
    p.setColor(color);
    p.setAntiAlias(false);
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

  private void frame(Canvas c, RectF r, boolean active, boolean enabled) {
    rect(c, new RectF(r.left, r.top + 2, r.right, r.bottom + 2), 0xffa3aebc, 6);
    rect(c, r, active ? BLUE : EDGE, 6);
    rect(
        c,
        new RectF(r.left + 1, r.top + 1, r.right - 1, r.bottom - 1),
        enabled ? (active ? 0xffe0efff : 0xfffafcfe) : 0xffdce3ea,
        5);
    rect(c, new RectF(r.left + 5, r.top + 2, r.right - 5, r.top + 3), Color.WHITE, 0);
    rect(c, new RectF(r.left + 5, r.bottom - 4, r.right - 5, r.bottom - 2), 0xffd1dce7, 0);
    if (active) {
      rect(c, new RectF(r.left + 2, r.top + 6, r.left + 5, r.bottom - 6), RED, 0);
      rect(c, new RectF(r.right - 5, r.top + 6, r.right - 2, r.bottom - 6), RED, 0);
    }
  }

  private boolean active(int index, int actual) {
    return index == (pressed >= 0 ? pressed : hover >= 0 ? hover : naming() ? keyFocus : actual);
  }

  private void button(
      Canvas c, RectF r, String label, String op, String arg, boolean enabled, int actual) {
    int i = hits.size();
    hits.add(new Hit(r, op, arg, enabled));
    frame(c, r, active(i, actual), enabled);
    float size = Math.min(14, (r.width() - 10) / Math.max(1, label.length()) * 1.65f);
    text(c, label, r.centerX(), r.centerY() + size * .33f, size, enabled ? INK : 0xff67788b, true);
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
      if (id.equals("POKEMON")) ball(c, x, y, size * .4f);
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
      } else if (id.equals("POKEDEX")) {
        rect(c, new RectF(x - size * .3f, y - size * .4f, x + size * .3f, y + size * .4f), RED, 3);
        rect(
            c,
            new RectF(x - size * .18f, y - size * .2f, x + size * .18f, y + size * .13f),
            0xffc9e0f1,
            1);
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
    c.drawColor(0xffd6e0eb);
    scale = Math.max(.01f, Math.min(getWidth() / 360f, getHeight() / 240f));
    c.save();
    c.scale(scale, scale);
    float w = getWidth() / scale, h = getHeight() / scale;
    for (int y = 0; y < h; y += 8) rect(c, new RectF(0, y, w, y + 1), 0xffcbd5e1, 0);
    rect(c, new RectF(6, 6, w - 6, h - 6), EDGE, 8);
    rect(c, new RectF(7, 7, w - 7, h - 7), 0xffedf2f8, 7);
    ball(c, 24, 21, 9);
    text(c, edition, 40, 26, 17, BLUE, false);
    text(
        c,
        naming()
            ? "KEYBOARD"
            : state.mode.equals("party") ? "PARTY" : state.mode.equals("bag") ? "BAG" : "TOUCH",
        w - 42,
        24,
        11,
        BLUE,
        true);
    rect(c, new RectF(15, 35, w - 15, 36), 0xffbbcbdc, 0);
    if (naming()) keyboard(c, w, h);
    else if (state.mode.equals("party")) party(c, w, h);
    else if (state.mode.equals("bag")) bag(c, w, h);
    else if (state.mode.equals("choices")) choices(c, w, h);
    else if (state.mode.equals("field") || state.mode.equals("menu")) home(c, w, h);
    else {
      ball(c, w / 2, h * .38f, 24);
      text(c, "YOUR ADVENTURE AWAITS", w / 2, h * .58f, 17, BLUE, true);
      text(c, "Touch menus follow the game", w / 2, h * .58f + 20, 12, EDGE, true);
      button(c, new RectF(20, h - 62, w / 2 - 4, h - 30), "CONFIRM", "input", "confirm", true, -1);
      button(
          c,
          new RectF(w / 2 + 4, h - 62, w - 20, h - 30),
          "BACK / MENU",
          "input",
          "back",
          true,
          -1);
    }
    rect(c, new RectF(15, h - 24, w - 15, h - 23), 0xffbbcbdc, 0);
    text(
        c,
        busy
            ? "OPENING..."
            : naming() ? "TOUCH A KEY · START TO CONFIRM" : "POKÉMON INFINITE FUSION",
        w / 2,
        h - 12,
        10,
        0xff5d728a,
        true);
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
    String value = state.fields[1];
    int len = value.codePointCount(0, value.length()),
        max = state.number(3, 12),
        min = state.number(2, 0);
    frame(c, new RectF(18, 42, w - 18, 72), false, true);
    text(c, value.isEmpty() ? "..." : value, 26, 63, 19, INK, false);
    text(c, len + "/" + max, w - 42, 61, 12, BLUE, true);
    String[] rows =
        symbols
            ? new String[] {"1234567890", ".,!?'\":;()", "@#&$%+-/"}
            : new String[] {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};
    float kh = (h - 113) / 4;
    for (int row = 0; row < 3; row++) {
      String chars = upper || symbols ? rows[row] : rows[row].toLowerCase(Locale.ROOT);
      float kw = (w - 36) / 10, left = (w - kw * chars.length()) / 2;
      for (int col = 0; col < chars.length(); col++) {
        String ch = chars.substring(col, col + 1);
        boolean allowed = state.fields.length < 5 || state.fields[4].contains(ch);
        button(
            c,
            new RectF(
                left + col * kw, 79 + row * kh, left + (col + 1) * kw - 3, 76 + (row + 1) * kh),
            ch,
            "char",
            ch,
            allowed && len < max,
            -1);
      }
    }
    String[] names = {upper ? "abc" : "ABC", symbols ? "ABC" : "123", "SPACE", "DEL", "OK"},
        ops = {"case", "symbols", "char", "delete", "done"};
    for (int i = 0; i < 5; i++)
      button(
          c,
          new RectF(18 + i * (w - 36) / 5, h - 60, 15 + (i + 1) * (w - 36) / 5, h - 30),
          names[i],
          ops[i],
          i == 2 ? " " : "",
          i != 4 || len >= min,
          -1);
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
    if (state.fields.length < 2) return;
    String help = state.fields[1];
    text(c, help.length() > 44 ? help.substring(0, 43) + "…" : help, w / 2, 52, 12, BLUE, true);
    int total = state.fields.length - 2,
        start = Math.min(page * 6, Math.max(0, (total - 1) / 6 * 6)),
        count = Math.min(6, total - start);
    float rh = Math.min(32, (h - 119) / Math.max(1, count));
    for (int i = 0; i < count; i++)
      button(
          c,
          new RectF(23, 63 + i * rh, w - 23, 60 + (i + 1) * rh),
          state.fields[2 + start + i],
          "choose",
          "" + (start + i),
          !busy,
          state.number(0, -1) - start);
    if (total > 6) {
      button(c, new RectF(23, h - 54, 85, h - 30), "PREV", "localpage", "previous", page > 0, -1);
      button(c, new RectF(91, h - 54, w - 91, h - 30), "BACK", "back", "", !busy, -1);
      button(
          c,
          new RectF(w - 85, h - 54, w - 23, h - 30),
          "NEXT",
          "localpage",
          "next",
          start + 6 < total,
          -1);
    } else button(c, new RectF(23, h - 54, w - 23, h - 30), "BACK", "back", "", !busy, -1);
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
    if (h.op.equals("case")) upper = !upper;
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
    if (!naming()) return false;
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
      if (repeat == 0) upper = !upper;
    } else return false;
    invalidate();
    return true;
  }
}

package org.libsdl.app;

import io.github.afsenovilla.ashdroid.launcher.DisplayPolicy;
import io.github.afsenovilla.ashdroid.launcher.GameScriptHooks;
import java.util.*;

public class DsBridgeTest {
  static int checks;

  static void check(boolean condition, String message) {
    if (!condition) throw new AssertionError(message);
    checks++;
  }

  public static void main(String[] args) throws Exception {
    int[][] screens = {{9, 1080, 1240}, {0, 1920, 1080}};
    check(DisplayPolicy.select(screens, -1, -1, true) == 0, "Automatic game display");
    check(DisplayPolicy.select(screens, -1, 0, false) == 9, "Touch display excludes game");
    check(DisplayPolicy.select(screens, 9, -1, true) == 9, "Manual display respected");
    check(DisplayPolicy.select(screens, 99, -1, true) == 0, "Removed preference falls back");
    check(DisplayPolicy.select(new int[][] {}, -1, -1, true) == -1, "No displays");
    check(
        DisplayPolicy.select(new int[][] {{0, 640, 480}}, -1, 0, false) == -1,
        "Single display has no mirror");
    check(
        DisplayPolicy.select(new int[][] {{5, 640, 480}, {0, 640, 480}}, -1, -1, true) == 0,
        "Ties use primary display");
    String session = "test-session";
    long time = 100000;
    for (String mode : Arrays.asList("idle", "field", "menu", "name", "party", "bag", "choices", "prompt", "settings", "battle", "moves", "targets", "battle_wait"))
      check(
          DsMenuState.parse(
                  new String[] {session, "2", mode, "123-1", "100000", "0"}, session, time)
              != null,
          "Known scene: " + mode);
    check(
        DsMenuState.parse(
                new String[] {session, "2", "menu", "123-1", "100000", "0"}, "wrong", time)
            == null,
        "Wrong session rejected");
    check(
        DsMenuState.parse(new String[] {session, "1", "menu", "123-1", "100000"}, session, time)
            == null,
        "Old protocol rejected");
    check(
        DsMenuState.parse(new String[] {session, "2", "menu", "123-1", "0"}, session, time) == null,
        "Stale frame rejected");
    check(
        DsMenuState.parse(new String[] {session, "2", "menu", "123-1", "110000"}, session, time)
            == null,
        "Future frame rejected");
    check(
        DsMenuState.parse(
                new String[] {session, "2", "menu", "bad-context", "100000"}, session, time)
            == null,
        "Invalid context rejected");
    check(
        DsMenuState.parse(new String[] {session, "2", "execute", "123-1", "100000"}, session, time)
            == null,
        "Unknown mode rejected");
    check(
        DsMenuState.parse(new String[] {session, "2", "menu", "123-1", "NaN"}, session, time)
            == null,
        "Bad timestamp rejected");
    DsMenuState
        a =
            DsMenuState.parse(
                new String[] {session, "2", "menu", "123-1", "100000", "0", "BAG|Bag"},
                session,
                time),
        b =
            DsMenuState.parse(
                new String[] {session, "2", "menu", "123-1", "100600", "0", "BAG|Bag"},
                session,
                time + 600),
        c =
            DsMenuState.parse(
                new String[] {session, "2", "menu", "123-1", "100600", "1", "BAG|Bag"},
                session,
                time + 600);
    check(a.same(b), "Heartbeat does not rebuild view");
    check(!a.same(c), "Selection changes are observed independently of mtime");
    String[] values = {"original"};
    DsMenuState immutable = new DsMenuState("field", "123-2", values);
    values[0] = "changed";
    check(immutable.fields[0].equals("original"), "Snapshot owns its payload");
    String map =
        "class Scene_Map\n  def update\n  end\nend\n";
    check(GameScriptHooks.map(map).contains("PFDScene.field(self)"), "Map hook applied");
    check(GameScriptHooks.map(map.replace("\n", "\r\n")).contains("PFDScene.field(self)"), "CRLF map hook applied");
    boolean failed = false;
    try {
      GameScriptHooks.map(map + map);
    } catch (java.io.IOException expected) {
      failed = true;
    }
    check(failed, "Ambiguous script rejected");
    failed = false;
    try {
      GameScriptHooks.map("changed upstream code");
    } catch (java.io.IOException expected) {
      failed = true;
    }
    check(failed, "Unknown revision rejected");
    System.out.println("DS bridge/display policy: " + checks + " checks passed");
  }
}

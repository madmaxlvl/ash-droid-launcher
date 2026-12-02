package io.github.afsenovilla.ashdroid.launcher;

import android.app.*;
import android.content.*;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.view.Display;
import java.util.*;

/** Shared runtime display policy. No Thor IDs or resolutions are hardcoded. */
public final class DisplayRouter {
  private DisplayRouter() {}

  public static Display[] screens(Context c) {
    ArrayList<Display> result = new ArrayList<>();
    for (Display d : ((DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE)).getDisplays())
      if (d.isValid()
          && d.getState() != Display.STATE_OFF
          && (d.getFlags() & Display.FLAG_PRIVATE) == 0) result.add(d);
    return result.toArray(new Display[0]);
  }

  public static int current(Activity a) {
    return a.getWindowManager().getDefaultDisplay().getDisplayId();
  }

  public static int select(int[][] screens, int preferred, int excluded, boolean largest) {
    return DisplayPolicy.select(screens, preferred, excluded, largest);
  }

  private static int[][] specs(Display[] displays) {
    int[][] result = new int[displays.length][3];
    for (int i = 0; i < displays.length; i++) {
      Display.Mode m = displays[i].getMode();
      result[i] =
          new int[] {displays[i].getDisplayId(), m.getPhysicalWidth(), m.getPhysicalHeight()};
    }
    return result;
  }

  public static int game(Activity a) {
    int id =
        select(
            specs(screens(a)),
            a.getSharedPreferences("pfd-displays", 0).getInt("game", -1),
            -1,
            true);
    return id < 0 ? current(a) : id;
  }

  public static Display controls(Activity a) {
    Display[] all = screens(a);
    int id = select(specs(all), -1, current(a), false);
    for (Display d : all) if (d.getDisplayId() == id) return d;
    return null;
  }

  public static void choose(Context c, int id) {
    c.getSharedPreferences("pfd-displays", 0).edit().putInt("game", id).apply();
  }

  public static String label(Display d) {
    Display.Mode m = d.getMode();
    return "Display "
        + d.getDisplayId()
        + " · "
        + m.getPhysicalWidth()
        + " × "
        + m.getPhysicalHeight();
  }

  public static String summary(Activity a) {
    return screens(a).length < 2
        ? "Single-screen mode"
        : "Game: display " + game(a) + " · Touch menu on the other screen";
  }

  public static void launch(Activity a) { launch(a, null, false); }

  public static void launch(Activity a, String attempt, boolean safe) {
    Intent intent =
        new Intent(a, io.github.afsenovilla.ashdroid.MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra("pfd-attempt", attempt).putExtra("pfd-safe", safe);
    int target = game(a);
    if (Build.VERSION.SDK_INT >= 26)
      try {
        if (Build.VERSION.SDK_INT < 29
            || ((ActivityManager) a.getSystemService(Context.ACTIVITY_SERVICE))
                .isActivityStartAllowedOnDisplay(a, target, intent)) {
          ActivityOptions options = ActivityOptions.makeBasic().setLaunchDisplayId(target);
          a.startActivity(intent, options.toBundle());
          return;
        }
      } catch (RuntimeException e) {
        android.util.Log.w("PokeFusionDS", "Display routing fallback", e);
      }
    a.startActivity(intent);
  }
}

package io.github.afsenovilla.ashdroid.ui;
import android.content.Context;
import io.github.afsenovilla.ashdroid.launcher.GameLibrary;
/** Opt-in informational display, separate for each selected game. */
public final class BattlePrefs {
  private BattlePrefs(){}
  private static String file(Context c){return "pfd-battle-"+GameLibrary.active(c);}
  public static boolean allowed(Context c){return c.getSharedPreferences(file(c),0).getBoolean("opponent_details",false);}
  public static void set(Context c,boolean value){c.getSharedPreferences(file(c),0).edit().putBoolean("opponent_details",value).apply();}
}

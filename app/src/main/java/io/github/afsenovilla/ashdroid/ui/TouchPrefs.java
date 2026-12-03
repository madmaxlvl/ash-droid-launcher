package io.github.afsenovilla.ashdroid.ui;
import android.content.Context;
/** Presentation preferences; never alter game timing or input delivery. */
public final class TouchPrefs {
  private TouchPrefs(){}
  public static boolean get(Context c,String key){return c.getSharedPreferences("pfd-touch-feedback",0).getBoolean(key,false);}
  public static boolean keepAwake(Context c,boolean fallback){return c.getSharedPreferences("pfd-touch-feedback",0).getBoolean("awake",fallback);}
  public static void toggle(Context c,String key){c.getSharedPreferences("pfd-touch-feedback",0).edit().putBoolean(key,!get(c,key)).apply();}
}

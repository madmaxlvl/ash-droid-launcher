package io.github.afsenovilla.ashdroid.ui;

import android.animation.ValueAnimator;
import android.content.Context;

/** Presentation only. Never changes game speed, input timing or game state. */
public final class UiMotion {
    public static final String PREFS = "pfd-presentation", KEY = "motion";
    private static volatile int mode = 2;
    private UiMotion() {}
    public static int read(Context c) { mode = c.getSharedPreferences(PREFS,0).getInt(KEY,2); return mode; }
    public static void set(Context c,int value) { mode=Math.max(0,Math.min(2,value));c.getSharedPreferences(PREFS,0).edit().putInt(KEY,mode).apply(); }
    public static boolean enabled() { return mode>0 && (android.os.Build.VERSION.SDK_INT<26 || ValueAnimator.areAnimatorsEnabled()); }
    public static int interval() { return mode==2?33:80; }
    public static float amount() { return mode==2?1:.3f; }
    public static String label(Context c) { int m=read(c);return m==2?"Dynamic":m==1?"Reduced":"Still"; }
}

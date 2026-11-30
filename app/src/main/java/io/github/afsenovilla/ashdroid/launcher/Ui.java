package io.github.afsenovilla.ashdroid.launcher;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Console-style launcher components with one shared controller/touch focus state. */
final class Ui
{
    static final int BG = 0xffe8f2f8;
    static final int FG = 0xff20354e;
    static final int DIM = 0xff5b7189;
    static final int ACCENT = 0xff177d9b;
    static final int SURFACE = 0xfffafcfe;
    static final int GREEN = 0xff177d9b;
    static final int GREEN_FOCUS = 0xff209bad;

    private final Activity mAct;

    Ui(Activity act)
    {
        mAct = act;
    }

    int dp(float v)
    {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, mAct.getResources().getDisplayMetrics());
    }

    ScrollView scroll(View child)
    {
        ScrollView sv = new ScrollView(mAct);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        sv.addView(child);
        return sv;
    }

    LinearLayout column()
    {
        LinearLayout l = new LinearLayout(mAct);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20), dp(16), dp(20), dp(16));
        l.setBackground(new ConsoleBackdrop(false,mAct.getResources().getDisplayMetrics().density));
        return l;
    }

    LinearLayout row()
    {
        LinearLayout l = new LinearLayout(mAct);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    View spacer(int dpH)
    {
        View v = new View(mAct);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(dpH)));
        return v;
    }

    private TextView text(String s, float sp, int color, boolean bold)
    {
        TextView t = new TextView(mAct);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    TextView title(String s) { TextView t=text(s, 30, FG, true); t.setTypeface(pixelFont()); return t; }
    TextView big(String s) { return text(s, 22, FG, true); }
    TextView body(String s) { return text(s, 16, FG, false); }
    TextView small(String s) { return text(s, 13, DIM, false); }
    TextView accent(String s) { return text(s, 16, ACCENT, true); }
    TextView highlight(String s) { return text(s, 20, ACCENT, true); }

    Button button(String label, View.OnClickListener l)
    {
        Button b = new Button(mAct);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        b.setTextColor(FG);
        b.setFocusable(true);
        b.setFocusableInTouchMode(false);
        b.setOnClickListener(l);
        b.setPadding(dp(20), dp(12), dp(20), dp(12));

        GradientDrawable normal = new GradientDrawable();
        normal.setColors(new int[]{Color.WHITE,0xffedf5fb});
        normal.setCornerRadius(dp(10));
        GradientDrawable focused = new GradientDrawable();
        focused.setColors(new int[]{0xffedfbff,0xffd9eff8});
        focused.setCornerRadius(dp(10));
        focused.setStroke(dp(3), ACCENT);
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[] { android.R.attr.state_focused }, focused);
        sl.addState(new int[] { android.R.attr.state_pressed }, focused);
        sl.addState(new int[] {}, normal);
        b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x2822a9bb),sl,null));
        b.setBackgroundTintList((ColorStateList) null);
        b.setStateListAnimator(null);
        focusStyle(b);
        b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), dp(12), dp(6));
        b.setLayoutParams(lp);
        return b;
    }

    /** Full-width blue button for the main action. */
    Button primaryButton(String label, View.OnClickListener l)
    {
        Button b = button(label, l);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(Color.WHITE);
        b.setPadding(dp(22), dp(15), dp(22), dp(15));

        GradientDrawable normal = new GradientDrawable();
        normal.setColors(new int[]{0xff177d9b,0xff1b527e});
        normal.setCornerRadius(dp(14));
        GradientDrawable focused = new GradientDrawable();
        focused.setColors(new int[]{0xff209bad,0xff286f9e});
        focused.setCornerRadius(dp(14));
        focused.setStroke(dp(4), Color.WHITE);
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[] { android.R.attr.state_focused }, focused);
        sl.addState(new int[] { android.R.attr.state_pressed }, focused);
        sl.addState(new int[] {}, normal);
        b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x2822a9bb),sl,null));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(12), 0, dp(16));
        b.setLayoutParams(lp);
        return b;
    }

    /**
     * Settings tile: title + current value, rounded translucent card with a
     * clear focus ring (works with the D-pad). Lays out with weight 1 in a row.
     */
    LinearLayout tile(String title, String value, View.OnClickListener l)
    {
        LinearLayout t = new LinearLayout(mAct);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(18), dp(12), dp(18), dp(12));
        t.setFocusable(true);
        t.setClickable(true);
        t.setOnClickListener(l);
        TextView a = text(title, 17, FG, true);
        a.setSingleLine(true);
        a.setEllipsize(android.text.TextUtils.TruncateAt.END);
        a.setPadding(0, 0, 0, dp(2));
        TextView b = text(value, 14, ACCENT, false);
        b.setSingleLine(true);
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        b.setPadding(0, 0, 0, 0);
        b.setTag("value");
        t.addView(a);
        t.addView(b);

        GradientDrawable normal = new GradientDrawable();
        normal.setColors(new int[]{Color.WHITE,0xffedf5fb});
        normal.setCornerRadius(dp(12));
        GradientDrawable focused = new GradientDrawable();
        focused.setColors(new int[]{0xffedfbff,0xffd9eff8});
        focused.setCornerRadius(dp(12));
        focused.setStroke(dp(3), ACCENT);
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[] { android.R.attr.state_focused }, focused);
        sl.addState(new int[] { android.R.attr.state_pressed }, focused);
        sl.addState(new int[] {}, normal);
        t.setBackground(sl);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        t.setLayoutParams(lp);
        return t;
    }

    /** Row of tiles with equal widths. */
    LinearLayout tileRow(View... tiles)
    {
        LinearLayout r = new LinearLayout(mAct);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (View v : tiles) r.addView(v);
        if (tiles.length == 1) {
            View filler = new View(mAct);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 1, 1f);
            lp.setMargins(dp(6), 0, dp(6), 0);
            filler.setLayoutParams(lp);
            r.addView(filler);
        }
        r.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return r;
    }

    static final int LIST_BG = 0xfffafcfe;
    static final int LIST_FOCUS = 0xffdeecfb;
    static final int LIST_LINE = 0xffc8d5e4;
    static final int DANGER = 0xffad3c4d;

    /** Rounded group of settings rows (console-style list). */
    LinearLayout group()
    {
        LinearLayout g = new LinearLayout(mAct);
        g.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LIST_BG);
        bg.setCornerRadius(dp(12));
        g.setBackground(bg);
        bg.setStroke(dp(1),0xffc4d8e5);
        g.setElevation(dp(2));
        g.setClipToOutline(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(14));
        g.setLayoutParams(lp);
        return g;
    }

    /** Adds a row to a group (with a divider above it if it isn't the first). */
    LinearLayout item(LinearLayout group, String label, View right, boolean danger, View.OnClickListener l)
    {
        if (group.getChildCount() > 0) {
            View line = new View(mAct);
            line.setBackgroundColor(LIST_LINE);
            group.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
        }
        LinearLayout r = new LinearLayout(mAct);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(18), 0, dp(18), 0);
        r.setMinimumHeight(dp(50));
        r.setFocusable(true);
        r.setClickable(true);
        r.setOnClickListener(l);
        focusStyle(r);

        GradientDrawable fbg = new GradientDrawable();
        fbg.setColor(LIST_FOCUS);
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(ACCENT);
        android.graphics.drawable.LayerDrawable focused =
                new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[] { fbg, bar });
        focused.setLayerWidth(1, dp(4));
        focused.setLayerGravity(1, Gravity.LEFT | Gravity.FILL_VERTICAL);
        StateListDrawable sl = new StateListDrawable();
        sl.addState(new int[] { android.R.attr.state_focused }, focused);
        sl.addState(new int[] { android.R.attr.state_pressed }, focused);
        sl.addState(new int[] {}, new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        r.setBackground(sl);

        TextView t = text(label, 17, danger ? DANGER : FG, false);
        r.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (right != null) r.addView(right);
        group.addView(r, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return r;
    }

    TextView value(String s)
    {
        TextView t = text(s, 15, DIM, false);
        t.setSingleLine(true);
        return t;
    }

    /** On/off switch drawn like the console's own toggles (display only; the row toggles it). */
    View toggle(boolean on)
    {
        android.widget.FrameLayout f = new android.widget.FrameLayout(mAct);
        GradientDrawable track = new GradientDrawable();
        track.setColor(on ? GREEN : Color.rgb(0x3A, 0x3F, 0x48));
        track.setCornerRadius(dp(10));
        f.setBackground(track);
        View thumb = new View(mAct);
        GradientDrawable k = new GradientDrawable();
        k.setShape(GradientDrawable.OVAL);
        k.setColor(on ? Color.WHITE : DIM);
        thumb.setBackground(k);
        android.widget.FrameLayout.LayoutParams tl = new android.widget.FrameLayout.LayoutParams(dp(16), dp(16));
        tl.gravity = Gravity.CENTER_VERTICAL | (on ? Gravity.RIGHT : Gravity.LEFT);
        tl.setMargins(dp(2), 0, dp(2), 0);
        f.addView(thumb, tl);
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(20)));
        return f;
    }

    TextView caption(String s) { return text(s, 12, DIM, true); }

    private Typeface pixelFont() { try { return Typeface.createFromAsset(mAct.getAssets(),"fonts/PixelifySans.ttf"); } catch(RuntimeException e) { return Typeface.MONOSPACE; } }
    private void focusStyle(View view) {
        if(android.os.Build.VERSION.SDK_INT>=26)view.setDefaultFocusHighlightEnabled(false);
        view.setOnHoverListener((v,e)->{if(e.getActionMasked()==android.view.MotionEvent.ACTION_HOVER_ENTER)v.requestFocusFromTouch();return false;});
    }
    View gameCard(String name,String state,int accent,View.OnClickListener listener) {
        LinearLayout card=new LinearLayout(mAct);card.setOrientation(LinearLayout.HORIZONTAL);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(18),dp(14),dp(18),dp(14));card.setClickable(true);card.setFocusable(true);focusStyle(card);card.setOnClickListener(listener);card.setMinimumHeight(dp(156));
        LinearLayout copy=new LinearLayout(mAct);copy.setOrientation(LinearLayout.VERTICAL);copy.addView(text("INFINITE FUSION",11,accent,true));TextView heading=text(name,30,FG,true);heading.setTypeface(pixelFont());copy.addView(heading);copy.addView(text(state,13,DIM,false));copy.addView(text("OPEN LIBRARY  ›",12,accent,true));card.addView(copy,new LinearLayout.LayoutParams(0,-2,1f));card.addView(new LibraryEmblem(mAct,accent),new LinearLayout.LayoutParams(dp(88),dp(100)));
        StateListDrawable states=new StateListDrawable();for(int key:new int[]{android.R.attr.state_pressed,android.R.attr.state_focused,0}) {GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.WHITE,key==0?0xffe7f3fa:0xffd5f2fa});bg.setCornerRadius(dp(20));bg.setStroke(dp(key==0?1:3),key==0?0xff9db3ce:accent);states.addState(key==0?new int[]{}:new int[]{key},bg);}card.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x2822a9bb),states,null));card.setElevation(dp(4));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(7),0,dp(8));card.setLayoutParams(lp);return card;
    }

    View hero(String subtitle) {
        LinearLayout hero=new LinearLayout(mAct);hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(22),dp(18),dp(22),dp(20));
        hero.setBackground(new ConsoleBackdrop(true,mAct.getResources().getDisplayMetrics().density));hero.setElevation(dp(4));
        TextView label=text("THE DUAL-SCREEN ADVENTURE",11,0xffa9e9ef,true);label.setLetterSpacing(.12f);hero.addView(label);
        TextView title=text("PokéFusionDS",36,Color.WHITE,true);title.setTypeface(pixelFont());hero.addView(title);
        hero.addView(text(subtitle,14,0xffd9f7fb,true));
        TextView version=text("AYN THOR  /  v"+io.github.afsenovilla.ashdroid.BuildConfig.VERSION_NAME,11,0xffa7cbdc,false);hero.addView(version);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(14));hero.setLayoutParams(lp);return hero;
    }

    @SuppressWarnings("deprecation")
    static void immersive(Window w)
    {
        w.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }
}

package org.libsdl.app;

import android.app.Activity;
import android.app.Presentation;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.HashSet;
import java.util.Set;

/** A non-focusable, same-process secondary display. SDL owns all actual game state. */
public final class FusionPanel implements DisplayManager.DisplayListener {
    private static FusionPanel active;
    private static volatile boolean keyboardVisible;
    private final Activity activity;
    private final DisplayManager displays;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Set<Integer> pressed = new HashSet<>();
    private final Set<Integer> claimed = new HashSet<>();
    private Panel panel;
    private boolean typing, upper = true, symbols;
    private int[] lastRect;
    private boolean stopped;

    private FusionPanel(Activity activity) {
        this.activity = activity;
        displays = (DisplayManager) activity.getSystemService(Context.DISPLAY_SERVICE);
        displays.registerDisplayListener(this, handler);
        refresh();
    }

    public static void attach(Activity activity) {
        if (activity.getIntent().getBooleanExtra("pfd-safe",false) || !io.github.afsenovilla.ashdroid.launcher.FusionSceneBridge.enabled(activity)) return;
        if (active != null && active.activity != activity) detach();
        if (active == null) active = new FusionPanel(activity);
        else { active.stopped = false; active.refresh(); }
    }
    public static void suspend() {
        if (active != null) { active.stopped = true; active.dismiss(); }
    }
    public static void detach() {
        if (active != null) {
            active.stopped = true;
            active.displays.unregisterDisplayListener(active);
            active.dismiss();
            active = null;
        }
        keyboardVisible = false;
    }
    public static boolean isKeyboardVisible() { return keyboardVisible; }
    // Called only on SDL's Java UI thread.
    public static boolean showKeyboard(int x, int y, int w, int h) {
        FusionPanel f = active;
        if (f == null || f.stopped || f.panel == null || !f.panel.isShowing()) return false;
        f.lastRect = new int[]{x,y,w,h};
        f.typing = true;
        keyboardVisible = true;
        f.panel.render();
        return true;
    }
    public static void hideKeyboard() {
        keyboardVisible = false;
        if (active == null) return;
        active.typing = false;
        active.lastRect = null;
        if (active.panel != null) active.panel.render();
    }
    public static void configurationChanged(Activity activity) { if(active!=null&&active.activity==activity)active.refresh(); }
    public static boolean controller(int key,int action,int repeat) {
        FusionPanel f=active;if(f==null)return false;
        if(action==KeyEvent.ACTION_UP)return f.claimed.remove(key);
        if(action!=KeyEvent.ACTION_DOWN||f.stopped||f.panel==null||f.panel.sceneSurface==null)return false;
        if(f.panel.sceneSurface.controller(key,repeat)){f.claimed.add(key);return true;}return false;
    }
    private Display otherDisplay() { return io.github.afsenovilla.ashdroid.launcher.DisplayRouter.controls(activity); }
    private void refresh() {
        if (stopped || activity.isFinishing()) return;
        Display target = otherDisplay();
        if (panel != null && panel.isShowing() && target != null && panel.getDisplay().getDisplayId() == target.getDisplayId()) return;
        boolean wasTyping = typing;
        int[] rect = lastRect;
        dismiss();
        if (target != null) {
            try {
                panel = new Panel(activity, target);
                panel.show();
                return;
            } catch (RuntimeException e) {
                android.util.Log.w("PokeFusionDS", "Secondary display unavailable", e);
                dismiss();
            }
        }
        if (wasTyping && rect != null) {
            typing = false;
            lastRect = null;
            new SDLActivity.ShowTextInputTask(rect[0], rect[1], rect[2], rect[3]).run();
        }
    }
    private void dismiss() {
        keyboardVisible = false;
        releaseKeys();
        if (panel != null) {
            Panel old = panel; panel = null;
            if (old.sceneSurface != null) old.sceneSurface.stop();
            if (old.isShowing()) old.dismiss();
        }
    }
    @Override public void onDisplayAdded(int id) { refresh(); }
    @Override public void onDisplayRemoved(int id) { refresh(); }
    @Override public void onDisplayChanged(int id) { refresh(); }

    private void releaseKeys() {
        handler.removeCallbacksAndMessages(null);
        for (int key : pressed) SDLActivity.onNativeKeyUp(key);
        pressed.clear();
        claimed.clear();
    }
    private void tap(int key) {
        if (stopped || !pressed.add(key)) return;
        SDLActivity.onNativeKeyDown(key);
        handler.postDelayed(() -> { if (pressed.remove(key)) SDLActivity.onNativeKeyUp(key); }, 85);
    }
    private void text(String value) {
        if (!typing || stopped) return;
        // Same two JNI calls that SDLInputConnection.updateText uses for IME text.
        for (char c : value.toCharArray()) SDLInputConnection.nativeGenerateScancodeForUnichar(c);
        SDLInputConnection.nativeCommitText(value, 0);
    }

    private final class Panel extends Presentation {
        private LinearLayout root;
        private FusionSceneSurface sceneSurface;
        Panel(Context c, Display d) { super(c, d); }
        @Override protected void onCreate(Bundle state) {
            super.onCreate(state);
            Window w = getWindow();
            if (w != null) {
                w.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);
                w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
            root = new LinearLayout(getContext());
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(0,0,0,0);
            root.setBackgroundColor(Color.rgb(25,35,48));
            setContentView(root);
            sceneSurface = new FusionSceneSurface(activity,getContext(),action -> tap(action.equals("confirm") ? KeyEvent.KEYCODE_C : KeyEvent.KEYCODE_X));
            sceneSurface.start();
            render();
        }
        private int dp(int x) { return Math.round(x * getContext().getResources().getDisplayMetrics().density); }
        private TextView label(String s, int sp, int color) {
            TextView t = new TextView(getContext());
            t.setText(s); t.setTextColor(color); t.setTextSize(sp); t.setGravity(Gravity.CENTER);
            return t;
        }
        private LinearLayout row() {
            LinearLayout r = new LinearLayout(getContext()); r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER);
            root.addView(r, new LinearLayout.LayoutParams(-1,0,1)); return r;
        }
        private void button(LinearLayout r, String s, Runnable action) {
            Button b = new Button(getContext());
            b.setText(s); b.setAllCaps(false); b.setTextSize(14); b.setTextColor(Color.rgb(34,48,60));
            b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0); b.setPadding(0,0,0,0);
            b.setFocusable(false);
            try { b.setTypeface(Typeface.createFromAsset(getContext().getAssets(),"fonts/PixelifySans.ttf")); } catch (RuntimeException ignored) { }
            b.setBackgroundTintList(null);
            b.setStateListAnimator(null);
            GradientDrawable shape = new GradientDrawable(); shape.setColor(Color.rgb(237,244,245));
            shape.setCornerRadius(dp(6)); shape.setStroke(dp(1),Color.rgb(137,161,172));
            b.setBackground(shape);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,-1,1); lp.setMargins(dp(2),dp(2),dp(2),dp(2));
            r.addView(b,lp); b.setOnClickListener(v -> action.run());
        }
        void render() {
            if (root == null) return;
            if (!typing && sceneSurface != null && sceneSurface.render(root)) { keyboardVisible = false; return; }
            root.removeAllViews();
            root.setBackgroundColor(0xffedf2f8);
            TextView title = label(typing ? "PokéFusionDS  •  Text input" : "PokéFusionDS",18,0xff245c9f);
            title.setTypeface(null, Typeface.BOLD); root.addView(title);
            if (typing) {
                String[] rows = symbols ? new String[]{"1234567890","!@#$%&*+-",".,?/:;()"} : new String[]{"QWERTYUIOP","ASDFGHJKL","ZXCVBNM"};
                for (String letters : rows) {
                    LinearLayout r = row();
                    for (char c : letters.toCharArray()) {
                        String value = String.valueOf(upper || symbols ? c : Character.toLowerCase(c));
                        button(r,value,() -> text(value));
                    }
                }
                LinearLayout r = row();
                button(r,upper ? "abc" : "ABC",() -> {upper = !upper; render();});
                button(r,symbols ? "ABC" : "123",() -> {symbols = !symbols; render();});
                button(r,"Space",() -> text(" "));
                button(r,"⌫",() -> tap(KeyEvent.KEYCODE_DEL));
                button(r,"Enter",() -> tap(KeyEvent.KEYCODE_ENTER));
                button(r,"Esc",() -> tap(KeyEvent.KEYCODE_ESCAPE));
            } else {
                TextView notice=label("Use the physical controller. The touch menu appears when the game reports a supported scene.",15,Color.WHITE);
                notice.setPadding(dp(15),dp(12),dp(15),dp(12));
                root.addView(notice,new LinearLayout.LayoutParams(-1,0,2));
                LinearLayout c = row();
                button(c,"Confirm",() -> tap(KeyEvent.KEYCODE_C));
                button(c,"Back / Menu",() -> tap(KeyEvent.KEYCODE_X));
            }
            root.addView(label(typing ? "The game owns text and character limits." : "Waiting for game scene",11,0xff5b7189));
            keyboardVisible = typing;
        }
    }
}

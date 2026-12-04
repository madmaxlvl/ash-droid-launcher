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
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import io.github.afsenovilla.ashdroid.launcher.DisplayRouter;
import io.github.afsenovilla.ashdroid.launcher.FusionSceneBridge;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public final class FusionPanel implements DisplayManager.DisplayListener {
    private static FusionPanel active;
    private static volatile boolean keyboardVisible;
    private final Activity activity;
    private final Set<Integer> claimed;
    private final DisplayManager displays;
    private final Handler handler;
    private int[] lastRect;
    private Panel panel;
    private final Set<Integer> pressed;
    private boolean stopped;
    private boolean symbols;
    private boolean typing;
    private boolean upper;

    private FusionPanel(Activity activity) {
        Handler handler = new Handler(Looper.getMainLooper());
        this.handler = handler;
        this.pressed = new HashSet();
        this.claimed = new HashSet();
        this.upper = true;
        this.activity = activity;
        DisplayManager displayManager = (DisplayManager) activity.getSystemService("display");
        this.displays = displayManager;
        displayManager.registerDisplayListener(this, handler);
        refresh();
    }

    public static void attach(Activity activity) {
        if (activity.getIntent().getBooleanExtra("pfd-safe", false) || !FusionSceneBridge.enabled(activity)) {
            return;
        }
        FusionPanel fusionPanel = active;
        if (fusionPanel != null && fusionPanel.activity != activity) {
            detach();
        }
        FusionPanel fusionPanel2 = active;
        if (fusionPanel2 == null) {
            active = new FusionPanel(activity);
        } else {
            fusionPanel2.stopped = false;
            fusionPanel2.refresh();
        }
    }

    public static void suspend() {
        FusionPanel fusionPanel = active;
        if (fusionPanel != null) {
            fusionPanel.stopped = true;
            fusionPanel.dismiss();
        }
    }

    public static void detach() {
        FusionPanel fusionPanel = active;
        if (fusionPanel != null) {
            fusionPanel.stopped = true;
            fusionPanel.displays.unregisterDisplayListener(fusionPanel);
            active.dismiss();
            active = null;
        }
        keyboardVisible = false;
    }

    public static boolean isKeyboardVisible() {
        return keyboardVisible;
    }

    public static boolean showKeyboard(int i, int i2, int i3, int i4) {
        Panel panel;
        FusionPanel fusionPanel = active;
        if (fusionPanel == null || fusionPanel.stopped || (panel = fusionPanel.panel) == null || !panel.isShowing()) {
            return false;
        }
        fusionPanel.lastRect = new int[]{i, i2, i3, i4};
        fusionPanel.typing = true;
        keyboardVisible = true;
        fusionPanel.panel.render();
        return true;
    }

    public static void hideKeyboard() {
        keyboardVisible = false;
        FusionPanel fusionPanel = active;
        if (fusionPanel == null) {
            return;
        }
        fusionPanel.typing = false;
        fusionPanel.lastRect = null;
        Panel panel = fusionPanel.panel;
        if (panel != null) {
            panel.render();
        }
    }

    public static void configurationChanged(Activity activity) {
        FusionPanel fusionPanel = active;
        if (fusionPanel == null || fusionPanel.activity != activity) {
            return;
        }
        fusionPanel.refresh();
    }

    public static boolean controller(int i, int i2, int i3) {
        Panel panel;
        FusionPanel fusionPanel = active;
        if (fusionPanel == null) {
            return false;
        }
        if (i2 == 1) {
            return fusionPanel.claimed.remove(Integer.valueOf(i));
        }
        if (i2 != 0 || fusionPanel.stopped || (panel = fusionPanel.panel) == null || panel.sceneSurface == null || !fusionPanel.panel.sceneSurface.controller(i, i3)) {
            return false;
        }
        fusionPanel.claimed.add(Integer.valueOf(i));
        return true;
    }

    private Display otherDisplay() {
        return DisplayRouter.controls(this.activity);
    }

    private void refresh() {
        if (this.stopped || this.activity.isFinishing()) {
            return;
        }
        Display displayOtherDisplay = otherDisplay();
        Panel panel = this.panel;
        if (panel == null || !panel.isShowing() || displayOtherDisplay == null || this.panel.getDisplay().getDisplayId() != displayOtherDisplay.getDisplayId()) {
            boolean z = this.typing;
            int[] iArr = this.lastRect;
            dismiss();
            if (displayOtherDisplay != null) {
                try {
                    Panel panel2 = new Panel(this.activity, displayOtherDisplay);
                    this.panel = panel2;
                    panel2.show();
                    return;
                } catch (RuntimeException e) {
                    Log.w("PokeFusionDS", "Secondary display unavailable", e);
                    dismiss();
                }
            }
            if (!z || iArr == null) {
                return;
            }
            this.typing = false;
            this.lastRect = null;
            new SDLActivity.ShowTextInputTask(iArr[0], iArr[1], iArr[2], iArr[3]).run();
        }
    }

    private void dismiss() {
        keyboardVisible = false;
        releaseKeys();
        Panel panel = this.panel;
        if (panel != null) {
            this.panel = null;
            if (panel.sceneSurface != null) {
                panel.sceneSurface.stop();
            }
            if (panel.isShowing()) {
                panel.dismiss();
            }
        }
    }

    @Override
    public void onDisplayAdded(int i) {
        refresh();
    }

    @Override
    public void onDisplayRemoved(int i) {
        refresh();
    }

    @Override
    public void onDisplayChanged(int i) {
        refresh();
    }

    private void releaseKeys() {
        this.handler.removeCallbacksAndMessages(null);
        Iterator<Integer> it = this.pressed.iterator();
        while (it.hasNext()) {
            SDLActivity.onNativeKeyUp(it.next().intValue());
        }
        this.pressed.clear();
        this.claimed.clear();
    }

    public void tap(final int i) {
        if (this.stopped || !this.pressed.add(Integer.valueOf(i))) {
            return;
        }
        SDLActivity.onNativeKeyDown(i);
        this.handler.postDelayed(new Runnable() {
            @Override
            public final void run() {
                FusionPanel.this.m133lambda$tap$0$orglibsdlappFusionPanel(i);
            }
        }, 85L);
    }

    void m133lambda$tap$0$orglibsdlappFusionPanel(int i) {
        if (this.pressed.remove(Integer.valueOf(i))) {
            SDLActivity.onNativeKeyUp(i);
        }
    }

    public void text(String str) {
        if (!this.typing || this.stopped) {
            return;
        }
        for (char c : str.toCharArray()) {
            SDLInputConnection.nativeGenerateScancodeForUnichar(c);
        }
        SDLInputConnection.nativeCommitText(str, 0);
    }

    final class Panel extends Presentation {
        private LinearLayout root;
        private FusionSceneSurface sceneSurface;

        Panel(Context context, Display display) {
            super(context, display);
        }

        @Override
        protected void onCreate(Bundle bundle) {
            super.onCreate(bundle);
            Window window = getWindow();
            if (window != null) {
                window.addFlags(1160);
                window.getDecorView().setSystemUiVisibility(4102);
            }
            LinearLayout linearLayout = new LinearLayout(getContext());
            this.root = linearLayout;
            linearLayout.setOrientation(1);
            this.root.setPadding(0, 0, 0, 0);
            this.root.setBackgroundColor(Color.rgb(25, 35, 48));
            setContentView(this.root);
            FusionSceneSurface fusionSceneSurface = new FusionSceneSurface(FusionPanel.this.activity, getContext(), new FusionSceneSurface.NativeInput() {
                @Override
                public final void tap(String str) {
                    Panel.this.m134lambda$onCreate$0$orglibsdlappFusionPanel$Panel(str);
                }
            });
            this.sceneSurface = fusionSceneSurface;
            fusionSceneSurface.start();
            render();
        }

        void m134lambda$onCreate$0$orglibsdlappFusionPanel$Panel(String str) {
            FusionPanel.this.tap(str.equals("confirm") ? 31 : 52);
        }

        private int dp(int i) {
            return Math.round(i * getContext().getResources().getDisplayMetrics().density);
        }

        private TextView label(String str, int i, int i2) {
            TextView textView = new TextView(getContext());
            textView.setText(str);
            textView.setTextColor(i2);
            textView.setTextSize(i);
            textView.setGravity(17);
            return textView;
        }

        private LinearLayout row() {
            LinearLayout linearLayout = new LinearLayout(getContext());
            linearLayout.setOrientation(0);
            linearLayout.setGravity(17);
            this.root.addView(linearLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            return linearLayout;
        }

        private void button(LinearLayout linearLayout, String str, final Runnable runnable) {
            Button button = new Button(getContext());
            button.setText(str);
            button.setAllCaps(false);
            button.setTextSize(14.0f);
            button.setTextColor(Color.rgb(34, 48, 60));
            button.setMinWidth(0);
            button.setMinimumWidth(0);
            button.setMinHeight(0);
            button.setMinimumHeight(0);
            button.setPadding(0, 0, 0, 0);
            button.setFocusable(false);
            try {
                button.setTypeface(Typeface.createFromAsset(getContext().getAssets(), "fonts/PixelifySans.ttf"));
            } catch (RuntimeException unused) {
            }
            button.setBackgroundTintList(null);
            button.setStateListAnimator(null);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(Color.rgb(237, 244, 245));
            gradientDrawable.setCornerRadius(dp(6));
            gradientDrawable.setStroke(dp(1), Color.rgb(137, 161, 172));
            button.setBackground(gradientDrawable);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
            layoutParams.setMargins(dp(2), dp(2), dp(2), dp(2));
            linearLayout.addView(button, layoutParams);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    runnable.run();
                }
            });
        }

        void render() {
            String str;
            String str2;
            String str3;
            FusionSceneSurface fusionSceneSurface;
            if (this.root == null) {
                return;
            }
            if (!FusionPanel.this.typing && (fusionSceneSurface = this.sceneSurface) != null && fusionSceneSurface.render(this.root)) {
                boolean unused = FusionPanel.keyboardVisible = false;
                return;
            }
            this.root.removeAllViews();
            this.root.setBackgroundColor(-1182984);
            TextView textViewLabel = label(FusionPanel.this.typing ? "PokéFusionDS  •  Text input" : "PokéFusionDS", 18, -14394209);
            textViewLabel.setTypeface(null, 1);
            this.root.addView(textViewLabel);
            if (FusionPanel.this.typing) {
                if (FusionPanel.this.symbols) {
                    str = "1234567890";
                    str2 = "!@#$%&*+-";
                    str3 = ".,?/:;()";
                } else {
                    str = "QWERTYUIOP";
                    str2 = "ASDFGHJKL";
                    str3 = "ZXCVBNM";
                }
                String[] strArr = {str, str2, str3};
                for (String str4 : strArr) {
                    LinearLayout linearLayoutRow = row();
                    for (char lowerCase : str4.toCharArray()) {
                        if (!FusionPanel.this.upper && !FusionPanel.this.symbols) {
                            lowerCase = Character.toLowerCase(lowerCase);
                        }
                        final String strValueOf = String.valueOf(lowerCase);
                        button(linearLayoutRow, strValueOf, new Runnable() {
                            @Override
                            public final void run() {
                                Panel.this.m136lambda$render$2$orglibsdlappFusionPanel$Panel(strValueOf);
                            }
                        });
                    }
                }
                LinearLayout linearLayoutRow2 = row();
                button(linearLayoutRow2, FusionPanel.this.upper ? "abc" : "ABC", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m137lambda$render$3$orglibsdlappFusionPanel$Panel();
                    }
                });
                button(linearLayoutRow2, FusionPanel.this.symbols ? "ABC" : "123", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m138lambda$render$4$orglibsdlappFusionPanel$Panel();
                    }
                });
                button(linearLayoutRow2, "Space", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m139lambda$render$5$orglibsdlappFusionPanel$Panel();
                    }
                });
                button(linearLayoutRow2, "⌫", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m140lambda$render$6$orglibsdlappFusionPanel$Panel();
                    }
                });
                button(linearLayoutRow2, "Enter", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m141lambda$render$7$orglibsdlappFusionPanel$Panel();
                    }
                });
                button(linearLayoutRow2, "Esc", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m142lambda$render$8$orglibsdlappFusionPanel$Panel();
                    }
                });
            } else {
                TextView textViewLabel2 = label("Use the physical controller. The touch menu appears when the game reports a supported scene.", 15, -1);
                textViewLabel2.setPadding(dp(15), dp(12), dp(15), dp(12));
                this.root.addView(textViewLabel2, new LinearLayout.LayoutParams(-1, 0, 2.0f));
                LinearLayout linearLayoutRow3 = row();
                button(linearLayoutRow3, "Confirm", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m143lambda$render$9$orglibsdlappFusionPanel$Panel();
                    }
                });
                button(linearLayoutRow3, "Back / Menu", new Runnable() {
                    @Override
                    public final void run() {
                        Panel.this.m135lambda$render$10$orglibsdlappFusionPanel$Panel();
                    }
                });
            }
            this.root.addView(label(FusionPanel.this.typing ? "The game owns text and character limits." : "Waiting for game scene", 11, -10784375));
            boolean unused2 = FusionPanel.keyboardVisible = FusionPanel.this.typing;
        }

        void m136lambda$render$2$orglibsdlappFusionPanel$Panel(String str) {
            FusionPanel.this.text(str);
        }

        void m137lambda$render$3$orglibsdlappFusionPanel$Panel() {
            FusionPanel fusionPanel = FusionPanel.this;
            fusionPanel.upper = !fusionPanel.upper;
            render();
        }

        void m138lambda$render$4$orglibsdlappFusionPanel$Panel() {
            FusionPanel fusionPanel = FusionPanel.this;
            fusionPanel.symbols = !fusionPanel.symbols;
            render();
        }

        void m139lambda$render$5$orglibsdlappFusionPanel$Panel() {
            FusionPanel.this.text(" ");
        }

        void m140lambda$render$6$orglibsdlappFusionPanel$Panel() {
            FusionPanel.this.tap(67);
        }

        void m141lambda$render$7$orglibsdlappFusionPanel$Panel() {
            FusionPanel.this.tap(66);
        }

        void m142lambda$render$8$orglibsdlappFusionPanel$Panel() {
            FusionPanel.this.tap(111);
        }

        void m143lambda$render$9$orglibsdlappFusionPanel$Panel() {
            FusionPanel.this.tap(31);
        }

        void m135lambda$render$10$orglibsdlappFusionPanel$Panel() {
            FusionPanel.this.tap(52);
        }
    }
}

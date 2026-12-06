package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Reserved footer makes overflow discoverable without covering the last menu row. */
public final class ScrollHintLayout extends LinearLayout {
    private final ScrollView scroll;
    private final TextView hint;
    private final ViewTreeObserver.OnGlobalLayoutListener changed=this::refreshHint;
    public ScrollHintLayout(Context context,ScrollView scroll) {
        super(context);this.scroll=scroll;setOrientation(VERTICAL);setBackgroundColor(Color.TRANSPARENT);
        addView(scroll,new LayoutParams(-1,0,1));
        hint=new TextView(context);hint.setTag("pfd-scroll-hint");hint.setGravity(Gravity.CENTER);
        hint.setTextSize(13);hint.setTextColor(KantoTheme.INK);hint.setBackgroundColor(KantoTheme.PAPER);
        hint.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        addView(hint,new LayoutParams(-1,(int)(30*getResources().getDisplayMetrics().density)));
        scroll.setVerticalScrollBarEnabled(true);scroll.setScrollbarFadingEnabled(false);
        scroll.setOnScrollChangeListener((view,x,y,oldX,oldY)->refreshHint());
        hint.setOnClickListener(v->{if(scroll.canScrollVertically(1))scroll.pageScroll(View.FOCUS_DOWN);else scroll.pageScroll(View.FOCUS_UP);});
    }
    private void refreshHint() {
        boolean down=scroll.canScrollVertically(1),up=scroll.canScrollVertically(-1),overflow=down||up;
        String text=down?"↓ Scroll for more options":"↑ Scroll up for earlier options";
        if(!hint.getText().toString().equals(text))hint.setText(text);
        hint.setVisibility(overflow?VISIBLE:INVISIBLE);hint.setFocusable(overflow);hint.setClickable(overflow);
        hint.setContentDescription(overflow?text:null);
    }
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();getViewTreeObserver().addOnGlobalLayoutListener(changed);}
    @Override protected void onDetachedFromWindow(){if(getViewTreeObserver().isAlive())getViewTreeObserver().removeOnGlobalLayoutListener(changed);super.onDetachedFromWindow();}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);refreshHint();}
}

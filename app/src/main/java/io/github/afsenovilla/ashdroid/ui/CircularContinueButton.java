package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.Button;

/** Accessible native Button whose touch region is the visible circle. */
public final class CircularContinueButton extends Button {
    private final ContinueChrome chrome;
    public CircularContinueButton(Context c){super(c);chrome=new ContinueChrome(c);setText("Continue");setAllCaps(false);setBackgroundColor(Color.TRANSPARENT);setStateListAnimator(null);setFocusable(true);}
    private boolean inside(MotionEvent e){float x=e.getX()-getWidth()/2f,y=e.getY()-getHeight()/2f,r=Math.min(getWidth(),getHeight())*.43f;return x*x+y*y<=r*r;}
    @Override public boolean onTouchEvent(MotionEvent e) {
        if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&!inside(e))return false;
        if((e.getActionMasked()==MotionEvent.ACTION_MOVE||e.getActionMasked()==MotionEvent.ACTION_UP)&&!inside(e)) {
            MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);boolean handled=super.onTouchEvent(cancel);cancel.recycle();return handled;
        }
        return super.onTouchEvent(e);
    }
    @Override protected void onDraw(Canvas c){float d=getResources().getDisplayMetrics().density;int save=c.save();c.scale(d,d);chrome.draw(c,getWidth()/d,getHeight()/d,getText().toString(),isEnabled(),isFocused(),isPressed(),UiMotion.enabled()?SystemClock.uptimeMillis():0);c.restoreToCount(save);if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());}
}

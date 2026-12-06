package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;

/** Accessible loading panel shared visually with the touchscreen, without another spinner. */
public final class JourneyProgressView extends View {
    private final JourneyChrome chrome;
    private String stage="Preparing your adventure";
    private long elapsed;
    public JourneyProgressView(Context context){super(context);chrome=new JourneyChrome(context);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);setState(stage,0);}
    public void setState(String stage,long elapsed){this.stage=stage;this.elapsed=elapsed;setContentDescription(stage+". Elapsed "+elapsed/1000+" seconds");invalidate();}
    @Override protected void onMeasure(int width,int height) {
        float d=getResources().getDisplayMetrics().density;
        int desired=(int)Math.min(440*d,getResources().getDisplayMetrics().heightPixels*.80f);
        setMeasuredDimension(resolveSize((int)(520*d),width),resolveSize(desired,height));
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);float scale=Math.min(getWidth()/360f,getHeight()/300f);int save=canvas.save();
        canvas.scale(scale,scale);chrome.draw(canvas,getWidth()/scale,getHeight()/scale,stage,elapsed,UiMotion.enabled()?SystemClock.uptimeMillis():0,false);canvas.restoreToCount(save);
        if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
    }
}

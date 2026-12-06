package io.github.afsenovilla.ashdroid.ui;

import android.graphics.*;

/** Decorative motion only; arcs never imply a measured percentage or accept input. */
public final class OrbitChrome {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    public void draw(Canvas c,float x,float y,float r,long time) {
        p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(1.3f);p.setColor(KantoTheme.INK);c.drawCircle(x,y,r,p);
        p.setColor(0xfffaffff);p.setStrokeWidth(3);c.drawCircle(x,y,r-3,p);
        p.setColor(0xff91b4d5);p.setStrokeWidth(.8f);c.drawCircle(x,y,r+4,p);
        float angle=time>0&&UiMotion.enabled()?(time%12000)/12000f*360:20;
        for(int i=0;i<3;i++) {
            p.setColor(i==0?KantoTheme.RED:i==1?0xff35b8d0:KantoTheme.SELECTED);p.setStrokeWidth(2.2f);
            c.drawArc(x-r,y-r,x+r,y+r,angle+i*120,48,false,p);
        }
        p.setStyle(Paint.Style.FILL);
    }
}

package io.github.afsenovilla.ashdroid.ui;

import android.graphics.*;

/** Decorative motion only; arcs never imply a measured percentage or accept input. */
public final class OrbitChrome {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ToonEffects comic=new ToonEffects();
    public void draw(Canvas c,float x,float y,float r,long time) {
        p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(5);p.setColor(KantoTheme.INK);c.drawCircle(x,y+1.5f,r,p);
        p.setColor(0xfffffff7);p.setStrokeWidth(3);c.drawCircle(x,y,r,p);
        float angle=20;
        if(time>0&&UiMotion.enabled())angle=UiMotion.amount()<1?20+(float)Math.sin(time/1500.0)*12*UiMotion.amount():(time%7800)/7800f*360;
        for(int i=0;i<3;i++) {
            int color=i==0?0xffff576a:i==1?0xff39cecb:KantoTheme.SELECTED;
            p.setColor(color);p.setStrokeWidth(3.5f);
            c.drawArc(x-r,y-r,x+r,y+r,angle+i*120,36,false,p);
            double radians=Math.toRadians(angle+i*120+18);
            comic.star(c,x+(float)Math.cos(radians)*r,y+(float)Math.sin(radians)*r,3.4f,color,angle*.5f+i*20);
            p.setStyle(Paint.Style.STROKE);
        }
        p.setStyle(Paint.Style.FILL);
    }
}

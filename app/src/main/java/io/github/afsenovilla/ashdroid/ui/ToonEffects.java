package io.github.afsenovilla.ashdroid.ui;

import android.graphics.*;

/** Small comic accents. All motion is decorative and clipped by its owner. */
public final class ToonEffects {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape=new Path();
    public void star(Canvas c,float x,float y,float r,int color,float turn) {
        int save=c.save();c.rotate(turn,x,y);shape.reset();
        for(int i=0;i<8;i++) {
            double a=-Math.PI/2+i*Math.PI/4;float radius=i%2==0?r:r*.30f;
            float px=x+(float)Math.cos(a)*radius,py=y+(float)Math.sin(a)*radius;
            if(i==0)shape.moveTo(px,py);else shape.lineTo(px,py);
        }
        shape.close();p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawPath(shape,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(Math.max(.65f,r*.12f));p.setColor(KantoTheme.INK);c.drawPath(shape,p);
        p.setStyle(Paint.Style.FILL);c.restoreToCount(save);
    }
    public void burst(Canvas c,float x,float y,float radius,int color,float turn) {
        shape.reset();
        for(int i=0;i<24;i++) {
            double a=Math.toRadians(turn+i*15);float r=radius*(i%2==0?1:.64f);
            float px=x+(float)Math.cos(a)*r,py=y+(float)Math.sin(a)*r;
            if(i==0)shape.moveTo(px,py);else shape.lineTo(px,py);
        }
        shape.close();p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawPath(shape,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(.6f,radius*.055f));p.setColor(KantoTheme.INK);p.setStrokeJoin(Paint.Join.ROUND);c.drawPath(shape,p);p.setStyle(Paint.Style.FILL);
    }
    public void dots(Canvas c,RectF box,int color,float spacing) {
        if(box.isEmpty())return;p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);
        for(float y=box.top; y<box.bottom;y+=spacing) {
            int row=(int)((y-box.top)/spacing);
            for(float x=box.left+(row%2)*spacing*.5f;x<box.right;x+=spacing)c.drawCircle(x,y,spacing*.13f,p);
        }
    }
    public void confetti(Canvas c,RectF box,long time,int seed) {
        float amount=time>0&&UiMotion.enabled()?UiMotion.amount():0;
        for(int i=0;i<3;i++) {
            float phase=((time+seed+i*417)%2400)/2400f;
            float x=box.left+box.width()*(.12f+i*.37f),y=box.top+box.height()*(.24f+i*.22f);
            float lift=(float)Math.sin(phase*Math.PI*2)*box.height()*.06f*amount;
            star(c,x,y+lift,Math.min(4,box.width()*.06f)*(1+.15f*amount*(float)Math.sin(phase*Math.PI*2)),i==1?0xff41d5d0:0xffffd447,i*23+amount*phase*40);
        }
    }
}

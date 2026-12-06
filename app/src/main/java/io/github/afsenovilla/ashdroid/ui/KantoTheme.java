package io.github.afsenovilla.ashdroid.ui;

import android.graphics.*;

/** Shared palette and surfaces for every launcher and touchscreen page. */
public final class KantoTheme {
    public static final int PAPER=0xfff5faff, INK=0xff172b49, MUTED=0xff536681;
    public static final int BLUE=0xff2862c6, RED=0xffdb3e59, GREEN=0xff248b69;
    public static final int EDGE=0xff91abc7, SELECTED=0xffffd65a;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ToonEffects comic=new ToonEffects();
    private final RectF detail=new RectF();
    private final Path ray=new Path();
    private Shader sky;
    private float skyWidth,skyHeight;
    public static int text(int color) {
        if(color==-1181953||color==-1)return INK;
        if(color==-4271116)return MUTED;
        if(color==-10030374)return BLUE;
        if(color==-40578)return RED;
        return color;
    }
    public static int mix(int a,int b,float amount) {
        return Color.rgb((int)(Color.red(a)*(1-amount)+Color.red(b)*amount),
                (int)(Color.green(a)*(1-amount)+Color.green(b)*amount),
                (int)(Color.blue(a)*(1-amount)+Color.blue(b)*amount));
    }
    public void background(Canvas c,float w,float h) {
        background(c,w,h,UiMotion.enabled()?android.os.SystemClock.uptimeMillis():0);
    }
    public void background(Canvas c,float w,float h,long time) {
        p.reset();p.setAntiAlias(true);p.setStyle(Paint.Style.FILL);
        if(sky==null||skyWidth!=w||skyHeight!=h){skyWidth=w;skyHeight=h;sky=new LinearGradient(0,0,w,h,new int[]{0xffb9f1fa,0xfffaffed,0xfff9fcff,0xffffe2ae},new float[]{0,.32f,.66f,1},Shader.TileMode.CLAMP);}
        p.setShader(sky);c.drawRect(0,0,w,h,p);p.setShader(null);
        // Cel-colored rays and halftone stay in the backdrop, behind opaque reading surfaces.
        float cx=w*.82f,cy=h*.18f,r=Math.max(w,h)*1.5f;
        for(int i=0;i<9;i++) {
            double angle=Math.toRadians(i*40-12);ray.reset();ray.moveTo(cx,cy);
            ray.lineTo(cx+(float)Math.cos(angle)*r,cy+(float)Math.sin(angle)*r);
            ray.lineTo(cx+(float)Math.cos(angle+.13)*r,cy+(float)Math.sin(angle+.13)*r);ray.close();
            p.setColor(i%2==0?0x15ffffff:0x1253c9e6);c.drawPath(ray,p);
        }
        int clip=c.save();
        c.clipRect(9,9,w-9,h-9);detail.set(w*.78f,12,w,h*.52f);comic.dots(c,detail,0x25509cba,9);
        detail.set(8,h*.67f,w*.17f,h-6);comic.dots(c,detail,0x27e59b49,9);
        p.setColor(0x20ffffff);c.drawOval(-w*.28f,h*.25f,w*.55f,h*1.1f,p);
        float motion=time>0&&UiMotion.enabled()?(float)Math.sin(time/780.0)*UiMotion.amount():0;
        comic.star(c,w-26,24+motion*2,7,0xffffd34a,12+motion*7);
        comic.star(c,24,h-26-motion*2,5,0xff52d3d3,-10-motion*8);
        comic.star(c,w-22,h-28+motion,4,0xffff7c8b,14);c.restoreToCount(clip);
        p.setColor(INK);c.drawRoundRect(3,4,7,h-4,2,2,p);c.drawRoundRect(w-7,4,w-3,h-4,2,2,p);
        p.setColor(0xffff5569);c.drawRoundRect(3,10,7,Math.min(h*.21f,57),2,2,p);
        p.setColor(0xff27c5c5);c.drawRoundRect(w-7,h-Math.min(h*.21f,57),w-3,h-10,2,2,p);
        p.setStyle(Paint.Style.STROKE);p.setColor(INK);p.setStrokeWidth(1.25f);c.drawRoundRect(3,3,w-3,h-3,8,8,p);p.setStyle(Paint.Style.FILL);
    }
    public void panel(Canvas c,RectF box,int tint,boolean focused,boolean enabled,boolean pressed) {
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(INK);
        c.drawRoundRect(box,7,7,p);
        detail.set(box.left+1,box.top+1,box.right-1,box.bottom-(pressed?1:3));
        int base=enabled?mix(Color.WHITE,tint,focused?.25f:.12f):0xffdce4e9;
        p.setColor(base);c.drawRoundRect(detail,6,6,p);
        int save=c.save();ray.reset();ray.addRoundRect(detail,6,6,Path.Direction.CW);c.clipPath(ray);
        p.setColor(enabled?mix(Color.WHITE,tint,.30f):0xffc6d0dc);c.drawRect(detail.left,detail.bottom-4,detail.right,detail.bottom,p);
        p.setColor(0xfffefff9);c.drawRoundRect(detail.left+3,detail.top+2,detail.right-3,detail.top+4,1,1,p);
        if(box.width()>95&&box.height()>27){p.setColor(enabled?mix(tint,Color.WHITE,.18f):EDGE);c.drawRoundRect(detail.left+3,detail.top+7,detail.left+5,detail.bottom-7,1,1,p);}
        if(pressed){p.setColor(0x16345772);c.drawPaint(p);}c.restoreToCount(save);
        p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(focused?2.5f:1.6f);p.setColor(focused?RED:INK);c.drawRoundRect(box,7,7,p);
        if(focused){p.setColor(SELECTED);p.setStrokeWidth(1.15f);c.drawRoundRect(box.left+2.6f,box.top+2.6f,box.right-2.6f,box.bottom-3.4f,4.5f,4.5f,p);}
        p.setStyle(Paint.Style.FILL);
    }
}

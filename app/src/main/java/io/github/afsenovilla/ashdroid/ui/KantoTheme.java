package io.github.afsenovilla.ashdroid.ui;

import android.graphics.*;

/** Shared palette and surfaces for every launcher and touchscreen page. */
public final class KantoTheme {
    public static final int PAPER=0xfff5faff, INK=0xff172b49, MUTED=0xff536681;
    public static final int BLUE=0xff2862c6, RED=0xffdb3e59, GREEN=0xff248b69;
    public static final int EDGE=0xff91abc7, SELECTED=0xffffd65a;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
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
        p.reset();p.setAntiAlias(true);p.setColor(PAPER);c.drawPaint(p);
        p.setShader(new LinearGradient(0,0,w,h,new int[]{0xffd8ecff,0xfff6fbff,0xffedf4ff,0xffbadde8},new float[]{0,.35f,.72f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,p);p.setShader(null);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        p.setStyle(Paint.Style.STROKE);
        for(int i=0;i<5;i++) {
            p.setColor(i%2==0?0x163178ca:0x1828adc3);p.setStrokeWidth(i==0?12:1);
            float r=Math.min(w,h)*(.57f+i*.12f);
            c.drawCircle(w*.94f,h*.90f,r,p);
        }
        p.setColor(0x1514528d);p.setStrokeWidth(.65f);
        for(int i=0;i<5;i++)c.drawLine(w*.65f+i*12,8,w*.65f+i*12+55,63,p);
        p.setStyle(Paint.Style.FILL);p.setColor(0xff24466d);
        c.drawRoundRect(3,3,8,h-3,2,2,p);c.drawRoundRect(w-8,3,w-3,h-3,2,2,p);
        p.setColor(RED);c.drawRoundRect(3,10,8,Math.min(h*.22f,55),2,2,p);
        p.setColor(0xff35b8d0);c.drawRoundRect(w-8,h-Math.min(h*.22f,55),w-3,h-10,2,2,p);
        p.setStyle(Paint.Style.STROKE);p.setColor(0xff839fba);p.setStrokeWidth(.8f);c.drawRoundRect(3,3,w-3,h-3,7,7,p);
        p.setStyle(Paint.Style.FILL);
    }
    public void panel(Canvas c,RectF box,int tint,boolean focused,boolean enabled,boolean pressed) {
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0x26395b8b);
        c.drawRoundRect(box.left,box.top+2,box.right,box.bottom+2,7,7,p);
        int base=enabled?mix(PAPER,tint,.16f):0xffdce5ef;
        p.setColor(Color.WHITE);
        p.setShader(new LinearGradient(box.left,box.top,box.left,box.bottom,
                new int[]{mix(base,Color.WHITE,.5f),base,mix(base,EDGE,.13f)},new float[]{0,.55f,1},Shader.TileMode.CLAMP));
        c.drawRoundRect(box,7,7,p);p.setShader(null);
        if(pressed){p.setColor(0x22485d75);c.drawRoundRect(box,7,7,p);}
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(focused?2.2f:1.1f);p.setColor(focused?RED:INK);c.drawRoundRect(box,7,7,p);
        p.setColor(focused?SELECTED:0xfffaffff);p.setStrokeWidth(.8f);
        c.drawRoundRect(box.left+2,box.top+2,box.right-2,box.bottom-2,5,5,p);p.setStyle(Paint.Style.FILL);
    }
}

package io.github.afsenovilla.ashdroid.ui;

import android.graphics.*;

/** Shared palette and surfaces for every launcher and touchscreen page. */
public final class KantoTheme {
    public static final int PAPER=0xfffff2d9, INK=0xff292d32, MUTED=0xff68634f;
    public static final int BLUE=0xff285c9c, RED=0xffb83c37, GREEN=0xff417339;
    public static final int EDGE=0xff9c8968, SELECTED=0xffe5bd50;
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
        p.setShader(new LinearGradient(0,0,w,h,new int[]{0x55ed8b70,0x00fff2d9,0x00578bd2,0x55578bd2},new float[]{0,.37f,.63f,1},Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,p);p.setShader(null);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        for(int row=0;row<h/39+1;row++)for(int col=0;col<w/47+1;col++) {
            float x=22+col*47+(row%2)*19,y=20+row*39;
            p.setColor(0x20a87554);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.8f);
            c.drawCircle(x,y,5.5f,p);c.drawLine(x-5,y,x+5,y,p);c.drawCircle(x,y,1.7f,p);
            p.setStyle(Paint.Style.FILL);p.setColor(0x1dc48351);for(int i=0;i<4;i++)c.drawCircle(x-13+i*8,y+12,.35f,p);
        }
        p.setStyle(Paint.Style.STROKE);p.setColor(INK);p.setStrokeWidth(1.2f);c.drawRoundRect(3,3,w-3,h-3,8,8,p);
        p.setStrokeWidth(.55f);c.drawRoundRect(6,6,w-6,h-6,6,6,p);p.setStyle(Paint.Style.FILL);
    }
    public void panel(Canvas c,RectF box,int tint,boolean focused,boolean enabled,boolean pressed) {
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0x247c5d3c);
        c.drawRoundRect(box.left,box.top+2,box.right,box.bottom+2,7,7,p);
        int base=enabled?mix(PAPER,tint,.15f):0xffe2dccf;
        p.setColor(Color.WHITE);
        p.setShader(new LinearGradient(box.left,box.top,box.left,box.bottom,
                new int[]{mix(base,Color.WHITE,.5f),base,mix(base,EDGE,.13f)},new float[]{0,.55f,1},Shader.TileMode.CLAMP));
        c.drawRoundRect(box,7,7,p);p.setShader(null);
        if(pressed){p.setColor(0x22485d75);c.drawRoundRect(box,7,7,p);}
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(focused?2.2f:1.1f);p.setColor(focused?RED:INK);c.drawRoundRect(box,7,7,p);
        p.setColor(focused?SELECTED:0xfffffcf0);p.setStrokeWidth(.8f);
        c.drawRoundRect(box.left+2,box.top+2,box.right-2,box.bottom-2,5,5,p);p.setStyle(Paint.Style.FILL);
    }
}

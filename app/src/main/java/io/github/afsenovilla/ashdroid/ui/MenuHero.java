package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/** Typographic console header: no pictures, characters or downloaded artwork. */
public final class MenuHero extends View {
  private final FusionChrome chrome=new FusionChrome();private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final RectF box=new RectF();private final String subtitle,version;private final float density;
  private final Typeface bold=Typeface.create("sans-serif-condensed",Typeface.BOLD), small=Typeface.create("sans-serif-medium",Typeface.NORMAL);
  public MenuHero(Context c,String subtitle,String version){super(c);this.subtitle=subtitle;this.version=version;density=c.getResources().getDisplayMetrics().density;setContentDescription("PokéFusionDS · "+subtitle+" · "+version);}
  private void text(Canvas c,String s,float x,float y,float size,int color,boolean strong){p.setTypeface(strong?bold:small);p.setTextSize(size);p.setColor(color);c.drawText(s,x,y,p);}
  @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(density,density);float w=getWidth()/density,h=getHeight()/density;long time=UiMotion.enabled()?SystemClock.uptimeMillis():0;
    box.set(1,1,w-1,h-4);chrome.panel(c,box,false,true,false,FusionChrome.MINT,time);
    c.save();c.clipRect(7,7,w-7,h-10);p.setColor(0x194ed3cc);p.setStrokeWidth(1);
    for(int i=0;i<7;i++)c.drawLine(w-115+i*15,10,w-185+i*15,h-10,p);
    chrome.crest(c,"POKEMON",w-42,h*.54f,99,0xff25475f);c.restore();
    p.setColor(FusionChrome.RED);c.drawRect(20,19,38,22,p);text(c,"DUAL SCREEN  /  RPG PLAYER",46,24,9,FusionChrome.EDGE,false);
    float title=Math.min(43,(w-56)/6.8f);text(c,"PokéFusion",20,30+title,title,FusionChrome.INK,true);
    float tx=Math.min(w-59,20+p.measureText("PokéFusion")+9);box.set(tx,36,tx+36,69);chrome.panel(c,box,true,true,false,FusionChrome.RED,time);text(c,"DS",tx+6,59,23,FusionChrome.INK,true);
    String label=subtitle.length()>39?subtitle.substring(0,38)+"…":subtitle;text(c,label,21,91,11,FusionChrome.MINT,true);
    text(c,"AYN THOR   •   "+version,21,h-17,9,FusionChrome.EDGE,false);
    p.setColor(FusionChrome.MINT);float start=UiMotion.enabled()?(time%3200)/3200f:0;
    c.drawRect(20,h-9,w-20,h-8,p);p.setColor(0xffe1fff8);c.drawRect(20+(w-62)*start,h-10,36+(w-62)*start,h-8,p);
    c.restore();if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
  }
}

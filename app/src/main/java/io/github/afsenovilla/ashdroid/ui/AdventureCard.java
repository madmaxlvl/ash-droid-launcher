package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/** Illustrated edition cover with real touch/controller focus and a visible primary action. */
public final class AdventureCard extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final PokemonTypography lettering;
    private final AnimeIcons icons=new AnimeIcons();
    private final CompanionArt companions=new CompanionArt();
    private final Typeface copy=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    private final String name,status,action;
    private final boolean ready,hoenn;
    private final float density;
    private final RectF r=new RectF();
    private final Path cut=new Path();
    private final ToonEffects comic=new ToonEffects();
    public AdventureCard(Context c,String name,String status,boolean ready) {
        super(c);this.name=name;this.status=status;this.ready=ready;hoenn=name.equals("HOENN");
        action=ready?"OPEN ADVENTURE":"SET UP GAME";lettering=new PokemonTypography(c);density=getResources().getDisplayMetrics().density;
        KantoArt.load(c);CompanionArt.load(c);setClickable(true);setFocusable(true);setMinimumHeight((int)(202*density));
        setContentDescription(name+". "+status+". "+action);
    }
    @Override protected void onMeasure(int width,int height) {
        setMeasuredDimension(resolveSize((int)(340*density),width),resolveSize((int)(202*density),height));
    }
    private void text(Canvas c,String text,float x,float y,float size,int color) {
        p.setShader(null);p.setTypeface(copy);p.setTextAlign(Paint.Align.LEFT);p.setTextSize(size);p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawText(text,x,y,p);
    }
    @Override protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);int save=canvas.save();canvas.scale(density,density);
        float w=getWidth()/density,h=getHeight()/density;long time=UiMotion.enabled()?SystemClock.uptimeMillis():0;
        int vivid=hoenn?0xff2ecbc1:0xffff6574,deep=hoenn?0xff1f81b1:0xffe84371;
        r.set(2,2,w-2,h-5);p.setStyle(Paint.Style.FILL);p.setColor(KantoTheme.INK);canvas.drawRoundRect(2,7,w-2,h,18,18,p);
        p.setColor(vivid);canvas.drawRoundRect(r,18,18,p);p.setShader(null);
        int clip=canvas.save();cut.reset();cut.addRoundRect(r,18,18,Path.Direction.CW);canvas.clipPath(cut);
        p.setStyle(Paint.Style.FILL);p.setColor(deep);canvas.drawRect(0,h*.49f,w,h,p);
        r.set(w*.59f,12,w-8,h-54);comic.dots(canvas,r,0x30ffffff,10);
        comic.burst(canvas,w*.79f,h*.39f,h*.35f,hoenn?0xffa9f4ee:0xffffda64,-12);
        p.setStyle(Paint.Style.FILL);p.setColor(0x29ffffff);
        cut.reset();cut.moveTo(w*.58f,0);cut.lineTo(w*.70f,0);cut.lineTo(w*.30f,h);cut.lineTo(w*.18f,h);cut.close();canvas.drawPath(cut,p);
        int art=canvas.save();r.set(w*.56f,25,w-9,h-55);canvas.clipRect(r);
        float size=Math.min(r.width(),r.height())*.88f;
        if(!companions.group(canvas,hoenn,r,time))icons.draw(canvas,hoenn?"POKEMON":"POKEDEX",r.centerX(),r.centerY(),size,true,time,255);
        canvas.restoreToCount(art);
        text(canvas,"INFINITE FUSION",18,27,10,0xfffffff6);
        lettering.label(canvas,name,new RectF(15,38,w*.57f,h*.58f),38,true,false);
        text(canvas,hoenn?"A new horizon awaits":"Your Kanto story begins",19,h*.64f,11,0xfff4faff);
        r.set(17,h-49,w-17,h-15);p.setColor(KantoTheme.INK);canvas.drawRoundRect(17,h-46,w-17,h-12,9,9,p);
        p.setColor(isPressed()?0xffeab536:0xffffd75b);canvas.drawRoundRect(r,9,9,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);p.setColor(KantoTheme.INK);canvas.drawRoundRect(r,9,9,p);p.setStyle(Paint.Style.FILL);
        text(canvas,action,28,h-27,12,0xff173253);
        p.setColor(0xff173253);cut.reset();cut.moveTo(w-37,h-40);cut.lineTo(w-29,h-32);cut.lineTo(w-37,h-24);cut.close();canvas.drawPath(cut,p);
        p.setColor(ready?0xff8ee8b8:0xffffdc93);canvas.drawCircle(22,h-59,2.5f,p);
        text(canvas,status,30,h-55.5f,9.5f,0xfff5fbff);
        canvas.restoreToCount(clip);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(isFocused()?3.5f:2.2f);p.setColor(isFocused()?KantoTheme.SELECTED:KantoTheme.INK);r.set(2,2,w-2,h-5);canvas.drawRoundRect(r,18,18,p);
        p.setColor(Color.WHITE);p.setStrokeWidth(1);canvas.drawRoundRect(5,5,w-5,h-8,15,15,p);
        p.setStyle(Paint.Style.FILL);canvas.restoreToCount(save);
        if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
    }
}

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
        setContentDescription("Pokémon Infinite Fusion"+(hoenn?" 2":"")+" — "+name+". "+status+". "+action);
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
        int vivid=hoenn?0xff0868f5:0xfff52240;
        r.set(2,2,w-2,h-5);p.setStyle(Paint.Style.FILL);p.setColor(KantoTheme.INK);canvas.drawRoundRect(2,6,w-2,h-1,15,15,p);
        p.setColor(KantoTheme.PAPER);canvas.drawRoundRect(r,15,15,p);
        int clip=canvas.save();cut.reset();cut.addRoundRect(r,15,15,Path.Direction.CW);canvas.clipPath(cut);
        p.setColor(vivid);canvas.drawRect(2,2,10,h-5,p);
        // Edition labels remain separate from artwork and from the action strip.
        lettering.label(canvas,"Pokémon",new RectF(20,11,w*.65f,42),26,true,false);
        text(canvas,hoenn?"INFINITE FUSION 2":"INFINITE FUSION",23,59,12,KantoTheme.INK);
        text(canvas,hoenn?"Hoenn":"Kanto",23,84,20,KantoTheme.INK);
        RectF artBox=new RectF(w*.64f,15,w-15,h-71);
        int art=canvas.save();canvas.clipRect(artBox);
        if(!companions.group(canvas,hoenn,artBox,time))icons.draw(canvas,"POKEMON",artBox.centerX(),artBox.centerY(),Math.min(artBox.width(),artBox.height())*.85f,true,time,255);
        canvas.restoreToCount(art);
        p.setColor(vivid);canvas.drawCircle(25,h-65,3,p);
        text(canvas,status,35,h-61,11,KantoTheme.INK);
        r.set(18,h-49,w-18,h-14);p.setColor(isPressed()?KantoTheme.mix(vivid,KantoTheme.INK,.23f):vivid);canvas.drawRoundRect(r,8,8,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setColor(KantoTheme.INK);canvas.drawRoundRect(r,8,8,p);p.setStyle(Paint.Style.FILL);
        p.setTypeface(copy);p.setTextSize(12);p.setColor(0xffffffff);canvas.drawText(action,29,h-27,p);
        cut.reset();cut.moveTo(w-39,h-39);cut.lineTo(w-31,h-31);cut.lineTo(w-39,h-23);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);canvas.drawPath(cut,p);p.setStyle(Paint.Style.FILL);
        canvas.restoreToCount(clip);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(isFocused()?3:1.7f);p.setColor(isFocused()?vivid:KantoTheme.INK);r.set(2,2,w-2,h-5);canvas.drawRoundRect(r,15,15,p);
        p.setStyle(Paint.Style.FILL);canvas.restoreToCount(save);
        if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
    }
}

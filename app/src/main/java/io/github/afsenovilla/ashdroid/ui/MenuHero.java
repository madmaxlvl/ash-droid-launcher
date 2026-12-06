package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/** Compact adventure identity, with readable copy and an illustrated Poké Ball. */
public final class MenuHero extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final PokemonTypography type;
    private final AnimeIcons art=new AnimeIcons();
    private final ToonEffects comic=new ToonEffects();
    private final String subtitle,version;
    private final float density;
    public MenuHero(Context c,String subtitle,String version) {
        super(c);this.subtitle=subtitle;this.version=version;density=getResources().getDisplayMetrics().density;
        type=new PokemonTypography(c);KantoArt.load(c);setContentDescription("PokéFusionDS. "+subtitle+". "+version);
    }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);int save=c.save();c.scale(density,density);float w=getWidth()/density,h=getHeight()/density;
        long time=UiMotion.enabled()?SystemClock.uptimeMillis():0;
        p.setColor(KantoTheme.INK);c.drawRoundRect(1,3,w-1,h,12,12,p);
        p.setColor(0xff246db8);c.drawRoundRect(1,1,w-1,h-4,12,12,p);p.setShader(null);
        int clip=c.save();Path shape=new Path();shape.addRoundRect(1,1,w-1,h-4,12,12,Path.Direction.CW);c.clipPath(shape);
        comic.dots(c,new RectF(w*.70f,6,w-4,h-9),0x33ffffff,9);comic.burst(c,w-44,h*.44f,h*.37f,0xffffd34a,-12);c.restoreToCount(clip);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);p.setColor(KantoTheme.INK);c.drawRoundRect(1,1,w-1,h-4,12,12,p);p.setStyle(Paint.Style.FILL);
        p.setColor(0xffff586d);c.drawRoundRect(1,13,6,h-16,2,2,p);
        float right=Math.max(120,w-90);
        float titleRight=Math.min(right-26,248);
        type.label(c,"PokéFusion",new RectF(15,8,titleRight,h-26),Math.min(36,h*.47f),true,false);
        p.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));p.setTextSize(12);p.setColor(0xff86e6ef);c.drawText("DS",titleRight+8,h*.53f,p);
        p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(9);p.setColor(0xffe8f4ff);
        String shown=subtitle;
        while(p.measureText(shown)>right-20&&shown.length()>4)shown=shown.substring(0,shown.length()-2)+"…";
        c.drawText(shown,19,h-13,p);
        art.draw(c,"POKEMON",w-44,h*.44f,Math.min(58,h*.78f),true,time,255);
        p.setTextSize(8);p.setColor(0xffc0d3ec);c.drawText(version,w-65,h-10,p);
        c.restoreToCount(save);
        if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&UiMotion.enabled())postInvalidateDelayed(UiMotion.interval());
    }
}

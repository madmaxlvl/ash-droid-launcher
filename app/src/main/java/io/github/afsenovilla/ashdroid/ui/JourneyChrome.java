package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;

/** One presentation for preparation and runtime handoff; no fabricated percentage. */
public final class JourneyChrome {
    private final KantoTheme theme=new KantoTheme();
    private final AnimeIcons art=new AnimeIcons();
    private final OrbitChrome orbit=new OrbitChrome();
    private final PokemonTypography type;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    public JourneyChrome(Context context){KantoArt.load(context);type=new PokemonTypography(context);}
    public void draw(Canvas c,float w,float h,String stage,long elapsed,long time,boolean waiting) {
        theme.background(c,w,h);
        float radius=Math.max(24,Math.min(w*.23f,(h-95)*.40f)),cy=h*.40f;
        orbit.draw(c,w/2,cy,radius,time);art.draw(c,"POKEMON",w/2,cy,radius*1.52f,true,time,255);
        float titleTop=cy+radius+12;
        type.label(c,waiting?"Please wait":"Loading",new RectF(20,titleTop,w-20,Math.min(titleTop+32,h-53)),22,true,false);
        String message=stage.isEmpty()?"Waiting for the game to respond":stage;
        paint.setTypeface(Typeface.DEFAULT);paint.setTextAlign(Paint.Align.CENTER);paint.setColor(KantoTheme.INK);
        paint.setTextSize(12);float measure=paint.measureText(message);if(measure>w-38)paint.setTextSize(12*(w-38)/measure);
        c.drawText(message,w/2,h-35,paint);
        paint.setColor(KantoTheme.MUTED);paint.setTextSize(9);c.drawText("Elapsed "+Math.max(0,elapsed/1000)+"s",w/2,h-16,paint);
    }
}

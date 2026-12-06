package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;

/** One presentation for preparation and runtime handoff; no fabricated percentage. */
public final class JourneyChrome {
    private final KantoMenu menu;
    private final PokemonTypography type;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final String[] IDS={"POKEDEX","SAVE","OPTIONS","MENU"};
    private static final String[] NAMES={"Files","Saves","Display","Menus"};
    public JourneyChrome(Context context){KantoArt.load(context);menu=new KantoMenu(context);type=new PokemonTypography(context);}
    public void draw(Canvas c,float w,float h,String stage,long elapsed,long time,boolean waiting) {
        menu.background(c,w,h);
        float wheelHeight=Math.max(110,h-57);
        KantoMenu.Geometry g=menu.choices(w,wheelHeight,4);menu.base(c,g,time);
        String lower=stage.toLowerCase(java.util.Locale.ROOT);
        int current=lower.contains("save")||lower.contains("backup")?1:
            lower.contains("display")||lower.contains("graphic")||lower.contains("audio")||lower.contains("control")?2:
            lower.contains("menu")||lower.contains("integration")||lower.contains("adapter")?3:0;
        for(int i=0;i<4;i++) {
            KantoMenu.Segment s=g.choices.get(i);
            menu.button(c,s,IDS[i],NAMES[i],true,!waiting&&i==current,false,time);
            menu.label(c,s,IDS[i],NAMES[i],true,!waiting&&i==current);
        }
        menu.emblem(c,g,waiting?"Waiting":"Loading",time);
        String message=stage.isEmpty()?"Waiting for the game to respond":stage;
        type.label(c,message,new RectF(18,wheelHeight+1,w-18,wheelHeight+29),14,true,true);
        paint.setTypeface(Typeface.DEFAULT_BOLD);paint.setTextAlign(Paint.Align.CENTER);paint.setColor(KantoTheme.MUTED);
        paint.setTextSize(9);c.drawText("Elapsed "+Math.max(0,elapsed/1000)+"s · live startup stage",w/2,h-12,paint);
    }
}

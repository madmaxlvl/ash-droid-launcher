package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Isolated menu cards: artwork and labels always occupy separate clipped areas. */
public final class KantoMenu {
    public static final int CREAM=KantoTheme.PAPER, INK=KantoTheme.INK;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final KantoTheme theme=new KantoTheme();
    private final AnimeIcons icons=new AnimeIcons();
    private final PokemonTypography type;
    private Geometry cached;

    public KantoMenu(Context context){type=new PokemonTypography(context);}

    public static final class Segment {
        public final RectF bounds, artworkBounds, labelBounds;
        public final float focusX,focusY,width;
        Segment(RectF box){
            bounds=new RectF(box);focusX=box.centerX();focusY=box.centerY();width=box.width();
            float labelHeight=Math.min(29,box.height()*.34f);
            labelBounds=new RectF(box.left+5,box.bottom-labelHeight-3,box.right-5,box.bottom-3);
            artworkBounds=new RectF(box.left+5,box.top+5,box.right-5,labelBounds.top-3);
        }
        public boolean contains(float x,float y){return bounds.contains(x,y);}
    }

    public static final class Geometry {
        final float w,h;
        public final Map<String,Segment> field=new LinkedHashMap<>(),battle=new LinkedHashMap<>();
        Geometry(float width,float height){
            w=width;h=height;
            field.put("POKEMON",cell(1,1));
            field.put("POKEDEX",cell(0,0));field.put("BAG",cell(1,0));
            field.put("APP_OPTIONS",cell(0,2));field.put("MENU",cell(1,2));
            field.put("PLAYER",cell(2,0));field.put("SAVE",cell(0,1));
            field.put("OPTIONS",cell(2,2));field.put("QUESTS",cell(2,1));
            battle.put("FIGHT",cell(1,1));battle.put("BAG",cell(0,1));
            battle.put("POKEMON",cell(2,1));battle.put("INFO",cell(1,0));battle.put("RUN",cell(1,2));
        }
        private Segment cell(int col,int row){
            float margin=12,gap=7,cw=(w-margin*2-gap*2)/3,ch=(h-margin*2-gap*2)/3;
            float x=margin+col*(cw+gap),y=margin+row*(ch+gap);
            return new Segment(new RectF(x,y,x+cw,y+ch));
        }
    }
    public Geometry layout(float w,float h){
        if(cached==null||cached.w!=w||cached.h!=h)cached=new Geometry(w,h);
        return cached;
    }
    public void background(Canvas c,float w,float h){theme.background(c,w,h);}
    public static int color(String id){
        switch(id){
            case "POKEDEX":case "FIGHT":return 0xffe86658;
            case "BAG":return 0xffe9c359;
            case "PLAYER":return 0xffa9c4db;
            case "SAVE":case "POKEMON":return 0xff9bc971;
            case "QUESTS":return 0xffdcaf61;
            case "INFO":return 0xff9dc2e5;
            case "RUN":return 0xffdd9c77;
            default:return 0xff88add9;
        }
    }
    public void button(Canvas c,Segment s,String id,String label,boolean enabled,boolean focus,boolean pressed,long time){
        theme.panel(c,s.bounds,color(id),focus,enabled,pressed);
        int save=c.save();c.clipRect(s.artworkBounds);
        float size=Math.min(s.artworkBounds.width(),s.artworkBounds.height())*.95f;
        icons.draw(c,id.equals("OPTIONS")?"GAME_OPTIONS":id,s.artworkBounds.centerX(),s.artworkBounds.centerY(),size,enabled,time,255);
        c.restoreToCount(save);
    }
    public void label(Canvas c,Segment s,String id,String label,boolean enabled,boolean focus){
        int save=c.save();c.clipRect(s.labelBounds);
        type.label(c,label,s.labelBounds,Math.min(15,s.labelBounds.height()*.62f),enabled,false);
        c.restoreToCount(save);
    }
    public void plaque(Canvas c,RectF box,int color,boolean focus){theme.panel(c,box,color,focus,true,false);}
    public void dialog(Canvas c,RectF box){
        paint.setColor(0x990d1724);c.drawPaint(paint);theme.panel(c,box,CREAM,false,true,false);
    }
}

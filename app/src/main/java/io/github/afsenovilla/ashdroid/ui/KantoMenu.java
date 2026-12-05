package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Circular menus with curved touch paths and separate, fully contained art/labels. */
public final class KantoMenu {
    public static final int CREAM=KantoTheme.PAPER, INK=KantoTheme.INK;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final KantoTheme theme=new KantoTheme();
    private final AnimeIcons icons=new AnimeIcons();
    private final PokemonTypography type;
    private Geometry cached;

    public KantoMenu(Context context){type=new PokemonTypography(context);}

    public static final class Segment {
        public final Path path;
        public final RectF bounds, artworkBounds, labelBounds;
        public final float focusX,focusY,width;
        private final Region region=new Region();
        Segment(Path shape,float x,float y,float desiredWidth,float desiredHeight){
            path=new Path(shape);bounds=new RectF();path.computeBounds(bounds,true);
            focusX=x;focusY=y;
            Path scaled=new Path(path);Matrix matrix=new Matrix();matrix.setScale(4,4);scaled.transform(matrix);
            region.setPath(scaled,new Region((int)Math.floor(bounds.left*4)-2,(int)Math.floor(bounds.top*4)-2,
                    (int)Math.ceil(bounds.right*4)+2,(int)Math.ceil(bounds.bottom*4)+2));
            RectF box=new RectF();float factor=1;
            do {box.set(x-desiredWidth*factor/2,y-desiredHeight*factor/2,x+desiredWidth*factor/2,y+desiredHeight*factor/2);factor*=.94f;}
            while(!containsBox(box)&&factor>.05f);
            box.inset(2,2);width=box.width();
            float labelHeight=Math.min(25,box.height()*.43f);
            labelBounds=new RectF(box.left,box.bottom-labelHeight,box.right,box.bottom);
            artworkBounds=new RectF(box.left,box.top,box.right,labelBounds.top-2);
        }
        public boolean containsBox(RectF box){
            Path outside=new Path();outside.addRect(box,Path.Direction.CW);
            return outside.op(path,Path.Op.DIFFERENCE)&&outside.isEmpty();
        }
        public boolean contains(float x,float y){
            return region.contains((int)Math.floor(x*4),(int)Math.floor(y*4));
        }
    }

    public static final class Geometry {
        final float w,h;
        public final float cx,cy,radius;
        public final Map<String,Segment> field=new LinkedHashMap<>(),battle=new LinkedHashMap<>();
        Geometry(float width,float height){
            w=width;h=height;cx=w/2;cy=h/2;radius=Math.min(w,h)/2-12;
            field.put("POKEMON",center());
            field.put("POKEDEX",sector(270,42,true));field.put("BAG",sector(225,42,true));
            field.put("APP_OPTIONS",sector(180,42,true));field.put("MENU",sector(135,42,true));
            field.put("PLAYER",sector(315,42,true));field.put("SAVE",sector(0,42,true));
            field.put("OPTIONS",sector(90,42,true));field.put("QUESTS",sector(45,42,true));
            battle.put("FIGHT",center());battle.put("BAG",sector(180,86,false));
            battle.put("POKEMON",sector(0,86,false));battle.put("INFO",sector(270,86,false));battle.put("RUN",sector(90,86,false));
        }
        private Segment center(){
            Path shape=new Path();float r=radius*.34f;shape.addCircle(cx,cy,r,Path.Direction.CW);
            return new Segment(shape,cx,cy,r*1.42f,r*1.42f);
        }
        private Segment sector(float angle,float sweep,boolean field){
            RingSegment ring=new RingSegment(cx,cy,radius*.41f,radius,radius,angle-sweep/2,sweep);
            return new Segment(ring.path,ring.focusX,ring.focusY,radius*(field?.60f:.84f),radius*(field?.56f:.70f));
        }
    }
    public Geometry layout(float w,float h){
        if(cached==null||cached.w!=w||cached.h!=h)cached=new Geometry(w,h);
        return cached;
    }
    public void background(Canvas c,float w,float h){theme.background(c,w,h);}
    public void base(Canvas c,Geometry g){
        paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setColor(CREAM);c.drawCircle(g.cx,g.cy,g.radius+2,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.2f);paint.setColor(INK);c.drawCircle(g.cx,g.cy,g.radius+2,paint);
        paint.setStrokeWidth(2);paint.setColor(KantoTheme.RED);
        c.drawArc(g.cx-g.radius-1,g.cy-g.radius-1,g.cx+g.radius+1,g.cy+g.radius+1,180,180,false,paint);
        paint.setStyle(Paint.Style.FILL);
    }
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
    public void surface(Canvas c,Segment s,String id,boolean enabled,boolean focus,boolean pressed){
        int tint=enabled?color(id):0xffbeb8ad;
        paint.setColor(Color.WHITE);paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(s.bounds.left,s.bounds.top,s.bounds.left,s.bounds.bottom,
                new int[]{KantoTheme.mix(CREAM,tint,.18f),KantoTheme.mix(CREAM,tint,.42f)},null,Shader.TileMode.CLAMP));
        c.drawPath(s.path,paint);paint.setShader(null);
        if(pressed){paint.setColor(0x22485d75);c.drawPath(s.path,paint);}
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(3);paint.setColor(0xfffffcf0);c.drawPath(s.path,paint);
        paint.setStrokeWidth(focus?2:1);paint.setColor(focus?KantoTheme.RED:INK);c.drawPath(s.path,paint);
        paint.setStyle(Paint.Style.FILL);
    }
    public void button(Canvas c,Segment s,String id,String label,boolean enabled,boolean focus,boolean pressed,long time){
        surface(c,s,id,enabled,focus,pressed);
        int save=c.save();c.clipPath(s.path);c.clipRect(s.artworkBounds);
        float size=Math.min(s.artworkBounds.width(),s.artworkBounds.height())*.95f;
        icons.draw(c,id.equals("OPTIONS")?"GAME_OPTIONS":id,s.artworkBounds.centerX(),s.artworkBounds.centerY(),size,enabled,time,255);
        c.restoreToCount(save);
    }
    public void label(Canvas c,Segment s,String id,String label,boolean enabled,boolean focus){
        int save=c.save();c.clipPath(s.path);c.clipRect(s.labelBounds);
        type.label(c,label,s.labelBounds,Math.min(15,s.labelBounds.height()*.66f),enabled,true);
        c.restoreToCount(save);
    }
    public void plaque(Canvas c,RectF box,int color,boolean focus){theme.panel(c,box,color,focus,true,false);}
    public void dialog(Canvas c,RectF box){
        paint.setColor(0x990d1724);c.drawPaint(paint);theme.panel(c,box,CREAM,false,true,false);
    }
}

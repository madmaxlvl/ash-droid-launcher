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
    private final Path glint=new Path();
    private final ToonEffects comic=new ToonEffects();
    private Geometry cached;
    private Geometry choiceCached;

    public KantoMenu(Context context){
        type=new PokemonTypography(context);
        paint.setStrokeJoin(Paint.Join.ROUND);paint.setStrokeCap(Paint.Cap.ROUND);
    }

    public static final class Segment {
        public final Path path;
        public final RectF bounds, artworkBounds, labelBounds;
        public final float focusX,focusY,width;
        private final Region region=new Region();
        private Shader face,disabledFace;
        private int faceTint;
        private float focusFrom,focusTo;
        private long focusChanged;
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
            // Give the illustration its own larger square; the caption remains fixed below it.
            float side=Math.min(bounds.width()*.65f,bounds.height()*.58f);
            RectF art=new RectF();
            while(side>4) {
                art.set(x-side/2,labelBounds.top-3-side,x+side/2,labelBounds.top-3);
                if(containsBox(art)){artworkBounds.set(art);break;}
                side*=.94f;
            }
        }
        public boolean containsBox(RectF box){
            Path outside=new Path();outside.addRect(box,Path.Direction.CW);
            return outside.op(path,Path.Op.DIFFERENCE)&&outside.isEmpty();
        }
        public boolean contains(float x,float y){
            return region.contains((int)Math.floor(x*4),(int)Math.floor(y*4));
        }
        float selection(boolean focused,long time) {
            float target=focused?1:0;
            if(time<=0||!UiMotion.enabled()){focusFrom=focusTo=target;focusChanged=time;return target;}
            float t=Math.max(0,Math.min(1,(time-focusChanged)/180f));
            float current=focusFrom+(focusTo-focusFrom)*(1-(1-t)*(1-t));
            if(target!=focusTo){focusFrom=current;focusTo=target;focusChanged=time;}
            return current;
        }
    }

    public static final class Geometry {
        final float w,h;
        public final float cx,cy,radius;
        public final Segment hub;
        public final java.util.List<Segment> choices=new java.util.ArrayList<>();
        public final Map<String,Segment> field=new LinkedHashMap<>(),battle=new LinkedHashMap<>();
        Geometry(float width,float height){this(width,height,-1);}
        Geometry(float width,float height,int count){
            w=width;h=height;cx=w/2;cy=h/2;radius=Math.min(w,h)/2-12;
            hub=center();
            if(count>=0) {
                for(int i=0;i<count;i++)choices.add(sector(270+360f*i/count,360f/count-4,count>4));
                return;
            }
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
    public Geometry choices(float w,float h,int count) {
        if(count<1||count>6)throw new IllegalArgumentException("A wheel page needs 1–6 choices");
        if(choiceCached==null||choiceCached.w!=w||choiceCached.h!=h||choiceCached.choices.size()!=count)
            choiceCached=new Geometry(w,h,count);
        return choiceCached;
    }
    public void emblem(Canvas c,Geometry g,String caption,long time) {
        button(c,g.hub,"POKEMON",caption,true,false,false,time);
        if(!caption.isEmpty())label(c,g.hub,"POKEMON",caption,true,false);
    }
    public void background(Canvas c,float w,float h){theme.background(c,w,h);}
    public void base(Canvas c,Geometry g){base(c,g,0);}
    public void base(Canvas c,Geometry g,long time){
        paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setColor(0x357e6240);
        c.drawCircle(g.cx,g.cy+3,g.radius+7,paint);
        paint.setColor(0xff1b375b);c.drawCircle(g.cx,g.cy,g.radius+6,paint);
        paint.setColor(0xffffcc45);c.drawCircle(g.cx,g.cy,g.radius+4.8f,paint);
        paint.setColor(CREAM);c.drawCircle(g.cx,g.cy,g.radius+2.3f,paint);
        paint.setColor(0xff2b4e79);c.drawCircle(g.cx,g.cy,g.radius*.405f,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(1.5f);paint.setColor(0xfffffcf0);circle(c,g,g.radius+4.4f);
        paint.setStrokeWidth(2.3f);paint.setColor(KantoTheme.RED);arc(c,g,g.radius+1.1f,183,174);
        paint.setColor(0xff466f99);arc(c,g,g.radius+1.1f,3,174);
        for(int i=0;i<32;i++) {
            double angle=i*Math.PI/16;float r=g.radius*.375f;
            paint.setStrokeWidth(.7f);paint.setColor(i%4==0?0xffaed8ee:0x7799c5e1);
            c.drawLine(g.cx+(float)Math.cos(angle)*(r-1),g.cy+(float)Math.sin(angle)*(r-1),
                    g.cx+(float)Math.cos(angle)*(r+1),g.cy+(float)Math.sin(angle)*(r+1),paint);
        }
        float amount=time>0&&UiMotion.enabled()?UiMotion.amount():0;
        if(amount>0) {
            float angle=(time%14000)/14000f*360;
            for(int i=0;i<3;i++) {
                int tint=i==0?0xffffeab1:i==1?0xff86cce3:0xfff1a280;
                paint.setColor(tint);paint.setAlpha((int)(amount*205));paint.setStrokeWidth(1.5f);
                arc(c,g,g.radius+4.4f,angle+i*120,18);
                paint.setStrokeWidth(1.2f);arc(c,g,g.radius*.375f,-angle+i*120,27);
                double radians=Math.toRadians(angle+i*120+18);
                paint.setStyle(Paint.Style.FILL);
                c.drawCircle(g.cx+(float)Math.cos(radians)*(g.radius+4.4f),g.cy+(float)Math.sin(radians)*(g.radius+4.4f),1.3f,paint);
                paint.setStyle(Paint.Style.STROKE);
            }
        }
        paint.setAlpha(255);paint.setStyle(Paint.Style.FILL);
    }
    private void circle(Canvas c,Geometry g,float radius){c.drawCircle(g.cx,g.cy,radius,paint);}
    private void arc(Canvas c,Geometry g,float radius,float start,float sweep){
        c.drawArc(g.cx-radius,g.cy-radius,g.cx+radius,g.cy+radius,start,sweep,false,paint);
    }
    /** Distinct saturated hues on each menu; captions keep their own opaque paper. */
    public static int color(String id){
        switch(id){
            case "POKEMON":return 0xff00d65a;
            case "POKEDEX":case "FIGHT":return 0xfff52240;
            case "BAG":return 0xffffba00;
            case "PLAYER":return 0xff0868f5;
            case "SAVE":return 0xff00d7d2;
            case "APP_OPTIONS":return 0xff7b2bf3;
            case "MENU":return 0xffff6900;
            case "OPTIONS":case "GAME_OPTIONS":return 0xffee15a6;
            case "QUESTS":return 0xffa5d800;
            case "INFO":return 0xff149eea;
            case "RUN":return 0xff8c27eb;
            default:return 0xff217bf1;
        }
    }
    public void surface(Canvas c,Segment s,String id,boolean enabled,boolean focus,boolean pressed){
        surface(c,s,id,enabled,focus,pressed,0);
    }
    private void surface(Canvas c,Segment s,String id,boolean enabled,boolean focus,boolean pressed,long time){
        if(s.face==null||s.faceTint!=color(id)) {
            s.faceTint=color(id);
            s.face=new LinearGradient(s.bounds.left,s.bounds.top,s.bounds.left,s.bounds.bottom,
                    new int[]{KantoTheme.mix(Color.WHITE,s.faceTint,.93f),s.faceTint,KantoTheme.mix(s.faceTint,0xff183052,.18f)},
                    new float[]{0,.74f,1},Shader.TileMode.CLAMP);
            s.disabledFace=new LinearGradient(s.bounds.left,s.bounds.top,s.bounds.left,s.bounds.bottom,0xffe7e0d1,0xffbcb4a6,Shader.TileMode.CLAMP);
        }
        paint.setColor(Color.WHITE);paint.setStyle(Paint.Style.FILL);
        paint.setShader(enabled?s.face:s.disabledFace);
        c.drawPath(s.path,paint);paint.setShader(null);
        int save=c.save();c.clipPath(s.path);
        // Comic halftone and action accents have their own region above the fixed label.
        int artClip=c.save();c.clipRect(s.artworkBounds);
        comic.dots(c,s.artworkBounds,enabled?0x24703f59:0x2081898d,7);
        c.restoreToCount(artClip);
        paint.setColor(enabled?0xfffffff6:0xffd8e2ed);
        c.drawRoundRect(s.labelBounds.left-3,s.labelBounds.top-1,s.labelBounds.right+3,s.labelBounds.bottom+2,4,4,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setColor(INK);paint.setStrokeWidth(1.1f);
        c.drawRoundRect(s.labelBounds.left-3,s.labelBounds.top-1,s.labelBounds.right+3,s.labelBounds.bottom+2,4,4,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(5);paint.setColor(0x44805b35);c.drawPath(s.path,paint);
        c.restoreToCount(save);
        if(pressed){paint.setStyle(Paint.Style.FILL);paint.setColor(0x22485d75);c.drawPath(s.path,paint);}
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(4.5f);paint.setColor(0xfffffff6);c.drawPath(s.path,paint);
        paint.setStrokeWidth(focus?2.6f:1.65f);paint.setColor(focus&&enabled?KantoTheme.RED:INK);c.drawPath(s.path,paint);
        float selection=s.selection((focus||pressed)&&enabled,time);
        if(selection>0) {
            float breathe=time>0&&UiMotion.enabled()?(float)Math.sin(time/240.0)*UiMotion.amount():0;
            save=c.save();c.clipPath(s.path);paint.setStrokeWidth(5.2f+breathe*.65f);
            paint.setColor(0xffffdd78);paint.setAlpha((int)(selection*215));c.drawPath(s.path,paint);c.restoreToCount(save);
        }
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
    }
    public void button(Canvas c,Segment s,String id,String label,boolean enabled,boolean focus,boolean pressed,long time){
        button(c,s,id,label,enabled,focus,pressed,time,id);
    }
    public void button(Canvas c,Segment s,String id,String label,boolean enabled,boolean focus,boolean pressed,long time,String artwork){
        surface(c,s,id,enabled,focus,pressed,time);
        int save=c.save();c.clipPath(s.path);c.clipRect(s.artworkBounds);
        if(pressed)c.scale(.94f,.94f,s.artworkBounds.centerX(),s.artworkBounds.centerY());
        float size=Math.min(s.artworkBounds.width(),s.artworkBounds.height())*.95f;
        icons.draw(c,artwork.equals("OPTIONS")?"GAME_OPTIONS":artwork,s.artworkBounds.centerX(),s.artworkBounds.centerY(),size,enabled,time,255);
        if(enabled&&time>0&&UiMotion.enabled()) {
            float phase=((time+Math.abs((long)id.hashCode())%3200)%4800)/4800f;
            if(phase<.24f) {
                float x=s.artworkBounds.left+(phase/.24f)*(s.artworkBounds.width()+22)-11;
                float y=s.artworkBounds.centerY(),height=s.artworkBounds.height();
                glint.reset();glint.moveTo(x-height*.23f-4,y-height/2);glint.lineTo(x-height*.23f+4,y-height/2);
                glint.lineTo(x+height*.23f+4,y+height/2);glint.lineTo(x+height*.23f-4,y+height/2);glint.close();
                paint.setColor(0xfffff6d5);paint.setAlpha((int)(42*UiMotion.amount()));c.drawPath(glint,paint);paint.setAlpha(255);
            }
        }
        c.restoreToCount(save);
    }
    public void label(Canvas c,Segment s,String id,String label,boolean enabled,boolean focus){
        int save=c.save();c.clipPath(s.path);c.clipRect(s.labelBounds);
        type.label(c,label,s.labelBounds,Math.min(15,s.labelBounds.height()*.66f),enabled,true);
        c.restoreToCount(save);
    }
    public void feedback(Canvas c,Segment s,float progress) {
        if(progress<0||progress>=1||!UiMotion.enabled())return;
        int save=c.save();c.clipPath(s.path);c.clipRect(s.artworkBounds);
        paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f);
        paint.setColor(0xfffff0ac);paint.setAlpha((int)((1-progress)*150*UiMotion.amount()));
        float radius=Math.max(s.artworkBounds.width(),s.artworkBounds.height())*.7f*progress;
        c.drawCircle(s.artworkBounds.centerX(),s.artworkBounds.centerY(),radius,paint);
        paint.setAlpha(255);paint.setStyle(Paint.Style.FILL);c.restoreToCount(save);
    }
    public void opening(Canvas c,Geometry g,long elapsed) {
        if(elapsed<0||elapsed>=600||!UiMotion.enabled())return;
        float progress=elapsed/600f;
        paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);
        paint.setColor(0xffffefbd);paint.setAlpha((int)(Math.sin(progress*Math.PI)*200*UiMotion.amount()));
        arc(c,g,g.radius+4.4f,-90+progress*300,50);
        arc(c,g,g.radius*.375f,90-progress*300,50);
        paint.setAlpha(255);paint.setStyle(Paint.Style.FILL);
    }
    public void plaque(Canvas c,RectF box,int color,boolean focus){theme.panel(c,box,color,focus,true,false);}
    public void dialog(Canvas c,RectF box){
        paint.setColor(0x990d1724);c.drawPaint(paint);theme.panel(c,box,CREAM,false,true,false);
    }
}

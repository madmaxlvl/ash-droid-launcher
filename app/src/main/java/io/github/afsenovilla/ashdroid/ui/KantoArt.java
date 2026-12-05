package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import java.io.IOException;
import java.io.InputStream;

/** Detailed illustrated atlas, with runtime motion and a native vector fallback. */
public final class KantoArt {
    private static Bitmap atlas;
    private static boolean attempted;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Rect source=new Rect();
    private final RectF target=new RectF();
    private final IconMotion motion=new IconMotion();
    private final Path sparkle=new Path();
    private static final ColorMatrixColorFilter GRAY;
    static {ColorMatrix matrix=new ColorMatrix();matrix.setSaturation(0);GRAY=new ColorMatrixColorFilter(matrix);}
    public static synchronized void load(Context context) {
        if(attempted)return;attempted=true;
        try(InputStream in=context.getAssets().open("ui/kanto-icons.png")){atlas=BitmapFactory.decodeStream(in);}
        catch(IOException|RuntimeException ignored){atlas=null;}
    }
    private int slot(String id) {
        switch(id){case "POKEDEX":return 0;case "BAG":return 1;case "PLAYER":return 2;case "SAVE":return 3;
            case "OPTIONS":case "APP_OPTIONS":return 4;case "MENU":return 5;case "GAME_OPTIONS":return 6;
            case "QUESTS":return 7;case "POKEMON":return 8;case "FIGHT":return 9;case "RUN":return 10;case "INFO":return 11;default:return -1;}
    }
    public boolean draw(Canvas c,String id,float x,float y,float size,boolean enabled,long time,int alpha) {
        int slot=slot(id);if(atlas==null||slot<0||size<=0)return false;
        int cellW=atlas.getWidth()/4,cellH=atlas.getHeight()/3;
        source.set(slot%4*cellW,slot/4*cellH,(slot%4+1)*cellW,(slot/4+1)*cellH);
        // Reserve room for the action so illustrated edges stay inside their button.
        float artSize=size*.94f;
        target.set(x-artSize/2,y-artSize/2,x+artSize/2,y+artSize/2);
        int save=c.save();
        motion.sample(id,time,enabled&&UiMotion.enabled()?UiMotion.amount():0);
        c.translate(motion.x*size,motion.y*size);
        c.rotate(motion.rotation,x,y);c.scale(motion.scale,motion.scale,x,y);
        p.setColorFilter(enabled?null:GRAY);p.setAlpha(enabled?alpha:alpha*145/255);
        c.drawBitmap(atlas,source,target,p);p.setAlpha(255);p.setColorFilter(null);
        if(motion.flare>0) {
            if(id.equals("RUN")) {
                p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(size*.018f);
                p.setColor(0xfff3c75a);p.setAlpha((int)(motion.flare*alpha*.8f));
                for(int line=0;line<3;line++)c.drawLine(x+size*.24f,y+size*(.04f+line*.09f),x+size*(.42f-line*.04f),y+size*(.04f+line*.09f),p);
            } else {
                float sx=x+size*(id.equals("FIGHT")?0:.24f),sy=y-size*(id.equals("FIGHT")?.12f:.25f);
                float r=size*(id.equals("FIGHT")?.13f:.07f)*motion.flare;
                sparkle.reset();sparkle.moveTo(sx,sy-r);sparkle.lineTo(sx+r*.25f,sy-r*.25f);
                sparkle.lineTo(sx+r,sy);sparkle.lineTo(sx+r*.25f,sy+r*.25f);
                sparkle.lineTo(sx,sy+r);sparkle.lineTo(sx-r*.25f,sy+r*.25f);
                sparkle.lineTo(sx-r,sy);sparkle.lineTo(sx-r*.25f,sy-r*.25f);sparkle.close();
                p.setStyle(Paint.Style.FILL);p.setColor(0xffffe18b);p.setAlpha((int)(motion.flare*alpha));c.drawPath(sparkle,p);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(size*.009f);p.setColor(0xffab7136);c.drawPath(sparkle,p);
            }
        }
        p.setStyle(Paint.Style.FILL);p.setAlpha(255);c.restoreToCount(save);return true;
    }
}

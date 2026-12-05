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
        target.set(x-size/2,y-size/2,x+size/2,y+size/2);
        int save=c.save();
        if(enabled&&time>0&&UiMotion.enabled()) {
            float wave=(float)Math.sin(time/600.0)*UiMotion.amount();
            if(id.equals("POKEMON"))c.rotate(wave*7,x,y);
            else if(id.equals("RUN")){c.translate(wave*size*.025f,-Math.abs(wave)*size*.025f);c.rotate(-wave*3,x,y);}
            else if(id.equals("FIGHT")){float scale=1+Math.abs(wave)*.035f;c.scale(scale,scale,x,y);}
            else {c.translate(0,-Math.abs(wave)*size*.018f);c.rotate(wave*1.5f,x,y);}
        }
        p.setColorFilter(enabled?null:GRAY);p.setAlpha(enabled?alpha:alpha*145/255);
        c.drawBitmap(atlas,source,target,p);p.setAlpha(255);p.setColorFilter(null);c.restoreToCount(save);return true;
    }
}

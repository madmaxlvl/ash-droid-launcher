package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.*;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Unmodified, credited character artwork with small independent presentation actions. */
public final class CompanionArt {
    private static final Map<Integer,Bitmap> IMAGES=new HashMap<>();
    private static boolean loaded;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final RectF target=new RectF();
    private static final ColorFilter STICKER=new PorterDuffColorFilter(Color.WHITE,PorterDuff.Mode.SRC_IN);
    public static synchronized void load(Context c) {
        if(loaded)return;loaded=true;
        for(int id:new int[]{1,4,7,252,255,258})try(InputStream in=c.getAssets().open("ui/companions/"+id+".png")) {
            Bitmap b=BitmapFactory.decodeStream(in);if(b!=null&&b.getWidth()<=512&&b.getHeight()<=512)IMAGES.put(id,b);
        }catch(Exception ignored){}
    }
    public boolean group(Canvas c,boolean hoenn,RectF bounds,long time) {
        int leaf=hoenn?252:1,fire=hoenn?255:4,water=hoenn?258:7;
        if(!IMAGES.containsKey(leaf)||!IMAGES.containsKey(fire)||!IMAGES.containsKey(water))return false;
        int save=c.save();c.clipRect(bounds);
        float side=Math.min(bounds.width(),bounds.height()),cx=bounds.centerX(),cy=bounds.centerY();
        p.setColor(0x25202e54);c.drawOval(cx-side*.4f,cy+side*.32f,cx+side*.4f,cy+side*.42f,p);
        character(c,leaf,cx-side*.24f,cy-side*.08f,side*.64f,time,0);
        character(c,water,cx+side*.24f,cy,side*.64f,time,700);
        character(c,fire,cx,cy+side*.13f,side*.72f,time,1500);
        c.restoreToCount(save);return true;
    }
    private void character(Canvas c,int id,float x,float y,float size,long time,long offset) {
        Bitmap b=IMAGES.get(id);int save=c.save();float wave=time>0&&UiMotion.enabled()?(float)Math.sin((time+offset)/370.0)*UiMotion.amount():0;
        float hop=Math.max(0,wave);c.translate(0,-hop*size*.075f);c.rotate(wave*5,x,y+size*.3f);c.scale(1-wave*.025f,1+wave*.035f,x,y+size*.3f);
        target.set(x-size/2,y-size/2,x+size/2,y+size/2);p.setColor(Color.WHITE);p.setAlpha(255);p.setColorFilter(STICKER);
        float rim=size*.014f;for(int i=0;i<8;i++){int outline=c.save();double a=i*Math.PI/4;c.translate((float)Math.cos(a)*rim,(float)Math.sin(a)*rim);c.drawBitmap(b,null,target,p);c.restoreToCount(outline);}
        p.setColorFilter(null);c.drawBitmap(b,null,target,p);c.restoreToCount(save);
    }
}

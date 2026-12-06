package org.libsdl.app;

import static org.junit.Assert.*;
import android.graphics.*;
import io.github.afsenovilla.ashdroid.ui.*;
import java.io.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DetailedIconsTest {
    private static final String[] IDS={"POKEDEX","BAG","PLAYER","SAVE","APP_OPTIONS","MENU","GAME_OPTIONS","QUESTS","POKEMON","FIGHT","RUN","INFO","SPEED","DISPLAY","MOTION","AUDIO","CONTROLLER","RESUME","EXIT","WAKE","HAPTIC","DIAGNOSTICS","REPORT","DOWNLOAD"};
    private Bitmap render(String id,long time,boolean enabled,boolean production){Bitmap b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);if(production)new AnimeIcons().draw(c,id,64,64,80,enabled,time,255);else assertTrue(id,new KantoArt().draw(c,id,64,64,80,enabled,time,255));return b;}
    @Before public void setup(){KantoArt.load(RuntimeEnvironment.getApplication());UiMotion.set(RuntimeEnvironment.getApplication(),2);}
    @Test public void everyMenuIllustrationUsesTheDetailedAtlasAndHasVisibleBoundedMotion()throws Exception {
        Bitmap sheet=Bitmap.createBitmap(768,IDS.length*112,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(sheet);c.drawColor(KantoTheme.PAPER);Paint label=new Paint(3);label.setColor(KantoTheme.INK);label.setTextSize(12);
        long[] times={0,180,410,740,1190,1900};
        for(int row=0;row<IDS.length;row++) {
            Bitmap first=render(IDS[row],0,true,true),atlas=render(IDS[row],0,true,false);assertTrue("Detailed artwork was hidden by fallback: "+IDS[row],first.sameAs(atlas));atlas.recycle();
            Set<Integer> colors=new HashSet<>();boolean changed=false;
            for(int col=0;col<times.length;col++) {
                Bitmap frame=render(IDS[row],times[col],true,true);changed|=!first.sameAs(frame);
                for(int x=0;x<128;x++)for(int y=0;y<128;y++)if(Color.alpha(frame.getPixel(x,y))>0){assertTrue(IDS[row],x>=24&&x<104&&y>=24&&y<104);colors.add(frame.getPixel(x,y));}
                c.drawBitmap(frame,null,new RectF(col*128,row*112,col*128+112,row*112+100),null);frame.recycle();
            }
            assertTrue("Blank or flat art: "+IDS[row],colors.size()>100);assertTrue("No action: "+IDS[row],changed);c.drawText(IDS[row],6,row*112+109,label);first.recycle();
        }
        File out=new File("build/reports/ds-ui046/detailed-icon-actions.png");out.getParentFile().mkdirs();try(OutputStream stream=new FileOutputStream(out)){assertTrue(sheet.compress(Bitmap.CompressFormat.PNG,100,stream));}sheet.recycle();
    }
    @Test public void stillAndDisabledDetailedArtRemainStableAtLongUptime() {
        for(boolean enabled:new boolean[]{false,true}){UiMotion.set(RuntimeEnvironment.getApplication(),enabled?0:2);for(String id:IDS){Bitmap a=render(id,0,enabled,true),b=render(id,111_000_000_180L,enabled,true);assertTrue(id,a.sameAs(b));a.recycle();b.recycle();}}
    }
    @Test public void eachMainAndBattleOptionHasItsOwnSaturatedHue() {
        for(String[] menu:new String[][]{{"POKEMON","POKEDEX","BAG","PLAYER","SAVE","APP_OPTIONS","MENU","OPTIONS","QUESTS"},{"FIGHT","BAG","POKEMON","INFO","RUN"}}){Set<Integer> colors=new HashSet<>();for(String id:menu){int color=KantoMenu.color(id);assertTrue("Duplicate option color: "+id,colors.add(color));float[] hsv=new float[3];Color.colorToHSV(color,hsv);assertTrue("Washed-out option: "+id,hsv[1]>.8f&&hsv[2]>.8f);}}
    }
}

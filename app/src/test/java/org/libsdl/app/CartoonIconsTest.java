package org.libsdl.app;

import static org.junit.Assert.*;
import android.graphics.*;
import io.github.afsenovilla.ashdroid.ui.*;
import java.io.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CartoonIconsTest {
    private static final String[] IDS={"POKEMON","FIGHT","RUN","BAG","POKEDEX","PLAYER","SAVE","MENU","QUESTS","INFO","APP_OPTIONS","GAME_OPTIONS"};
    private Bitmap render(String id,long time,boolean enabled) {
        Bitmap b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
        assertTrue(new CartoonIcons().draw(new Canvas(b),id,64,64,80,enabled,time,255));return b;
    }
    @Test public void everyPrimaryActionMovesAndCannotPaintOutsideItsFixedIconBox()throws Exception {
        UiMotion.set(RuntimeEnvironment.getApplication(),2);
        Bitmap sheet=Bitmap.createBitmap(768,IDS.length*112,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(sheet);c.drawColor(0xfffffff6);
        Paint text=new Paint(Paint.ANTI_ALIAS_FLAG);text.setColor(KantoTheme.INK);text.setTextSize(12);text.setTypeface(Typeface.DEFAULT_BOLD);
        long[] times={0,180,410,740,1190,1900};
        for(int row=0;row<IDS.length;row++) {
            Bitmap first=render(IDS[row],0,true);boolean changed=false;int visible=0;
            for(int col=0;col<times.length;col++) {
                Bitmap frame=render(IDS[row],times[col],true);changed|=!first.sameAs(frame);
                for(int x=0;x<128;x++)for(int y=0;y<128;y++)if(Color.alpha(frame.getPixel(x,y))>0){assertTrue("Icon escaped its box: "+IDS[row],x>=24&&x<104&&y>=24&&y<104);visible++;}
                c.drawBitmap(frame,null,new RectF(col*128,row*112,col*128+112,row*112+100),null);frame.recycle();
            }
            assertTrue("A requested action has no animation: "+IDS[row],changed);assertTrue("Icon is blank: "+IDS[row],visible>500);
            c.drawText(IDS[row],6,row*112+109,text);first.recycle();
        }
        File out=new File("build/reports/ds-ui046/cartoon-icon-actions.png");out.getParentFile().mkdirs();try(OutputStream stream=new FileOutputStream(out)){assertTrue(sheet.compress(Bitmap.CompressFormat.PNG,100,stream));}sheet.recycle();
    }
    @Test public void disabledAndStillActionsRemainPixelIdenticalAcrossTheWholeCycle() {
        UiMotion.set(RuntimeEnvironment.getApplication(),2);
        for(String id:IDS){Bitmap first=render(id,0,false);for(long t:new long[]{180,740,1900,3600}){Bitmap next=render(id,t,false);assertTrue(id,first.sameAs(next));next.recycle();}first.recycle();}
        UiMotion.set(RuntimeEnvironment.getApplication(),0);
        for(String id:IDS){Bitmap first=render(id,0,true);for(long t:new long[]{180,740,1900,3600}){Bitmap next=render(id,t,true);assertTrue(id,first.sameAs(next));next.recycle();}first.recycle();}
    }
    @Test public void reducedGearDoesNotSnapAtAFullRotationBoundaryAndLongUptimeKeepsMotion() {
        UiMotion.set(RuntimeEnvironment.getApplication(),1);
        Bitmap before=render("APP_OPTIONS",7999,true),after=render("APP_OPTIONS",8001,true);int changes=0;
        for(int x=0;x<128;x++)for(int y=0;y<128;y++)if(before.getPixel(x,y)!=after.getPixel(x,y))changes++;
        assertTrue("Reduced motion snapped at the cycle boundary",changes<200);before.recycle();after.recycle();
        UiMotion.set(RuntimeEnvironment.getApplication(),2);
        before=render("RUN",111_000_000_000L,true);after=render("RUN",111_000_000_180L,true);
        assertFalse("Float uptime rounded away the icon action",before.sameAs(after));before.recycle();after.recycle();
    }
}

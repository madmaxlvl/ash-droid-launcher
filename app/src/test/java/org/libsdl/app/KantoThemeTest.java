package org.libsdl.app;
import static org.junit.Assert.*;
import android.graphics.*;
import io.github.afsenovilla.ashdroid.ui.KantoTheme;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class KantoThemeTest {
  @Test public void readablePanelsDoNotLetThePatternOrUnderlyingColorsShowThrough() {
    KantoTheme theme=new KantoTheme();Bitmap a=Bitmap.createBitmap(200,100,Bitmap.Config.ARGB_8888),b=Bitmap.createBitmap(200,100,Bitmap.Config.ARGB_8888);
    a.eraseColor(Color.RED);b.eraseColor(Color.BLUE);RectF panel=new RectF(10,10,190,90);
    theme.panel(new Canvas(a),panel,KantoTheme.BLUE,false,true,false);theme.panel(new Canvas(b),panel,KantoTheme.BLUE,false,true,false);
    for(int x=30;x<170;x+=20)for(int y=30;y<70;y+=10)assertEquals("Body surface must be opaque",a.getPixel(x,y),b.getPixel(x,y));
    assertTrue(Color.red(a.getPixel(100,50))>180);assertEquals(KantoTheme.INK,KantoTheme.text(-1181953));
  }
}

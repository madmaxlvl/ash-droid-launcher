package org.libsdl.app;
import static org.junit.Assert.*;
import android.graphics.*;
import io.github.afsenovilla.ashdroid.ui.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class KantoMenuTest {
  @Test public void animatedArtNeverPaintsInLabelAreasOrNeighboringCards() {
    KantoArt.load(RuntimeEnvironment.getApplication());UiMotion.set(RuntimeEnvironment.getApplication(),2);
    KantoMenu menu=new KantoMenu(RuntimeEnvironment.getApplication());KantoTheme theme=new KantoTheme();
    for(int[] size:new int[][]{{360,240},{360,314},{360,540}}) {
      KantoMenu.Geometry geometry=menu.layout(size[0],size[1]);
      for(java.util.Map.Entry<String,KantoMenu.Segment> item:geometry.field.entrySet())for(long time:new long[]{0,450,1100}) {
        KantoMenu.Segment card=item.getValue();
        Bitmap baseline=Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888),actual=Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888);
        baseline.eraseColor(Color.MAGENTA);actual.eraseColor(Color.MAGENTA);
        theme.panel(new Canvas(baseline),card.bounds,KantoMenu.color(item.getKey()),false,true,false);
        menu.button(new Canvas(actual),card,item.getKey(),item.getKey(),true,false,false,time);
        for(int x=0;x<size[0];x++)for(int y=0;y<size[1];y++) {
          if(card.artworkBounds.contains(x+.5f,y+.5f))continue;
          assertEquals("Artwork escaped its own image area: "+item.getKey(),baseline.getPixel(x,y),actual.getPixel(x,y));
        }
        baseline.recycle();actual.recycle();
      }
    }
  }
}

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
  @Test public void touchRipplesCannotPaintOverLabelsOrOutsideTheirSegment() {
    UiMotion.set(RuntimeEnvironment.getApplication(),2);
    KantoMenu menu=new KantoMenu(RuntimeEnvironment.getApplication());
    KantoMenu.Geometry geometry=menu.layout(360,314);
    java.util.List<KantoMenu.Segment> segments=new java.util.ArrayList<>(geometry.field.values());
    segments.addAll(geometry.battle.values());
    for(KantoMenu.Segment card:segments)for(float progress:new float[]{0,.25f,.6f,.95f}) {
      Bitmap image=Bitmap.createBitmap(360,314,Bitmap.Config.ARGB_8888);
      menu.feedback(new Canvas(image),card,progress);
      for(int x=0;x<360;x++)for(int y=0;y<314;y++)if(Color.alpha(image.getPixel(x,y))>0) {
        assertTrue("Ripple left its image region",card.artworkBounds.contains(x+.5f,y+.5f));
        assertTrue("Ripple crossed another button",card.contains(x+.5f,y+.5f));
      }
      image.recycle();
    }
  }

  @Test public void animationKeepsEveryLabelPixelStationary() {
    KantoArt.load(RuntimeEnvironment.getApplication());UiMotion.set(RuntimeEnvironment.getApplication(),2);
    KantoMenu menu=new KantoMenu(RuntimeEnvironment.getApplication());
    KantoMenu.Geometry geometry=menu.layout(360,314);
    for(java.util.Map.Entry<String,KantoMenu.Segment> entry:geometry.field.entrySet()) {
      KantoMenu.Segment card=entry.getValue();Bitmap first=null;
      for(long time:new long[]{0,410,950,1800,3300}) {
        Bitmap image=Bitmap.createBitmap(360,314,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(image);
        menu.button(c,card,entry.getKey(),entry.getKey(),true,false,false,time);
        menu.label(c,card,entry.getKey(),entry.getKey(),true,false);
        if(first==null)first=image;
        else {
          for(int x=(int)Math.ceil(card.labelBounds.left);x<card.labelBounds.right-1;x++)
            for(int y=(int)Math.ceil(card.labelBounds.top);y<card.labelBounds.bottom-1;y++)
              assertEquals("Animation painted over a label",first.getPixel(x,y),image.getPixel(x,y));
          image.recycle();
        }
      }
      first.recycle();
    }
  }

  @Test public void animatedArtNeverPaintsInLabelAreasOrNeighboringSegments() {
    KantoArt.load(RuntimeEnvironment.getApplication());UiMotion.set(RuntimeEnvironment.getApplication(),2);
    KantoMenu menu=new KantoMenu(RuntimeEnvironment.getApplication());
    for(int[] size:new int[][]{{360,240},{360,314},{360,540}}) {
      KantoMenu.Geometry geometry=menu.layout(size[0],size[1]);
      for(java.util.Map.Entry<String,KantoMenu.Segment> item:geometry.field.entrySet())for(long time:new long[]{0,450,1100}) {
        KantoMenu.Segment card=item.getValue();
        Bitmap baseline=Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888),actual=Bitmap.createBitmap(size[0],size[1],Bitmap.Config.ARGB_8888);
        baseline.eraseColor(Color.MAGENTA);actual.eraseColor(Color.MAGENTA);
        menu.surface(new Canvas(baseline),card,item.getKey(),true,false,false);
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

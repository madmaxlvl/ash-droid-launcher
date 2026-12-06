package org.libsdl.app;

import static org.junit.Assert.*;
import android.app.Activity;
import android.graphics.*;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import io.github.afsenovilla.ashdroid.ui.*;
import java.io.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ScrollHintLayoutTest {
    private Activity activity;private ScrollView scroll;private ScrollHintLayout layout;private TextView content,hint;
    @Before public void setup(){RuntimeEnvironment.setQualifiers("w360dp-h420dp-land-mdpi");activity=Robolectric.buildActivity(Activity.class).setup().get();scroll=new ScrollView(activity);scroll.setSmoothScrollingEnabled(false);content=new TextView(activity);content.setTextSize(24);content.setTextColor(KantoTheme.INK);content.setBackgroundColor(KantoTheme.PAPER);scroll.addView(content,new ScrollView.LayoutParams(-1,700));layout=new ScrollHintLayout(activity,scroll);activity.setContentView(layout);hint=layout.findViewWithTag("pfd-scroll-hint");}
    private void draw(){layout.measure(View.MeasureSpec.makeMeasureSpec(360,1073741824),View.MeasureSpec.makeMeasureSpec(420,1073741824));layout.layout(0,0,360,420);Shadows.shadowOf(Looper.getMainLooper()).idle();}
    private void capture(String name)throws Exception{Bitmap b=Bitmap.createBitmap(360,420,Bitmap.Config.ARGB_8888);layout.draw(new Canvas(b));File f=new File("build/reports/ds-ui046/"+name+".png");f.getParentFile().mkdirs();try(OutputStream out=new FileOutputStream(f)){b.compress(Bitmap.CompressFormat.PNG,100,out);}b.recycle();}
    @Test public void overflowIsVisibleAndItsActionScrollsWithoutCoveringMenuRows()throws Exception {
        content.setText("Game setup\n\nDownload game\n\nInstall ZIP\n\nExisting folder\n\nCopy folder\n\nUpdates\n\nSave files\n\nMore options");draw();
        assertTrue(scroll.canScrollVertically(1));assertEquals(View.VISIBLE,hint.getVisibility());assertTrue(hint.getText().toString().contains("more options"));assertTrue(scroll.getBottom()<=hint.getTop());capture("scroll-more-options");
        hint.performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();assertTrue(scroll.getScrollY()>0);
        scroll.fullScroll(View.FOCUS_DOWN);draw();assertFalse(scroll.canScrollVertically(1));assertTrue(hint.getText().toString().contains("earlier options"));capture("scroll-earlier-options");
        hint.performClick();Shadows.shadowOf(Looper.getMainLooper()).idle();assertEquals(0,scroll.getScrollY());
    }
    @Test public void fittingMenusHaveNoFalseScrollPromptOrExtraFocusableAction() {
        content.setLayoutParams(new ScrollView.LayoutParams(-1,100));content.setText("Two games");draw();assertFalse(scroll.canScrollVertically(1));assertFalse(scroll.canScrollVertically(-1));assertEquals(View.INVISIBLE,hint.getVisibility());assertFalse(hint.isFocusable());
    }
}

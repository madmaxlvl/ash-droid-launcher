package io.github.afsenovilla.ashdroid.launcher;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Original console artwork. Gradients are rebuilt only when bounds change. */
final class ConsoleBackdrop extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean dark;
    private final float density;
    private final io.github.afsenovilla.ashdroid.ui.KantoTheme theme=new io.github.afsenovilla.ashdroid.ui.KantoTheme();
    private LinearGradient gradient;
    ConsoleBackdrop(boolean dark, float density) { this.dark=dark; this.density=density; }
    @Override protected void onBoundsChange(Rect r) {
        gradient=new LinearGradient(r.left,r.top,r.right,r.bottom,dark?new int[]{0xff142b47,0xff245a76,0xff157f92}:new int[]{0xfff2f8fc,0xffdcebf4},null,Shader.TileMode.CLAMP);
    }
    @Override public void draw(Canvas c) {
        Rect r=getBounds();int save=c.save();c.translate(r.left,r.top);c.scale(density,density);
        theme.background(c,r.width()/density,r.height()/density);c.restoreToCount(save);
    }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

package io.github.afsenovilla.ashdroid.launcher;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Original console artwork. Gradients are rebuilt only when bounds change. */
final class ConsoleBackdrop extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean dark;
    private final float density;
    private LinearGradient gradient;
    ConsoleBackdrop(boolean dark, float density) { this.dark=dark; this.density=density; }
    @Override protected void onBoundsChange(Rect r) {
        gradient=new LinearGradient(r.left,r.top,r.right,r.bottom,dark?new int[]{0xff142b47,0xff245a76,0xff157f92}:new int[]{0xfff2f8fc,0xffdcebf4},null,Shader.TileMode.CLAMP);
    }
    @Override public void draw(Canvas c) {
        Rect r=getBounds();float radius=dark?22*density:0;
        paint.setStyle(Paint.Style.FILL);paint.setShader(gradient);
        c.drawRoundRect(r.left,r.top,r.right,r.bottom,radius,radius,paint);paint.setShader(null);
        c.save();Path clip=new Path();clip.addRoundRect(new RectF(r),radius,radius,Path.Direction.CW);c.clipPath(clip);
        paint.setColor(dark?0x1233ddeb:0x0c4c89ab);paint.setStrokeWidth(density);
        for(float x=r.left-r.height();x<r.right;x+=28*density)c.drawLine(x,r.top,x+r.height(),r.bottom,paint);
        float x=r.right-32*density,y=r.centerY(),ball=76*density;
        paint.setColor(dark?0x22b4f9ff:0x16578ea9);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3*density);
        c.drawCircle(x,y,ball,paint);c.drawCircle(x,y,ball*.26f,paint);
        c.drawLine(x-ball,y,x-ball*.26f,y,paint);c.drawLine(x+ball*.26f,y,x+ball,y,paint);
        c.drawCircle(x,y,ball*.13f,paint);paint.setStyle(Paint.Style.FILL);c.restore();
    }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

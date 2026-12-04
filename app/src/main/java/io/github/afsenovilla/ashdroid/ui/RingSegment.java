package io.github.afsenovilla.ashdroid.ui;

import android.graphics.Matrix;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;

public final class RingSegment {
    public final RectF bounds;
    public final float focusX;
    public final float focusY;
    public final float inner;
    public final Path path;
    private final Region region;
    public final float rx;
    public final float ry;
    public final float start;
    public final float sweep;
    public final float x;
    public final float y;

    public RingSegment(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        Path path = new Path();
        this.path = path;
        RectF rectF = new RectF();
        this.bounds = rectF;
        Region region = new Region();
        this.region = region;
        this.x = f;
        this.y = f2;
        this.inner = f3;
        this.rx = f4;
        this.ry = f5;
        this.start = f6;
        this.sweep = f7;
        path.arcTo(new RectF(f - f4, f2 - f5, f + f4, f2 + f5), f6, f7);
        float f8 = f6 + f7;
        double radians = Math.toRadians(f8);
        path.lineTo((((float) Math.cos(radians)) * f3) + f, (((float) Math.sin(radians)) * f3) + f2);
        path.arcTo(new RectF(f - f3, f2 - f3, f + f3, f2 + f3), f8, -f7);
        path.close();
        path.computeBounds(rectF, true);
        double radians2 = Math.toRadians(f6 + (f7 / 2.0f));
        this.focusX = f + ((f4 + f3) * 0.5f * ((float) Math.cos(radians2)));
        this.focusY = ((f5 + f3) * 0.5f * ((float) Math.sin(radians2))) + f2;
        Path path2 = new Path(path);
        Matrix matrix = new Matrix();
        matrix.setScale(4.0f, 4.0f);
        path2.transform(matrix);
        region.setPath(path2, new Region(((int) Math.floor(rectF.left * 4.0f)) - 2, ((int) Math.floor(rectF.top * 4.0f)) - 2, ((int) Math.ceil(rectF.right * 4.0f)) + 2, ((int) Math.ceil(rectF.bottom * 4.0f)) + 2));
    }

    public boolean contains(float f, float f2) {
        return this.region.contains((int) Math.floor(f * 4.0f), (int) Math.floor(f2 * 4.0f));
    }
}

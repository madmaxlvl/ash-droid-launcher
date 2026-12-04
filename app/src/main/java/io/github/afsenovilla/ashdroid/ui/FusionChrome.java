package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import java.util.HashMap;
import java.util.Map;

public final class FusionChrome {
    public static final int EDGE = -4271116;
    public static final int GOLD = -12168;
    public static final int INK = -1181953;
    public static final int MINT = -10030374;
    public static final int RED = -40578;
    private final Paint p = new Paint(1);
    private final Path path = new Path();
    private final Path segment = new Path();
    private final PathMeasure measure = new PathMeasure();
    private final Matrix matrix = new Matrix();
    private final RectF rect = new RectF();
    private final AnimeIcons icons = new AnimeIcons();
    private final LinearGradient face = new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{-12028219, -13873507}, (float[]) null, Shader.TileMode.CLAMP);
    private final LinearGradient focus = new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{-10716723, -10137940}, (float[]) null, Shader.TileMode.CLAMP);
    private final LinearGradient muted = new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{-15063235, -15458249}, (float[]) null, Shader.TileMode.CLAMP);
    private final LinearGradient space = new LinearGradient(0.0f, 0.0f, 1.0f, 1.0f, new int[]{-15254919, -14129487, -12502142}, (float[]) null, Shader.TileMode.CLAMP);
    private final RadialGradient glow = new RadialGradient(0.0f, 0.0f, 1.0f, new int[]{911330236, 5360572}, (float[]) null, Shader.TileMode.CLAMP);
    private final LinearGradient[] battleFaces = {new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{-35775, -1758120, -6482338}, (float[]) null, Shader.TileMode.CLAMP), new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{-11445, -2125286, -7843819}, (float[]) null, Shader.TileMode.CLAMP), new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{-7611048, -13850781, -15572390}, (float[]) null, Shader.TileMode.CLAMP), new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{-11673123, -15361859, -14332527}, (float[]) null, Shader.TileMode.CLAMP)};
    private final Map<Integer, LinearGradient> vivid = new HashMap();

    public FusionChrome() {
    }

    public void icon(Canvas canvas, String str, float f, float f2, float f3, boolean z) {
        this.icons.draw(canvas, str, f, f2, f3, z, UiMotion.enabled() ? SystemClock.uptimeMillis() : 0L);
    }

    public void artwork(Canvas canvas, String str, float f, float f2, float f3, boolean z, long j, int i) {
        this.icons.draw(canvas, str, f, f2, f3, z, j, i);
    }

    private void shape(RectF rectF, float f) {
        this.path.reset();
        float fMin = Math.min(22.0f, rectF.height() * 0.5f);
        this.path.addRoundRect(rectF, fMin, fMin, Path.Direction.CW);
    }

    private void fill(Canvas canvas, int i) {
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(i);
        this.p.setShader(null);
        canvas.drawPath(this.path, this.p);
    }

    private void stroke(Canvas canvas, int i, float f) {
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(f);
        this.p.setColor(i);
        this.p.setShader(null);
        canvas.drawPath(this.path, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    private void shader(Canvas canvas, RectF rectF, LinearGradient linearGradient) {
        this.matrix.setScale(rectF.width(), rectF.height());
        this.matrix.postTranslate(rectF.left, rectF.top);
        linearGradient.setLocalMatrix(this.matrix);
        this.p.setShader(linearGradient);
        this.p.setColor(-1);
        this.p.setStyle(Paint.Style.FILL);
        canvas.drawPath(this.path, this.p);
        this.p.setShader(null);
    }

    public void panel(Canvas canvas, RectF rectF, boolean z, boolean z2, boolean z3, int i, long j) {
        LinearGradient linearGradientVivid;
        canvas.save();
        canvas.translate(0.0f, z3 ? 1.0f : 4.0f);
        shape(rectF, 0.0f);
        fill(canvas, -15719604);
        canvas.restore();
        shape(rectF, 0.0f);
        fill(canvas, -15719604);
        stroke(canvas, -15719604, 3.4f);
        this.rect.set(rectF);
        this.rect.inset(2.2f, 2.2f);
        if (z3) {
            this.rect.offset(0.0f, 1.8f);
        }
        shape(this.rect, 0.0f);
        RectF rectF2 = this.rect;
        if (z2) {
            linearGradientVivid = i == -10030374 ? this.face : vivid(i);
        } else {
            linearGradientVivid = this.muted;
        }
        shader(canvas, rectF2, linearGradientVivid);
        if (z2) {
            this.p.setColor((16777215 & i) | 570425344);
            canvas.drawPath(this.path, this.p);
        }
        stroke(canvas, z2 ? -2692097 : -10981221, 1.1f);
        canvas.save();
        canvas.clipPath(this.path);
        this.p.setColor(z2 ? 687865855 : 150994943);
        canvas.drawOval(rectF.left - 8.0f, rectF.top - (rectF.height() * 0.45f), rectF.right + 8.0f, (rectF.height() * 0.45f) + rectF.top, this.p);
        canvas.restore();
        if (z && z2) {
            shape(rectF, 0.0f);
            stroke(canvas, i, 2.4f);
            this.p.setColor(-459777);
            canvas.drawCircle(rectF.left + 8.0f, rectF.top + 8.0f, 2.0f, this.p);
            if (UiMotion.enabled()) {
                shape(rectF, 0.0f);
                this.measure.setPath(this.path, true);
                float length = this.measure.getLength();
                float f = ((j % 2400) / 2400.0f) * length;
                this.segment.reset();
                this.measure.getSegment(f, Math.min(length, (0.16f * length) + f), this.segment, true);
                this.p.setColor(-198962);
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(2.0f);
                canvas.drawPath(this.segment, this.p);
                this.p.setStyle(Paint.Style.FILL);
            }
        }
    }

    private LinearGradient vivid(int i) {
        LinearGradient linearGradient = this.vivid.get(Integer.valueOf(i));
        if (linearGradient != null) {
            return linearGradient;
        }
        LinearGradient linearGradient2 = new LinearGradient(0.0f, 0.0f, 0.0f, 1.0f, new int[]{Color.rgb(Math.min(255, Color.red(i) + 45), Math.min(255, Color.green(i) + 45), Math.min(255, Color.blue(i) + 45)), i, Color.rgb((Color.red(i) * 42) / 100, (Color.green(i) * 42) / 100, (Color.blue(i) * 55) / 100)}, new float[]{0.0f, 0.42f, 1.0f}, Shader.TileMode.CLAMP);
        this.vivid.put(Integer.valueOf(i), linearGradient2);
        return linearGradient2;
    }

    public void ring(Canvas canvas, RingSegment ringSegment, int i, boolean z, boolean z2, boolean z3, long j) {
        int i2;
        canvas.save();
        canvas.translate(0.0f, z3 ? 1.0f : 3.0f);
        this.p.setColor(-16313306);
        this.p.setStyle(Paint.Style.FILL);
        canvas.drawPath(ringSegment.path, this.p);
        canvas.restore();
        this.matrix.setScale(ringSegment.bounds.width(), ringSegment.bounds.height());
        this.matrix.postTranslate(ringSegment.bounds.left, ringSegment.bounds.top);
        LinearGradient linearGradientVivid = z2 ? vivid(i) : this.muted;
        linearGradientVivid.setLocalMatrix(this.matrix);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-1);
        this.p.setShader(linearGradientVivid);
        canvas.drawPath(ringSegment.path, this.p);
        this.p.setShader(null);
        canvas.save();
        canvas.clipPath(ringSegment.path);
        this.p.setColor(z2 ? 855638015 : 150994943);
        canvas.drawOval(ringSegment.bounds.left - 7.0f, ringSegment.bounds.top - (ringSegment.bounds.height() * 0.4f), ringSegment.bounds.right + 7.0f, ringSegment.bounds.centerY(), this.p);
        if (z2 && j > 0) {
            float f = ringSegment.start + (ringSegment.sweep * ((j % 3600) / 3600.0f));
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(Math.max(5.0f, (ringSegment.ry - ringSegment.inner) * 0.4f));
            this.p.setColor(z ? 1979711487 : 687865855);
            canvas.drawArc((ringSegment.x - ringSegment.rx) + 5.0f, (ringSegment.y - ringSegment.ry) + 5.0f, (ringSegment.x + ringSegment.rx) - 5.0f, (ringSegment.y + ringSegment.ry) - 5.0f, f, 12.0f, false, this.p);
            this.p.setStyle(Paint.Style.FILL);
        }
        if (z3) {
            this.p.setColor(1141380400);
            canvas.drawPaint(this.p);
        }
        canvas.restore();
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth((z && z2) ? 2.2f : 1.1f);
        Paint paint = this.p;
        if (z && z2) {
            i2 = MINT;
        } else {
            i2 = z2 ? -592913 : -10717800;
        }
        paint.setColor(i2);
        canvas.drawPath(ringSegment.path, this.p);
        if (z && z2 && j > 0) {
            this.measure.setPath(ringSegment.path, true);
            float length = this.measure.getLength();
            float f2 = ((j % 1800) / 1800.0f) * length;
            this.segment.reset();
            this.measure.getSegment(f2, Math.min(length, (0.17f * length) + f2), this.segment, true);
            this.p.setColor(-1);
            this.p.setStrokeWidth(2.2f);
            canvas.drawPath(this.segment, this.p);
        }
        this.p.setStyle(Paint.Style.FILL);
    }

    public void orb(Canvas canvas, RectF rectF, int i, boolean z, boolean z2, boolean z3, long j) {
        LinearGradient linearGradientVivid;
        canvas.save();
        canvas.translate(0.0f, z3 ? 1.0f : 3.0f);
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-16246738);
        canvas.drawOval(rectF, this.p);
        canvas.restore();
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(-15720134);
        canvas.drawOval(rectF, this.p);
        this.rect.set(rectF);
        this.rect.inset(2.3f, 2.3f);
        this.path.reset();
        this.path.addOval(this.rect, Path.Direction.CW);
        RectF rectF2 = this.rect;
        if (z2) {
            linearGradientVivid = i == -10030374 ? this.face : vivid(i);
        } else {
            linearGradientVivid = this.muted;
        }
        shader(canvas, rectF2, linearGradientVivid);
        canvas.save();
        canvas.clipPath(this.path);
        this.p.setColor(z2 ? (i & 16777215) | (-1711276032) : 575891592);
        canvas.drawRect(this.rect.left, this.rect.top, this.rect.right, this.rect.centerY(), this.p);
        this.p.setColor(1712399680);
        canvas.drawRect(this.rect.left, this.rect.centerY() - 1.0f, this.rect.right, this.rect.centerY() + 2.0f, this.p);
        this.p.setColor(z2 ? 587202559 : 167772159);
        canvas.drawOval(this.rect.left + 4.0f, this.rect.top - 7.0f, this.rect.right - 3.0f, this.rect.centerY() - 2.0f, this.p);
        canvas.restore();
        this.path.reset();
        this.path.addOval(this.rect, Path.Direction.CW);
        stroke(canvas, z2 ? -1969409 : -10849896, 1.1f);
        if (z && z2) {
            this.path.reset();
            this.path.addOval(rectF, Path.Direction.CW);
            stroke(canvas, MINT, 2.2f);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(2.2f);
            this.p.setColor(-1833);
            canvas.drawArc(rectF, j > 0 ? ((j % 2400) * 360) / 2400.0f : -45.0f, 50.0f, false, this.p);
            this.p.setStyle(Paint.Style.FILL);
        }
    }

    public void orbit(Canvas canvas, float f, float f2, float f3, float f4, long j) {
        canvas.save();
        this.p.setStyle(Paint.Style.FILL);
        this.p.setColor(721376622);
        float f5 = f - f4;
        float f6 = f2 - f4;
        float f7 = f + f4;
        float f8 = f2 + f4;
        canvas.drawArc(f5, f6, f7, f8, 180.0f, 180.0f, true, this.p);
        this.p.setColor(408795856);
        canvas.drawArc(f5, f6, f7, f8, 0.0f, 180.0f, true, this.p);
        this.p.setColor(-15389620);
        canvas.drawRect(f5, f2 - 2.0f, f7, f2 + 2.0f, this.p);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.1f);
        this.p.setColor(1970059739);
        canvas.drawCircle(f, f2, f4, this.p);
        canvas.drawCircle(f, f2, 0.78f * f4, this.p);
        this.p.setStrokeWidth(0.8f);
        this.p.setColor(1483261660);
        canvas.drawOval(f - f3, f6, f + f3, f8, this.p);
        this.p.setColor(1124073471);
        canvas.drawCircle(f, f2, 0.38f * f4, this.p);
        this.p.setStyle(Paint.Style.FILL);
        canvas.restore();
    }

    private void battleShape(RectF rectF, String str) {
        float fMin = Math.min(10.0f, rectF.height() * 0.22f);
        float fMin2 = Math.min(9.0f, rectF.width() * 0.1f);
        this.path.reset();
        this.path.moveTo(rectF.left + fMin, rectF.top);
        this.path.lineTo(rectF.right - fMin, rectF.top);
        this.path.quadTo(rectF.right, rectF.top, rectF.right, rectF.top + fMin);
        this.path.quadTo(rectF.right - fMin2, rectF.centerY(), rectF.right, rectF.bottom - fMin);
        this.path.quadTo(rectF.right, rectF.bottom, rectF.right - fMin, rectF.bottom);
        this.path.lineTo(rectF.left + fMin, rectF.bottom);
        this.path.quadTo(rectF.left, rectF.bottom, rectF.left, rectF.bottom - fMin);
        if (str.equals("FIGHT")) {
            this.path.quadTo(rectF.left + (fMin2 * 2.0f), rectF.centerY(), rectF.left, rectF.top + fMin);
        } else {
            this.path.quadTo(rectF.left + (fMin2 * 0.4f), rectF.centerY(), rectF.left, rectF.top + fMin);
        }
        this.path.quadTo(rectF.left, rectF.top, rectF.left + fMin, rectF.top);
        this.path.close();
    }

    public void battlePanel(Canvas canvas, RectF rectF, int i, boolean z, boolean z2, boolean z3, String str, long j) {
        char c;
        canvas.save();
        canvas.translate(0.0f, 3.0f);
        battleShape(rectF, str);
        fill(canvas, -1442707178);
        canvas.restore();
        battleShape(rectF, str);
        fill(canvas, -16182492);
        stroke(canvas, -15719604, 3.4f);
        this.rect.set(rectF);
        this.rect.inset(3.0f, 3.0f);
        if (z3) {
            this.rect.top += 1.5f;
        }
        battleShape(this.rect, str);
        if (str.equals("FIGHT")) {
            c = 0;
        } else if (str.equals("BAG")) {
            c = 1;
        } else {
            c = str.equals("POKEMON") ? (char) 2 : (char) 3;
        }
        shader(canvas, this.rect, z2 ? this.battleFaces[c] : this.muted);
        stroke(canvas, z2 ? -463395 : -10981221, 1.2f);
        canvas.save();
        canvas.clipPath(this.path);
        float fSin = UiMotion.enabled() ? ((float) Math.sin(j / 2100.0d)) * 4.0f * UiMotion.amount() : 0.0f;
        this.p.setColor(z2 ? 603979775 : 184549375);
        this.path.reset();
        this.path.moveTo(rectF.left - 20.0f, rectF.bottom);
        this.path.lineTo((rectF.right - 18.0f) + fSin, rectF.top);
        this.path.lineTo(rectF.right + 10.0f, rectF.top);
        this.path.lineTo(rectF.left + 8.0f + fSin, rectF.bottom);
        this.path.close();
        canvas.drawPath(this.path, this.p);
        this.p.setColor(z2 ? 855638015 : 310352312);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(1.0f);
        canvas.drawCircle(rectF.right - 8.0f, rectF.top + 8.0f, Math.min(rectF.width(), rectF.height()) * 0.72f, this.p);
        this.p.setStyle(Paint.Style.FILL);
        canvas.restore();
        if (z && z2) {
            battleShape(rectF, str);
            stroke(canvas, -851976, 0.9f);
            if (UiMotion.enabled()) {
                this.measure.setPath(this.path, true);
                float length = this.measure.getLength();
                float f = ((j % 2200) / 2200.0f) * length;
                this.segment.reset();
                float f2 = (0.2f * length) + f;
                this.measure.getSegment(f, Math.min(length, f2), this.segment, true);
                if (f2 > length) {
                    this.measure.getSegment(0.0f, f2 - length, this.segment, true);
                }
                this.p.setColor(-1);
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(2.2f);
                canvas.drawPath(this.segment, this.p);
                this.p.setStyle(Paint.Style.FILL);
            }
        }
    }

    public void background(Canvas canvas, float f, float f2, long j) {
        float f3 = 0.0f;
        this.rect.set(0.0f, 0.0f, f, f2);
        shape(this.rect, 0.0f);
        shader(canvas, this.rect, this.space);
        float fSin = UiMotion.enabled() ? ((float) Math.sin(j / 5000.0d)) * 8.0f * UiMotion.amount() : 0.0f;
        float f4 = 0.75f * f;
        this.matrix.setScale(f4, f4);
        this.matrix.postTranslate(f4 + fSin, 0.23f * f2);
        this.glow.setLocalMatrix(this.matrix);
        this.p.setColor(-1);
        this.p.setShader(this.glow);
        canvas.drawRect(0.0f, 0.0f, f, f2, this.p);
        this.p.setShader(null);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(2.2f);
        this.p.setColor(811326447);
        float f5 = 0.8f * f;
        float f6 = 0.47f * f2;
        canvas.drawCircle(f5, f6, (Math.min(f, f2) * 0.6f) + fSin, this.p);
        this.p.setStrokeWidth(1.0f);
        this.p.setColor(620756991);
        canvas.drawCircle(f5, f6, (Math.min(f, f2) * 0.51f) - fSin, this.p);
        this.p.setStyle(Paint.Style.FILL);
        int i = 0;
        while (i < 18) {
            float fMax = ((i * 67) + 31) % Math.max(1.0f, f);
            float fMax2 = ((i * 41) + 53) % Math.max(1.0f, f2);
            float fSin2 = UiMotion.enabled() ? ((float) Math.sin((j / 2100.0d) + ((double) i))) * 2.0f * UiMotion.amount() : f3;
            int i2 = i % 3;
            this.p.setColor(i2 == 0 ? 1090515632 : 559212525);
            if (i2 == 0) {
                float f7 = fMax2 + fSin2;
                canvas.drawRoundRect(fMax - 3.0f, f7 - 0.7f, fMax + 3.0f, f7 + 0.7f, 1.0f, 1.0f, this.p);
                canvas.drawRoundRect(fMax - 0.7f, f7 - 3.0f, fMax + 0.7f, f7 + 3.0f, 1.0f, 1.0f, this.p);
            } else {
                canvas.drawCircle(fMax, fMax2 + fSin2, 1.2f, this.p);
            }
            i++;
            f3 = 0.0f;
        }
    }
    public void crest(Canvas c,String id,float x,float y,float size,int color) {
        c.save();c.translate(x,y);c.scale(size/50,size/50);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f);p.setStrokeCap(Paint.Cap.ROUND);
        if(id.equals("FIGHT")) {
            path.reset();path.moveTo(-6,21);path.cubicTo(-30,10,-16,-8,-8,-15);path.cubicTo(-10,-5,-4,0,-1,-2);
            path.cubicTo(9,-9,7,-17,5,-23);path.cubicTo(26,-9,27,8,12,20);path.lineTo(8,7);path.lineTo(-1,14);path.close();
            c.drawPath(path,p);path.reset();path.moveTo(-4,7);path.lineTo(6,-8);path.lineTo(3,2);path.lineTo(12,0);c.drawPath(path,p);
        } else if(id.equals("BAG")) {
            rect.set(-16,-12,16,21);c.drawRoundRect(rect,5,5,p);rect.set(-9,-22,9,-7);c.drawArc(rect,180,180,false,p);
            c.drawLine(-16,-2,16,-2,p);rect.set(-8,3,8,15);c.drawRoundRect(rect,2,2,p);c.drawLine(-3,2,-3,7,p);c.drawLine(3,2,3,7,p);
        } else if(id.equals("POKEMON")||id.equals("POKEDEX")) {
            if(id.equals("POKEDEX")){rect.set(-17,-22,17,22);c.drawRoundRect(rect,3,3,p);c.drawCircle(-9,-15,2,p);c.drawLine(-8,15,8,15,p);}
            c.drawCircle(0,0,id.equals("POKEMON")?20:11,p);c.drawCircle(0,0,id.equals("POKEMON")?6:4,p);
            c.drawLine(id.equals("POKEMON")?-20:-11,0,-6,0,p);c.drawLine(6,0,id.equals("POKEMON")?20:11,0,p);
            if(id.equals("POKEMON")){rect.set(-25,-25,25,25);c.drawArc(rect,210,70,false,p);c.drawArc(rect,30,70,false,p);}
        } else if(id.equals("RUN")) {
            c.save();c.rotate(-24);rect.set(-15,-19,-4,2);c.drawOval(rect,p);rect.set(4,-7,15,14);c.drawOval(rect,p);
            c.drawCircle(-9,-25,3,p);c.drawCircle(9,-13,3,p);c.restore();
        } else if(id.equals("PLAYER")) {
            rect.set(-22,-15,22,16);c.drawRoundRect(rect,3,3,p);c.drawCircle(-10,-4,5,p);c.drawArc(-18,2,-2,14,180,180,false,p);
            c.drawLine(2,-6,14,-6,p);c.drawLine(2,2,14,2,p);c.drawLine(2,9,10,9,p);
        } else if(id.equals("SAVE")) {
            path.reset();path.moveTo(-15,-22);path.lineTo(16,-22);path.lineTo(21,-16);path.lineTo(21,21);path.lineTo(-15,21);path.close();c.drawPath(path,p);
            c.drawLine(-8,-14,11,-14,p);c.drawLine(-8,-7,11,-7,p);c.drawLine(-8,2,8,2,p);c.drawLine(-8,11,5,11,p);c.drawLine(-20,-17,-20,15,p);
        } else if(id.equals("OPTIONS")) {
            for(int i=0;i<8;i++){c.save();c.rotate(i*45);c.drawLine(0,-17,0,-23,p);c.restore();}c.drawCircle(0,0,16,p);c.drawCircle(0,0,7,p);
        } else if(id.equals("POKENAV")) {
            rect.set(-16,-23,16,23);c.drawRoundRect(rect,5,5,p);rect.set(-11,-16,11,9);c.drawRoundRect(rect,2,2,p);
            path.reset();path.moveTo(-7,4);path.lineTo(-2,-7);path.lineTo(3,-1);path.lineTo(7,-11);c.drawPath(path,p);c.drawCircle(0,16,2,p);
        } else {
            for(int i=0;i<4;i++){rect.set(-17+(i%2)*19,-17+(i/2)*19,-4+(i%2)*19,-4+(i/2)*19);c.drawRoundRect(rect,2,2,p);}
        }
        p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.BUTT);c.restore();
    }

    public static final class Surface extends Drawable implements Runnable {
        private final int accent;
        private final boolean backdrop;
        private final float density;
        private boolean focused;
        private boolean pressed;
        private final FusionChrome chrome = new FusionChrome();
        private final RectF bounds = new RectF();
        private int alpha = 255;

        @Override
        public int getOpacity() {
            return -3;
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        public Surface(Context context, int i, boolean z) {
            this.accent = i;
            this.backdrop = z;
            this.density = context.getResources().getDisplayMetrics().density;
            UiMotion.read(context);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (this.alpha < 255) {
                canvas.saveLayerAlpha(bounds.left, bounds.top, bounds.right, bounds.bottom, this.alpha);
            } else {
                canvas.save();
            }
            canvas.translate(bounds.left, bounds.top);
            float f = this.density;
            canvas.scale(f, f);
            float fWidth = bounds.width() / this.density;
            float fHeight = bounds.height() / this.density;
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (this.backdrop) {
                this.chrome.background(canvas, fWidth, fHeight, jUptimeMillis);
            } else {
                this.bounds.set(0.0f, 0.0f, fWidth, fHeight);
                this.chrome.panel(canvas, this.bounds, this.focused, isEnabled(), this.pressed, this.accent, jUptimeMillis);
            }
            canvas.restore();
            if ((this.backdrop || this.focused) && UiMotion.enabled() && visibleHost()) {
                scheduleSelf(this, SystemClock.uptimeMillis() + ((long) UiMotion.interval()));
            }
        }

        private boolean isEnabled() {
            for (int i : getState()) {
                if (i == 16842910) {
                    return true;
                }
            }
            return getState().length == 0;
        }

        private boolean visibleHost() {
            Object callback = getCallback();
            for (int i = 0; i < 6 && (callback instanceof Drawable); i++) {
                callback = ((Drawable) callback).getCallback();
            }
            if (!isVisible() || !(callback instanceof View)) {
                return false;
            }
            View view = (View) callback;
            return view.isAttachedToWindow() && view.isShown() && view.getWindowVisibility() == 0;
        }

        @Override
        protected boolean onStateChange(int[] iArr) {
            this.pressed = false;
            this.focused = false;
            for (int i : iArr) {
                if (i == 16842908 || i == 16842913) {
                    this.focused = true;
                }
                if (i == 16842919) {
                    this.focused = true;
                    this.pressed = true;
                }
            }
            invalidateSelf();
            return true;
        }

        @Override
        public boolean setVisible(boolean z, boolean z2) {
            if (!z) {
                unscheduleSelf(this);
            }
            return super.setVisible(z, z2);
        }

        @Override
        public void run() {
            if (visibleHost() && UiMotion.enabled()) {
                invalidateSelf();
            } else {
                unscheduleSelf(this);
            }
        }

        @Override
        public void setAlpha(int i) {
            this.alpha = i;
            invalidateSelf();
        }
    }
}

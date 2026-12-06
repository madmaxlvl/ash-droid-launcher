package io.github.afsenovilla.ashdroid.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class AnimeIcons {
    private static final Map<String, A> ART = build();
    private static final int BLUE = -10106380;
    private static final int DARK = -12418117;
    private static final int GOLD = -12967;
    private static final ColorMatrixColorFilter GRAY;
    private static final int INK = -15260096;
    private static final int RED = -696728;
    private static final int TEAL = -10425645;
    private static final int WHITE = -1296;
    private final Paint paint = new Paint(1);
    private int opacity = 255;
    private final KantoArt detailed = new KantoArt();
    private final CartoonIcons cartoon = new CartoonIcons();
    private final Path moving = new Path();

    static {
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(0.0f);
        GRAY = new ColorMatrixColorFilter(colorMatrix);
    }

    public static boolean contains(String str) {
        return str.equals("QUESTS") || str.equals("APP_OPTIONS") || str.equals("GAME_OPTIONS") || ART.containsKey(str);
    }

    public void draw(Canvas canvas, String str, float f, float f2, float f3, boolean z) {
        draw(canvas, str, f, f2, f3, z, 0L);
    }

    public void draw(Canvas canvas, String str, float f, float f2, float f3, boolean z, long j) {
        draw(canvas, str, f, f2, f3, z, j, 255);
    }

    public void draw(Canvas canvas, String str, float f, float f2, float f3, boolean z, long j, int i) {
        if(cartoon.draw(canvas,str,f,f2,f3,z,j,i))return;
        if(detailed.draw(canvas,str,f,f2,f3,z,j,i))return;
        this.opacity = Math.max(0, Math.min(255, i));
        String str2 = str;
        if (str2.equals("APP_OPTIONS")) {
            str2 = "OPTIONS";
        }
        A a = ART.get(str2);
        if ((a == null && !str2.equals("GAME_OPTIONS")) || f3 <= 0.0f) {
            return;
        }
        int iSave = canvas.save();
        float f4 = f3 / 2.0f;
        canvas.translate(f - f4, f2 - f4);
        float f5 = f3 / 100.0f;
        canvas.scale(f5, f5);
        this.paint.setColorFilter(z ? null : GRAY);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        float f6 = (j > 0 && z && UiMotion.enabled()) ? (j % 2800) / 2800.0f : 0.0f;
        double d = ((double) f6) * 3.141592653589793d;
        double d2 = d * 2.0d;
        float f7 = f6;
        float fPow = ((float) Math.pow(Math.max(0.0d, Math.sin(d2)), 2.0d)) * UiMotion.amount();
        if (str2.equals("POKEDEX")) {
            drawDex(canvas,fPow);
        } else if (str2.equals("INFO")) {
            canvas.scale(1+fPow*.04f,1+fPow*.04f,50,50);
            this.moving.reset();this.moving.moveTo(12,23);this.moving.quadTo(31,14,50,25);
            this.moving.quadTo(69,14,88,23);this.moving.lineTo(90,79);
            this.moving.quadTo(70,71,50,82);this.moving.quadTo(30,71,10,79);this.moving.close();face(canvas,RED,3);
            this.moving.reset();this.moving.moveTo(16,20);this.moving.quadTo(33,15,50,27);
            this.moving.quadTo(67,15,84,20);this.moving.lineTo(84,73);
            this.moving.quadTo(67,67,50,78);this.moving.quadTo(33,67,16,73);this.moving.close();face(canvas,WHITE,2);
            line(canvas,50,27,50,78,INK,1.5f);
            for(int pageLine=0;pageLine<5;pageLine++) {float y=31+pageLine*8;line(canvas,22,y,42,y+3,0xff8d968e,1.2f);line(canvas,58,y+3,78,y,0xff8d968e,1.2f);}
        } else if (str2.equals("GAME_OPTIONS")) {
            canvas.rotate(fPow*4,50,50);
            line(canvas,29,76,73,28,INK,12);
            line(canvas,29,76,73,28,WHITE,7);
            oval(canvas,22,70,35,83,BLUE,2);
            this.moving.reset();this.moving.moveTo(64,31);this.moving.lineTo(62,17);
            this.moving.lineTo(70,24);this.moving.lineTo(80,17);this.moving.lineTo(82,29);
            this.moving.lineTo(72,38);this.moving.close();face(canvas,WHITE,2.5f);
            line(canvas,28,24,75,74,INK,11);line(canvas,28,24,75,74,WHITE,5);
            line(canvas,60,61,78,80,RED,10);line(canvas,63,62,79,79,RED,6);
        } else if (str2.equals("BAG")) {
            drawBag(canvas, fPow);
        } else if (str2.equals("POKEMON")) {
            drawBall(canvas, ((float) Math.sin(d2)) * 10.0f * UiMotion.amount());
        } else if (str2.equals("FIGHT")) {
            drawFight(canvas, fPow);
        } else if (str2.equals("RUN")) {
            drawRun(canvas, fPow, f7);
        } else if (str2.equals("MENU")) {
            canvas.rotate(fPow * (-3.0f), 50.0f, 50.0f);
            round(canvas, 21.0f, 15.0f, 79.0f, 87.0f, 9.0f, -2492686, 3.0f);
            round(canvas, 27.0f, 23.0f, 73.0f, 79.0f, 5.0f, -12747355, 1.7f);
            for (int i2 = 0; i2 < 3; i2++) {
                float f8 = (i2 * 17) + 34;
                oval(canvas, 32.0f, f8 - 3.0f, 39.0f, 4.0f + f8, GOLD, 1.0f);
                line(canvas, 46.0f, f8, 66.0f, f8, WHITE, 3.0f);
                float f9 = f8 + 5.0f;
                line(canvas, 46.0f, f9, 61.0f, f9, -5972759, 1.5f);
            }
        } else if (str2.equals("RESUME")) {
            oval(canvas, 15.0f, 15.0f, 85.0f, 85.0f, -13320805, 3.0f);
            canvas.translate(fPow * 3.0f, 0.0f);
            this.moving.reset();
            this.moving.moveTo(40.0f, 29.0f);
            this.moving.lineTo(70.0f, 50.0f);
            this.moving.lineTo(40.0f, 71.0f);
            this.moving.close();
            face(canvas, WHITE, 2.0f);
        } else if (str2.equals("EXIT")) {
            round(canvas, 22.0f, 16.0f, 62.0f, 84.0f, 4.0f, -858945, 3.0f);
            round(canvas, 29.0f, 23.0f, 56.0f, 78.0f, 2.0f, -13282701, 2.0f);
            canvas.translate(fPow * 5.0f, 0.0f);
            this.moving.reset();
            this.moving.moveTo(45,41);this.moving.lineTo(45,29);this.moving.lineTo(23,49);
            this.moving.lineTo(45,69);this.moving.lineTo(45,57);
            this.moving.quadTo(70,56,74,76);this.moving.quadTo(92,43,45,41);
            this.moving.close();
            face(canvas, -30348, 3.0f);
        } else if (str2.equals("WAKE")) {
            canvas.rotate(fPow * 15.0f, 50.0f, 50.0f);
            for (int i3 = 0; i3 < 8; i3++) {
                int iSave2 = canvas.save();
                canvas.rotate(i3 * 45, 50.0f, 50.0f);
                line(canvas, 50.0f, 8.0f, 50.0f, 20.0f, GOLD, 5.0f);
                canvas.restoreToCount(iSave2);
            }
            oval(canvas, 28.0f, 28.0f, 72.0f, 72.0f, GOLD, 3.0f);
            oval(canvas, 36.0f, 34.0f, 47.0f, 42.0f, -4950, 0.0f);
        } else if (str2.equals("HAPTIC") || str2.equals("CONTROLLER")) {
            if (str2.equals("HAPTIC")) {
                canvas.translate(((float) Math.sin(d * 12.0d)) * fPow * 2.0f, 0.0f);
                line(canvas, 8.0f, 38.0f, 4.0f, 49.0f, TEAL, 3.0f);
                line(canvas, 4.0f, 49.0f, 8.0f, 60.0f, TEAL, 3.0f);
                line(canvas, 92.0f, 38.0f, 96.0f, 49.0f, TEAL, 3.0f);
                line(canvas, 96.0f, 49.0f, 92.0f, 60.0f, TEAL, 3.0f);
            }
            this.moving.reset();
            this.moving.moveTo(29.0f, 29.0f);
            this.moving.quadTo(50.0f, 34.0f, 71.0f, 29.0f);
            this.moving.cubicTo(86.0f, 28.0f, 94.0f, 70.0f, 80.0f, 76.0f);
            this.moving.quadTo(71.0f, 81.0f, 64.0f, 65.0f);
            this.moving.lineTo(36.0f, 65.0f);
            this.moving.quadTo(29.0f, 81.0f, 20.0f, 76.0f);
            this.moving.cubicTo(6.0f, 70.0f, 14.0f, 28.0f, 29.0f, 29.0f);
            this.moving.close();
            face(canvas, -1379864, 3.0f);
            line(canvas, 28.0f, 41.0f, 28.0f, 59.0f, INK, 5.0f);
            line(canvas, 19.0f, 50.0f, 37.0f, 50.0f, INK, 5.0f);
            oval(canvas, 63.0f, 39.0f, 73.0f, 49.0f, RED, 2.0f);
            oval(canvas, 73.0f, 49.0f, 83.0f, 59.0f, TEAL, 2.0f);
            round(canvas, 44.0f, 51.0f, 56.0f, 56.0f, 2.0f, -9860961, 0.0f);
        } else if (str2.equals("DIAGNOSTICS")) {
            round(canvas, 23.0f, 19.0f, 77.0f, 87.0f, 5.0f, -1116954, 3.0f);
            round(canvas, 36.0f, 13.0f, 64.0f, 28.0f, 3.0f, TEAL, 2.0f);
            int i4 = 0;
            while (i4 < 3) {
                float f10 = (i4 * 12) + 40;
                line(canvas, 33.0f, f10, 65.0f, f10, i4 == ((int) (fPow * 3.0f)) ? TEAL : -9335906, 3.0f);
                i4++;
            }
            canvas.translate(0.0f, (-fPow) * 3.0f);
            oval(canvas, 62.0f, 65.0f, 88.0f, 91.0f, GOLD, 2.0f);
            line(canvas, 75.0f, 71.0f, 75.0f, 80.0f, INK, 3.0f);
            oval(canvas, 73.5f, 83.0f, 76.5f, 86.0f, INK, 0.0f);
        } else {
            if (str2.equals("OPTIONS")) {
                canvas.rotate(34.0f * fPow, 50.0f, 50.0f);
            } else if (str2.equals("POKEDEX")) {
                canvas.rotate((-fPow) * 5.0f, 50.0f, 75.0f);
            } else if (str2.equals("PLAYER")) {
                canvas.rotate(fPow * 5.0f, 50.0f, 50.0f);
            } else if (str2.equals("INFO")) {
                float f11 = (0.06f * fPow) + 1.0f;
                canvas.scale(f11, f11, 50.0f, 50.0f);
            } else if (str2.equals("SAVE")) {
                canvas.translate(0.0f, fPow * 3.0f);
            } else if (str2.equals("SPEED")) {
                canvas.translate(fPow * 5.0f, 0.0f);
            } else if (str2.equals("AUDIO")) {
                float f12 = (0.07f * fPow) + 1.0f;
                canvas.scale(f12, f12, 50.0f, 50.0f);
            } else {
                canvas.translate(0.0f, (-fPow) * 2.0f);
            }
            Iterator<L> it = a.layers.iterator();
            while (it.hasNext()) {
                layer(canvas, it.next(), z);
            }
            if (fPow > 0.12f) {
                tint(-922749224);
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(2.0f);
                canvas.drawLine(72.0f, 18.0f, 72.0f, 26.0f, this.paint);
                canvas.drawLine(68.0f, 22.0f, 76.0f, 22.0f, this.paint);
            }
        }
        this.paint.setColorFilter(null);
        this.paint.setAlpha(255);
        canvas.restoreToCount(iSave);
    }

    private void tint(int i) {
        this.paint.setColor(i);
        this.paint.setAlpha((Color.alpha(i) * this.opacity) / 255);
    }

    private void drawDex(Canvas c,float motion) {
        c.rotate(-9-motion*3,50,52);
        round(c,8,13,49,88,4,RED,2.7f);round(c,51,13,92,88,4,RED,2.7f);
        round(c,46,18,54,84,2,0xffbd382c,1.8f);
        oval(c,12,16,27,31,WHITE,1.8f);oval(c,15,19,24,28,BLUE,1.4f);
        oval(c,17,20,20,23,WHITE,0);
        for(int i=0;i<3;i++)oval(c,30+i*5,18,33+i*5,21,i==0?RED:i==1?GOLD:TEAL,.8f);
        round(c,14,35,43,69,2,WHITE,1.6f);round(c,18,39,39,63,1,0xff243c49,1.3f);
        line(c,21,42,34,42,0xff7badae,1.5f);
        line(c,25,75,25,83,INK,3);line(c,21,79,29,79,INK,3);
        oval(c,34,75,38,79,BLUE,1);oval(c,39,80,43,84,GOLD,1);
        round(c,59,19,85,40,1,INK,1.8f);round(c,62,22,82,37,1,0xff324751,0);
        round(c,58,46,86,64,1,0xff164f72,1.5f);
        for(int row=0;row<2;row++)for(int col=0;col<4;col++)round(c,60+col*6,48+row*7,65+col*6,54+row*7,1,BLUE,.7f);
        round(c,59,70,66,76,1,WHITE,1);round(c,69,70,76,76,1,WHITE,1);
        oval(c,80,70,86,76,GOLD,1);line(c,60,81,85,81,INK,3);
    }

    private void face(Canvas canvas, int i, float f) {
        tint(i);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setAlpha(this.opacity);
        canvas.drawPath(this.moving, this.paint);
        if (f > 0.0f) {
            tint(INK);
            this.paint.setStrokeWidth(f);
            this.paint.setStyle(Paint.Style.STROKE);
            canvas.drawPath(this.moving, this.paint);
        }
    }

    private void line(Canvas canvas, float f, float f2, float f3, float f4, int i, float f5) {
        tint(i);
        this.paint.setStrokeWidth(f5);
        this.paint.setStyle(Paint.Style.STROKE);
        canvas.drawLine(f, f2, f3, f4, this.paint);
    }

    private void round(Canvas canvas, float f, float f2, float f3, float f4, float f5, int i, float f6) {
        this.moving.reset();
        this.moving.addRoundRect(f, f2, f3, f4, f5, f5, Path.Direction.CW);
        face(canvas, i, f6);
    }

    private void oval(Canvas canvas, float f, float f2, float f3, float f4, int i, float f5) {
        this.moving.reset();
        this.moving.addOval(f, f2, f3, f4, Path.Direction.CW);
        face(canvas, i, f5);
    }

    private void drawBag(Canvas canvas, float f) {
        round(canvas, 22.0f, 34.0f, 32.0f, 83.0f, 5.0f, -13087898, 3.0f);
        round(canvas, 68.0f, 34.0f, 78.0f, 83.0f, 5.0f, -13087898, 3.0f);
        round(canvas, 37.0f, 17.0f, 63.0f, 36.0f, 8.0f, GOLD, 3.0f);
        round(canvas, 43.0f, 22.0f, 57.0f, 35.0f, 4.0f, INK, 0.0f);
        this.moving.reset();
        this.moving.moveTo(26.0f, 33.0f);
        this.moving.cubicTo(20.0f, 42.0f, 19.0f, 70.0f, 24.0f, 84.0f);
        this.moving.quadTo(50.0f, 94.0f, 76.0f, 84.0f);
        this.moving.cubicTo(81.0f, 70.0f, 80.0f, 42.0f, 74.0f, 33.0f);
        this.moving.close();
        face(canvas, -1266883, 3.5f);
        this.moving.reset();
        this.moving.moveTo(65.0f, 35.0f);
        this.moving.lineTo(74.0f, 36.0f);
        this.moving.cubicTo(80.0f, 55.0f, 80.0f, 76.0f, 73.0f, 83.0f);
        this.moving.lineTo(63.0f, 86.0f);
        this.moving.close();
        face(canvas, -3445204, 0.0f);
        round(canvas, 29.0f, 63.0f, 70.0f, 82.0f, 7.0f, -1739710, 2.5f);
        line(canvas, 35.0f, 68.0f, 65.0f, 68.0f, WHITE, 2.0f);
        round(canvas, 59.0f, 67.0f, 64.0f, 73.0f, 1.0f, INK, 0.0f);
        if (f > 0.05f) {
            oval(canvas, 25.0f, 27.0f, 75.0f, 43.0f, -15258815, 2.0f);
        }
        float f2 = 55.0f - (39.0f * f);
        this.moving.reset();
        this.moving.moveTo(24.0f, 31.0f);
        this.moving.quadTo(50.0f, 24.0f - (12.0f * f), 76.0f, 31.0f);
        this.moving.lineTo(73.0f, f2);
        this.moving.quadTo(50.0f, (9.0f + f2) - (f * 3.0f), 27.0f, f2);
        this.moving.close();
        face(canvas, f > 0.62f ? -9851 : -605103, 3.0f);
        line(canvas, 32.0f, 34.0f, 68.0f, 34.0f, -5719, 2.0f);
        round(canvas, 45.0f, f2 - 3.0f, 55.0f, f2 + 6.0f, 2.0f, -12091534, 2.0f);
    }

    private void drawBall(Canvas canvas, float f) {
        int iSave = canvas.save();
        canvas.rotate(f, 50.0f, 77.0f);
        canvas.translate(0.0f, (-Math.abs(f)) * 0.045f);
        oval(canvas, 16.0f, 16.0f, 84.0f, 84.0f, INK, 3.0f);
        this.moving.reset();
        this.moving.moveTo(17.0f, 47.0f);
        this.moving.cubicTo(20.0f, 7.0f, 80.0f, 7.0f, 83.0f, 47.0f);
        this.moving.lineTo(17.0f, 47.0f);
        this.moving.close();
        face(canvas, -959897, 2.0f);
        this.moving.reset();
        this.moving.moveTo(24.0f, 37.0f);
        this.moving.cubicTo(30.0f, 22.0f, 42.0f, 19.0f, 51.0f, 20.0f);
        this.moving.cubicTo(39.0f, 23.0f, 34.0f, 29.0f, 32.0f, 38.0f);
        this.moving.close();
        face(canvas, -19020, 0.0f);
        this.moving.reset();
        this.moving.moveTo(17.0f, 53.0f);
        this.moving.lineTo(83.0f, 53.0f);
        this.moving.cubicTo(79.0f, 94.0f, 21.0f, 94.0f, 17.0f, 53.0f);
        this.moving.close();
        face(canvas, WHITE, 2.0f);
        this.moving.reset();
        this.moving.moveTo(67.0f, 53.0f);
        this.moving.lineTo(82.0f, 53.0f);
        this.moving.cubicTo(77.0f, 74.0f, 69.0f, 80.0f, 52.0f, 83.0f);
        this.moving.cubicTo(63.0f, 74.0f, 67.0f, 64.0f, 67.0f, 53.0f);
        this.moving.close();
        face(canvas, -5847335, 0.0f);
        line(canvas, 18.0f, 50.0f, 82.0f, 50.0f, INK, 6.0f);
        oval(canvas, 38.0f, 38.0f, 62.0f, 62.0f, INK, 0.0f);
        oval(canvas, 43.0f, 43.0f, 57.0f, 57.0f, WHITE, 2.0f);
        oval(canvas, 47.0f, 47.0f, 53.0f, 53.0f, -4593170, 0.0f);
        canvas.restoreToCount(iSave);
    }

    private void drawFight(Canvas canvas, float f) {
        int iSave = canvas.save();
        float f2 = 3.0f * f;
        canvas.rotate((-43.0f) - f2, 50.0f, 50.0f);
        drawSword(canvas, false);
        canvas.restoreToCount(iSave);
        int iSave2 = canvas.save();
        canvas.rotate(f2 + 43.0f, 50.0f, 50.0f);
        drawSword(canvas, true);
        canvas.restoreToCount(iSave2);
        if (f > 0.25f) {
            float f3 = (f * 5.0f) + 5.0f;
            this.moving.reset();
            this.moving.moveTo(50.0f, 46.0f - f3);
            this.moving.lineTo(53.0f, 43.0f);
            this.moving.lineTo(f3 + 50.0f, 46.0f);
            this.moving.lineTo(53.0f, 49.0f);
            this.moving.lineTo(50.0f, f3 + 46.0f);
            this.moving.lineTo(47.0f, 49.0f);
            this.moving.lineTo(50.0f - f3, 46.0f);
            this.moving.lineTo(47.0f, 43.0f);
            this.moving.close();
            face(canvas, -3670, 1.2f);
            line(canvas, 75.0f, 14.0f, 80.0f, 9.0f, -4674, 2.0f);
            line(canvas, 25.0f, 15.0f, 20.0f, 10.0f, -2885377, 2.0f);
        }
    }

    private void drawSword(Canvas canvas, boolean z) {
        this.moving.reset();
        this.moving.moveTo(50.0f, 5.0f);
        this.moving.lineTo(59.0f, 21.0f);
        this.moving.lineTo(56.0f, 62.0f);
        this.moving.lineTo(44.0f, 62.0f);
        this.moving.lineTo(41.0f, 21.0f);
        this.moving.close();
        face(canvas, z ? -1115649 : -4598039, 2.5f);
        this.moving.reset();
        this.moving.moveTo(50.0f, 5.0f);
        this.moving.lineTo(50.0f, 61.0f);
        this.moving.lineTo(56.0f, 61.0f);
        this.moving.lineTo(59.0f, 21.0f);
        this.moving.close();
        face(canvas, z ? -7293740 : -9333316, 0.0f);
        line(canvas, 46.0f, 24.0f, 46.0f, 54.0f, -1, 1.7f);
        line(canvas, 50.0f, 21.0f, 50.0f, 60.0f, -12689016, 1.0f);
        this.moving.reset();
        this.moving.moveTo(33.0f, 59.0f);
        this.moving.quadTo(40.0f, 63.0f, 50.0f, 60.0f);
        this.moving.quadTo(60.0f, 63.0f, 67.0f, 59.0f);
        this.moving.lineTo(69.0f, 67.0f);
        this.moving.quadTo(61.0f, 71.0f, 50.0f, 68.0f);
        this.moving.quadTo(39.0f, 71.0f, 31.0f, 67.0f);
        this.moving.close();
        face(canvas, GOLD, 2.3f);
        oval(canvas, 45.0f, 59.0f, 55.0f, 69.0f, z ? RED : TEAL, 1.5f);
        round(canvas, 46.0f, 69.0f, 54.0f, 87.0f, 2.0f, z ? -7123097 : -12685937, 2.0f);
        for (int i = 72; i < 86; i += 4) {
            line(canvas, 47.0f, i, 53.0f, i - 2, -1914484, 1.2f);
        }
        oval(canvas, 43.0f, 85.0f, 57.0f, 94.0f, GOLD, 2.0f);
        oval(canvas, 47.0f, 88.0f, 53.0f, 92.0f, z ? RED : TEAL, 0.0f);
    }

    private void drawRun(Canvas canvas, float f, float f2) {
        int iSave = canvas.save();
        canvas.translate(-5.0f, -5.0f);
        canvas.scale(1.0f, 0.72f, 50.0f, 55.0f);
        float f3 = -f;
        canvas.translate(f * 2.0f, f3 * 2.0f);
        canvas.rotate(f3 * 7.0f, 65.0f, 71.0f);
        this.moving.reset();
        this.moving.moveTo(21.0f, 53.0f);
        this.moving.lineTo(29.0f, 31.0f);
        this.moving.quadTo(35.0f, 24.0f, 42.0f, 31.0f);
        this.moving.lineTo(53.0f, 37.0f);
        this.moving.lineTo(59.0f, 49.0f);
        this.moving.lineTo(82.0f, 54.0f);
        this.moving.quadTo(95.0f, 57.0f, 92.0f, 70.0f);
        this.moving.lineTo(22.0f, 75.0f);
        this.moving.quadTo(13.0f, 68.0f, 21.0f, 53.0f);
        this.moving.close();
        face(canvas, -1116696, 2.8f);
        this.moving.reset();
        this.moving.moveTo(24.0f, 50.0f);
        this.moving.lineTo(31.0f, 33.0f);
        this.moving.lineTo(44.0f, 35.0f);
        this.moving.lineTo(41.0f, 54.0f);
        this.moving.lineTo(23.0f, 63.0f);
        this.moving.close();
        face(canvas, -37506, 1.7f);
        this.moving.reset();
        this.moving.moveTo(43.0f, 37.0f);
        this.moving.lineTo(53.0f, 40.0f);
        this.moving.lineTo(59.0f, 50.0f);
        this.moving.lineTo(81.0f, 55.0f);
        this.moving.quadTo(91.0f, 59.0f, 89.0f, 66.0f);
        this.moving.lineTo(44.0f, 68.0f);
        this.moving.lineTo(36.0f, 58.0f);
        this.moving.close();
        face(canvas, -11943211, 1.8f);
        oval(canvas, 30.0f, 31.0f, 43.0f, 43.0f, -14928818, 1.4f);
        this.moving.reset();
        this.moving.moveTo(23.0f, 65.0f);
        this.moving.quadTo(50.0f, 73.0f, 92.0f, 64.0f);
        this.moving.lineTo(92.0f, 75.0f);
        this.moving.quadTo(51.0f, 84.0f, 21.0f, 75.0f);
        this.moving.close();
        face(canvas, WHITE, 2.6f);
        line(canvas, 27.0f, 73.0f, 85.0f, 73.0f, -8546650, 1.3f);
        for (int i = 30; i <= 80; i += 10) {
            line(canvas, i, 76.0f, i - 1, 80.0f, INK, 1.3f);
        }
        for (int i2 = 0; i2 < 3; i2++) {
            float f4 = (i2 * 4) + 44;
            float f5 = (i2 * 5) + 45;
            oval(canvas, f4 - 2.0f, f5 - 2.0f, f4 + 2.0f, f5 + 2.0f, INK, 0.0f);
            line(canvas, f4, f5, f4 + 11.0f, f5 - 1.0f, WHITE, 2.4f);
        }
        line(canvas, 57.0f, 58.0f, 68.0f, 62.0f, -1573633, 2.8f);
        line(canvas, 72.0f, 59.0f, 81.0f, 61.0f, -1573633, 2.4f);
        canvas.restoreToCount(iSave);
    }

    private void layer(Canvas canvas, L l, boolean z) {
        if (Color.alpha(l.color) > 0) {
            this.paint.setStyle(Paint.Style.FILL);
            tint(l.color);
            if (!z) {
                this.paint.setAlpha(((Color.alpha(l.color) * 130) * this.opacity) / 65025);
            }
            canvas.drawPath(l.path, this.paint);
        }
        if (l.width > 0.0f) {
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(l.width);
            tint(INK);
            if (!z) {
                this.paint.setAlpha((this.opacity * 130) / 255);
            }
            canvas.drawPath(l.path, this.paint);
        }
    }

    private static class C {
        final Path p;

        private C() {
            this.p = new Path();
        }

        C c(float f, float f2, float f3, float f4, float f5, float f6) {
            this.p.cubicTo(f, f2, f3, f4, f5, f6);
            return this;
        }

        C l(float f, float f2) {
            this.p.lineTo(f, f2);
            return this;
        }

        C m(float f, float f2) {
            this.p.moveTo(f, f2);
            return this;
        }

        C q(float f, float f2, float f3, float f4) {
            this.p.quadTo(f, f2, f3, f4);
            return this;
        }

        C z() {
            this.p.close();
            return this;
        }
    }

    public static String action(String str, String str2) {
        if (str.equals("tools-close")) {
            return "RESUME";
        }
        if (str.equals("tools-exit")) {
            return "EXIT";
        }
        if (str.equals("tools-game")) {
            return str2;
        }
        if (str.contains("haptic")) {
            return "HAPTIC";
        }
        if (str.contains("awake")) {
            return "WAKE";
        }
        if (str.contains("diagnostics")) {
            return "DIAGNOSTICS";
        }
        if (str.contains("speed") || str.contains("boost")) {
            return "SPEED";
        }
        if (str.contains("volume") || str.contains("sound") || str.contains("mute")) {
            return "AUDIO";
        }
        if (str.contains("fit")) {
            return "DISPLAY";
        }
        if (str.contains("info") || str.contains("stats")) {
            return "INFO";
        }
        if (str.contains(UiMotion.KEY)) {
            return "MOTION";
        }
        return str.contains("guide") ? "CONTROLLER" : "OPTIONS";
    }

    private static class L {
        final int color;
        final Path path;
        final float width;

        L(Path path, int i, float f) {
            this.path = path;
            this.color = i;
            this.width = f;
        }
    }

    private static class A {
        final ArrayList<L> layers;

        private A() {
            this.layers = new ArrayList<>();
        }

        A flat(C c, int i) {
            this.layers.add(new L(c.p, i, 0.0f));
            return this;
        }

        A shape(C c, int i) {
            this.layers.add(new L(c.p, i, 3.3f));
            return this;
        }

        A oval(float f, float f2, float f3, float f4, int i, float f5) {
            Path path = new Path();
            path.addOval(new RectF(f, f2, f3, f4), Path.Direction.CW);
            this.layers.add(new L(path, i, f5));
            return this;
        }

        A round(float f, float f2, float f3, float f4, float f5, int i, float f6) {
            Path path = new Path();
            path.addRoundRect(new RectF(f, f2, f3, f4), f5, f5, Path.Direction.CW);
            this.layers.add(new L(path, i, f6));
            return this;
        }

        A line(C c, int i, float f) {
            Paint paint = new Paint(1);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(f);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
            Path path = new Path();
            paint.getFillPath(c.p, path);
            this.layers.add(new L(path, i, 0.0f));
            return this;
        }

        A spark(float f, float f2, float f3, int i) {
            float f4 = 0.28f * f3;
            float f5 = f + f4;
            float f6 = f2 - f4;
            float f7 = f2 + f4;
            float f8 = f - f4;
            return flat(new C().m(f, f2 - f3).l(f5, f6).l(f + f3, f2).l(f5, f7).l(f, f2 + f3).l(f8, f7).l(f - f3, f2).l(f8, f6).z(), i);
        }
    }

    private static Map<String, A> build() {
        HashMap map = new HashMap();
        A a = new A();
        a.shape(new C().m(12.0f, 50.0f).l(5.0f, 34.0f).l(25.0f, 36.0f).l(20.0f, 12.0f).l(40.0f, 23.0f).l(49.0f, 5.0f).l(58.0f, 23.0f).l(82.0f, 13.0f).l(78.0f, 34.0f).l(94.0f, 39.0f).l(83.0f, 53.0f).l(91.0f, 70.0f).l(70.0f, 72.0f).l(61.0f, 92.0f).l(43.0f, 80.0f).l(22.0f, 91.0f).l(23.0f, 70.0f).l(7.0f, 69.0f).z(), GOLD);
        a.flat(new C().m(11.0f, 49.0f).l(31.0f, 49.0f).l(26.0f, 26.0f).l(45.0f, 39.0f).l(54.0f, 14.0f).l(59.0f, 39.0f).l(84.0f, 31.0f).l(72.0f, 51.0f).l(86.0f, 63.0f).l(62.0f, 62.0f).l(54.0f, 84.0f).l(43.0f, 65.0f).l(21.0f, 75.0f).l(29.0f, 58.0f).z(), RED);
        a.shape(new C().m(27.0f, 61.0f).l(29.0f, 36.0f).q(29.0f, 29.0f, 35.0f, 29.0f).q(39.0f, 20.0f, 46.0f, 25.0f).q(53.0f, 18.0f, 59.0f, 26.0f).q(69.0f, 22.0f, 72.0f, 32.0f).l(77.0f, 47.0f).q(80.0f, 58.0f, 71.0f, 67.0f).l(61.0f, 77.0f).l(34.0f, 77.0f).z(), WHITE);
        a.flat(new C().m(65.0f, 29.0f).l(72.0f, 34.0f).l(77.0f, 48.0f).q(79.0f, 58.0f, 70.0f, 67.0f).l(60.0f, 77.0f).l(40.0f, 74.0f).l(45.0f, 64.0f).l(62.0f, 59.0f).z(), -3811100);
        a.shape(new C().m(30.0f, 46.0f).q(35.0f, 42.0f, 41.0f, 46.0f).l(53.0f, 54.0f).q(59.0f, 62.0f, 51.0f, 64.0f).l(39.0f, 59.0f).q(45.0f, 67.0f, 39.0f, 73.0f).l(31.0f, 66.0f).q(23.0f, 56.0f, 30.0f, 46.0f).z(), WHITE);
        a.line(new C().m(39.0f, 31.0f).l(38.0f, 43.0f).m(50.0f, 28.0f).l(49.0f, 42.0f).m(61.0f, 30.0f).l(60.0f, 44.0f).m(65.0f, 49.0f).l(72.0f, 47.0f), INK, 2.2f);
        a.shape(new C().m(29.0f, 70.0f).l(62.0f, 72.0f).l(59.0f, 89.0f).l(25.0f, 86.0f).z(), -4508073);
        a.flat(new C().m(30.0f, 73.0f).l(59.0f, 75.0f).l(58.0f, 80.0f).l(29.0f, 78.0f).z(), RED);
        a.oval(40.0f, 77.0f, 47.0f, 84.0f, GOLD, 1.6f).spark(85.0f, 21.0f, 7.0f, WHITE);
        map.put("FIGHT", a);
        A a2 = new A();
        a2.line(new C().m(33.0f, 26.0f).l(33.0f, 20.0f).q(33.0f, 10.0f, 50.0f, 10.0f).q(67.0f, 10.0f, 67.0f, 20.0f).l(67.0f, 27.0f), INK, 10.0f).line(new C().m(34.0f, 25.0f).l(34.0f, 21.0f).q(34.0f, 14.0f, 50.0f, 14.0f).q(66.0f, 14.0f, 66.0f, 21.0f).l(66.0f, 25.0f), GOLD, 4.0f);
        a2.round(12.0f, 40.0f, 29.0f, 77.0f, 6.0f, -4886466, 3.2f).round(73.0f, 40.0f, 89.0f, 77.0f, 6.0f, -7514048, 3.2f).round(22.0f, 23.0f, 79.0f, 90.0f, 11.0f, -1661362, 3.6f);
        a2.flat(new C().m(65.0f, 26.0f).q(78.0f, 26.0f, 78.0f, 37.0f).l(78.0f, 78.0f).q(78.0f, 89.0f, 67.0f, 89.0f).l(31.0f, 89.0f).l(34.0f, 80.0f).l(62.0f, 80.0f).q(68.0f, 80.0f, 68.0f, 72.0f).z(), -4425411);
        a2.shape(new C().m(22.0f, 27.0f).q(50.0f, 18.0f, 79.0f, 27.0f).l(77.0f, 48.0f).q(51.0f, 59.0f, 24.0f, 48.0f).z(), -12171);
        a2.round(34.0f, 61.0f, 66.0f, 80.0f, 4.0f, -13708, 2.3f).line(new C().m(38.0f, 65.0f).l(62.0f, 65.0f), WHITE, 1.5f).round(44.0f, 41.0f, 56.0f, 58.0f, 3.0f, INK, 0.0f).round(47.0f, 44.0f, 53.0f, 53.0f, 1.0f, GOLD, 0.0f).oval(57.0f, 65.0f, 65.0f, 73.0f, RED, 1.5f).line(new C().m(29.0f, 31.0f).q(47.0f, 26.0f, 63.0f, 30.0f), WHITE, 2.3f);
        map.put("BAG", a2);
        A a3 = new A();
        a3.oval(10.0f, 13.0f, 90.0f, 93.0f, 1176919176, 0.0f).oval(12.0f, 9.0f, 88.0f, 85.0f, WHITE, 3.8f).flat(new C().m(13.0f, 45.0f).c(13.0f, -2.0f, 87.0f, -2.0f, 87.0f, 45.0f).z(), RED).flat(new C().m(73.0f, 18.0f).q(90.0f, 36.0f, 85.0f, 53.0f).q(76.0f, 79.0f, 50.0f, 84.0f).q(73.0f, 70.0f, 73.0f, 53.0f).z(), -4269848).flat(new C().m(73.0f, 18.0f).q(87.0f, 30.0f, 87.0f, 45.0f).l(72.0f, 45.0f).q(76.0f, 31.0f, 67.0f, 23.0f).z(), -4508073).line(new C().m(14.0f, 46.0f).l(86.0f, 46.0f), INK, 7.0f).oval(35.0f, 31.0f, 65.0f, 61.0f, INK, 0.0f).oval(40.0f, 36.0f, 60.0f, 56.0f, WHITE, 0.0f).oval(45.0f, 41.0f, 55.0f, 51.0f, -4331025, 0.0f).line(new C().m(25.0f, 30.0f).q(29.0f, 21.0f, 41.0f, 19.0f), WHITE, 5.0f).line(new C().m(29.0f, 70.0f).q(39.0f, 78.0f, 51.0f, 77.0f), WHITE, 3.0f).spark(84.0f, 10.0f, 8.0f, GOLD).spark(9.0f, 72.0f, 6.0f, TEAL);
        map.put("POKEMON", a3);
        A a4 = new A();
        a4.line(new C().m(7.0f, 30.0f).l(32.0f, 30.0f).m(3.0f, 42.0f).l(24.0f, 42.0f).m(9.0f, 56.0f).l(23.0f, 56.0f), TEAL, 4.0f).shape(new C().m(33.0f, 22.0f).l(48.0f, 28.0f).l(56.0f, 44.0f).l(77.0f, 53.0f).q(87.0f, 55.0f, 88.0f, 64.0f).l(87.0f, 76.0f).l(18.0f, 76.0f).l(18.0f, 56.0f).l(27.0f, 44.0f).z(), BLUE).flat(new C().m(50.0f, 43.0f).l(57.0f, 46.0f).l(76.0f, 54.0f).q(87.0f, 57.0f, 87.0f, 65.0f).l(51.0f, 64.0f).l(29.0f, 53.0f).l(20.0f, 57.0f).l(28.0f, 44.0f).z(), DARK).shape(new C().m(30.0f, 24.0f).l(35.0f, 16.0f).l(51.0f, 24.0f).l(46.0f, 35.0f).z(), WHITE).shape(new C().m(19.0f, 62.0f).q(32.0f, 68.0f, 49.0f, 65.0f).l(67.0f, 64.0f).q(77.0f, 60.0f, 88.0f, 63.0f).l(91.0f, 75.0f).q(78.0f, 84.0f, 61.0f, 83.0f).l(18.0f, 82.0f).l(15.0f, 73.0f).z(), WHITE).line(new C().m(49.0f, 39.0f).l(41.0f, 46.0f).m(56.0f, 46.0f).l(48.0f, 53.0f).m(64.0f, 50.0f).l(56.0f, 57.0f), WHITE, 3.2f).shape(new C().m(24.0f, 46.0f).l(33.0f, 51.0f).l(29.0f, 63.0f).l(19.0f, 60.0f).z(), RED).spark(84.0f, 31.0f, 8.0f, GOLD);
        map.put("RUN", a4);
        A a5 = new A();
        a5.round(19.0f, 9.0f, 80.0f, 91.0f, 8.0f, -4508073, 3.5f).round(19.0f, 9.0f, 72.0f, 91.0f, 8.0f, RED, 3.4f).oval(26.0f, 15.0f, 44.0f, 33.0f, WHITE, 1.8f).oval(30.0f, 19.0f, 40.0f, 29.0f, BLUE, 1.5f).oval(32.0f, 20.0f, 36.0f, 24.0f, WHITE, 0.0f).oval(49.0f, 18.0f, 54.0f, 23.0f, GOLD, 0.0f).oval(59.0f, 18.0f, 64.0f, 23.0f, TEAL, 0.0f).round(27.0f, 40.0f, 65.0f, 69.0f, 3.0f, INK, 0.0f).round(31.0f, 44.0f, 61.0f, 65.0f, 2.0f, -4985639, 0.0f).flat(new C().m(32.0f, 44.0f).l(49.0f, 44.0f).l(34.0f, 64.0f).l(31.0f, 64.0f).z(), -1769486).line(new C().m(43.0f, 49.0f).l(54.0f, 49.0f).m(43.0f, 54.0f).l(54.0f, 54.0f).m(35.0f, 60.0f).l(54.0f, 60.0f), DARK, 1.7f).oval(29.0f, 75.0f, 38.0f, 84.0f, INK, 0.0f).line(new C().m(47.0f, 77.0f).l(63.0f, 77.0f).m(47.0f, 82.0f).l(59.0f, 82.0f), WHITE, 2.0f);
        map.put("POKEDEX", a5);
        A a6 = new A();
        a6.shape(new C().m(12.0f, 21.0f).l(83.0f, 17.0f).l(89.0f, 76.0f).l(17.0f, 83.0f).z(), DARK).round(10.0f, 23.0f, 87.0f, 79.0f, 6.0f, WHITE, 3.5f).round(10.0f, 23.0f, 87.0f, 39.0f, 5.0f, TEAL, 0.0f).line(new C().m(12.0f, 39.0f).l(85.0f, 39.0f), INK, 2.3f).round(17.0f, 45.0f, 45.0f, 72.0f, 3.0f, -3808787, 0.0f).shape(new C().m(21.0f, 72.0f).q(22.0f, 60.0f, 31.0f, 60.0f).q(41.0f, 60.0f, 42.0f, 72.0f).z(), DARK).oval(25.0f, 47.0f, 38.0f, 63.0f, -12385, 1.4f).flat(new C().m(24.0f, 53.0f).l(26.0f, 47.0f).q(32.0f, 43.0f, 38.0f, 49.0f).l(39.0f, 54.0f).l(32.0f, 51.0f).z(), INK).shape(new C().m(24.0f, 49.0f).l(25.0f, 45.0f).l(36.0f, 45.0f).l(41.0f, 50.0f).z(), RED).line(new C().m(53.0f, 49.0f).l(77.0f, 49.0f).m(53.0f, 56.0f).l(73.0f, 56.0f).m(53.0f, 64.0f).l(65.0f, 64.0f), DARK, 2.4f).oval(70.0f, 62.0f, 80.0f, 72.0f, GOLD, 1.7f);
        map.put("PLAYER", a6);
        A a7 = new A();
        a7.shape(new C().m(19.0f, 12.0f).l(72.0f, 12.0f).l(85.0f, 26.0f).l(85.0f, 87.0f).l(16.0f, 87.0f).l(16.0f, 16.0f).z(), DARK).round(28.0f, 13.0f, 65.0f, 39.0f, 2.0f, WHITE, 2.2f).round(50.0f, 17.0f, 59.0f, 34.0f, 1.0f, INK, 0.0f).round(27.0f, 51.0f, 72.0f, 87.0f, 3.0f, WHITE, 2.5f).line(new C().m(35.0f, 75.0f).l(64.0f, 75.0f).m(35.0f, 81.0f).l(57.0f, 81.0f), -6637616, 2.0f).shape(new C().m(44.0f, 44.0f).l(56.0f, 44.0f).l(56.0f, 55.0f).l(64.0f, 55.0f).l(50.0f, 68.0f).l(36.0f, 55.0f).l(44.0f, 55.0f).z(), TEAL).spark(15.0f, 45.0f, 6.0f, GOLD);
        map.put("SAVE", a7);
        map.put("REPORT", a7);
        A a8 = new A();
        C c = new C();
        for (int i = 0; i < 32; i++) {
            double d = ((((double) i) * 3.141592653589793d) / 16.0d) - 1.5707963267948966d;
            int i2 = i % 4;
            float f = (i2 == 0 || i2 == 3) ? 43.0f : 34.0f;
            float fCos = (((float) Math.cos(d)) * f) + 50.0f;
            float fSin = (((float) Math.sin(d)) * f) + 50.0f;
            if (i == 0) {
                c.m(fCos, fSin);
            } else {
                c.l(fCos, fSin);
            }
        }
        a8.shape(c.z(), GOLD).oval(22.0f, 23.0f, 78.0f, 79.0f, -2320572, 2.4f).oval(28.0f, 27.0f, 72.0f, 71.0f, WHITE, 2.4f).oval(35.0f, 34.0f, 65.0f, 64.0f, TEAL, 2.4f).flat(new C().m(39.0f, 38.0f).q(46.0f, 32.0f, 56.0f, 38.0f).l(40.0f, 55.0f).q(35.0f, 46.0f, 39.0f, 38.0f).z(), WHITE);
        map.put("OPTIONS", a8);
        A a9 = new A();
        a9.round(32.0f, 3.0f, 67.0f, 96.0f, 6.0f, INK, 0.0f).round(37.0f, 6.0f, 62.0f, 94.0f, 4.0f, -7686718, 0.0f).round(15.0f, 20.0f, 84.0f, 81.0f, 12.0f, -13398639, 3.4f).round(18.0f, 20.0f, 79.0f, 76.0f, 10.0f, TEAL, 2.6f).round(25.0f, 28.0f, 71.0f, 65.0f, 4.0f, INK, 0.0f).round(29.0f, 32.0f, 67.0f, 61.0f, 2.0f, -3871293, 0.0f).line(new C().m(30.0f, 40.0f).l(43.0f, 43.0f).l(54.0f, 34.0f).m(38.0f, 60.0f).l(45.0f, 48.0f).l(66.0f, 52.0f), -8732775, 3.0f).shape(new C().m(48.0f, 35.0f).l(58.0f, 54.0f).l(48.0f, 49.0f).l(39.0f, 55.0f).z(), RED).oval(74.0f, 39.0f, 80.0f, 46.0f, GOLD, 1.4f).round(39.0f, 68.0f, 58.0f, 72.0f, 2.0f, INK, 0.0f);
        map.put("POKENAV", a9);
        A a10 = new A();
        a10.shape(new C().m(16.0f, 16.0f).l(78.0f, 9.0f).l(87.0f, 75.0f).l(25.0f, 83.0f).z(), -4613377).shape(new C().m(12.0f, 27.0f).l(78.0f, 20.0f).l(87.0f, 83.0f).l(20.0f, 90.0f).z(), BLUE).round(15.0f, 31.0f, 79.0f, 88.0f, 7.0f, WHITE, 3.4f).round(15.0f, 31.0f, 79.0f, 46.0f, 6.0f, -7371809, 0.0f).line(new C().m(17.0f, 46.0f).l(77.0f, 46.0f), INK, 2.3f).round(23.0f, 55.0f, 36.0f, 67.0f, 2.0f, TEAL, 1.7f).round(43.0f, 55.0f, 56.0f, 67.0f, 2.0f, GOLD, 1.7f).round(23.0f, 73.0f, 36.0f, 81.0f, 2.0f, BLUE, 1.7f).oval(54.0f, 61.0f, 85.0f, 92.0f, RED, 2.7f).flat(new C().m(55.0f, 77.0f).l(84.0f, 77.0f).q(82.0f, 92.0f, 69.0f, 92.0f).q(56.0f, 91.0f, 55.0f, 77.0f).z(), WHITE).line(new C().m(55.0f, 77.0f).l(84.0f, 77.0f), INK, 3.0f).oval(65.0f, 72.0f, 75.0f, 82.0f, WHITE, 2.0f);
        map.put("MENU", a10);
        A a11 = new A();
        a11.shape(new C().m(53.0f, 8.0f).l(24.0f, 54.0f).l(45.0f, 54.0f).l(36.0f, 91.0f).l(78.0f, 39.0f).l(56.0f, 39.0f).l(67.0f, 8.0f).z(), GOLD).flat(new C().m(61.0f, 15.0f).l(48.0f, 46.0f).l(65.0f, 46.0f).l(45.0f, 75.0f).l(53.0f, 51.0f).l(35.0f, 51.0f).l(57.0f, 15.0f).z(), WHITE).line(new C().m(9.0f, 39.0f).l(25.0f, 39.0f).m(8.0f, 64.0f).l(23.0f, 64.0f).m(78.0f, 64.0f).l(91.0f, 64.0f), TEAL, 4.0f);
        map.put("SPEED", a11);
        A a12 = new A();
        a12.round(16.0f, 5.0f, 84.0f, 94.0f, 8.0f, DARK, 3.3f).round(23.0f, 13.0f, 77.0f, 45.0f, 3.0f, BLUE, 2.0f).round(23.0f, 55.0f, 77.0f, 85.0f, 3.0f, TEAL, 2.0f).flat(new C().m(26.0f, 16.0f).l(58.0f, 16.0f).l(28.0f, 42.0f).l(26.0f, 42.0f).z(), -3738881).line(new C().m(39.0f, 50.0f).l(61.0f, 50.0f), WHITE, 2.0f);
        map.put("DISPLAY", a12);
        A a13 = new A();
        a13.oval(10.0f, 10.0f, 90.0f, 90.0f, DARK, 3.5f).oval(16.0f, 14.0f, 82.0f, 80.0f, BLUE, 0.0f).oval(43.0f, 26.0f, 57.0f, 40.0f, WHITE, 0.0f).round(44.0f, 47.0f, 56.0f, 71.0f, 4.0f, WHITE, 0.0f).line(new C().m(26.0f, 29.0f).q(33.0f, 20.0f, 44.0f, 19.0f), WHITE, 3.0f);
        map.put("INFO", a13);
        A a14 = new A();
        a14.line(new C().m(12.0f, 71.0f).q(34.0f, 69.0f, 40.0f, 41.0f).m(20.0f, 85.0f).q(47.0f, 83.0f, 57.0f, 62.0f), TEAL, 5.0f).shape(new C().m(63.0f, 10.0f).l(71.0f, 33.0f).l(94.0f, 42.0f).l(72.0f, 51.0f).l(63.0f, 75.0f).l(53.0f, 51.0f).l(30.0f, 42.0f).l(53.0f, 33.0f).z(), -4283905).spark(63.0f, 42.0f, 17.0f, WHITE).spark(25.0f, 20.0f, 8.0f, GOLD);
        map.put("MOTION", a14);
        A a15 = new A();
        a15.round(12.0f, 36.0f, 33.0f, 65.0f, 3.0f, DARK, 3.0f).shape(new C().m(31.0f, 35.0f).l(57.0f, 15.0f).l(57.0f, 86.0f).l(31.0f, 66.0f).z(), BLUE).flat(new C().m(35.0f, 39.0f).l(49.0f, 28.0f).l(49.0f, 73.0f).l(35.0f, 62.0f).z(), -4854017).line(new C().m(69.0f, 32.0f).q(84.0f, 49.0f, 69.0f, 69.0f).m(79.0f, 22.0f).q(102.0f, 49.0f, 79.0f, 80.0f), INK, 7.0f).line(new C().m(69.0f, 32.0f).q(84.0f, 49.0f, 69.0f, 69.0f).m(79.0f, 22.0f).q(102.0f, 49.0f, 79.0f, 80.0f), TEAL, 3.5f);
        map.put("AUDIO", a15);
        map.put("CONTROLLER", (A) map.get("MENU"));
        String[] strArr = {"RESUME", "EXIT", "WAKE", "HAPTIC", "DIAGNOSTICS"};
        for (int i3 = 0; i3 < 5; i3++) {
            map.put(strArr[i3], map.get("INFO"));
        }
        return Collections.unmodifiableMap(map);
    }
}

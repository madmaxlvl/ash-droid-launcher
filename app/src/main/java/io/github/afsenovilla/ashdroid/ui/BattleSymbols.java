package io.github.afsenovilla.ashdroid.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import java.util.Locale;

public final class BattleSymbols {
    public static final int GREEN = -9114216;
    public static final int RED = -39816;
    public static final int YELLOW = -10150;
    private final Paint p = new Paint(1);
    private final Path path = new Path();

    public static String effect(String str) {
        try {
            double d = Double.parseDouble(str);
            if (d == 0.0d) {
                return "immune";
            }
            if (d >= 4.0d) {
                return "quad";
            }
            if (d > 1.0d) {
                return "super";
            }
            if (d > 0.0d && d < 1.0d) {
                return "resist";
            }
            return "normal";
        } catch (Exception unused) {
            return "unknown";
        }
    }

    public static int color(String str) {
        String upperCase = str.trim().toUpperCase(Locale.ROOT);
        upperCase.hashCode();
        upperCase.hashCode();
        switch (upperCase) {
            case "POISON":
                return -6267974;
            case "SHADOW":
                return -11851421;
            case "FIGHTING":
                return -3911864;
            case "BUG":
                return -7295947;
            case "ICE":
                return -11029318;
            case "DARK":
                return -11382170;
            case "FIRE":
                return -1611717;
            case "ROCK":
                return -6189737;
            case "FAIRY":
                return -2979907;
            case "GHOST":
                return -8953430;
            case "GRASS":
                return -10177204;
            case "STEEL":
                return -9792865;
            case "WATER":
                return -12546081;
            case "PSYCHIC":
                return -2137717;
            case "ELECTRIC":
                return -2773720;
            case "DRAGON":
                return -9871152;
            case "FLYING":
                return -7304752;
            case "GROUND":
                return -4946099;
            default:
                return -7759964;
        }
    }

    private void fill(Canvas canvas, int i) {
        this.p.setShader(null);
        this.p.setColor(i);
        this.p.setStyle(Paint.Style.FILL);
        canvas.drawPath(this.path, this.p);
    }

    private void stroke(Canvas canvas, int i, float f) {
        this.p.setColor(i);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeWidth(f);
        this.p.setStrokeCap(Paint.Cap.ROUND);
        this.p.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(this.path, this.p);
        this.p.setStyle(Paint.Style.FILL);
    }

    private void line(Canvas canvas, float f, float f2, float f3, float f4, int i, float f5) {
        this.path.reset();
        this.path.moveTo(f, f2);
        this.path.lineTo(f3, f4);
        stroke(canvas, i, f5);
    }

    private void oval(Canvas canvas, float f, float f2, float f3, float f4, int i) {
        this.p.setColor(i);
        this.p.setStyle(Paint.Style.FILL);
        canvas.drawOval(f, f2, f3, f4, this.p);
    }

    private void polygon(Canvas canvas, int i, float... fArr) {
        this.path.reset();
        this.path.moveTo(fArr[0], fArr[1]);
        for (int i2 = 2; i2 < fArr.length; i2 += 2) {
            this.path.lineTo(fArr[i2], fArr[i2 + 1]);
        }
        this.path.close();
        fill(canvas, i);
    }

    public void type(Canvas canvas, String str, float f, float f2, float f3) {
        canvas.save();
        float f4 = f3 / 2.0f;
        canvas.translate(f - f4, f2 - f4);
        float f5 = f3 / 40.0f;
        canvas.scale(f5, f5);
        oval(canvas, 0.0f, 0.0f, 40.0f, 40.0f, -15852491);
        oval(canvas, 2.0f, 2.0f, 38.0f, 38.0f, color(str));
        String upperCase = str.trim().toUpperCase(Locale.ROOT);
        upperCase.hashCode();
        upperCase.hashCode();
        switch (upperCase) {
            case "NORMAL":
                oval(canvas, 9.0f, 9.0f, 31.0f, 31.0f, -1038);
                oval(canvas, 15.0f, 15.0f, 25.0f, 25.0f, color(str));
                break;
            case "POISON":
                oval(canvas, 9.0f, 8.0f, 31.0f, 28.0f, -1038);
                oval(canvas, 13.0f, 16.0f, 17.0f, 21.0f, color(str));
                oval(canvas, 23.0f, 16.0f, 27.0f, 21.0f, color(str));
                polygon(canvas, -1038, 15.0f, 26.0f, 25.0f, 26.0f, 24.0f, 33.0f, 21.0f, 30.0f, 18.0f, 33.0f);
                break;
            case "FIGHTING":
                polygon(canvas, -1038, 9.0f, 21.0f, 12.0f, 12.0f, 17.0f, 11.0f, 20.0f, 8.0f, 24.0f, 12.0f, 29.0f, 12.0f, 32.0f, 23.0f, 27.0f, 32.0f, 14.0f, 31.0f);
                for (int i = 0; i < 3; i++) {
                    float f6 = (i * 5) + 16;
                    line(canvas, f6, 14.0f, f6, 20.0f, color(str), 1.5f);
                }
                break;
            case "BUG":
                oval(canvas, 13.0f, 12.0f, 27.0f, 32.0f, -1038);
                line(canvas, 14.0f, 9.0f, 17.0f, 14.0f, -1038, 2.0f);
                line(canvas, 26.0f, 9.0f, 23.0f, 14.0f, -1038, 2.0f);
                int i2 = 0;
                for (int i3 = 3; i2 < i3; i3 = 3) {
                    float f7 = (i2 * 6) + 16;
                    float f8 = (i2 * 5) + 18;
                    line(canvas, 8.0f, f7, 15.0f, f8, -1038, 2.0f);
                    line(canvas, 32.0f, f7, 25.0f, f8, -1038, 2.0f);
                    i2++;
                }
                line(canvas, 20.0f, 18.0f, 20.0f, 30.0f, color(str), 2.0f);
                break;
            case "ICE":
                for (int i4 = 0; i4 < 6; i4++) {
                    canvas.save();
                    canvas.rotate(i4 * 60, 20.0f, 20.0f);
                    line(canvas, 20.0f, 7.0f, 20.0f, 20.0f, -1038, 2.3f);
                    line(canvas, 15.0f, 10.0f, 20.0f, 15.0f, -1038, 2.0f);
                    line(canvas, 25.0f, 10.0f, 20.0f, 15.0f, -1038, 2.0f);
                    canvas.restore();
                }
                break;
            case "DARK":
                oval(canvas, 8.0f, 8.0f, 33.0f, 33.0f, -1038);
                oval(canvas, 17.0f, 4.0f, 35.0f, 27.0f, color(str));
                break;
            case "FIRE":
                this.path.reset();
                this.path.moveTo(19.0f, 6.0f);
                this.path.cubicTo(23.0f, 15.0f, 34.0f, 18.0f, 29.0f, 29.0f);
                this.path.cubicTo(22.0f, 40.0f, 4.0f, 29.0f, 12.0f, 18.0f);
                this.path.lineTo(14.0f, 24.0f);
                this.path.quadTo(21.0f, 19.0f, 19.0f, 6.0f);
                this.path.close();
                fill(canvas, -1038);
                polygon(canvas, color(str), 19.0f, 22.0f, 23.0f, 29.0f, 17.0f, 29.0f);
                break;
            case "ROCK":
                polygon(canvas, -1038, 8.0f, 27.0f, 12.0f, 13.0f, 24.0f, 8.0f, 32.0f, 18.0f, 29.0f, 31.0f, 16.0f, 33.0f);
                line(canvas, 13.0f, 15.0f, 21.0f, 20.0f, color(str), 2.0f);
                line(canvas, 21.0f, 20.0f, 30.0f, 19.0f, color(str), 2.0f);
                line(canvas, 21.0f, 20.0f, 19.0f, 30.0f, color(str), 2.0f);
                break;
            case "FAIRY":
                polygon(canvas, -1038, 20.0f, 5.0f, 24.0f, 15.0f, 35.0f, 20.0f, 24.0f, 24.0f, 20.0f, 35.0f, 15.0f, 24.0f, 5.0f, 20.0f, 15.0f, 15.0f);
                oval(canvas, 16.0f, 16.0f, 24.0f, 24.0f, color(str));
                break;
            case "GHOST":
                this.path.reset();
                this.path.moveTo(9.0f, 31.0f);
                this.path.lineTo(10.0f, 18.0f);
                this.path.cubicTo(10.0f, 3.0f, 32.0f, 5.0f, 31.0f, 20.0f);
                this.path.lineTo(34.0f, 31.0f);
                this.path.lineTo(26.0f, 28.0f);
                this.path.lineTo(21.0f, 33.0f);
                this.path.lineTo(16.0f, 29.0f);
                this.path.close();
                fill(canvas, -1038);
                oval(canvas, 14.0f, 17.0f, 18.0f, 23.0f, color(str));
                oval(canvas, 23.0f, 17.0f, 27.0f, 23.0f, color(str));
                break;
            case "GRASS":
                this.path.reset();
                this.path.moveTo(9.0f, 28.0f);
                this.path.quadTo(7.0f, 10.0f, 32.0f, 8.0f);
                this.path.quadTo(30.0f, 34.0f, 9.0f, 28.0f);
                this.path.close();
                fill(canvas, -1038);
                line(canvas, 11.0f, 31.0f, 27.0f, 15.0f, color(str), 2.0f);
                break;
            case "STEEL":
                polygon(canvas, -1038, 13.0f, 8.0f, 27.0f, 8.0f, 34.0f, 20.0f, 27.0f, 32.0f, 13.0f, 32.0f, 6.0f, 20.0f);
                oval(canvas, 13.0f, 13.0f, 27.0f, 27.0f, color(str));
                break;
            case "WATER":
                this.path.reset();
                this.path.moveTo(20.0f, 7.0f);
                this.path.cubicTo(15.0f, 15.0f, 8.0f, 23.0f, 13.0f, 29.0f);
                this.path.cubicTo(23.0f, 40.0f, 37.0f, 26.0f, 26.0f, 15.0f);
                this.path.close();
                fill(canvas, -1038);
                line(canvas, 15.0f, 25.0f, 17.0f, 29.0f, color(str), 2.0f);
                break;
            case "PSYCHIC":
                this.path.reset();
                this.path.moveTo(8.0f, 20.0f);
                this.path.quadTo(20.0f, 4.0f, 32.0f, 20.0f);
                this.path.quadTo(20.0f, 36.0f, 8.0f, 20.0f);
                this.path.close();
                fill(canvas, -1038);
                oval(canvas, 14.0f, 14.0f, 26.0f, 26.0f, color(str));
                oval(canvas, 18.0f, 18.0f, 22.0f, 22.0f, -1038);
                break;
            case "ELECTRIC":
                polygon(canvas, -1038, 22.0f, 5.0f, 10.0f, 23.0f, 20.0f, 23.0f, 17.0f, 35.0f, 31.0f, 16.0f, 22.0f, 16.0f);
                break;
            case "DRAGON":
                polygon(canvas, -1038, 9.0f, 31.0f, 14.0f, 20.0f, 12.0f, 8.0f, 22.0f, 14.0f, 29.0f, 9.0f, 27.0f, 20.0f, 33.0f, 27.0f, 25.0f, 31.0f, 22.0f, 25.0f, 16.0f, 28.0f);
                oval(canvas, 21.0f, 18.0f, 25.0f, 22.0f, color(str));
                break;
            case "FLYING":
                this.path.reset();
                this.path.moveTo(8.0f, 29.0f);
                this.path.cubicTo(18.0f, 28.0f, 31.0f, 19.0f, 33.0f, 8.0f);
                this.path.lineTo(14.0f, 15.0f);
                this.path.lineTo(10.0f, 21.0f);
                this.path.lineTo(22.0f, 17.0f);
                this.path.lineTo(12.0f, 24.0f);
                this.path.lineTo(20.0f, 22.0f);
                this.path.close();
                fill(canvas, -1038);
                break;
            case "GROUND":
                polygon(canvas, -1038, 7.0f, 30.0f, 14.0f, 13.0f, 22.0f, 13.0f, 17.0f, 26.0f, 23.0f, 26.0f, 26.0f, 19.0f, 33.0f, 30.0f);
                break;
            default:
                line(canvas, 14.0f, 12.0f, 26.0f, 12.0f, -1038, 3.0f);
                line(canvas, 26.0f, 12.0f, 20.0f, 22.0f, -1038, 3.0f);
                oval(canvas, 18.0f, 27.0f, 22.0f, 31.0f, -1038);
                break;
        }
        canvas.restore();
    }

    public void types(Canvas canvas, String[] strArr, float f, float f2, float f3) {
        for (int i = 0; i < Math.min(3, strArr.length); i++) {
            type(canvas, strArr[i], f + (i * (3.0f + f3)), f2, f3);
        }
    }

    public void triangle(Canvas canvas, float f, float f2, float f3, int i, boolean z) {
        float f4 = f3 * 0.7f;
        float f5 = (z ? -1.0f : 1.0f) * f3;
        float f6 = f2 + (0.48f * f5);
        polygon(canvas, -15719875, f - f4, f6, f, f2 - (0.7f * f5), f + f4, f6);
        float f7 = 0.52f * f3;
        float f8 = f2 + (0.3f * f5);
        polygon(canvas, i, f - f7, f8, f, f2 - (f5 * 0.5f), f + f7, f8);
    }

    public void effectiveness(Canvas canvas, String str, float f, float f2, float f3) {
        String strEffect = effect(str);
        strEffect.hashCode();
        strEffect.hashCode();
        switch (strEffect) {
            case "immune":
                float f4 = 0.72f * f3;
                oval(canvas, f - f4, f2 - f4, f + f4, f2 + f4, -854534);
                float f5 = 0.4f * f3;
                float f6 = f - f5;
                float f7 = f2 - f5;
                float f8 = f + f5;
                float f9 = f2 + f5;
                float f10 = f3 * 0.22f;
                line(canvas, f6, f7, f8, f9, -16777216, f10);
                line(canvas, f8, f7, f6, f9, -16777216, f10);
                break;
            case "resist":
                triangle(canvas, f, f2, f3, RED, true);
                break;
            case "unknown":
                if (!str.equals("-")) {
                    this.p.setTypeface(Typeface.DEFAULT_BOLD);
                    this.p.setTextAlign(Paint.Align.CENTER);
                    this.p.setTextSize(1.5f * f3);
                    this.p.setColor(-3088913);
                    canvas.drawText("?", f, f2 + (0.5f * f3), this.p);
                    break;
                }
                break;
            case "quad":
                float f11 = f3 * 0.43f;
                triangle(canvas, f - f11, f2, f3, GREEN, false);
                triangle(canvas, f + f11, f2, f3, GREEN, false);
                break;
            case "super":
                triangle(canvas, f, f2, f3, YELLOW, false);
                break;
        }
    }

    public static String statusLabel(String str) {
        str.hashCode();
        str.hashCode();
        switch (str) {
            case "POISON":
                return "PSN";
            case "FAINTED":
                return "FNT";
            case "BURN":
                return "BRN";
            case "SLEEP":
                return "SLP";
            case "TOXIC":
                return "TOX";
            case "PARALYSIS":
                return "PAR";
            case "FREEZE":
            case "FROZEN":
                return "FRZ";
            default:
                return str.length() > 4 ? str.substring(0, 4) : str;
        }
    }

    public void status(Canvas canvas,String status,float x,float y,float size) {
        if(status.isEmpty()||status.equals("NONE"))return;
        String kind=status.equals("BURN")?"FIRE":status.equals("POISON")||status.equals("TOXIC")?"POISON":status.equals("PARALYSIS")?"ELECTRIC":status.equals("FREEZE")||status.equals("FROZEN")?"ICE":status.equals("SLEEP")?"PSYCHIC":"DARK";
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color(kind));
        canvas.drawRoundRect(x,y-size*.55f,x+size*3,y+size*.55f,size/2,size/2,p);
        type(canvas,kind,x+size*.5f,y,size);
        p.setColor(-15721941);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(size*.6f);
        canvas.drawText(statusLabel(status),x+size*1.05f,y+size*.22f,p);
    }

    public void stage(Canvas canvas, String str, float f, float f2, float f3) {
        if (str.isEmpty()) {
            this.p.setTypeface(Typeface.DEFAULT_BOLD);
            this.p.setTextSize(f3);
            this.p.setColor(-4666396);
            this.p.setTextAlign(Paint.Align.LEFT);
            canvas.drawText("?", f, f2 + (f3 * 0.3f), this.p);
            return;
        }
        try {
            int i = Integer.parseInt(str);
            if (i == 0) {
                return;
            }
            int i2 = RED;
            triangle(canvas, f, f2, f3, i > 0 ? -9114216 : -39816, i < 0);
            this.p.setTypeface(Typeface.DEFAULT_BOLD);
            this.p.setTextSize(1.2f * f3);
            Paint paint = this.p;
            if (i > 0) {
                i2 = -9114216;
            }
            paint.setColor(i2);
            this.p.setTextAlign(Paint.Align.LEFT);
            canvas.drawText((i > 0 ? "+" : "") + i, f + (0.7f * f3), f2 + (f3 * 0.4f), this.p);
        } catch (NumberFormatException unused) {
        }
    }
}

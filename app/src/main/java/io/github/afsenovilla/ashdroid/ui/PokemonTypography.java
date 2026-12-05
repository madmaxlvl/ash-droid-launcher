package io.github.afsenovilla.ashdroid.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

public final class PokemonTypography {
    private static Typeface hollow;
    private static Typeface solid;
    private final Typeface face;
    private final Typeface outline;
    private final Paint paint = new Paint(1);
    private final Rect ink = new Rect();

    public PokemonTypography(Context context) {
        synchronized (PokemonTypography.class) {
            if (solid == null) {
                solid = Typeface.createFromAsset(context.getAssets(), "fonts/PokemonSolid.ttf");
                hollow = Typeface.createFromAsset(context.getAssets(), "fonts/PokemonHollow.ttf");
            }
        }
        this.face = solid;
        this.outline = hollow;
    }

    public void label(Canvas canvas, String str, RectF rectF, float f, boolean z, boolean z2) {
        int iLastIndexOf;
        if (str.isEmpty() || rectF.width() <= 0.0f || rectF.height() <= 0.0f) {
            return;
        }
        String[] strArr = {str};
        this.paint.setTypeface(this.face);
        this.paint.setTextSize(f);
        float fWidth = rectF.width() - 5.0f;
        if (z2 && str.contains(" ") && this.paint.measureText(str) > 0.88f * fWidth && (iLastIndexOf = str.lastIndexOf(32, (str.length() / 2) + 2)) > 0) {
            strArr = new String[]{str.substring(0, iLastIndexOf), str.substring(iLastIndexOf + 1)};
        }
        String[] strArr2 = strArr;
        float fMin = Math.min(f, rectF.height() / (strArr2.length == 1 ? 1.35f : 2.5f));
        for (String str2 : strArr2) {
            this.paint.setTypeface(this.face);
            this.paint.setTextSize(fMin);
            float fMeasureText = this.paint.measureText(str2);
            if (fMeasureText > fWidth) {
                fMin *= fWidth / fMeasureText;
            }
        }
        // These display fonts have unusually tall ink bounds. Fit the actual
        // outlined glyphs and line spacing, rather than only their nominal size.
        for(int pass=0;pass<3;pass++) {
            float inkHeight=0,maxWidth=0;
            paint.setTypeface(face);paint.setTextSize(fMin);
            for(String line:strArr2){paint.getTextBounds(line,0,line.length(),ink);inkHeight=Math.max(inkHeight,ink.height());maxWidth=Math.max(maxWidth,paint.measureText(line));}
            float totalHeight=inkHeight+(strArr2.length-1)*fMin*1.15f+fMin*.4f;
            float ratio=Math.min((rectF.height()-2)/Math.max(1,totalHeight),fWidth/Math.max(1,maxWidth+fMin*.4f));
            if(ratio>=1)break;
            fMin*=Math.max(.1f,ratio);
        }
        float f2 = fMin * 1.15f;
        for (int i = 0; i < strArr2.length; i++) {
            drawLine(canvas, strArr2[i], rectF.centerX(), rectF.centerY() + ((i - ((strArr2.length - 1) / 2.0f)) * f2), fMin, z);
        }
    }

    private void drawLine(Canvas canvas, String str, float f, float f2, float f3, boolean z) {
        this.paint.setTypeface(this.face);
        int iCharCount = 0;
        while (iCharCount < str.length()) {
            int iCodePointAt = str.codePointAt(iCharCount);
            if (!Character.isWhitespace(iCodePointAt) && !this.paint.hasGlyph(new String(Character.toChars(iCodePointAt)))) {
                this.paint.setTypeface(Typeface.DEFAULT_BOLD);
                break;
            }
            iCharCount += Character.charCount(iCodePointAt);
        }
        this.paint.setTextSize(f3);
        this.paint.setTextAlign(Paint.Align.CENTER);
        this.paint.getTextBounds(str, 0, str.length(), this.ink);
        float f4 = f2 - ((this.ink.top + this.ink.bottom) * 0.5f);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        this.paint.setStrokeWidth(Math.max(0.9f, 0.17f * f3));
        this.paint.setColor(z ? -15251821 : -13350298);
        this.paint.setShadowLayer(0.09f * f3, 0.0f, f3 * 0.08f, -1073737697);
        canvas.drawText(str, f, f4, this.paint);
        this.paint.clearShadowLayer();
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(z ? -8375 : -5589820);
        canvas.drawText(str, f, f4, this.paint);
        if (this.paint.getTypeface() == this.face) {
            this.paint.setTypeface(this.outline);
            this.paint.setColor(z ? -14397798 : -12035211);
            canvas.drawText(str, f, f4, this.paint);
        }
    }
}

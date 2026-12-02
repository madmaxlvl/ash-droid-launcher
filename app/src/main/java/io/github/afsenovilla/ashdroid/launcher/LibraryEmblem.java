package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Original cartridge artwork; no commercial game artwork is bundled. */
final class LibraryEmblem extends View {
  private final Paint paint = new Paint();
  private final int accent;
  private final io.github.afsenovilla.ashdroid.ui.FusionChrome chrome=new io.github.afsenovilla.ashdroid.ui.FusionChrome();

  LibraryEmblem(Context context, int accent) {
    super(context);
    this.accent = accent;
    setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }

  @Override
  protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);
    canvas.save();
    float scale = Math.min(getWidth() / 88f, getHeight() / 100f);
    canvas.translate((getWidth() - 88 * scale) / 2, (getHeight() - 100 * scale) / 2);
    canvas.scale(scale, scale);
    paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.2f);paint.setColor(0xff496982);
    canvas.drawCircle(44,44,36,paint);canvas.drawCircle(44,44,29,paint);
    chrome.crest(canvas,"POKEMON",44,44,45,accent);
    paint.setColor(accent);paint.setStrokeWidth(3);canvas.drawArc(8,8,80,80,-55,75,false,paint);
    paint.setStyle(Paint.Style.FILL);canvas.drawRect(17,87,69,89,paint);
    paint.setColor(0xffa2bad2);paint.setTextSize(8);paint.setTextAlign(Paint.Align.CENTER);canvas.drawText("SELECT  ›",44,80,paint);
    canvas.restore();
  }
}

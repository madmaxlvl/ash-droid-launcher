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
    paint.setColor(0xffa7b5c7);
    canvas.drawRoundRect(new RectF(4, 5, 84, 96), 8, 8, paint);
    paint.setColor(0xffedf2f8);
    canvas.drawRoundRect(new RectF(3, 2, 83, 91), 7, 7, paint);
    paint.setColor(0xff334a62);
    canvas.drawRoundRect(new RectF(9, 9, 77, 73), 4, 4, paint);
    paint.setColor(accent);
    canvas.drawRoundRect(new RectF(12, 12, 74, 70), 3, 3, paint);
    paint.setColor(0x225eafff);
    for (int y = 15; y < 68; y += 6) canvas.drawRect(14, y, 72, y + 2, paint);
    paint.setColor(0xff253c53);
    canvas.drawCircle(43, 41, 23, paint);
    paint.setColor(Color.WHITE);
    canvas.drawCircle(43, 41, 20, paint);
    paint.setColor(0xffd34e5b);
    canvas.drawArc(23, 21, 63, 61, 180, 180, true, paint);
    paint.setColor(0xff253c53);
    canvas.drawRect(21, 39, 65, 43, paint);
    canvas.drawCircle(43, 41, 8, paint);
    paint.setColor(Color.WHITE);
    canvas.drawCircle(43, 41, 4, paint);
    paint.setColor(0xffc4a76d);
    for (int x = 18; x < 72; x += 8) canvas.drawRect(x, 79, x + 5, 89, paint);
    canvas.restore();
  }
}

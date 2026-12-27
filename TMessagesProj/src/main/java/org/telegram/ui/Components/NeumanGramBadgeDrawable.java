package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** neumanGram's rosette-and-crown badge, based on the supplied visual reference. */
public final class NeumanGramBadgeDrawable extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path seal = new Path();
    private final Path crown = new Path();
    private final int color;

    public NeumanGramBadgeDrawable(int color) {
        this.color = color;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        buildPaths();
    }

    private void buildPaths() {
        // Eight softly rounded lobes, matching the reference's seal silhouette.
        float cx = 50f, cy = 50f, outer = 47f, inner = 38f;
        seal.reset();
        for (int i = 0; i < 16; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 8;
            float radius = (i % 2 == 0) ? outer : inner;
            float x = cx + (float) Math.cos(a) * radius;
            float y = cy + (float) Math.sin(a) * radius;
            if (i == 0) seal.moveTo(x, y); else seal.lineTo(x, y);
        }
        seal.close();
        // Crown cut-out: three raised points and a broad curved base.
        crown.reset();
        crown.moveTo(29, 39);
        crown.cubicTo(25, 36, 22, 38, 23, 44);
        crown.lineTo(27, 70);
        crown.cubicTo(28, 78, 34, 82, 42, 82);
        crown.lineTo(58, 82);
        crown.cubicTo(66, 82, 72, 78, 73, 70);
        crown.lineTo(77, 44);
        crown.cubicTo(78, 38, 75, 36, 71, 39);
        crown.lineTo(60, 49);
        crown.cubicTo(57, 52, 54, 50, 53, 46);
        crown.lineTo(50, 29);
        crown.cubicTo(49, 24, 45, 24, 44, 29);
        crown.lineTo(39, 46);
        crown.cubicTo(38, 50, 35, 52, 32, 49);
        crown.close();
    }

    @Override public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        int save = canvas.save();
        canvas.translate(b.left, b.top);
        canvas.scale(b.width() / 100f, b.height() / 100f);
        paint.setColor(color);
        canvas.drawPath(seal, paint);
        paint.setColor(Color.rgb(24, 25, 28));
        canvas.drawPath(crown, paint);
        canvas.restoreToCount(save);
    }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
    @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    @Override public int getIntrinsicWidth() { return 22; }
    @Override public int getIntrinsicHeight() { return 22; }
}

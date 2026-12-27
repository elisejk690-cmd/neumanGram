package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** Smooth neumanGram rosette badge with a transparent crown-shaped center. */
public final class NeumanGramBadgeDrawable extends Drawable {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cutout = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path seal = new Path();
    private final Path crown = new Path();
    private final int color;

    public NeumanGramBadgeDrawable(int color) {
        this.color = color;
        fill.setStyle(Paint.Style.FILL);
        cutout.setStyle(Paint.Style.FILL);
        cutout.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        buildPaths();
    }

    private void buildPaths() {
        // Rounded eight-lobed seal: broad shoulders and soft valleys, not a pointed star.
        seal.reset();
        seal.moveTo(50, 3);
        seal.cubicTo(44, 3, 40, 13, 34, 17);
        seal.cubicTo(28, 21, 16, 16, 10, 21);
        seal.cubicTo(4, 25, 9, 38, 7, 44);
        seal.cubicTo(5, 50, -2, 57, 2, 64);
        seal.cubicTo(5, 71, 17, 76, 19, 83);
        seal.cubicTo(21, 90, 16, 99, 24, 99);
        seal.cubicTo(32, 100, 42, 91, 50, 96);
        seal.cubicTo(58, 91, 68, 100, 76, 99);
        seal.cubicTo(84, 99, 79, 90, 81, 83);
        seal.cubicTo(83, 76, 95, 71, 98, 64);
        seal.cubicTo(102, 57, 95, 50, 93, 44);
        seal.cubicTo(91, 38, 96, 25, 90, 21);
        seal.cubicTo(84, 16, 72, 21, 66, 17);
        seal.cubicTo(60, 13, 56, 3, 50, 3);
        seal.close();

        // Three-point crown is a transparent cut-out, so the surface behind remains visible.
        crown.reset();
        crown.moveTo(28, 37);
        crown.cubicTo(24, 34, 20, 37, 21, 43);
        crown.lineTo(25, 70);
        crown.cubicTo(26, 79, 33, 84, 42, 84);
        crown.lineTo(58, 84);
        crown.cubicTo(67, 84, 74, 79, 75, 70);
        crown.lineTo(79, 43);
        crown.cubicTo(80, 37, 76, 34, 72, 37);
        crown.lineTo(60, 47);
        crown.cubicTo(57, 50, 54, 49, 53, 44);
        crown.lineTo(50, 28);
        crown.cubicTo(49, 22, 45, 22, 44, 28);
        crown.lineTo(39, 44);
        crown.cubicTo(38, 49, 35, 50, 32, 47);
        crown.close();
    }

    @Override public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        int save = canvas.saveLayer(b.left, b.top, b.right, b.bottom, null);
        canvas.translate(b.left, b.top);
        canvas.scale(b.width() / 100f, b.height() / 100f);
        fill.setColor(color);
        canvas.drawPath(seal, fill);
        canvas.drawPath(crown, cutout);
        canvas.restoreToCount(save);
    }

    @Override public void setAlpha(int alpha) { fill.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(android.graphics.ColorFilter filter) { fill.setColorFilter(filter); invalidateSelf(); }
    @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    @Override public int getIntrinsicWidth() { return 27; }
    @Override public int getIntrinsicHeight() { return 27; }
}

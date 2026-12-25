package org.telegram.ui;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

/**
 * neumanGram-local status mark.
 *
 * These marks are app-local labels and do not represent Telegram verification.
 * Only the four built-in statuses are supported.
 */
public final class NeumanGramBadge {

    public enum Type {
        VERIFIED("Verified", Color.rgb(45, 156, 255)),
        SUPPORT("Support", Color.rgb(232, 74, 91)),
        PLUS("Plus", Color.rgb(160, 92, 245)),
        DEVELOPER("Developer", Color.rgb(28, 30, 34));

        public final String title;
        public final int color;

        Type(String title, int color) {
            this.title = title;
            this.color = color;
        }
    }

    private NeumanGramBadge() {
    }

    /**
     * Creates a compact checkmark to place directly beside a display name.
     * The mark intentionally has no background or backing shape.
     */
    public static TextView create(Context context, Type type) {
        TextView mark = new TextView(context);
        mark.setText("\u2713");
        mark.setTextColor(type.color);
        mark.setTextSize(15);
        mark.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        mark.setGravity(android.view.Gravity.CENTER);
        mark.setIncludeFontPadding(false);
        mark.setContentDescription(type.title + " — статус neumanGram");
        mark.setTag(type);
        mark.setPadding(3, 0, 3, 0);
        return mark;
    }

    /**
     * Optional restrained pulse for places where the badge is first displayed.
     * Call only after the view is attached to the window.
     */
    public static void playIntroAnimation(View mark) {
        if (mark == null) {
            return;
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(
                mark, View.ALPHA, 0.55f, 1.0f
        );
        animator.setDuration(420);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
    }
}

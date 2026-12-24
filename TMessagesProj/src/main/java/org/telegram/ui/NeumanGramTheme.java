
package org.telegram.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

public class NeumanGramTheme {

    public static final int BACKGROUND =
            Color.rgb(24, 25, 28);

    public static final int SURFACE =
            Color.rgb(37, 39, 43);

    public static final int ACCENT =
            Color.rgb(145, 150, 165);

    public static final int TEXT =
            Color.rgb(245, 245, 247);

    public static final int SECONDARY =
            Color.rgb(160, 163, 170);

    public static GradientDrawable background(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(24);
        return drawable;
    }

    private NeumanGramTheme() {
    }
}

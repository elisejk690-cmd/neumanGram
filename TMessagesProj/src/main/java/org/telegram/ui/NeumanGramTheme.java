
package org.telegram.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramTheme {

    public static final int BACKGROUND =
            Color.rgb(24, 25, 28);

    public static final int SURFACE =
            Color.rgb(37, 39, 43);

    public static final int ACCENT =
            Color.rgb(145, 150, 165);

    public static final int TEXT =
            Color.WHITE;

    public static final int SECONDARY =
            Color.rgb(160, 163, 170);

    public static GradientDrawable background(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(24);
        return drawable;
    }

    public static TextView createTitle(
            android.content.Context context,
            String title
    ) {
        TextView text = new TextView(context);
        text.setText(title);
        text.setTextColor(TEXT);
        text.setTextSize(25);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setGravity(Gravity.CENTER_VERTICAL);
        return text;
    }

    public static LinearLayout createContainer(
            android.content.Context context
    ) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(BACKGROUND);
        layout.setPadding(20, 20, 20, 20);
        return layout;
    }
}


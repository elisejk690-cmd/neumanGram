
package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramAbout extends LinearLayout {

    public NeumanGramAbout(Context context) {
        super(context);

        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setPadding(24, 60, 24, 24);
        setBackgroundColor(NeumanGramTheme.BACKGROUND);

        TextView logo = new TextView(context);
        logo.setText("N");
        logo.setTextSize(64);
        logo.setTextColor(Color.WHITE);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(
            NeumanGramTheme.background(
                NeumanGramTheme.SURFACE
            )
        );

        addView(logo, new LayoutParams(130, 130));

        TextView name = new TextView(context);
        name.setText("neumanGram");
        name.setTextSize(29);
        name.setTextColor(Color.WHITE);
        name.setPadding(0, 25, 0, 10);
        addView(name);

        TextView version = new TextView(context);
        version.setText("Версия 1.0.0");
        version.setTextSize(15);
        version.setTextColor(NeumanGramTheme.SECONDARY);
        addView(version);

        TextView description = new TextView(context);
        description.setText(
            "Современный мессенджер на Android.\n\n" +
            "Графитовый дизайн. Удобное общение. " +
            "Новые возможности."
        );
        description.setTextSize(16);
        description.setTextColor(Color.WHITE);
        description.setGravity(Gravity.CENTER);
        description.setPadding(10, 35, 10, 10);
        addView(description);
    }
}

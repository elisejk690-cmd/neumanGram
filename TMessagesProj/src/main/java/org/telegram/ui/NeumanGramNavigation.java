
package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramNavigation extends LinearLayout {

    public NeumanGramNavigation(Context context) {
        super(context);

        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Color.rgb(30, 31, 35));
        setPadding(5, 15, 5, 15);

        addTab(context, "Чаты");
        addTab(context, "Контакты");
        addTab(context, "Звонки");
        addTab(context, "Настройки");
    }

    private void addTab(Context context, String name) {
        TextView tab = new TextView(context);

        tab.setText(name);
        tab.setTextSize(12);
        tab.setTextColor(Color.WHITE);
        tab.setGravity(Gravity.CENTER);
        tab.setTypeface(Typeface.DEFAULT_BOLD);

        addView(tab, new LayoutParams(
            0,
            LayoutParams.WRAP_CONTENT,
            1
        ));
    }
}

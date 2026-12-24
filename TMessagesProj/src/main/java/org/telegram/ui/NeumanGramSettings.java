
package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramSettings extends LinearLayout {

    private TextView selectedTheme;

    public NeumanGramSettings(Context context) {
        super(context);

        setOrientation(VERTICAL);
        setPadding(22, 35, 22, 22);
        setBackgroundColor(NeumanGramTheme.BACKGROUND);

        TextView title = new TextView(context);
        title.setText("Настройки");
        title.setTextSize(27);
        title.setTextColor(Color.WHITE);
        addView(title);

        addSection(context, "Оформление");

        addTheme(context, "Тёмная");
        addTheme(context, "Светлая");
        addTheme(context, "Системная");

        addSection(context, "Аккаунт");

        addOption(context, "Профиль");
        addOption(context, "Конфиденциальность");
        addOption(context, "Безопасность");

        addSection(context, "Приложение");

        addOption(context, "Уведомления");
        addOption(context, "Язык");
        addOption(context, "О neumanGram");
    }

    private void addSection(Context context, String name) {
        TextView section = new TextView(context);
        section.setText(name);
        section.setTextSize(18);
        section.setTextColor(NeumanGramTheme.ACCENT);
        section.setPadding(0, 25, 0, 12);
        addView(section);
    }

    private void addTheme(Context context, String theme) {
        TextView item = new TextView(context);
        item.setText(theme);
        item.setTextSize(16);
        item.setTextColor(Color.WHITE);
        item.setPadding(18, 18, 18, 18);
        item.setBackground(
            NeumanGramTheme.background(
                NeumanGramTheme.SURFACE
            )
        );

        LayoutParams params = new LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = 8;

        addView(item, params);

        item.setOnClickListener(v -> {
            if (selectedTheme != null) {
                selectedTheme.setTextColor(Color.WHITE);
            }

            selectedTheme = item;
            item.setTextColor(NeumanGramTheme.ACCENT);
        });
    }

    private void addOption(Context context, String name) {
        TextView item = new TextView(context);
        item.setText(name);
        item.setTextSize(16);
        item.setTextColor(Color.WHITE);
        item.setPadding(18, 18, 18, 18);
        addView(item);
    }
}

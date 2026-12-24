
package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramProfile extends LinearLayout {

    public NeumanGramProfile(Context context) {
        super(context);

        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setBackgroundColor(NeumanGramTheme.BACKGROUND);
        setPadding(24, 50, 24, 24);

        addAvatar();
        addInfo();
        addSettings();
    }

    private void addAvatar() {
        TextView avatar = new TextView(getContext());
        avatar.setText("N");
        avatar.setTextSize(42);
        avatar.setTextColor(Color.WHITE);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(
            NeumanGramTheme.background(
                NeumanGramTheme.SURFACE
            )
        );

        addView(avatar, new LayoutParams(110, 110));
    }

    private void addInfo() {
        TextView name = new TextView(getContext());
        name.setText("Пользователь neumanGram");
        name.setTextSize(22);
        name.setTextColor(Color.WHITE);
        name.setPadding(0, 20, 0, 8);
        addView(name);

        TextView username = new TextView(getContext());
        username.setText("@username");
        username.setTextSize(15);
        username.setTextColor(
            NeumanGramTheme.SECONDARY
        );
        addView(username);
    }

    private void addSettings() {
        String[] options = {
            "Изменить профиль",
            "Имя пользователя",
            "Уведомления",
            "Конфиденциальность",
            "О neumanGram"
        };

        for (String option : options) {
            TextView item = new TextView(getContext());
            item.setText(option);
            item.setTextSize(16);
            item.setTextColor(Color.WHITE);
            item.setPadding(16, 20, 16, 20);
            item.setBackground(
                NeumanGramTheme.background(
                    NeumanGramTheme.SURFACE
                )
            );

            LayoutParams params = new LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            );
            params.topMargin = 12;

            addView(item, params);
        }
    }
}

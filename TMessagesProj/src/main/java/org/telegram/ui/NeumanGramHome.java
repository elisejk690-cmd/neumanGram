
package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramHome extends LinearLayout {

    private final Context context;

    public NeumanGramHome(Context context) {
        super(context);
        this.context = context;

        setOrientation(VERTICAL);
        setBackgroundColor(NeumanGramTheme.BACKGROUND);

        createHeader();
        createChats();
        createNavigation();
    }

    private void createHeader() {
        TextView title = new TextView(context);

        title.setText("neumanGram");
        title.setTextSize(27);
        title.setTextColor(Color.WHITE);
        title.setPadding(20, 35, 20, 25);

        addView(title);
    }

    private void createChats() {
        String[] names = {
            "Избранное",
            "Общий чат",
            "Новости",
            "Друзья"
        };

        String[] messages = {
            "Ваши сохранённые сообщения",
            "Добро пожаловать!",
            "Последние новости",
            "Привет!"
        };

        for (int i = 0; i < names.length; i++) {
            LinearLayout chat = new LinearLayout(context);
            chat.setOrientation(HORIZONTAL);
            chat.setGravity(Gravity.CENTER_VERTICAL);
            chat.setPadding(18, 15, 18, 15);

            TextView avatar = new TextView(context);
            avatar.setText(names[i].substring(0, 1));
            avatar.setTextSize(22);
            avatar.setTextColor(Color.WHITE);
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackground(
                NeumanGramTheme.background(
                    NeumanGramTheme.SURFACE
                )
            );

            chat.addView(avatar,
                new LayoutParams(52, 52));

            LinearLayout info = new LinearLayout(context);
            info.setOrientation(VERTICAL);
            info.setPadding(15, 0, 0, 0);

            TextView name = new TextView(context);
            name.setText(names[i]);
            name.setTextColor(Color.WHITE);
            name.setTextSize(17);

            TextView message = new TextView(context);
            message.setText(messages[i]);
            message.setTextColor(
                NeumanGramTheme.SECONDARY
            );
            message.setTextSize(13);

            info.addView(name);
            info.addView(message);

            chat.addView(info);

            addView(chat,
                new LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
                ));
        }
    }

    private void createNavigation() {
        TextView navigation = new TextView(context);

        navigation.setText(
            "Чаты       Контакты       Настройки"
        );
        navigation.setTextColor(Color.WHITE);
        navigation.setTextSize(14);
        navigation.setGravity(Gravity.CENTER);
        navigation.setPadding(10, 25, 10, 25);

        addView(navigation);
    }
}

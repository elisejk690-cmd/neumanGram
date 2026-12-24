
package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramApp extends LinearLayout {

    private FrameLayout content;

    public NeumanGramApp(Context context) {
        super(context);

        setOrientation(VERTICAL);
        setBackgroundColor(NeumanGramTheme.BACKGROUND);

        content = new FrameLayout(context);

        addView(content, new LayoutParams(
            LayoutParams.MATCH_PARENT,
            0,
            1
        ));

        createNavigation(context);
        showChats(context);
    }

    private void createNavigation(Context context) {
        LinearLayout navigation = new LinearLayout(context);
        navigation.setGravity(Gravity.CENTER);
        navigation.setBackgroundColor(Color.rgb(30, 31, 35));

        addTab(context, navigation, "Чаты", () -> showChats(context));
        addTab(context, navigation, "Звонки", () -> showCalls(context));
        addTab(context, navigation, "Профиль", () -> showProfile(context));
        addTab(context, navigation, "Настройки", () -> showSettings(context));

        addView(navigation, new LayoutParams(
            LayoutParams.MATCH_PARENT,
            65
        ));
    }

    private void addTab(
        Context context,
        LinearLayout navigation,
        String name,
        Runnable action
    ) {
        TextView tab = new TextView(context);
        tab.setText(name);
        tab.setTextColor(Color.WHITE);
        tab.setTextSize(12);
        tab.setGravity(Gravity.CENTER);

        navigation.addView(tab, new LayoutParams(
            0,
            LayoutParams.MATCH_PARENT,
            1
        ));

        tab.setOnClickListener(v -> action.run());
    }

    private void showChats(Context context) {
        setScreen(new NeumanGramHome(context));
    }

    private void showCalls(Context context) {
        setScreen(new NeumanGramCalls(context));
    }

    private void showProfile(Context context) {
        setScreen(new NeumanGramProfile(context));
    }

    private void showSettings(Context context) {
        setScreen(new NeumanGramSettings(context));
    }

    private void setScreen(View view) {
        content.removeAllViews();
        content.addView(view, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));
    }
}


package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class NeumanGramCalls extends LinearLayout {

    public NeumanGramCalls(Context context) {
        super(context);

        setOrientation(VERTICAL);
        setPadding(20, 35, 20, 20);
        setBackgroundColor(NeumanGramTheme.BACKGROUND);

        TextView title = new TextView(context);
        title.setText("Звонки");
        title.setTextSize(27);
        title.setTextColor(Color.WHITE);
        addView(title);

        addCall(context, "Александр", "Входящий звонок", "10:42");
        addCall(context, "Мария", "Исходящий звонок", "Вчера");
        addCall(context, "Друзья", "Групповой звонок", "Понедельник");
    }

    private void addCall(
        Context context,
        String name,
        String type,
        String time
    ) {
        LinearLayout item = new LinearLayout(context);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(15, 18, 15, 18);

        TextView info = new TextView(context);
        info.setText(name + "\n" + type + " · " + time);
        info.setTextSize(16);
        info.setTextColor(Color.WHITE);

        item.addView(info, new LayoutParams(
            0,
            LayoutParams.WRAP_CONTENT,
            1
        ));

        TextView icon = new TextView(context);
        icon.setText("☎");
        icon.setTextSize(24);
        icon.setTextColor(NeumanGramTheme.ACCENT);
        item.addView(icon);

        LayoutParams params = new LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        );
        params.topMargin = 8;

        addView(item, params);
    }
}

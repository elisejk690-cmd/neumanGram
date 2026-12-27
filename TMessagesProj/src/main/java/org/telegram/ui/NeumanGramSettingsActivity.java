package org.telegram.ui;

import android.view.View;
import java.util.ArrayList;
import org.telegram.messenger.NeumanGramPlus;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

/** Dedicated settings hub for neumanGram-only options. */
public class NeumanGramSettingsActivity extends UniversalFragment {
    private static final int ID_PLUS = 1;
    private static final int ID_ICON = 2;
    private static final int ID_GIFTS = 3;

    @Override protected CharSequence getTitle() { return "Настройки neumanGram"; }

    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        boolean enabled = NeumanGramPlus.isEnabled(currentAccount);
        items.add(UItem.asHeader("Мой аккаунт"));
        items.add(UItem.asButton(ID_PLUS, enabled ? "Локальный Plus: включён" : "Локальный Plus: выключен"));
        items.add(UItem.asShadow("Переключатель действует только для твоего аккаунта на этом устройстве. Он не включает официальный Telegram Premium."));
        items.add(UItem.asHeader("Оформление"));
        items.add(UItem.asButton(ID_ICON, "Иконка приложения"));
        items.add(UItem.asButton(ID_GIFTS, "Каталог подарков neumanGram"));
        items.add(UItem.asShadow("Здесь находятся настройки и дополнительные функции именно neumanGram."));
    }

    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_PLUS) {
            boolean enabled = NeumanGramPlus.isEnabled(currentAccount);
            NeumanGramPlus.setEnabled(currentAccount, !enabled);
            listView.adapter.update(true);
        } else if (item.id == ID_ICON) {
            presentFragment(new NeumanGramIconActivity());
        } else if (item.id == ID_GIFTS) {
            presentFragment(new NeumanGramGiftsActivity());
        }
    }

    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
}

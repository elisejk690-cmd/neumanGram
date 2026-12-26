package org.telegram.ui;

import android.view.View;
import java.util.ArrayList;
import org.telegram.messenger.NeumanGramPlus;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

/** Local, device-only neumanGram Plus status and feature overview. */
public class NeumanGramPlusActivity extends UniversalFragment {
    private static final int ID_TOGGLE = 1;

    @Override
    protected CharSequence getTitle() {
        return "neumanGram Plus";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        boolean enabled = NeumanGramPlus.isEnabled(currentAccount);
        items.add(UItem.asHeader("Статус подписки"));
        items.add(UItem.asShadow(enabled ? "Plus активен на этом устройстве для текущего аккаунта." : "Plus не активен на этом устройстве."));
        items.add(UItem.asHeader("Возможности neumanGram Plus"));
        items.add(UItem.asShadow("Дополнительные темы и оформление neumanGram; расширенные настройки профиля; экспериментальные функции приложения по мере их добавления."));
        items.add(UItem.asShadow("Локальный статус хранится на этом устройстве и не синхронизируется с другими устройствами."));
        items.add(UItem.asShadow("neumanGram Plus не является официальной подпиской Telegram Premium и не открывает платные функции Telegram."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}

package org.telegram.ui;

import android.view.View;

import java.util.ArrayList;

import org.telegram.messenger.NeumanGramPlus;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

/**
 * Explains the device-local neumanGram Plus flag without presenting it as
 * an official Telegram Premium entitlement.
 */
public class NeumanGramPlusActivity extends UniversalFragment {
    private static final int ID_OFFICIAL_PREMIUM = 2;
    private static final int ID_TOGGLE_LOCAL_PLUS = 3;

    @Override
    protected CharSequence getTitle() {
        return "neumanGram Plus";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        boolean enabled = NeumanGramPlus.isEnabled(currentAccount);

        items.add(UItem.asHeader("Статус на этом устройстве"));
        items.add(UItem.asShadow(enabled
                ? "neumanGram Plus активен для текущего аккаунта на этом устройстве."
                : "neumanGram Plus пока не выдан этому аккаунту на этом устройстве."));
        items.add(UItem.asButton(ID_TOGGLE_LOCAL_PLUS, enabled ? "Отключить локальный Plus" : "Активировать локальный Plus"));
        items.add(UItem.asHeader("Как это работает"));
        items.add(UItem.asShadow("Это локальный статус neumanGram. Он хранится отдельно для каждого аккаунта на устройстве и не синхронизируется с другими устройствами."));
        items.add(UItem.asShadow("Статус используется только дополнительными функциями самого neumanGram, когда они явно помечены как Plus."));
        items.add(UItem.asShadow("Локальный Plus не меняет данные аккаунта на серверах Telegram и не активирует официальную подписку Telegram Premium."));
        items.add(UItem.asButton(ID_OFFICIAL_PREMIUM, "Открыть страницу официального Premium"));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_TOGGLE_LOCAL_PLUS) {
            boolean enabled = NeumanGramPlus.isEnabled(currentAccount);
            NeumanGramPlus.setEnabled(currentAccount, !enabled);
            showLocalPlusResult(!enabled);
            return;
        }
        if (item.id == ID_OFFICIAL_PREMIUM) {
            // Opens Telegram's normal Premium information/purchase flow.
            // It does not grant or simulate a server-side entitlement.
            presentFragment(new PremiumPreviewFragment("settings"));
        }
    }

    private void showLocalPlusResult(boolean enabled) {
        new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity())
                .setTitle("neumanGram Plus")
                .setMessage(enabled ? "Локальный Plus активирован для твоего аккаунта на этом устройстве."
                        : "Локальный Plus отключён для твоего аккаунта на этом устройстве.")
                .setPositiveButton("Готово", (dialog, which) -> {
                    if (listView != null) listView.adapter.update(true);
                })
                .show();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}

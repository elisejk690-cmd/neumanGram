package org.telegram.ui;

import android.view.View;

import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** Read-only view of the current Star Gifts catalogue loaded from Telegram. */
public class NeumanGramGiftsActivity extends UniversalFragment {
    private static final int ID_LOAD = 1;

    @Override
    protected CharSequence getTitle() {
        return "Подарки neumanGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Каталог подарков"));
        items.add(UItem.asButton(ID_LOAD, "Загрузить актуальный каталог"));
        items.add(UItem.asShadow("Каталог загружается из Telegram. Здесь пока доступен просмотр: покупка, отправка и оплата через nGRAM не подключены."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id != ID_LOAD || getParentActivity() == null) {
            return;
        }
        NeumanGramTelegramGifts.load(currentAccount, gifts -> {
            if (getParentActivity() == null) {
                return;
            }
            if (gifts == null) {
                showResult("Не удалось загрузить каталог. Проверь подключение к Telegram и попробуй позже.");
                return;
            }
            if (gifts.isEmpty()) {
                showResult("Telegram вернул пустой каталог подарков.");
                return;
            }
            StringBuilder result = new StringBuilder();
            int limit = Math.min(gifts.size(), 35);
            for (int i = 0; i < limit; i++) {
                TL_stars.StarGift gift = gifts.get(i);
                if (gift == null) {
                    continue;
                }
                String title = gift.title == null || gift.title.isEmpty()
                        ? "Подарок #" + gift.id : gift.title;
                result.append(title)
                        .append(" — ")
                        .append(gift.stars)
                        .append(" Stars");
                if (gift.sold_out) {
                    result.append(" · распродан");
                } else if (gift.limited && gift.availability_remains >= 0) {
                    result.append(" · осталось: ").append(gift.availability_remains);
                }
                result.append('\n');
            }
            if (gifts.size() > limit) {
                result.append("\nИ ещё ").append(gifts.size() - limit).append(" подарков.");
            }
            showResult(result.toString());
        });
    }

    private void showResult(String message) {
        if (getParentActivity() == null) {
            return;
        }
        new AlertDialog.Builder(getParentActivity())
                .setTitle("Каталог подарков")
                .setMessage(message)
                .setPositiveButton("Закрыть", null)
                .show();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}

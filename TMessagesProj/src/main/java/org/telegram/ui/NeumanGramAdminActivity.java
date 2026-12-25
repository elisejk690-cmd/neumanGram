package org.telegram.ui;

import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** neumanGram administrator dashboard. Server actions remain unavailable until identity proof is configured. */
public class NeumanGramAdminActivity extends UniversalFragment {
    private static final int ID_SEARCH = 1;
    private static final int ID_BADGES = 2;
    private static final int ID_WALLET = 3;
    private static final int ID_STARS = 4;
    private static final int ID_AUDIT = 5;

    @Override
    protected CharSequence getTitle() {
        return "Админ-панель neumanGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Управление"));
        items.add(UItem.asButton(ID_SEARCH, "Найти пользователя по @username"));
        items.add(UItem.asButton(ID_BADGES, "Выданные значки"));
        items.add(UItem.asButton(ID_WALLET, "Управление nGram Wallet"));
        items.add(UItem.asButton(ID_STARS, "Локальные Stars"));
        items.add(UItem.asButton(ID_AUDIT, "Журнал действий"));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader("Доступ к серверу"));
        items.add(UItem.asButton(6, "Проверка подключения"));
        items.add(UItem.asShadow("Здесь будут только локальные функции neumanGram. Значки, nGram и локальные Stars не меняют официальные данные Telegram."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        String title;
        String message;
        switch (item.id) {
            case ID_SEARCH:
                title = "Поиск пользователя";
                message = "Поиск будет доступен после настройки защищённой авторизации сервера. Сейчас сервер не принимает команды из приложения.";
                break;
            case ID_BADGES:
                title = "Значки neumanGram";
                message = "Фиксированные типы: Verified, Support, Developer и Plus. Выдача и снятие пока заблокированы до настройки авторизации.";
                break;
            case ID_WALLET:
                title = "nGram Wallet";
                message = "Внутренний баланс приложения, не реальные деньги. Выдача и списание пока заблокированы до настройки авторизации.";
                break;
            case ID_STARS:
                title = "Локальные Stars";
                message = "Это отдельный баланс neumanGram, не официальный Telegram Stars. Управление пока заблокировано.";
                break;
            case ID_AUDIT:
                title = "Журнал действий";
                message = "Журнал будет доступен после подключения защищённого серверного входа.";
                break;
            default:
                title = "Подключение";
                message = "Серверный адрес локальный и недоступен телефону. Сначала нужно настроить защищённое соединение HTTPS и проверку личности администратора.";
                break;
        }
        new AlertDialog.Builder(getContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Понятно", null)
            .show();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}

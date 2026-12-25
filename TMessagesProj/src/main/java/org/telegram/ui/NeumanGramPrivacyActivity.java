package org.telegram.ui;

import android.view.View;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** neumanGram privacy and security hub. All entries open Telegram's existing, real settings screens. */
public class NeumanGramPrivacyActivity extends UniversalFragment {
    private static final int ID_PRIVACY = 1;
    private static final int ID_BLOCKED = 2;
    private static final int ID_DEVICES = 3;
    private static final int ID_WEB_SESSIONS = 4;
    private static final int ID_PASSCODE = 5;
    private static final int ID_DATA = 6;

    @Override
    protected CharSequence getTitle() {
        return "Приватность neumanGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Защита аккаунта Telegram"));
        items.add(UItem.asButton(ID_PRIVACY, "Настройки приватности"));
        items.add(UItem.asButton(ID_BLOCKED, "Заблокированные пользователи"));
        items.add(UItem.asButton(ID_DEVICES, "Активные устройства"));
        items.add(UItem.asButton(ID_WEB_SESSIONS, "Веб-сеансы"));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader("Защита приложения"));
        items.add(UItem.asButton(ID_PASSCODE, "Код-пароль и блокировка"));
        items.add(UItem.asButton(ID_DATA, "Данные и хранилище"));
        items.add(UItem.asShadow("Настройки открывают штатные экраны Telegram. Изменения применяются к вашему аккаунту и устройству; скрытые данные других пользователей не раскрываются."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_PRIVACY:
                presentFragment(new PrivacySettingsActivity());
                break;
            case ID_BLOCKED:
                presentFragment(new PrivacyUsersActivity());
                break;
            case ID_DEVICES:
                presentFragment(new SessionsActivity(SessionsActivity.TYPE_DEVICES));
                break;
            case ID_WEB_SESSIONS:
                presentFragment(new SessionsActivity(SessionsActivity.TYPE_WEB_SESSIONS));
                break;
            case ID_PASSCODE:
                presentFragment(new PasscodeActivity(PasscodeActivity.TYPE_MANAGE_CODE_SETTINGS));
                break;
            case ID_DATA:
                presentFragment(new DataSettingsActivity());
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
package org.telegram.ui;

import android.text.InputType;
import android.view.View;
import android.widget.EditText;

import org.telegram.messenger.ContactsController;
import org.telegram.messenger.NeumanGramTelegramData;
import org.telegram.tgnet.TLRPC;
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
    private static final int ID_LOCAL_PLUS = 7;

    @Override
    protected CharSequence getTitle() {
        return "Админ-панель neumanGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Управление"));
        items.add(UItem.asButton(ID_SEARCH, "Найти пользователя по @username"));
        items.add(UItem.asButton(ID_BADGES, "Выданные значки"));
        items.add(UItem.asButton(ID_WALLET, "Управление nGRAM Wallet"));
        items.add(UItem.asButton(ID_STARS, "Локальные Stars"));
        items.add(UItem.asButton(ID_AUDIT, "Журнал действий"));
        items.add(UItem.asButton(ID_LOCAL_PLUS, "Выдать / снять локальный Plus"));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader("Доступ к серверу"));
        items.add(UItem.asButton(6, "Проверка подключения"));
        items.add(UItem.asShadow("Поиск обращается к Telegram и находит публичные username. Значки, nGram и локальные Stars — отдельные функции neumanGram и не меняют официальные данные Telegram."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_SEARCH) {
            showTelegramUserSearch();
            return;
        }
        String title;
        String message;
        switch (item.id) {
            case ID_BADGES:
                title = "Значки neumanGram";
                message = "Фиксированные типы: Verified, Support, Developer и Plus. Выдача и снятие пока заблокированы до настройки безопасной авторизации администратора.";
                break;
            case ID_WALLET:
                title = "nGRAM Wallet";
                message = "Внутренний баланс приложения, не реальные деньги. Выдача и списание пока заблокированы до настройки безопасной авторизации администратора.";
                break;
            case ID_STARS:
                title = "Локальные Stars";
                message = "Это отдельный баланс neumanGram, не официальный Telegram Stars. Управление пока заблокировано.";
                break;
            case ID_AUDIT:
                title = "Журнал действий";
                message = "Журнал будет доступен после подключения защищённого серверного входа.";
                break;
            case ID_LOCAL_PLUS:
                boolean enabled = org.telegram.messenger.NeumanGramPlus.isEnabled(currentAccount);
                org.telegram.messenger.NeumanGramPlus.setEnabled(currentAccount, !enabled);
                title = "neumanGram Plus";
                message = !enabled ? "Локальный Plus включён для текущего аккаунта на этом устройстве." : "Локальный Plus отключён для текущего аккаунта на этом устройстве.";
                break;
            default:
                title = "Подключение";
                message = "Серверный адрес локальный и недоступен телефону. Сначала нужно настроить защищённое соединение HTTPS и проверку личности администратора.";
                break;
        }
        new AlertDialog.Builder(getParentActivity())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Понятно", null)
            .show();
    }

    private void showTelegramUserSearch() {
        EditText input = new EditText(getParentActivity());
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        input.setHint("@username");

        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle("Поиск в Telegram");
        builder.setMessage("Введите публичный username. Поиск выполняется через Telegram, а не только по базе neumanGram.");
        builder.setView(input);
        builder.setNegativeButton("Отмена", null);
        builder.setPositiveButton("Найти", (dialog, which) -> {
            String username = input.getText() == null ? "" : input.getText().toString().trim();
            if (username.isEmpty()) {
                showSearchMessage("Введите username Telegram.");
                return;
            }
            NeumanGramTelegramData.resolveUsername(currentAccount, username, this::showResolvedPeer);
        });
        showDialog(builder.create());
    }

    private void showResolvedPeer(TLRPC.TL_contacts_resolvedPeer resolved) {
        if (resolved == null || ((resolved.users == null || resolved.users.isEmpty())
                && (resolved.chats == null || resolved.chats.isEmpty()))) {
            showSearchMessage("Telegram не нашёл этот публичный username. Закрытые аккаунты таким способом обнаружить нельзя.");
            return;
        }
        StringBuilder result = new StringBuilder();
        if (resolved.users != null && !resolved.users.isEmpty()) {
            TLRPC.User user = resolved.users.get(0);
            result.append("Пользователь: ").append(ContactsController.formatName(user.first_name, user.last_name));
            if (user.username != null && !user.username.isEmpty()) {
                result.append("\nUsername: @").append(user.username);
            }
            result.append("\nTelegram ID: ").append(user.id);
            showBadgeActions(user);
            return;
        } else {
            TLRPC.Chat chat = resolved.chats.get(0);
            result.append(chat.broadcast ? "Канал: " : "Группа: ").append(chat.title);
            if (chat.username != null && !chat.username.isEmpty()) {
                result.append("\nUsername: @").append(chat.username);
            }
            result.append("\nTelegram ID: ").append(chat.id);
        }
        result.append("\n\nНайдено через Telegram.");
        showSearchMessage(result.toString());
    }

    private void showBadgeActions(TLRPC.User user) {
        final String[] types = {
                org.telegram.messenger.NeumanGramBadges.VERIFIED,
                org.telegram.messenger.NeumanGramBadges.SUPPORT,
                org.telegram.messenger.NeumanGramBadges.PLUS,
                org.telegram.messenger.NeumanGramBadges.DEVELOPER
        };
        final String[] labels = {"Verified — синяя", "Support — красная", "Plus — фиолетовая", "Developer — графитовая"};
        new AlertDialog.Builder(getParentActivity())
                .setTitle("Значки для @" + (user.username == null ? user.id : user.username))
                .setItems(labels, (dialog, which) -> showBadgeToggle(user, types[which], labels[which]))
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private void showBadgeToggle(TLRPC.User user, String type, String label) {
        boolean granted = org.telegram.messenger.NeumanGramBadges.has(user.id, type);
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity())
                .setTitle(label)
                .setMessage("Пользователь: " + ContactsController.formatName(user.first_name, user.last_name)
                        + "\n@" + (user.username == null ? "" : user.username)
                        + "\n\n" + (granted ? "Значок сейчас выдан." : "Значок сейчас не выдан.")
                        + "\nИзменение действует локально на этом устройстве.");
        builder.setPositiveButton(granted ? "Оставить" : "Выдать", (dialog, which) -> {
            if (!granted) {
                org.telegram.messenger.NeumanGramBadges.grant(user.id, type);
                showSearchMessage("Значок " + label + " выдан @" + user.username + " на этом устройстве.");
            }
        });
        if (granted) {
            builder.setNegativeButton("Снять значок", (dialog, which) -> {
                org.telegram.messenger.NeumanGramBadges.revoke(user.id, type);
                showSearchMessage("Значок " + label + " снят с @" + user.username + " на этом устройстве.");
            });
        } else {
            builder.setNegativeButton("Отмена", null);
        }
        builder.show();
    }

    private void showSearchMessage(String message) {
        if (getParentActivity() == null) {
            return;
        }
        new AlertDialog.Builder(getParentActivity())
            .setTitle("Результат поиска")
            .setMessage(message)
            .setPositiveButton("ОК", null)
            .show();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
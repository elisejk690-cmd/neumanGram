package org.telegram.ui;

import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.net.Uri;
import org.json.JSONObject;

import org.telegram.messenger.ContactsController;
import org.telegram.messenger.NeumanGramTelegramData;
import org.telegram.messenger.NeumanGramAdminApi;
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
        items.add(UItem.asButton(6, "Настроить HTTPS-подключение"));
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
                message = NeumanGramAdminApi.isConfigured() ? "Найди пользователя по @username, затем выбери значок. Изменения будут отправлены на сервер." : "Сначала настрой HTTPS-подключение к серверу.";
                break;
            case ID_WALLET:
                showWalletDialog();
                return;
            case ID_STARS:
                title = "Локальные Stars";
                message = "Это отдельный баланс neumanGram, не официальный Telegram Stars. Управление пока заблокировано.";
                break;
            case ID_AUDIT:
                NeumanGramAdminApi.request("GET", "/admin/actions?limit=30", null, (data, error) -> showSearchMessage(error != null ? error : "Последние действия сервера:\\n" + data.optJSONArray("actions")));
                return;
            case ID_LOCAL_PLUS:
                showSearchMessage("Выдача Plus пользователю выполняется через поиск пользователя и серверный значок Plus. Локальный переключатель оставлен отдельно для тестирования.");
                return;
            default:
                showConnectionDialog();
                return;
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
                        + "\nTelegram ID: " + user.id
                        + "\n\n" + (granted ? "Значок уже выдан на этом устройстве." : "Значок ещё не выдан.")
                        + "\n\nВыдача сразу отобразится в профиле и чатах на этом устройстве.");
        if (!granted) {
            builder.setPositiveButton("Выдать галочку", (dialog, which) -> {
                org.telegram.messenger.NeumanGramBadges.grant(user.id, type);
                showSearchMessage("Галочка " + label + " выдана пользователю @" +
                        (user.username == null ? user.id : user.username) + ".");
            });
        } else {
            builder.setPositiveButton("Снять галочку", (dialog, which) -> {
                org.telegram.messenger.NeumanGramBadges.revoke(user.id, type);
                showSearchMessage("Галочка " + label + " снята у пользователя @" +
                        (user.username == null ? user.id : user.username) + ".");
            });
        }
        builder.setNegativeButton("Назад", (dialog, which) -> showBadgeActions(user));
        builder.show();
    }


    private void applyServerBadge(TLRPC.User user, String type, String label, boolean grant) {
        if (!NeumanGramAdminApi.isConfigured()) {
            showSearchMessage("Сначала настрой HTTPS-подключение в разделе «Проверка подключения».");
            return;
        }
        try {
            JSONObject sync = new JSONObject();
            sync.put("telegram_id", user.id);
            sync.put("username", user.username);
            NeumanGramAdminApi.request("POST", "/admin/users/sync", sync, (data, error) -> {
                if (error != null) { showSearchMessage("Не удалось синхронизировать пользователя: " + error); return; }
                String path = "/admin/badges/" + Uri.encode(user.username);
                if (grant) {
                    try {
                        JSONObject body = new JSONObject();
                        body.put("badge_type", type);
                        body.put("description", "neumanGram " + label);
                        NeumanGramAdminApi.request("POST", path, body, (result, failure) ->
                            showSearchMessage(failure == null ? "Значок " + label + " выдан @" + user.username + " на сервере." : "Ошибка: " + failure));
                    } catch (Exception e) { showSearchMessage(e.getMessage()); }
                } else {
                    NeumanGramAdminApi.request("DELETE", path + "/" + type, null, (result, failure) ->
                        showSearchMessage(failure == null ? "Значок " + label + " снят с @" + user.username + " на сервере." : "Ошибка: " + failure));
                }
            });
        } catch (Exception e) { showSearchMessage(e.getMessage()); }
    }

    private void showConnectionDialog() {
        LinearLayout layout = new LinearLayout(getParentActivity());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 8, 24, 0);
        EditText endpoint = new EditText(getParentActivity());
        endpoint.setSingleLine(true);
        endpoint.setHint("https://api.example.com");
        endpoint.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        EditText token = new EditText(getParentActivity());
        token.setSingleLine(true);
        token.setHint("Секретный токен администратора (32+ символа)");
        token.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(endpoint);
        layout.addView(token);
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle("Подключение neumanGram API");
        builder.setMessage("Нужен публичный HTTPS-адрес API и токен, настроенный на сервере. Токен хранится только в памяти до закрытия приложения и не записывается в APK.");
        builder.setView(layout);
        builder.setNegativeButton("Отмена", null);
        builder.setPositiveButton("Подключить", (d, w) -> {
            try {
                NeumanGramAdminApi.configure(endpoint.getText().toString(), token.getText().toString());
                NeumanGramAdminApi.request("GET", "/health", null, (data, error) ->
                    showSearchMessage(error == null ? "Соединение установлено: " + data.optString("service") : "Ошибка подключения: " + error));
            } catch (Exception e) { showSearchMessage(e.getMessage()); }
        });
        builder.show();
    }

    private void showWalletDialog() {
        LinearLayout layout = new LinearLayout(getParentActivity());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 8, 24, 0);
        EditText username = new EditText(getParentActivity()); username.setSingleLine(true); username.setHint("@username");
        EditText amount = new EditText(getParentActivity()); amount.setSingleLine(true); amount.setHint("Количество nGRAM (+ выдать / - списать)");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText reason = new EditText(getParentActivity()); reason.setSingleLine(true); reason.setHint("Причина (не менее 3 символов)");
        layout.addView(username); layout.addView(amount); layout.addView(reason);
        new AlertDialog.Builder(getParentActivity()).setTitle("nGRAM Wallet")
            .setMessage("Внутренние единицы приложения, не реальные деньги. Списание ниже нуля запрещено.")
            .setView(layout).setNegativeButton("Отмена", null)
            .setPositiveButton("Применить", (d, w) -> {
                if (!NeumanGramAdminApi.isConfigured()) { showSearchMessage("Сначала настрой HTTPS-подключение."); return; }
                try {
                    String name = username.getText().toString().trim().replace("@", "");
                    int value = Integer.parseInt(amount.getText().toString().trim());
                    JSONObject body = new JSONObject();
                    body.put("amount", value); body.put("reason", reason.getText().toString().trim());
                    body.put("operation_id", java.util.UUID.randomUUID().toString());
                    NeumanGramAdminApi.request("POST", "/admin/wallet/" + Uri.encode(name) + "/adjust", body,
                        (data, error) -> showSearchMessage(error == null ? "Баланс @" + name + ": " + data.optLong("balance") + " nGRAM" : "Ошибка: " + error));
                } catch (Exception e) { showSearchMessage("Проверь username и количество nGRAM."); }
            }).show();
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
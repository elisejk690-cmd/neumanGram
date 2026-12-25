/*
 * neumanGram Telegram data access.
 *
 * This class reads the real Telegram account cache and asks Telegram to refresh it.
 * It does not create mock users, chats, or channels.
 */
package org.telegram.messenger;

import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class NeumanGramTelegramData {

    private NeumanGramTelegramData() {
    }

    /** Returns a copy of the account's real Telegram dialogs (private chats, groups and channels). */
    public static ArrayList<TLRPC.Dialog> getDialogs(int account, int folderId) {
        ArrayList<TLRPC.Dialog> dialogs = MessagesController.getInstance(account).getDialogs(folderId);
        return dialogs == null ? new ArrayList<>() : new ArrayList<>(dialogs);
    }

    /** Returns users already received from Telegram for this account. */
    public static ArrayList<TLRPC.User> getUsers(int account) {
        ArrayList<TLRPC.User> result = new ArrayList<>(
                MessagesController.getInstance(account).getUsers().values()
        );
        Collections.sort(result, Comparator.comparing(
                user -> ContactsController.formatName(user.first_name, user.last_name),
                String.CASE_INSENSITIVE_ORDER
        ));
        return result;
    }

    /** Returns groups and channels already received from Telegram for this account. */
    public static ArrayList<TLRPC.Chat> getChats(int account) {
        ArrayList<TLRPC.Chat> result = new ArrayList<>(
                MessagesController.getInstance(account).getChats().values()
        );
        Collections.sort(result, Comparator.comparing(
                chat -> chat.title == null ? "" : chat.title,
                String.CASE_INSENSITIVE_ORDER
        ));
        return result;
    }

    /**
     * Requests real account data from Telegram.
     * Results arrive through Telegram's normal controllers and notifications.
     */
    public static void refresh(int account) {
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT
                || !UserConfig.getInstance(account).isClientActivated()) {
            return;
        }
        ContactsController.getInstance(account).loadContacts(false, 0);
        MessagesController.getInstance(account).loadDialogs(0, 0, 100, false);
    }


    /**
     * Resolves a public Telegram username through Telegram itself.
     * This can find users, groups and channels that are not in the local cache.
     * The resolved peers are also inserted into Telegram's normal account cache.
     *
     * @return Telegram request id, or 0 when the input/account is invalid.
     */
    public static int resolveUsername(int account, String username,
                                      Utilities.Callback<TLRPC.TL_contacts_resolvedPeer> callback) {
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT
                || !UserConfig.getInstance(account).isClientActivated()
                || username == null) {
            if (callback != null) {
                AndroidUtilities.runOnUIThread(() -> callback.run(null));
            }
            return 0;
        }

        String normalized = username.trim();
        while (normalized.startsWith("@")) {
            normalized = normalized.substring(1);
        }
        if (normalized.isEmpty() || normalized.contains(" ") || normalized.length() > 64) {
            if (callback != null) {
                AndroidUtilities.runOnUIThread(() -> callback.run(null));
            }
            return 0;
        }

        TLRPC.TL_contacts_resolveUsername request = new TLRPC.TL_contacts_resolveUsername();
        request.username = normalized;
        return ConnectionsManager.getInstance(account).sendRequest(request, (response, error) ->
                AndroidUtilities.runOnUIThread(() -> {
                    if (response instanceof TLRPC.TL_contacts_resolvedPeer) {
                        TLRPC.TL_contacts_resolvedPeer resolved =
                                (TLRPC.TL_contacts_resolvedPeer) response;
                        MessagesController controller = MessagesController.getInstance(account);
                        controller.putUsers(resolved.users, false);
                        controller.putChats(resolved.chats, false);
                        if (callback != null) {
                            callback.run(resolved);
                        }
                    } else if (callback != null) {
                        callback.run(null);
                    }
                })
        );
    }

    /** Finds a user or channel only if Telegram has already resolved it for this account. */
    public static Object findCachedPeer(int account, String username) {
        if (username == null) {
            return null;
        }
        String normalized = username.trim();
        while (normalized.startsWith("@")) {
            normalized = normalized.substring(1);
        }
        if (normalized.isEmpty()) {
            return null;
        }
        return MessagesController.getInstance(account).getUserOrChat(normalized);
    }
}

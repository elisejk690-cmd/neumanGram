package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Device-local neumanGram Plus entitlement.
 * This is an app-only feature flag; it never changes Telegram server entitlements
 * or unlocks official Telegram Premium features.
 */
public final class NeumanGramPlus {
    private static final String PREFS = "neumangram_local_plus";
    private NeumanGramPlus() {}

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String key(int account) {
        long userId = UserConfig.getInstance(account).getClientUserId();
        return "plus_" + userId;
    }

    public static boolean isEnabled(int account) {
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT
                || !UserConfig.getInstance(account).isClientActivated()) {
            return false;
        }
        return prefs().getBoolean(key(account), false);
    }

    public static void setEnabled(int account, boolean enabled) {
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT
                || !UserConfig.getInstance(account).isClientActivated()) {
            return;
        }
        prefs().edit().putBoolean(key(account), enabled).apply();
    }
}

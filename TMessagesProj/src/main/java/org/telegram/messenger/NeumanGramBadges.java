package org.telegram.messenger;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import java.util.Set;

/** Device-local neumanGram badges; these do not alter official Telegram verification. */
public final class NeumanGramBadges {
    public static final String VERIFIED = "verified";
    public static final String SUPPORT = "support";
    public static final String DEVELOPER = "developer";
    public static final String PLUS = "plus";
    private static final String PREFS = "neumangram_local_badges";
    private NeumanGramBadges() {}
    private static android.content.SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    private static String key(long id) { return "user_" + id; }
    public static boolean isValid(String type) {
        return VERIFIED.equals(type) || SUPPORT.equals(type) || DEVELOPER.equals(type) || PLUS.equals(type);
    }
    public static boolean has(long id, String type) {
        return id > 0 && isValid(type) && prefs().getStringSet(key(id), java.util.Collections.emptySet()).contains(type);
    }
    public static void grant(long id, String type) {
        if (id <= 0 || !isValid(type)) return;
        Set<String> values = new java.util.HashSet<>(prefs().getStringSet(key(id), java.util.Collections.emptySet()));
        values.add(type);
        prefs().edit().putStringSet(key(id), values).apply();
    }
    public static void revoke(long id, String type) {
        if (id <= 0 || !isValid(type)) return;
        Set<String> values = new java.util.HashSet<>(prefs().getStringSet(key(id), java.util.Collections.emptySet()));
        values.remove(type);
        if (values.isEmpty()) prefs().edit().remove(key(id)).apply();
        else prefs().edit().putStringSet(key(id), values).apply();
    }
    public static String getPrimary(long id) {
        if (has(id, DEVELOPER)) return DEVELOPER;
        if (has(id, VERIFIED)) return VERIFIED;
        if (has(id, SUPPORT)) return SUPPORT;
        if (has(id, PLUS)) return PLUS;
        return null;
    }
    public static int getColor(String type) {
        if (VERIFIED.equals(type)) return android.graphics.Color.rgb(92, 178, 246);
        if (SUPPORT.equals(type)) return android.graphics.Color.rgb(238, 65, 75);
        if (PLUS.equals(type)) return android.graphics.Color.rgb(165, 105, 245);
        return android.graphics.Color.rgb(42, 44, 49);
    }

    public static org.telegram.ui.Components.NeumanGramBadgeDrawable createDrawable(String type) {
        return new org.telegram.ui.Components.NeumanGramBadgeDrawable(getColor(type));
    }

    public static String getDescription(String type) {
        if (VERIFIED.equals(type)) return "Подтверждённый статус neumanGram. Этот аккаунт отмечен системой neumanGram.";
        if (SUPPORT.equals(type)) return "Команда neumanGram. Пользователь помогает поддерживать и развивать проект.";
        if (PLUS.equals(type)) return "neumanGram Plus. Дополнительный статус и возможности внутри neumanGram.";
        return "Разработчик neumanGram. Пользователь участвует в разработке проекта.";
    }

    /** Names remain plain text; the actual badge is rendered as the shared graphic drawable. */
    public static CharSequence decorateName(long id, CharSequence name) {
        return name;
    }
}

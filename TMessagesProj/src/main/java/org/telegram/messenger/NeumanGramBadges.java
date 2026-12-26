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
    public static CharSequence decorateName(long id, CharSequence name) {
        String type = getPrimary(id);
        if (type == null || name == null) return name;
        int color = VERIFIED.equals(type) ? Color.rgb(45,145,255)
                : SUPPORT.equals(type) ? Color.rgb(238,65,75)
                : DEVELOPER.equals(type) ? Color.rgb(35,35,38)
                : Color.rgb(165,105,245);
        SpannableStringBuilder out = new SpannableStringBuilder(name);
        int start = out.length();
        out.append("  ✓");
        out.setSpan(new ForegroundColorSpan(color), start, out.length(), SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }
}
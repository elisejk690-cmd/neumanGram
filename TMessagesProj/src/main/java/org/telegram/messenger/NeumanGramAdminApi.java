package org.telegram.messenger;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Session-only admin API client. Requires an HTTPS endpoint and a server-issued admin secret. */
public final class NeumanGramAdminApi {
    public interface Result { void onResult(JSONObject data, String error); }
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile String baseUrl;
    private static volatile String bearer;
    private NeumanGramAdminApi() {}

    public static void configure(String endpoint, String token) {
        String value = endpoint == null ? "" : endpoint.trim();
        while (value.endsWith("/")) value = value.substring(0, value.length() - 1);
        if (!value.startsWith("https://") || value.length() > 240) throw new IllegalArgumentException("Нужен HTTPS-адрес сервера.");
        if (token == null || token.trim().length() < 32) throw new IllegalArgumentException("Токен должен содержать не менее 32 символов.");
        baseUrl = value;
        bearer = token.trim();
    }
    public static void clearSession() { baseUrl = null; bearer = null; }
    public static boolean isConfigured() { return baseUrl != null && bearer != null; }

    public static void request(String method, String path, JSONObject body, Result callback) {
        final String url = baseUrl, token = bearer;
        if (url == null || token == null) {
            deliver(callback, null, "Сначала настройте HTTPS-подключение.");
            return;
        }
        EXECUTOR.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL target = new URL(url + path);
                connection = (HttpURLConnection) target.openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + token);
                if (body != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    try (OutputStream out = connection.getOutputStream()) {
                        out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }
                int status = connection.getResponseCode();
                InputStream stream = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
                StringBuilder response = new StringBuilder();
                if (stream != null) try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                }
                JSONObject json = response.length() == 0 ? new JSONObject() : new JSONObject(response.toString());
                if (status < 200 || status >= 300) {
                    String detail = json.optString("detail", "HTTP " + status);
                    deliver(callback, null, detail);
                } else deliver(callback, json, null);
            } catch (Exception e) {
                deliver(callback, null, e.getMessage() == null ? "Ошибка соединения" : e.getMessage());
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }
    private static void deliver(Result callback, JSONObject data, String error) {
        if (callback != null) MAIN.post(() -> callback.onResult(data, error));
    }
}

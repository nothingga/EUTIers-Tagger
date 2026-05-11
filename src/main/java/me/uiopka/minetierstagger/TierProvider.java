package me.uiopka.minetierstagger;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class TierProvider {
    private static final Map<String, String> cache = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> loading = new ConcurrentHashMap<>();
    public static String currentMode = "sword"; // sword, axe, pot, mace

    public static String getTier(String username) {
        if (username == null || username.isEmpty()) return "None";

        if (cache.containsKey(username)) return cache.get(username);

        if (!loading.getOrDefault(username, false)) {
            loading.put(username, true);

            CompletableFuture.runAsync(() -> {
                try {
                    URI uri = new URI("https://minetiers.onrender.com/api/v1/player/" + username);
                    HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(4000);

                    if (conn.getResponseCode() == 200) {
                        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                        JsonObject response = JsonParser.parseReader(in).getAsJsonObject();

                        String foundTier = "None";
                        if (response.has("data")) {
                            JsonObject tiers = response.get("data").getAsJsonObject().getAsJsonObject("tiers");
                            if (tiers.has(currentMode)) {
                                foundTier = tiers.get(currentMode).getAsString();
                            }
                        }
                        cache.put(username, foundTier);
                    } else {
                        cache.put(username, "None");
                    }
                } catch (Exception e) {
                    cache.put(username, "None"); // Защита от спама при ошибке
                } finally {
                    loading.put(username, false);
                }
            });
        }
        return "None";
    }

    public static void clearCache() {
        cache.clear();
        loading.clear();
    }
}
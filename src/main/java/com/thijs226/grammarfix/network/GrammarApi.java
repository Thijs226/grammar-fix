
package com.thijs226.grammarfix.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.thijs226.grammarfix.config.Config;

public class GrammarApi {

    private static final Gson GSON = new Gson();
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static CompletableFuture<String> correctGrammar(String message) {
        Config cfg = Config.getInstance();
        String key = cfg.apiKey == null ? "" : cfg.apiKey.trim(); 
        if (key == null || key.isBlank()) {
            return CompletableFuture.completedFuture(null);
        }

        JsonObject body = new JsonObject();
        body.addProperty("type", "GRAMMAR_CHECKER");
    body.addProperty("model", cfg.getResolvedModel());
        body.addProperty("conversationId", "GRAMMAR_CHECKER");

        JsonObject promptObject = new JsonObject();
        promptObject.addProperty("prompt", message);
        body.add("promptObject", promptObject);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.1min.ai/api/features"))
                .header("API-KEY", key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    if (resp.statusCode() != 200) return null;
                    JsonObject root = GSON.fromJson(resp.body(), JsonObject.class);
                    JsonObject aiRecord = root.getAsJsonObject("aiRecord");
                    if (aiRecord == null) return null;
                    JsonObject detail = aiRecord.getAsJsonObject("aiRecordDetail");
                    if (detail == null) return null;
                    JsonArray resultArray = detail.getAsJsonArray("resultObject");
                    if (resultArray == null || resultArray.isEmpty()) return null;
                    return resultArray.get(0).getAsString();
                })
                .exceptionally(e -> null);
    }
}

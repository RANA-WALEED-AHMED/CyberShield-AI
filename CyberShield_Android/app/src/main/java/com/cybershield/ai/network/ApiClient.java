package com.cybershield.ai.network;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.models.QuizQuestion;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.utils.PrefsManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * OkHttp client communicating with the CyberShield Python FastAPI Backend.
 * Keeps third-party API keys (Gemini, VirusTotal) completely out of the APK.
 */
public class ApiClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final PrefsManager prefsManager;
    private final Gson gson = new Gson();
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public ApiClient(Context context) {
        this.prefsManager = new PrefsManager(context);
        this.client = new OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .build();
    }

    public static class ChatApiResponse {
        public String reply;
        public String source;
        public String model;
        public boolean isDemo;
        public String disclaimer;
    }

    public void checkHealth(ApiCallback<JsonObject> callback) {
        executor.execute(() -> {
            Request req = new Request.Builder()
                    .url(prefsManager.getBackendUrl() + "/health")
                    .get()
                    .build();
            try (Response resp = client.newCall(req).execute()) {
                if (!resp.isSuccessful() || resp.body() == null) {
                    postError(callback, "Backend returned HTTP " + resp.code());
                    return;
                }
                JsonObject obj = gson.fromJson(resp.body().string(), JsonObject.class);
                postSuccess(callback, obj);
            } catch (Exception e) {
                postError(callback, "Backend unreachable: " + e.getMessage());
            }
        });
    }

    public void sendChat(String message, List<ChatMessage> history, String language, ApiCallback<ChatApiResponse> callback) {
        executor.execute(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("message", message);
                body.addProperty("language", language != null ? language : "en");

                JsonArray histArray = new JsonArray();
                if (history != null) {
                    int start = Math.max(0, history.size() - 8);
                    for (int i = start; i < history.size(); i++) {
                        ChatMessage m = history.get(i);
                        JsonObject item = new JsonObject();
                        item.addProperty("role", ChatMessage.ROLE_AI.equals(m.getRole()) ? "model" : "user");
                        item.addProperty("content", m.getContent());
                        histArray.add(item);
                    }
                }
                body.add("history", histArray);

                Request req = new Request.Builder()
                        .url(prefsManager.getBackendUrl() + "/api/v1/ai/chat")
                        .post(RequestBody.create(gson.toJson(body), JSON))
                        .build();

                try (Response resp = client.newCall(req).execute()) {
                    if (!resp.isSuccessful() || resp.body() == null) {
                        postError(callback, "AI endpoint HTTP " + resp.code());
                        return;
                    }
                    JsonObject json = gson.fromJson(resp.body().string(), JsonObject.class);
                    ChatApiResponse out = new ChatApiResponse();
                    out.reply = json.get("reply").getAsString();
                    out.source = json.get("source").getAsString();
                    out.model = json.get("model").getAsString();
                    out.isDemo = json.has("is_demo") && json.get("is_demo").getAsBoolean();
                    out.disclaimer = json.has("disclaimer") && !json.get("disclaimer").isJsonNull()
                            ? json.get("disclaimer").getAsString() : null;
                    postSuccess(callback, out);
                }
            } catch (Exception e) {
                postError(callback, e.getMessage() != null ? e.getMessage() : "Network error");
            }
        });
    }

    public void analyzeImage(String base64Image, String mimeType, String prompt, String language,
                             ApiCallback<ChatApiResponse> callback) {
        executor.execute(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("image_base64", base64Image);
                body.addProperty("mime_type", mimeType != null ? mimeType : "image/jpeg");
                body.addProperty("prompt", prompt);
                body.addProperty("language", language != null ? language : "en");

                Request req = new Request.Builder()
                        .url(prefsManager.getBackendUrl() + "/api/v1/ai/analyze-image")
                        .post(RequestBody.create(gson.toJson(body), JSON))
                        .build();

                try (Response resp = client.newCall(req).execute()) {
                    if (!resp.isSuccessful() || resp.body() == null) {
                        postError(callback, "Vision endpoint HTTP " + resp.code());
                        return;
                    }
                    JsonObject json = gson.fromJson(resp.body().string(), JsonObject.class);
                    ChatApiResponse out = new ChatApiResponse();
                    out.reply = json.get("reply").getAsString();
                    out.source = json.get("source").getAsString();
                    out.model = json.get("model").getAsString();
                    out.isDemo = json.has("is_demo") && json.get("is_demo").getAsBoolean();
                    postSuccess(callback, out);
                }
            } catch (Exception e) {
                postError(callback, e.getMessage() != null ? e.getMessage() : "Vision request failed");
            }
        });
    }

    public void scanUrl(String url, ApiCallback<ScanResult> callback) {
        JsonObject body = new JsonObject();
        body.addProperty("url", url);
        postThreatRequest("/api/v1/threat/scan-url", body, callback);
    }

    public void analyzePhishing(String text, String language, ApiCallback<ScanResult> callback) {
        JsonObject body = new JsonObject();
        body.addProperty("text", text);
        body.addProperty("language", language != null ? language : "en");
        postThreatRequest("/api/v1/threat/analyze-phishing", body, callback);
    }

    public void checkFileHash(String sha256, String fileName, long fileSizeBytes, ApiCallback<ScanResult> callback) {
        JsonObject body = new JsonObject();
        body.addProperty("sha256", sha256);
        body.addProperty("file_name", fileName);
        body.addProperty("file_size_bytes", fileSizeBytes);
        postThreatRequest("/api/v1/threat/check-file-hash", body, callback);
    }

    public void generateQuiz(String category, String difficulty, int count, ApiCallback<List<QuizQuestion>> callback) {
        executor.execute(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("category", category);
                body.addProperty("difficulty", difficulty);
                body.addProperty("count", count);

                Request req = new Request.Builder()
                        .url(prefsManager.getBackendUrl() + "/api/v1/academy/generate-quiz")
                        .post(RequestBody.create(gson.toJson(body), JSON))
                        .build();

                try (Response resp = client.newCall(req).execute()) {
                    if (!resp.isSuccessful() || resp.body() == null) {
                        postError(callback, "Quiz API HTTP " + resp.code());
                        return;
                    }
                    JsonObject json = gson.fromJson(resp.body().string(), JsonObject.class);
                    List<QuizQuestion> out = new ArrayList<>();
                    JsonArray arr = json.getAsJsonArray("questions");
                    for (JsonElement el : arr) {
                        JsonObject q = el.getAsJsonObject();
                        List<String> opts = new ArrayList<>();
                        for (JsonElement o : q.getAsJsonArray("options")) {
                            opts.add(o.getAsString());
                        }
                        out.add(new QuizQuestion(
                                q.get("question").getAsString(),
                                opts,
                                q.get("correct_index").getAsInt(),
                                q.get("explanation").getAsString()
                        ));
                    }
                    postSuccess(callback, out);
                }
            } catch (Exception e) {
                postError(callback, e.getMessage() != null ? e.getMessage() : "Quiz request failed");
            }
        });
    }

    private void postThreatRequest(String path, JsonObject body, ApiCallback<ScanResult> callback) {
        executor.execute(() -> {
            try {
                Request req = new Request.Builder()
                        .url(prefsManager.getBackendUrl() + path)
                        .post(RequestBody.create(gson.toJson(body), JSON))
                        .build();
                try (Response resp = client.newCall(req).execute()) {
                    if (!resp.isSuccessful() || resp.body() == null) {
                        postError(callback, "Threat API HTTP " + resp.code());
                        return;
                    }
                    JsonObject j = gson.fromJson(resp.body().string(), JsonObject.class);
                    ScanResult r = parseScanResult(j);
                    postSuccess(callback, r);
                }
            } catch (IOException e) {
                postError(callback, "Backend unreachable: " + e.getMessage());
            } catch (Exception e) {
                postError(callback, "Scan error: " + e.getMessage());
            }
        });
    }

    private ScanResult parseScanResult(JsonObject j) {
        ScanResult r = new ScanResult();
        r.setTarget(j.get("target").getAsString());
        r.setScanType(j.get("scan_type").getAsString());
        r.setStatus(j.get("status").getAsString());
        r.setRiskScore(j.get("risk_score").getAsInt());
        r.setExplanation(j.get("explanation").getAsString());
        r.setApiSource(j.get("api_source").getAsString());
        r.setDemo(j.has("is_demo") && j.get("is_demo").getAsBoolean());
        r.setTimestamp(System.currentTimeMillis());

        List<String> inds = new ArrayList<>();
        for (JsonElement el : j.getAsJsonArray("indicators")) inds.add(el.getAsString());
        r.setIndicators(inds);

        List<String> recs = new ArrayList<>();
        for (JsonElement el : j.getAsJsonArray("recommendations")) recs.add(el.getAsString());
        r.setRecommendations(recs);
        return r;
    }

    private <T> void postSuccess(ApiCallback<T> cb, T data) {
        mainHandler.post(() -> cb.onSuccess(data));
    }

    private <T> void postError(ApiCallback<T> cb, String msg) {
        mainHandler.post(() -> cb.onError(msg));
    }
}

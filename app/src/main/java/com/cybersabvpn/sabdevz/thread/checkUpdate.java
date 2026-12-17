package com.cybersabvpn.sabdevz.thread;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.cybersabvpn.sabdevz.utils.panelapi_auth;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import io.michaelrocks.paranoid.Obfuscate;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Obfuscate
public class checkUpdate {
    private final Listener listener;
    private final String URL_JSON;
    private String token = null;

    private static final ExecutorService executor = Executors.newCachedThreadPool();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface Listener {
        void onCompleted(String config);
        void onError(String ex);
    }

    public checkUpdate(String mUrl, Listener listener) {
        this.listener = listener;
        String decryptedUrl;
        if (mUrl != null && (mUrl.startsWith("http://") || mUrl.startsWith("https://"))) {
            decryptedUrl = mUrl;
        } else {
            decryptedUrl = panelapi_auth.decrypt(mUrl);
        }

        if (decryptedUrl != null && decryptedUrl.contains("?")) {
            this.URL_JSON = decryptedUrl + "&t=" + System.currentTimeMillis();
        } else {
            this.URL_JSON = decryptedUrl + "?t=" + System.currentTimeMillis();
        }
    }

    public checkUpdate(String mUrl, String token, Listener listener) {
        this(mUrl, listener);
        this.token = token;
    }

    public void start() {
        executor.execute(this::tryDirectUpdate);
    }

    private void tryDirectUpdate() {
        OkHttpClient directClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .build();

        Request request = buildRequest();
        try (Response response = directClient.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                sendSuccess(response.body().string());
            } else {
                sendError("Update Failed: Code " + response.code());
            }
        } catch (IOException e) {
            String msg = e.getMessage();
            if (msg != null) {
                String lowerMsg = msg.toLowerCase();
                if (lowerMsg.contains("abort") || lowerMsg.contains("canceled") ||
                        lowerMsg.contains("socket") || lowerMsg.contains("closed") ||
                        lowerMsg.contains("reset") || lowerMsg.contains("timeout") ||
                        lowerMsg.contains("refused")) {
                    Log.w("checkUpdate", "Silent update skip due to network shifting: " + msg);
                    return;
                }
            }
            sendError("Network error: " + e.getMessage());
        }
    }

    private Request buildRequest() {
        Request.Builder builder = new Request.Builder()
                .url(URL_JSON)
                .addHeader("Cache-Control", "no-cache")
                .addHeader("Connection", "keep-alive");

        if (token != null && !token.isEmpty()) {
            builder.addHeader("Authorization", "Bearer " + token)
                    .addHeader("User-Agent", "SabrinaPro-App")
                    .addHeader("Accept", "application/vnd.github.v3.raw");
        }
        return builder.build();
    }

    private void sendSuccess(String result) {
        mainHandler.post(() -> {
            if (listener != null) listener.onCompleted(result);
        });
    }

    private void sendError(String error) {
        mainHandler.post(() -> {
            if (listener != null) listener.onError(error);
        });
    }
}

package com.cybersabvpn.sabdevz.thread;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.cybersabvpn.sabdevz.utils.panelapi_auth;
import com.v2ray.ang.handler.SettingsManager;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import io.michaelrocks.paranoid.Obfuscate;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Obfuscate
public class checkUpdateSab {
    private final Listener listener;
    private final String URL_JSON;
    private String token = null;

    private static final ExecutorService executor = Executors.newCachedThreadPool();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface Listener {
        void onCompleted(String config);
        void onError(String ex);
    }

    public checkUpdateSab(String mUrl, Listener listener) {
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

    public checkUpdateSab(String mUrl, String token, Listener listener) {
        this(mUrl, listener);
        this.token = token;
    }

    public void start() {
        executor.execute(() -> {
            try {
                if (com.v2ray.ang.service.V2RayVpnService.isServiceRunning) {
                    int port = SettingsManager.INSTANCE.getHttpPort();
                    if (port > 0) {
                        Proxy v2rayProxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", port));
                        OkHttpClient proxyClient = new OkHttpClient.Builder()
                                .connectTimeout(15, TimeUnit.SECONDS)
                                .proxy(v2rayProxy)
                                .build();

                        Request request = buildRequest();
                        try (Response response = proxyClient.newCall(request).execute()) {
                            if (response.isSuccessful() && response.body() != null) {
                                sendSuccess(response.body().string());
                            } else {
                                sendError("Update Failed: Code " + response.code());
                            }
                        }
                    } else {
                        sendError("V2Ray HTTP Port not found");
                    }
                } else {
                    sendError("V2Ray is not running. Update via Sab skipped.");
                }
            } catch (Exception e) {
                Log.e("checkUpdateSab", "Proxy Error: " + e.getMessage());
                sendError("Network error via V2Ray Proxy: " + e.getMessage());
            }
        });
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

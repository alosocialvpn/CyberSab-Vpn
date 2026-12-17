package com.cybersabvpn.sabdevz.utils;

import android.content.SharedPreferences;
import android.util.Base64;

import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.thread.checkUpdate;

import java.nio.charset.StandardCharsets;

import io.michaelrocks.paranoid.Obfuscate;

@Obfuscate
public class panelapi_auth {


    public String panelapi_auth;

    public panelapi_auth() {
        SharedPreferences prefs = MainApplication.getPrivateSharedPreferences();
        this.panelapi_auth = prefs.getString("dynamic_panel_api", "");
    }

    public static String decrypt(String data) {
        if (data == null || data.isEmpty()) return data;
        if (data.trim().startsWith("{")) return data;
        try {
            byte[] decoded = Base64.decode(data, Base64.NO_WRAP);
            byte[] key = Base64.decode(c_01.getModel(), Base64.NO_WRAP);
            byte[] result = new byte[decoded.length];
            for (int i = 0; i < decoded.length; i++) {
                result[i] = (byte) (decoded[i] ^ key[i % key.length]);
            }
            return new String(result, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return data;
        }
    }

    public static void fetchLatestApi() {
        String decryptedUrl = decrypt(c_01.getGitHubApi());
        String decryptedToken = decrypt(c_01.getGitHubToken());
        new checkUpdate(decryptedUrl, decryptedToken, new checkUpdate.Listener() {
            @Override
            public void onCompleted(String newLink) {
                if (newLink != null && newLink.trim().startsWith("http")) {
                    SharedPreferences.Editor editor = MainApplication.getPrivateSharedPreferences().edit();
                    editor.putString("dynamic_panel_api", newLink.trim());
                    editor.apply();
                }
            }
            @Override
            public void onError(String ex) {
            }
        }).start();
    }
}

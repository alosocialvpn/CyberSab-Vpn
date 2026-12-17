package com.cybersabvpn.sabdevz;

import static com.v2ray.ang.AppConfig.ANG_PACKAGE;

import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import android.app.Application;
import androidx.preference.PreferenceManager;
import androidx.work.Configuration;

import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.utils.util;
import com.tencent.mmkv.MMKV;
import net.openvpn.openvpn.BuildConfig;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainApplication extends Application implements Configuration.Provider
{
    private static SharedPreferences privateSharedPreferences;
    private static SharedPreferences defaultSharedPreferences;
    private static MainApplication MainApp;
    private static final String PREF_LAST_VERSION = "pref_last_version";
    private static final String PREFS_GERAL = "HarlieApplication";

    private final ExecutorService initExecutor = Executors.newSingleThreadExecutor();

    @NonNull
    @Override
    public Configuration getWorkManagerConfiguration() {
        return new Configuration.Builder()
                .setDefaultProcessName(ANG_PACKAGE + ":bg")
                .setMinimumLoggingLevel(android.util.Log.INFO)
                .build();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        MainApp = MainApplication.this;
        TopExceptionHandler.init(MainApplication.this);

        privateSharedPreferences = getSharedPreferences(PREFS_GERAL, MODE_PRIVATE);
        defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(MainApplication.this);

        // Apply theme immediately on startup
        ConfigUtil config = ConfigUtil.getInstance(MainApplication.this);
        if (config.getAppThemeUtil()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        MMKV.initialize(MainApplication.this);
        initExecutor.execute(() -> {
            boolean firstRun = defaultSharedPreferences.getInt(PREF_LAST_VERSION, 0) != BuildConfig.VERSION_CODE;
            if (firstRun) {
                defaultSharedPreferences.edit().putInt(PREF_LAST_VERSION, BuildConfig.VERSION_CODE).apply();
            }

            new util(MainApplication.this).overrideFont("SERIF", "GoogleSans-Regular.ttf");
        });

        ConfigUtil.setNotificationActivityClass(MainActivity.class);
    }

    public static MainApplication getApp() {
        return MainApp;
    }

    public static String resString(int res_id) {
        return MainApp.getResources().getString(res_id);
    }

    public static SharedPreferences getDefaultSharedPreferences() {
        return defaultSharedPreferences;
    }
    public static SharedPreferences getPrivateSharedPreferences() {
        return privateSharedPreferences;
    }
}

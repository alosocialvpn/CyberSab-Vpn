package com.cybersabvpn.sabdevz.wifi;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowInsetsController;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.preference.PreferenceManager;

import com.github.angads25.toggle.widget.LabeledSwitch;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.activities.OpenVPNClientBase;
import com.cybersabvpn.sabdevz.config.ConfigUtil;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class MainActivityWifi extends OpenVPNClientBase {
    private TextView tv_status, tv_address, tv_port, timers;
    private LabeledSwitch labeledSwitch;

    public ConfigUtil mConfig;
    private final int port = 8080;
    private SharedPreferences myPrefs;
    private SharedPreferences.Editor editor;

    @SuppressLint("SetTextI18n")
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        setContentView(R.layout.fragment_tethering);
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isDarkMode = nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!isDarkMode);
        controller.setAppearanceLightNavigationBars(!isDarkMode);
        myPrefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = myPrefs.edit();
        Toolbar tb = findViewById(R.id.toolbar);
        setSupportActionBar(tb);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Hotshare");
        }
        int colorAccent = androidx.core.content.ContextCompat.getColor(this, R.color.black);
        tb.setTitleTextColor(colorAccent);
        if (tb.getNavigationIcon() != null) {
            tb.getNavigationIcon().setTint(colorAccent);
        }

        mConfig = ConfigUtil.getInstance(this);
        timers = findViewById(R.id.tv_timer);
        tv_status = findViewById(R.id.tv_status);
        tv_address = findViewById(R.id.tv_address);
        tv_port = findViewById(R.id.tv_port);
        labeledSwitch = findViewById(R.id.switch_tether);

        boolean hotspot = mConfig.getEnableHotspot();
        if (hotspot) {
            startProxyService();
            labeledSwitch.setOn(true);
        } else {
            stopProxyService();
            labeledSwitch.setOn(false);
        }

        labeledSwitch.setOnToggledListener((buttonView, isChecked) -> {
            if (isChecked) {
                String ip = getIPAddress(true);
                if (ip.isEmpty() || !ip.startsWith("192.")) {
                    openTetheringSettings();
                    labeledSwitch.setOn(false);
                    Toast.makeText(this, "Please enable Hotspot first", Toast.LENGTH_SHORT).show();
                    return;
                }
                startProxyService();
                mConfig.setEnableHotspot(true);
            } else {
                stopProxyService();
                mConfig.setEnableHotspot(false);
            }
        });
    }

    private void startProxyService() {
        Intent inters = new Intent(this, ProxyService.class);
        inters.putExtra("h_port", port);
        myPrefs.edit().putString("h_port", String.valueOf(port)).apply();
        startService(inters);
        tv_address.setVisibility(View.VISIBLE);
        tv_port.setVisibility(View.VISIBLE);
        tv_status.setText(getString(R.string.proxy_is_running));
        tv_address.setText("Address: " + getIPAddress(true));
        tv_port.setText("Port: " + port);
    }

    private void stopProxyService() {
        stopService(new Intent(this, ProxyService.class));
        tv_status.setText(getString(R.string.proxy_stopped));
        tv_address.setText("");
        tv_port.setText("");
        tv_address.setVisibility(View.GONE);
        tv_port.setVisibility(View.GONE);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home) {
            finish();
            return true;
        }
        if (itemId == R.id.menu_share) {
            launchMarket();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void launchMarket() {
        Uri uri = Uri.parse("market://details?id=" + getPackageName());
        Intent myAppLinkToMarket = new Intent(Intent.ACTION_VIEW, uri);
        try {
            startActivity(myAppLinkToMarket);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, " unable to find market app", Toast.LENGTH_LONG).show();
        }
    }

    public String getIPAddress(boolean useIPv4) {
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress()) {
                        String sAddr = addr.getHostAddress();
                        if (sAddr != null) {
                            boolean isIPv4 = sAddr.indexOf(':') < 0;
                            if (useIPv4) {
                                if (isIPv4) return sAddr;
                            } else {
                                if (!isIPv4) {
                                    int delim = sAddr.indexOf('%');
                                    return delim < 0 ? sAddr.toUpperCase() : sAddr.substring(0, delim).toUpperCase();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    private void openTetheringSettings() {
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.android.settings", "com.android.settings.TetherSettings"));
            startActivity(intent);
        } catch (Exception e) {
            try {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.setClassName("com.android.settings", "com.android.settings.Settings$TetherSettingsActivity");
                startActivity(intent);
            } catch (Exception ex) {
                Toast.makeText(this, "Could not open tethering settings", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }
}

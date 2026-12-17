package com.cybersabvpn.sabdevz.activities;

import static com.cybersabvpn.sabdevz.utils.util.showToast;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.TaskStackBuilder;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.MutableLiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputLayout;
import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.adapter.ConfigSpinnerAdapter;
import com.cybersabvpn.sabdevz.adapter.LogsAdapter;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.core.vpnutils.TunnelUtils;
import com.cybersabvpn.sabdevz.logger.ConnectionStatus;
import com.cybersabvpn.sabdevz.logger.hLogStatus;
import com.cybersabvpn.sabdevz.service.SabrinaService;
import com.cybersabvpn.sabdevz.service.OpenVPNService;
import com.cybersabvpn.sabdevz.service.OpenVPNService.ConnectionStats;
import com.cybersabvpn.sabdevz.thread.ExpireDate;
import com.cybersabvpn.sabdevz.thread.ExpireDateV2ray;
import com.cybersabvpn.sabdevz.thread.checkUpdate;
import com.cybersabvpn.sabdevz.thread.checkUpdateSab;
import com.cybersabvpn.sabdevz.utils.DialogAnimationHelper;
import com.cybersabvpn.sabdevz.utils.PasswordUtil;
import com.cybersabvpn.sabdevz.utils.PrefUtil;
import com.cybersabvpn.sabdevz.utils.UsageHistoryDB;
import com.cybersabvpn.sabdevz.utils.c_01;
import com.cybersabvpn.sabdevz.utils.panelapi_auth;
import com.cybersabvpn.sabdevz.utils.util;
import com.cybersabvpn.sabdevz.view.CircleProgressBar;
import com.cybersabvpn.sabdevz.view.NetworkStatus;
import com.cybersabvpn.sabdevz.view.StatisticGraphData;
import com.cybersabvpn.sabdevz.view.swipe.ItemAdapter;
import com.cybersabvpn.sabdevz.wifi.MainActivityWifi;
import com.tencent.mmkv.MMKV;
import com.v2ray.ang.AppConfig;
import com.v2ray.ang.util.harliesAppManager;

import net.openvpn.openvpn.OpenVPNPrefs;

import org.github.mikephil.charting.charts.CombinedChart;
import org.github.mikephil.charting.charts.PieChart;
import org.github.mikephil.charting.components.AxisBase;
import org.github.mikephil.charting.components.XAxis;
import org.github.mikephil.charting.data.BarData;
import org.github.mikephil.charting.data.BarDataSet;
import org.github.mikephil.charting.data.BarEntry;
import org.github.mikephil.charting.data.CombinedData;
import org.github.mikephil.charting.data.Entry;
import org.github.mikephil.charting.data.LineData;
import org.github.mikephil.charting.data.LineDataSet;
import org.github.mikephil.charting.data.PieData;
import org.github.mikephil.charting.data.PieDataSet;
import org.github.mikephil.charting.data.PieEntry;
import org.github.mikephil.charting.formatter.IAxisValueFormatter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.sabdevz.widget.LiveMapView;
import io.michaelrocks.paranoid.Obfuscate;

@SuppressWarnings("ALL")
@Obfuscate
@SuppressLint("NewApi")
public class OpenVPNClient extends OpenVPNClientBase implements
        NavigationView.OnNavigationItemSelectedListener,
        hLogStatus.StateListener,
        SettingsConstants,
        hLogStatus.ByteCountListener,
        OnClickListener {

    private ImageView show_password;
    private EditText xUser, xPass;
    private Handler authHandler;
    private Runnable authRunnable;
    private final int AUTH_INTERVAL = 30000;
    private int i4 = 0;
    private static final int REQUEST_MANAGE_STORAGE = 2296;
    private static final int REQUEST_STORAGE_PERMISSION = 101;
    public DrawerLayout mDrawerLayout;
    private NavigationView drawerNavigationView;
    private CheckBox pingbox;
    private RelativeLayout contentView;
    private int i1 = 0;
    private boolean isCheckUpdateIsRunning = false;
    private long sampleRxBytes = 0;
    private long sampleTxBytes = 0;
    private boolean _stop = false;
    private String date = "0 Days";
    private LogsAdapter mAdapter;
    private ImageView showLog;
    private BottomSheetBehavior logSheetBehavior, progressSheetBehavior;
    private RecyclerView logRecycle;
    private ImageView mDrawerMenu, status_log_menu, mPoint;
    private Animation animation;
    private int mSelectedColor;
    private LinearLayout serverDialog, networkDialog, bottomlog, bottomView;
    private boolean isMostrarSenha = false;
    private static final String TAG = "MainActivity";
    private boolean lastRunningState = false;
    private static final String KEY_NOTIF_ENABLED = "notifEnabled";
    private static final String NOTIFICATION_CHANNEL_ID = "AdTimerChannel";
    private NotificationManager notificationManager;
    private SwitchCompat notifSwitch;
    private TextView mTunnelType;
    private Button btn_connector;
    private TextView duration_view, byteIn_view, byteOut_view, status_view, Config_vers, pingTextView, s_name, p_name, ac_xp;
    private static final int START_BIND_CALLED = 1;
    private static final int REQUEST_IMPORT_FILE = 2;
    private Handler mHandler;
    private AlertDialog cBuiler;
    private CircleProgressBar circle_progress;
    private boolean isConnected = false;
    private boolean wasConnected = false;
    private boolean isSessionSaved = false;
    private PrefUtil prefs;
    private boolean isChecking = false;
    private ImageView btn_connect_icon;
    private MutableLiveData<String> updateTestResultAction;
    private final Handler stats_timer_handler = new Handler();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ItemAdapter listAdapter;
    private SharedPreferences.Editor mEditor;
    private ImageView btnImageToggle;
    private boolean isDarkMode;
    private MMKV kv;
    private TextView btn_connect_text;
    private RelativeLayout btn_click_area;
    private int currentUsagePeriod = 0;
    private boolean isBreakdownByServer = true;

    private UsageHistoryDB usageHistoryDB;
    private ScheduledExecutorService autoUpdateScheduler;
    private final java.util.concurrent.ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Runnable stats_timer_task = new Runnable() {
        @Override
        public void run() {
            if (hLogStatus.isTunnelActive()) {
                generateValue();
                if (getUpDateBytes().isConnected()) {
                    long totalMillis = getUpDateBytes().getElapsedTime();
                    long totalSeconds = totalMillis / 1000;
                    long hours = totalSeconds / 3600;
                    long minutes = (totalSeconds % 3600) / 60;
                    long seconds = totalSeconds % 60;
                    String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
                    duration_view.setText(timeFormatted);
                } else {
                    duration_view.setText("00:00:00");
                }
            }

            OpenVPNClient.this.show_stats();
            OpenVPNClient.this.schedule_stats();
        }
    };
    private void cancel_stats() {
        this.stats_timer_handler.removeCallbacks(this.stats_timer_task);
    }

    private void schedule_stats() {
        cancel_stats();
        this.stats_timer_handler.postDelayed(this.stats_timer_task, 1000);
    }

    private static long m_SentBytes = 0;
    private static long m_ReceivedBytes = 0;

    public void show_stats() {
        try {
            if (hLogStatus.isTunnelActive() && !isConnected) {
                if (getConfig().getServerType().equals(SERVER_TYPE_OVPN)) {
                    ConnectionStats stats = get_connection_stats();
                    hLogStatus.updateByteCount(stats.bytes_in, stats.bytes_out);
                } else {
                    m_ReceivedBytes += getUpDateBytes().getBytesReceived();
                    m_SentBytes += getUpDateBytes().getBytesSent();
                    hLogStatus.updateByteCount(m_ReceivedBytes, m_SentBytes);
                }
            }
            if (hLogStatus.isTunnelActive() && isConnected) {
                if (getConfig().getServerType().equals(SERVER_TYPE_OVPN)) {
                    ConnectionStats stats = get_connection_stats();
                    hLogStatus.updateByteCount(stats.bytes_in, stats.bytes_out);
                } else if (isV2rayType(getConfig().getServerType()) || getConfig().getServerType().equals(SERVER_TYPE_UDP_HYSTERIA_V1)) {
                    m_ReceivedBytes += getUpDateBytes().getBytesReceived();
                    m_SentBytes += getUpDateBytes().getBytesSent();
                    hLogStatus.updateByteCount(m_ReceivedBytes, m_SentBytes);
                } else {
                    hLogStatus.updateByteCount(getUpDateBytes().getTotalBytesReceived(), getUpDateBytes().getTotalBytesSent());
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void fetchRealCountry(LiveMapView map) {
        Log.d("VPN_MAP", "fetchRealCountry started");
        executor.execute(() -> {
            try {
                JSONArray servers = serverArrayDragaPosition();
                if (servers.length() == 0) {
                    Log.d("VPN_MAP", "Servers array empty");
                    return;
                }
                int servPos = getPref().getInt(SERVER_POSITION, 0);
                if (servPos < 0 || servPos >= servers.length()) servPos = 0;
                JSONObject js2 = servers.getJSONObject(servPos);
                final String serverName = js2.optString("Name", "VPN Active");
                final String flag = js2.optString("FLAG", "default");
                Log.d("VPN_MAP", "Selected Server: " + serverName + ", Flag: " + flag);
                runOnUiThread(() -> {
                    TextView ipTv = findViewById(R.id.iplocal);
                    if (ipTv != null) {
                        ipTv.setText(serverName);
                    }

                    if (map != null) {
                        if (isConnected) {
                            Log.d("VPN_MAP", "Updating LiveMapView with " + serverName + " / " + flag);
                            map.setCountry(serverName, flag);
                            map.setActiveFlag(flag);
                            map.setBlinking(true);
                        } else {
                            map.setActiveNode(-1);
                            map.setBlinking(false);
                        }
                        map.postInvalidate();
                    } else {
                        Log.d("VPN_MAP", "LiveMapView is NULL");
                    }

                    try {
                        InputStream open = null;
                        try {
                            open = getAssets().open("flags/" + flag + ".png");
                        } catch (Exception e1) {
                            try {
                                open = getAssets().open("flags/flag_" + flag + ".png");
                            } catch (Exception e2) {
                                open = getAssets().open("flags/DEFAULT.png");
                            }
                        }
                        ImageView serverIcon = findViewById(R.id.sicon);
                        if (serverIcon != null && open != null) {
                            serverIcon.setImageDrawable(Drawable.createFromStream(open, null));
                            open.close();
                        }
                    } catch (Exception e) {
                        Log.e("fetchRealCountry", "Error loading flag: " + e.getMessage());
                    }
                });
            } catch (Exception e) {
                Log.e("fetchRealCountry", "Error: " + e.getMessage());
            }
        });
    }

    private void doUpdateLayout() {
        boolean isRunning = hLogStatus.isTunnelActive();
        if (isRunning != lastRunningState) {
            if (serverDialog != null) serverDialog.setEnabled(!isRunning);
            if (networkDialog != null) networkDialog.setEnabled(!isRunning);
            lastRunningState = isRunning;
        }
        int textColor = ContextCompat.getColor(this, R.color.textColorDim);
        if (s_name != null) s_name.setTextColor(textColor);
        if (p_name != null) p_name.setTextColor(textColor);
        setupBTNanimation(isRunning);
    }


    private boolean isV2rayType(String type) {
        if (type == null) return false;
        return type.equals(SERVER_TYPE_V2RAY) ||
                type.equals(SERVER_TYPE_CDN_V2RAY) ||
                type.equals(SERVER_TYPE_SSL_V2RAY) ||
                type.equals(SERVER_TYPE_PROXY_V2RAY) ||
                type.equals(SERVER_TYPE_XHTTP_V2RAY) ||
                type.equals(SERVER_TYPE_WEBSOCKET_V2RAY);
    }


    @Override
    public void updateState(String state, String logMessage, int localizedResId, ConnectionStatus level) {
        mHandler.post(() -> {
            boolean nowConnected = level.equals(ConnectionStatus.LEVEL_CONNECTED);
            if (nowConnected) {
                isSessionSaved = false;
                wasConnected = true;
            } else if (wasConnected) {
                saveCurrentSessionToDB();
                wasConnected = false;
            }

            isConnected = nowConnected;
            if (getConfig().getServerType().contains("V2RAY")) {

            } else {
                status_view.setText(state);
            }
            LiveMapView liveMap = findViewById(R.id.liveMap);
            if (liveMap != null) {
                if (isConnected) {
                    liveMap.setBlinking(true);
                    fetchRealCountry(liveMap);
                } else {
                    liveMap.setActiveNode(-1);
                    liveMap.setBlinking(false);
                }
                liveMap.postInvalidate();
            }
            int dimColor = ContextCompat.getColor(this, R.color.colorPingRed);
            if (isConnected) {
                status_view.setTextColor(ContextCompat.getColor(this, R.color.connected_color));
            } else {
                status_view.setTextColor(dimColor);
            }
            doUpdateLayout();
            if (state.equals(resString(R.string.state_reconnecting))) {
                getEditor().putInt("loadOnce", 0).apply();
                if (getPref().getBoolean("isRandom", false)) {
                    reLoad_Configs();
                }
            } else if (state.equals(resString(R.string.state_auth_failed))) {
                if (wasConnected) {
                    saveCurrentSessionToDB();
                    wasConnected = false;
                }
                isConnected = false;
                doUpdateLayout();
            }
        });
    }

    private String formatProtocolName(String raw) {
        if (raw == null) return "VPN Protocol";
        String lower = raw.toLowerCase();
        if (lower.contains("ovpn") || lower.contains("openvpn")) return "OpenVPN";
        if (lower.contains("ssh")) return "SSH";
        if (lower.contains("v2ray") || lower.contains("vmess") || lower.contains("vless") || lower.contains("trojan") || lower.contains("shadowsocks")) return "V2Ray";
        if (lower.contains("hysteria") || lower.contains("udp")) return "UDP Hysteria";
        if (lower.contains("dns") || lower.contains("slowdns")) return "SlowDNS";
        return raw.toUpperCase();
    }

    private void saveCurrentSessionToDB() {
        if (isSessionSaved) return;
        isSessionSaved = true;

        executor.execute(() -> {
            try {
                long startTime = SabrinaService.getSessionStartTime();
                if (startTime <= 0) return;

                long duration = System.currentTimeMillis() - startTime;
                if (duration < 1000) return;

                long bytesIn = SabrinaService.getSessionReceivedBytes();
                long bytesOut = SabrinaService.getSessionSentBytes();
                double peakDL = SabrinaService.getPeakDownload();
                double peakUL = SabrinaService.getPeakUpload();

                String serverName = (getConfig() != null && getConfig().getServerName() != null)
                        ? getConfig().getServerName() : "Unknown Server";
                String protocol = (getConfig() != null && getConfig().getServerType() != null)
                        ? formatProtocolName(getConfig().getServerType()) : "VPN Protocol";

                if (usageHistoryDB != null) {
                    usageHistoryDB.insertSession(startTime, duration, serverName, protocol, bytesIn, bytesOut, peakDL, peakUL);
                    Log.d("UsageMonitoring", "Saved session to DB: " + serverName + " (" + protocol + "), In: " + bytesIn + ", Out: " + bytesOut);
                }
            } catch (Exception e) {
                Log.e("UsageMonitoring", "Failed to save session to DB", e);
            }
        });
    }


    @Override
    public void updateByteCount(long in, long out, long diffIn, long diffOut) {
        sampleRxBytes = diffIn;
        sampleTxBytes = diffOut;
        String in1 = ConfigUtil.render_bandwidth(diffIn, true);
        String ut1 = ConfigUtil.render_bandwidth(diffOut, true);
        byteIn_view.setText(ConfigUtil.render_bandwidth(in, false));
        byteOut_view.setText(ConfigUtil.render_bandwidth(out, false));
    }

    private void generateValue() {
        if (!_stop) {
            networkStatus.addData(sampleRxBytes, sampleTxBytes);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        _stop = false;
    }

    @Override
    public void onStop() {
        super.onStop();
        _stop = true;
    }

    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        if (kv != null) {
            kv.encode("night_mode", isDarkMode);
        }
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    private void updateSystemBars() {
        Window window = getWindow();
        View decorView = window.getDecorView();
        int color = ContextCompat.getColor(this, R.color.window_bg);
        window.setStatusBarColor(color);
        window.setNavigationBarColor(color);
        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(window, decorView);
        controller.setAppearanceLightStatusBars(!isDarkMode);
        controller.setAppearanceLightNavigationBars(!isDarkMode);
    }

    private void updateThemeIcon() {
        if (isDarkMode) {
            btnImageToggle.setImageResource(R.drawable.ic_moon);
        } else {
            btnImageToggle.setImageResource(R.drawable.ic_sun);
        }
    }

    private void loadIds() {
        mDrawerMenu = findViewById(R.id.btn_menu);
        loadMainDrawer();
        btn_connect_icon = findViewById(R.id.btn_connect_icon);
        s_name = findViewById(R.id.sname1);
        p_name = findViewById(R.id.pname1);
        serverDialog = findViewById(R.id.sSpin);
        bottomlog = findViewById(R.id.right_drawer_logs);
        networkDialog = findViewById(R.id.pSpin);
        btn_connector = findViewById(R.id.btn_connect);
        duration_view = findViewById(R.id.duration);
        byteIn_view = findViewById(R.id.bytes_in);
        byteOut_view = findViewById(R.id.bytes_out);
        status_view = findViewById(R.id.status);
        Config_vers = findViewById(R.id.config_version);
        xUser = findViewById(R.id.x_username);
        xPass = findViewById(R.id.x_password);
        xUser.setText(getPref().getString("_screenUsername_key", ""));
        xPass.setText(getPref().getString("_screenPassword_key", ""));
        show_password = findViewById(R.id.show_password);
        cBuiler = new AlertDialog.Builder(this).create();
        ac_xp = findViewById(R.id.ac_xp);
        btn_connect_text = findViewById(R.id.btn_connect_text);
        btn_click_area = findViewById(R.id.btn_click_area);
        circle_progress = findViewById(R.id.circle_progress);
        TextView ipTextView = findViewById(R.id.ip_text_view);
        TextView graphNetType = findViewById(R.id.graph_net_type);
        util.observeNetworkChange(this, (type, ip) -> runOnUiThread(() -> {
            if (graphNetType != null) {
                graphNetType.setText(type);
            }
            if (ipTextView != null) {
                ipTextView.setText(ip);
            }
        }));
        btnImageToggle = findViewById(R.id.btn_image_toggle);
        updateThemeIcon();
        btnImageToggle.setOnClickListener(view -> {
            toggleTheme();
        });
        LinearLayout btn_addnetwork = findViewById(R.id.btn_custom_add_network);
        LinearLayout btn_addserver= findViewById(R.id.btn_custom_add_server);
        int colorFromRes = ContextCompat.getColor(this, R.color.colorAccent);
        ((ImageView) findViewById(R.id.addimg)).setColorFilter(colorFromRes);
        ((TextView) findViewById(R.id.addTxt)).setTextColor(colorFromRes);
        Config_vers.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        status_view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        duration_view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        byteIn_view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        byteOut_view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        byteOut_view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        logRecycle = findViewById(R.id.lRecyclerView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        mAdapter = new LogsAdapter(layoutManager, this);
        logRecycle.setAdapter(mAdapter);
        logRecycle.setLayoutManager(layoutManager);
        View progbottomSheet = findViewById(R.id.progress_bottom_sheet);
        View updateProgLayout = findViewById(R.id.update_progress_layout);
        View targetProgView = updateProgLayout != null ? updateProgLayout : progbottomSheet;
        if (targetProgView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(targetProgView, (v, insets) -> {
                int bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottomInset);
                return insets;
            });
        }
        mPoint = findViewById(R.id.progPoint);
        if (progbottomSheet != null) {
            progressSheetBehavior = BottomSheetBehavior.from(progbottomSheet);
            progressSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
        showLog = findViewById(R.id.show_log_view);
        status_log_menu = findViewById(R.id.status_log_menu);
        status_log_menu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(OpenVPNClient.this, v);
            popup.getMenu().add(1, 1, 1, "Clear logs");
            popup.getMenu().add(2, 2, 2, "Copy logs");
            popup.setOnMenuItemClickListener(item -> {
                switch (item.getItemId()) {
                    case 1:
                        mAdapter.clearLog();
                        break;
                    case 2:
                        if (c_01.copyToClipboard(OpenVPNClient.this, hLogStatus.CopyLogs())) {
                            showToast(resString(R.string.app_name), "Logs copy to clipboard");
                        }
                        break;
                }
                return true;
            });
            popup.show();
        });
        xUser.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String u = xUser.getText().toString().trim();
                getEditor().putString("_screenUsername_key",u).apply();
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        xPass.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String u = xPass.getText().toString().trim();
                getEditor().putString("_screenPassword_key",u).apply();
            }
            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        show_password.setOnClickListener(v -> {
            isMostrarSenha = !isMostrarSenha;
            if (isMostrarSenha) {
                xPass.setTransformationMethod(android.text.method.HideReturnsTransformationMethod.getInstance());
                show_password.setImageResource(R.drawable.ic_eye_off);
            } else {
                xPass.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                show_password.setImageResource(R.drawable.ic_eye);
            }
            if (xPass.getText() != null) {
                xPass.setSelection(xPass.getText().length());
            }
        });
        findViewById(R.id.log_view).setOnClickListener(v -> {
            if (mDrawerLayout != null && mDrawerLayout.isDrawerOpen(GravityCompat.END)) {
                mDrawerLayout.closeDrawer(GravityCompat.END);
            }
        });
        mDrawerMenu.setOnClickListener(v -> {
            open();
        });
        findViewById(R.id.popmenu).setOnClickListener(view -> {
            PopupMenu popup = new PopupMenu(OpenVPNClient.this, view);

            final int MENU_JOIN_US = 0;
            final int MENU_CLEAR_APP = 1;
            final int MENU_LOGOUT = 2;
            final int MENU_EXIT_ALL = 3;

            popup.getMenu().add(0, MENU_JOIN_US, 0, "Contact us");
            popup.getMenu().add(0, MENU_CLEAR_APP, 1, "Clear app");
            popup.getMenu().add(0, MENU_EXIT_ALL, 2, "Exit All");

            popup.setOnMenuItemClickListener(item -> {
                switch (item.getItemId()) {
                    case MENU_JOIN_US:
                        String whatsappNumber = "639709310250";
                        String message = "Hello, I need assistance with Sabrina Pro VPN.";

                        try {
                            String url = "https://api.whatsapp.com/send?phone=" + whatsappNumber + "&text=" + Uri.encode(message);
                            Intent whatsappIntent = new Intent(Intent.ACTION_VIEW);
                            whatsappIntent.setData(Uri.parse(url));
                            whatsappIntent.setPackage("com.whatsapp");
                            startActivity(whatsappIntent);
                        } catch (Exception e) {
                            String browserUrl = "https://wa.me/" + whatsappNumber;
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(browserUrl));
                            startActivity(browserIntent);
                        }
                        return true;

                    case MENU_CLEAR_APP:
                        mClear();
                        return true;
                    case MENU_EXIT_ALL:
                        showExitDialog();
                        return true;

                    default:
                        return false;
                }
            });
            popup.show();
        });
        btn_addnetwork.setOnClickListener(p1 -> {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_network_prompt, null);

            androidx.appcompat.app.AlertDialog addNetDialog = new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setView(dialogView)
                    .create();

            if (addNetDialog.getWindow() != null) {
                addNetDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }

            EditText etLink = dialogView.findViewById(R.id.et_config_link);
            ImageView btnCopy = dialogView.findViewById(R.id.btn_dialog_copy);
            ImageView btnDelete = dialogView.findViewById(R.id.btn_dialog_delete);
            ImageView btnShare = dialogView.findViewById(R.id.btn_dialog_share);
            TextView btnCreate = dialogView.findViewById(R.id.btn_dialog_create);
            TextView btnSave = dialogView.findViewById(R.id.btn_dialog_save);

            etLink.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    btnCopy.setVisibility(s.toString().trim().length() > 0 ? View.VISIBLE : View.GONE);
                }
                @Override public void afterTextChanged(Editable s) {}
            });
            btnCreate.setOnClickListener(v -> {
                com.cybersabvpn.sabdevz.view.PayloadDialog payloadDialog = new com.cybersabvpn.sabdevz.view.PayloadDialog(this);
                payloadDialog.add();
                payloadDialog.onPayloadAdd(json -> {
                    try {
                        org.json.JSONArray ja = new org.json.JSONArray(getPref().getString(LOAD_ALL_TWEAKS_KEY, "[]"));
                        json.put("isAddOrEdited", true);
                        ja.put(json);
                        getEditor().putString(LOAD_ALL_TWEAKS_KEY, ja.toString()).apply();
                        getEditor().putInt(NETWORK_POSITION, ja.length() - 1).apply();
                        getEditor().putBoolean("isRandom", false).apply();
                        reLoad_Configs(); loadNetwork();
                        String encrypted = c_01.encrypt(json.toString());
                        etLink.setText("SabDev://" + encrypted);

                        util.showToast("Success", "Payload Created!");
                    } catch (Exception e) {
                        util.showToast("Error", e.getMessage());
                    }
                });
                payloadDialog.init();
            });

            btnSave.setOnClickListener(v -> {
                String text = etLink.getText().toString().trim();
                if (text.startsWith("SabDev://") && text.length() > 9) {
                    try {
                        String dec = c_01.decrypt(text.replace("SabDev://", ""));
                        org.json.JSONObject obj = new org.json.JSONObject(dec);
                        org.json.JSONArray ja = new org.json.JSONArray(getPref().getString(LOAD_ALL_TWEAKS_KEY, "[]"));
                        obj.put("isAddOrEdited", true);
                        ja.put(obj);
                        getEditor().putString(LOAD_ALL_TWEAKS_KEY, ja.toString()).apply();
                        getEditor().putInt(NETWORK_POSITION, ja.length() - 1).apply();
                        getEditor().putBoolean("isRandom", false).apply();
                        reLoad_Configs(); loadNetwork();
                        util.showToast("Success", "Config Imported!");
                        addNetDialog.dismiss();
                    } catch (Exception e) { util.showToast("Error", "Invalid format"); }
                } else { util.showToast("Notice", "Setup payload or paste link first."); }
            });

            btnCopy.setOnClickListener(v -> {
                if (c_01.copyToClipboard(this, etLink.getText().toString())) util.showToast("Success", "Copied!");
            });

            btnDelete.setOnClickListener(v -> etLink.setText(""));
            btnShare.setOnClickListener(v -> {
                String s = etLink.getText().toString().trim();
                if (s.length() > 9) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("text/plain");
                        intent.putExtra(Intent.EXTRA_TEXT, s);
                        intent.setPackage("com.whatsapp");

                        startActivity(intent);
                    } catch (android.content.ActivityNotFoundException e) {
                        Intent shareIntent = new Intent(Intent.ACTION_SEND);
                        shareIntent.setType("text/plain");
                        shareIntent.putExtra(Intent.EXTRA_TEXT, s);
                        startActivity(Intent.createChooser(shareIntent, "Share via"));

                        util.showToast("Notice", "WhatsApp not installed, using default share.");
                    }
                } else {
                    util.showToast("Notice", "No config para i-share.");
                }
            });
            dialogView.findViewById(R.id.btn_dialog_cancel).setOnClickListener(v -> addNetDialog.dismiss());
            addNetDialog.show();
        });
        btn_addserver.setOnClickListener(p1 -> {
            android.view.ContextThemeWrapper wrapper = new android.view.ContextThemeWrapper(p1.getContext(), R.style.mPopupOverlay_d);
            androidx.appcompat.widget.PopupMenu popup = new androidx.appcompat.widget.PopupMenu(wrapper, p1);

            popup.getMenu().add(0, 0, 0, "Add Custom Server");
            popup.getMenu().add(0, 1, 1, "Import Server Config");


            popup.setOnMenuItemClickListener(item -> {
                switch (item.getItemId()) {

                    case 0:
                        int currentRadioKey = getPref().getInt(manual_tunnel_radio_key, 0);
                        if (currentRadioKey == 0) getEditor().putInt(server_spin_mSelection_key, 0).apply();
                        else if (currentRadioKey == 2) getEditor().putInt(server_spin_mSelection_key, 1).apply();
                        else if (currentRadioKey == 3) getEditor().putInt(server_spin_mSelection_key, 2).apply();
                        else if (currentRadioKey >= 4 && currentRadioKey <= 9) {
                            getEditor().putInt(server_spin_mSelection_key, 3).apply();
                            getEditor().putInt(v2ray_server_type_mSelection_key, currentRadioKey - 4).apply();
                        } else if (currentRadioKey == 1) getEditor().putInt(server_spin_mSelection_key, 4).apply();

                        com.cybersabvpn.sabdevz.view.ServerDialog serverDialog = new com.cybersabvpn.sabdevz.view.ServerDialog(OpenVPNClient.this);
                        serverDialog.add();
                        serverDialog.onServerAdd(json -> {
                            try {
                                int type = json.getInt("serverType");
                                String key = SERVER_TYPE_OVPN;
                                int radioIndex = 0;

                                if (type == 1) {
                                    key = SERVER_TYPE_SSH;
                                    radioIndex = 2;
                                } else if (type == 2) {
                                    key = SERVER_TYPE_DNS;
                                    radioIndex = 3;
                                } else if (type == 3) {
                                    int v2Type = json.optInt("V2rayType", 0);
                                    radioIndex = 4 + v2Type;
                                    if (v2Type == 1) key = SERVER_TYPE_CDN_V2RAY;
                                    else if (v2Type == 2) key = SERVER_TYPE_SSL_V2RAY;
                                    else if (v2Type == 3) key = SERVER_TYPE_PROXY_V2RAY;
                                    else if (v2Type == 4) key = SERVER_TYPE_XHTTP_V2RAY;
                                    else if (v2Type == 5) key = SERVER_TYPE_WEBSOCKET_V2RAY;
                                    else key = SERVER_TYPE_V2RAY;
                                } else if (type == 4) {
                                    key = SERVER_TYPE_UDP_HYSTERIA_V1;
                                    radioIndex = 1;
                                }

                                org.json.JSONArray ja = new org.json.JSONArray(getPref().getString(key, "[]"));
                                json.put("isAddOrEdited", true);
                                ja.put(json);

                                getEditor().putString(key, ja.toString()).apply();
                                getEditor().putInt(manual_tunnel_radio_key, radioIndex).apply();
                                getEditor().putBoolean("isRandom", false).apply();

                                syncTweakWithProtocol(radioIndex);

                                JSONArray filteredArr = serverArrayDragaPosition();
                                int newPos = Math.max(0, filteredArr.length() - 1);
                                getEditor().putInt(SERVER_POSITION, newPos).apply();
                                getEditor().putString("last_selected_server_name", json.optString("Name", "")).apply();

                                if (radioIndex == 0) {
                                    submitReloadProfileIntent(ja.toString());
                                }

                                reLoad_Configs();
                                loadServers();
                                if (mTunnelType != null) {
                                    mTunnelType.setText(mTypeList[radioIndex]);
                                }

                                util.showToast("Success", "Custom server added and selected!");
                            } catch (Exception e) {
                                util.showToast("Error", e.getMessage());
                            }
                        });
                        serverDialog.init();
                        break;

                    case 1:
                        try {
                            android.content.ClipboardManager cb = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                            if (cb != null && cb.hasPrimaryClip() && cb.getPrimaryClip().getItemAt(0).getText() != null) {
                                String text = cb.getPrimaryClip().getItemAt(0).getText().toString().trim();

                                if (text.startsWith("sabdevz://")) {
                                    String dec = c_01.decrypt(text.replace("sabdevz://", ""));
                                    org.json.JSONObject obj = new org.json.JSONObject(dec);

                                    int type = obj.getInt("serverType");
                                    String key = SERVER_TYPE_OVPN;
                                    int radioIndex = 0;

                                    if (type == 1) {
                                        key = SERVER_TYPE_SSH;
                                        radioIndex = 2;
                                    } else if (type == 2) {
                                        key = SERVER_TYPE_DNS;
                                        radioIndex = 3;
                                    } else if (type == 3) {
                                        int v2Type = obj.optInt("V2rayType", 0);
                                        radioIndex = 4 + v2Type;
                                        if (v2Type == 1) key = SERVER_TYPE_CDN_V2RAY;
                                        else if (v2Type == 2) key = SERVER_TYPE_SSL_V2RAY;
                                        else if (v2Type == 3) key = SERVER_TYPE_PROXY_V2RAY;
                                        else if (v2Type == 4) key = SERVER_TYPE_XHTTP_V2RAY;
                                        else if (v2Type == 5) key = SERVER_TYPE_WEBSOCKET_V2RAY;
                                        else key = SERVER_TYPE_V2RAY;
                                    } else if (type == 4) {
                                        key = SERVER_TYPE_UDP_HYSTERIA_V1;
                                        radioIndex = 1;
                                    }

                                    org.json.JSONArray ja = new org.json.JSONArray(getPref().getString(key, "[]"));
                                    obj.put("isAddOrEdited", true);
                                    ja.put(obj);
                                    getEditor().putString(key, ja.toString()).apply();
                                    getEditor().putInt(manual_tunnel_radio_key, radioIndex).apply();
                                    getEditor().putBoolean("isRandom", false).apply();

                                    syncTweakWithProtocol(radioIndex);

                                    JSONArray filteredArr = serverArrayDragaPosition();
                                    int newPos = Math.max(0, filteredArr.length() - 1);
                                    getEditor().putInt(SERVER_POSITION, newPos).apply();
                                    getEditor().putString("last_selected_server_name", obj.optString("Name", "")).apply();

                                    if (radioIndex == 0) {
                                        submitReloadProfileIntent(ja.toString());
                                    }

                                    reLoad_Configs();
                                    loadServers();
                                    if (mTunnelType != null) {
                                        mTunnelType.setText(mTypeList[radioIndex]);
                                    }

                                    util.showToast("Success", "Server imported and selected successfully!");
                                } else {
                                    util.showToast("Notice", "Invalid server config format from clipboard.");
                                }
                            } else {
                                util.showToast("Notice", "Clipboard is empty or contains non-text content.");
                            }
                        } catch (Exception e) {
                            util.showToast("Import Error", e.getMessage());
                        }
                        break;
                }
                return true;
            });
            popup.show();
        });
    }

    private void showExitDialog() {
        if (cBuiler != null && cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        cBuiler = new AlertDialog.Builder(this).create();

        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        TextView title = inflate.findViewById(R.id.notiftext1);
        TextView ms = inflate.findViewById(R.id.confimsg);
        TextView ok = inflate.findViewById(R.id.appButton2txt);
        TextView cancel = inflate.findViewById(R.id.appButton1);
        cancel.setTextColor(Color.BLACK);
        ms.setTextColor(getConfig().gettextColor());
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        ok.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);

        title.setText("Confirmation");
        ms.setText("Do you want exit?");
        cancel.setText("Minimize");
        ok.setText("Exit");

        btn.setOnClickListener(p1 -> {
            try {
                if (SabrinaService.isVPNRunning()) stopTunnelService();
                if (android.os.Build.VERSION.SDK_INT >= 21) {
                    finishAndRemoveTask();
                } else {
                    android.os.Process.killProcess(android.os.Process.myPid());
                }
                System.exit(0);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                cBuiler.dismiss();
            }
        });

        inflate.findViewById(R.id.appButton0).setOnClickListener(p1 -> {
            try {
                Intent startMain = new Intent(Intent.ACTION_MAIN);
                startMain.addCategory(Intent.CATEGORY_HOME);
                startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(startMain);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                cBuiler.dismiss();
            }
        });

        cBuiler.setView(inflate);
        cBuiler.setCancelable(true);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }


    private NetworkStatus networkStatus;
    public void onCreate(Bundle savedInstanceState) {
        MMKV.initialize(this);
        kv = MMKV.defaultMMKV();
        isDarkMode = kv.decodeBool("night_mode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        super.onCreate(savedInstanceState);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);
        controller.setAppearanceLightNavigationBars(true);
        setContentView(R.layout.activity_main);
        isConnected = false;
        new util(OpenVPNClient.this);
        usageHistoryDB = new UsageHistoryDB(this);
        mHandler = new Handler();
        prefs = new PrefUtil(MainApplication.getDefaultSharedPreferences());
        new PasswordUtil(MainApplication.getDefaultSharedPreferences());
        animation = AnimationUtils.loadAnimation(this, R.anim.blink);
        doBindService();
        LoadDefaultConfig();
        findViewById(R.id.main_window_bg).setBackgroundColor(getConfig().getMainLayoutBG());
        findViewById(R.id.drawerNavigationView).setBackgroundResource(getConfig().getNavMainLayoutBG());
        updateSystemBars();
        loadIds();
        panelapi_auth.fetchLatestApi();
        startAuthenticationCheck();
        checkAppsSabProtect();
        SabStepByStep();
        loadV2RaySetups();
        setBottomLayout();
        mTunnelType = findViewById(R.id.tunnel_spin);
        mTunnelType.setText(mTypeList[getPref().getInt(manual_tunnel_radio_key, 0)]);
        serverDialog.setOnClickListener(OpenVPNClient.this);
        networkDialog.setOnClickListener(OpenVPNClient.this);
        btn_connector.setOnClickListener(OpenVPNClient.this);
        LineChart lineChart = findViewById(R.id.line_chart);
        networkStatus = new NetworkStatus(lineChart, new NetworkStatus.OnValueSelectedListener() {
            @Override
            public void onValueSelected(float value, String unit) {
            }

            @Override
            public void onNothingSelected() {
            }
        });
        submitReloadProfileIntent(getPref().getString(SERVER_TYPE_OVPN, "[]"));

        autoUpdateScheduler = Executors.newSingleThreadScheduledExecutor();
        try {
            autoUpdateScheduler.scheduleWithFixedDelay(() -> runOnUiThread(() -> {
                if (util.isNetworkAvailable(OpenVPNClient.this)) {
                    if (!isCheckUpdateIsRunning) {
                        checkAppsSabProtect();
                    }
                }
            }), 0, 120, TimeUnit.SECONDS);
        } catch (Exception e) {
            hLogStatus.logDebug(e.getMessage());
        }
        if (ActivityCompat.checkSelfPermission(OpenVPNClient.this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1234);
        }
        try {
            JSONObject p_js;
            p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));

            if (p_js.has("payload_type")) {
                String password = p_js.getString("payload_type");
                int sabrinav2raytype = p_js.getInt("V2rayPayloadType");
                switch (password) {
                    case "ovpn" -> {
                        getEditor().putInt(manual_tunnel_radio_key, 0).apply();
                    }
                    case "ssh" -> {
                        getEditor().putInt(manual_tunnel_radio_key, 2).apply();
                    }
                    case "udp" -> {
                        getEditor().putInt(manual_tunnel_radio_key, 1).apply();
                    }
                    case "dnstt" -> {
                        getEditor().putInt(manual_tunnel_radio_key, 3).apply();
                    }
                    case "v2ray" -> {
                        if (sabrinav2raytype == 0){
                            getEditor().putInt(manual_tunnel_radio_key, 4).apply();
                        } else if (sabrinav2raytype == 1) {
                            getEditor().putInt(manual_tunnel_radio_key, 5).apply();
                        }else if (sabrinav2raytype == 2) {
                            getEditor().putInt(manual_tunnel_radio_key, 6).apply();
                        } else if (sabrinav2raytype == 3) {
                            getEditor().putInt(manual_tunnel_radio_key, 7).apply();
                        }else if (sabrinav2raytype == 4) {
                            getEditor().putInt(manual_tunnel_radio_key, 8).apply();
                        }else if (sabrinav2raytype == 5) {
                            getEditor().putInt(manual_tunnel_radio_key, 9).apply();
                        }

                    }
                }
            }
        } catch (JSONException ignored) {
        }
    }


    private void checkAppsSabProtect() {
        String[] packageNames = {
            "com.guoshi.httpcanary", "com.guoshi.httpcanary.premium",
            "app.greyshirts.sslcapture", "com.minhui.networkcapture",
            "com.eg42.pcapdroid", "jp.co.taosoftware.android.packetcapture",
            "com.evp.proxy", "com.github.xf2016.httpcapture",
            "bin.mt.plus", "bin.mt.plus.canary", "com.wn.app.np",
            "com.termux", "com.data.phreak", "com.data.dor",
            "com.server.auditor.ssh.client", "com.chelpus.lackypatch",
            "org.meowcat.edxposed.manager", "org.lsposed.manager"
        };
        List<String> installedApps = new ArrayList<String>();
        PackageManager packageManager = getPackageManager();
        for (String packageName : packageNames) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0));
                } else {
                    packageManager.getPackageInfo(packageName, 0);
                }
                installedApps.add(packageName);
            } catch (PackageManager.NameNotFoundException e) {
            } catch (Exception e) {
            }
        }

        if (installedApps.isEmpty()) {
            try {
                JSONObject p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
                String shantype = p_js.getString("payload_type");
                boolean isRunning = hLogStatus.isTunnelActive() || isV2rayServiceRunning();
                if (shantype.equals("v2ray")) {
                    if (isRunning) {
                        autoUpdateSabrina();
                    } else {
                        autoUpdate();
                    }
                } else {
                    autoUpdate();
                }
            } catch (JSONException e) {
            }
        } else {
            if (hLogStatus.isTunnelActive()) {
                submitDisconnectIntent();
            }
            util.showToast("Security Alert", "Packet sniffer/analyzer detected (" + installedApps.get(0) + "). Action blocked!");
        }
    }

    private void checkAppsSabProtects() {
        String[] packageNames = {
            "com.guoshi.httpcanary", "com.guoshi.httpcanary.premium",
            "app.greyshirts.sslcapture", "com.minhui.networkcapture",
            "com.master.decode", "com.azima.vpninspector",
            "com.eg42.pcapdroid", "jp.co.taosoftware.android.packetcapture",
            "com.evp.proxy", "com.github.xf2016.httpcapture",
            "bin.mt.plus", "bin.mt.plus.canary", "com.wn.app.np",
            "com.termux", "com.data.phreak", "com.data.dor",
            "com.server.auditor.ssh.client", "com.chelpus.lackypatch",
            "org.meowcat.edxposed.manager", "org.lsposed.manager"
        };
        List<String> installedApps = new ArrayList<String>();
        PackageManager packageManager = getPackageManager();
        for (String packageName : packageNames) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0));
                } else {
                    packageManager.getPackageInfo(packageName, 0);
                }
                installedApps.add(packageName);
            } catch (PackageManager.NameNotFoundException e) {
            } catch (Exception e) {
            }
        }

        if (installedApps.isEmpty()) {
            try {
                JSONObject p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
                String shantype = p_js.getString("payload_type");
                boolean isRunning = hLogStatus.isTunnelActive() || isV2rayServiceRunning();
                if (shantype.equals("v2ray")) {
                    if (isRunning) {
                        mUpdateSabrina();
                    } else {
                        mUpdate();
                    }
                } else {
                    mUpdate();
                }
            } catch (JSONException e) {
            }
        } else {
            if (hLogStatus.isTunnelActive()) {
                submitDisconnectIntent();
            }
            util.showToast("Security Alert", "Packet sniffer/analyzer detected (" + installedApps.get(0) + "). Action blocked!");
        }
    }

    private void SabStepByStep() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {

            } else {
                proceedIfPermissionReallyGranted();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            } else {
                proceedIfPermissionReallyGranted();
            }
        }
    }

    private void proceedIfPermissionReallyGranted() {
        boolean canAccess = isStorageAccessActuallyWorking();
        if (canAccess) {
            reLoad_Configs();
        } else {
            util.showToast("Permission Required", "Storage access is needed for configs.");
        }
    }

    private boolean isStorageAccessActuallyWorking() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return Environment.isExternalStorageManager();
            } else {
                return ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private void mFirstNotes() {
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        if (!getDPrefs().getBoolean("join_tele", false)) {
            View inflate = LayoutInflater.from(this).inflate(R.layout.notification_dialog, null);
            cBuiler = new AlertDialog.Builder(this).create();
            ((TextView) inflate.findViewById(R.id.notification_message)).setText("We have a Telegram support channel where we post\n" +
                    "and discuss about Settings, new Features, and also\n" +
                    "assist our Users.\n" +
                    "Would you like to join us there?");
            inflate.findViewById(R.id.notification_btn_no).setOnClickListener(p1 -> {
                getDEditor().putBoolean("join_tele", false).apply();
                cBuiler.dismiss();
            });
            inflate.findViewById(R.id.notification_btn_yes).setOnClickListener(p1 -> {
                getDEditor().putBoolean("join_tele", true).apply();
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getConfig().getContactUrl()));
                    startActivity(Intent.createChooser(intent, "launch Telegram"));
                } catch (Exception e) {
                    showToast("Error", "Please download the Telegram app");
                }
                cBuiler.dismiss();
            });
            cBuiler.setView(inflate);
            cBuiler.setCancelable(false);
            cBuiler.show();
        }
    }

    private void inboxNotification(int icon, String title, String msg, int ntfy) {
        Notification.Builder mBuilder = new Notification.Builder(OpenVPNClient.this)
                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.ic_app_icon))
                .setSmallIcon(icon)
                .setContentTitle("Message Received")
                .setContentText(msg)
                .setAutoCancel(true);
        Notification.BigTextStyle inboxStyle = new Notification.BigTextStyle();
        inboxStyle.setBigContentTitle(title);
        inboxStyle.bigText(msg);
        mBuilder.setStyle(inboxStyle);
        Intent intent = getIntent();
        TaskStackBuilder stackBuilder = TaskStackBuilder.create(OpenVPNClient.this);
        stackBuilder.addNextIntent(intent);
        mBuilder.setContentIntent(ConfigUtil.getPendingIntent(OpenVPNClient.this));
        NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.channel_name_userreq);
            NotificationChannel mChannel = new NotificationChannel("openvpn_userreq", name, NotificationManager.IMPORTANCE_HIGH);
            mChannel.setDescription(resString(R.string.channel_description_userreq));
            mChannel.enableVibration(true);
            mChannel.setLightColor(Color.CYAN);
            mBuilder.setChannelId("openvpn_userreq");
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(mChannel);
            }
        } else {
            mBuilder.setDefaults(Notification.DEFAULT_SOUND | Notification.DEFAULT_LIGHTS | Notification.DEFAULT_VIBRATE);
        }
        if (mNotificationManager != null) {
            mNotificationManager.notify(ntfy, mBuilder.build());
        }
    }

    private void saveSelection() {
        try {JSONArray s_arr = serverArrayDragaPosition();
            JSONArray n_arr = networkArrayDragaPosition();
            int s_pos = getPref().getInt(SERVER_POSITION, 0);
            int n_pos = getPref().getInt(NETWORK_POSITION, 0);
            getEditor().putBoolean("last_is_random", getPref().getBoolean("isRandom", false)).apply();
            if (s_arr.length() > s_pos) {
                getEditor().putString("last_selected_server_name", s_arr.getJSONObject(s_pos).getString("Name")).apply();
            }
            if (n_arr.length() > n_pos) {
                getEditor().putString("last_selected_network_name", n_arr.getJSONObject(n_pos).getString("Name")).apply();
            }
        } catch (Exception ignored) {}
    }

    private void restoreSelection() {
        try {
            boolean lastIsRandom = getPref().getBoolean("last_is_random", false);
            getEditor().putBoolean("isRandom", lastIsRandom).apply();

            String lastServer = getPref().getString("last_selected_server_name", "");
            String lastNetwork = getPref().getString("last_selected_network_name", "");

            if (!lastServer.isEmpty()) {
                JSONArray s_arr = serverArrayDragaPosition();
                for (int i = 0; i < s_arr.length(); i++) {
                    if (s_arr.getJSONObject(i).getString("Name").equals(lastServer)) {
                        getEditor().putInt(SERVER_POSITION, i).apply();
                        break;
                    }
                }
            }

            JSONArray n_arr = networkArrayDragaPosition();
            if (!lastNetwork.isEmpty()) {
                for (int i = 0; i < n_arr.length(); i++) {
                    if (n_arr.getJSONObject(i).getString("Name").equals(lastNetwork)) {
                        getEditor().putInt(NETWORK_POSITION, i).apply();
                        break;
                    }
                }
            }
            JSONObject p_js = n_arr.getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
            if (p_js.has("payload_type")) {
                String payloadType = p_js.getString("payload_type");
                int v2rayType = p_js.optInt("V2rayPayloadType", 0);
                int targetIndex = 0;

                switch (payloadType) {
                    case "ovpn" -> targetIndex = 0;
                    case "udp"  -> targetIndex = 1;
                    case "ssh"  -> targetIndex = 2;
                    case "dnstt"-> targetIndex = 3;
                    case "v2ray" -> targetIndex = 4 + v2rayType;
                }
                getEditor().putInt(manual_tunnel_radio_key, targetIndex).apply();
                mTunnelType.setText(mTypeList[targetIndex]);
            }
        } catch (Exception ignored) {}
    }

    private void processConfigResponse(String config) {
        try {
            saveSelection();
            String mData = util.decrypt(util.decrypt(config));
            JSONObject obj = new JSONObject(mData.replace("Telegram@noob_xman", ""));
            String newVersion = obj.getString("Version");
            String currentVersion = getPref().getString(CONFIG_VERSION, "0");

            if (getConfig().getVersionCompare(newVersion, currentVersion)) {
                getEditor().putString(CONFIG_VERSION, newVersion).apply();
                runOnUiThread(() -> {
                    if (Config_vers != null) {
                        Config_vers.setText(String.format("Config Ver: %s", newVersion));
                    }
                    doUpdateLayout();
                    reLoad_Configs();
                    showToast("Updated to v" + newVersion, "Update Success");
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            hLogStatus.logDebug("Config Parsing Error: " + e.getMessage());
        }
    }

    private void autoUpdate() {
        if (!util.isNetworkAvailable(OpenVPNClient.this)) return;
        isCheckUpdateIsRunning = true;
        String decryptedToken = panelapi_auth.decrypt(c_01.getGitHubToken());
        String decryptedUrl = panelapi_auth.decrypt(c_01.getGitJson());
        new checkUpdate(decryptedUrl, decryptedToken, new checkUpdate.Listener() {
            @Override
            public void onError(String error) {
                isCheckUpdateIsRunning = false;
                Log.d("autoUpdate", "Background update failed (silent on promo load): " + error);
            }

            @Override
            public void onCompleted(final String config) {
                isCheckUpdateIsRunning = false;
                try {
                    String mData = util.decrypt(util.decrypt(config));
                    JSONObject obj = new JSONObject(mData.replace("Telegram@noob_xman", ""));

                    String newVersion = obj.getString("Version");
                    String currentVersion = getPref().getString(CONFIG_VERSION, "0");

                    if (getConfig().getVersionCompare(newVersion, currentVersion)) {
                        saveSelection();

                        JSONArray sjarr = new JSONArray();
                        JSONArray pjarr = new JSONArray();

                        if (addOrEditedServers().length() != 0) {
                            for (int i = 0; i < addOrEditedServers().length(); i++) {
                                sjarr.put(addOrEditedServers().getJSONObject(i));
                            }
                        }

                        if (obj.getJSONArray("Servers").length() != 0) {
                            for (int i = 0; i < obj.getJSONArray("Servers").length(); i++) {
                                sjarr.put(obj.getJSONArray("Servers").getJSONObject(i));
                            }
                        }

                        if (addOrEditedNetwork().length() != 0) {
                            for (int i = 0; i < addOrEditedNetwork().length(); i++) {
                                pjarr.put(addOrEditedNetwork().getJSONObject(i));
                            }
                        }

                        if (obj.getJSONArray("HTTPNetworks").length() != 0) {
                            for (int i = 0; i < obj.getJSONArray("HTTPNetworks").length(); i++) {
                                pjarr.put(obj.getJSONArray("HTTPNetworks").getJSONObject(i));
                            }
                        }

                        getServerData().updateData("1", sjarr.toString());
                        getNetworkData().updateData("1", pjarr.toString());

                        loadServerArrayDragaPosition();
                        loadNetworkArrayDragaPosition();
                        restoreSelection();

                        getEditor().putInt(SERVER_POSITION, getPref().getInt(SERVER_POSITION, 0)).apply();
                        getEditor().putInt(NETWORK_POSITION, getPref().getInt(NETWORK_POSITION, 0)).apply();
                        getEditor().putString(CONFIG_VERSION, obj.getString("Version")).apply();
                        getEditor().putString(RELEASE_NOTE, obj.getString("ReleaseNotes")).apply();
                        getEditor().putString(CONTACT_SUPPORT, obj.getString("contactSupport")).apply();
                        getEditor().putString(OPEN_VPN_CERT, obj.getString("Ovpn_Cert")).apply();
                        getEditor().putString(CONFIG_URL, c_01.decrypt(obj.getString("config_url"))).apply();
                        getEditor().putString(CONFIG_API, obj.has("account_api") ? c_01.decrypt(obj.getString("account_api")) : "").apply();
                        getEditor().putString(UPLOAD_GET_API, obj.has("upload_get_api") ? c_01.decrypt(obj.getString("upload_get_api")) : "").apply();
                        getEditor().putString(UPLOAD_POST_API, obj.has("upload_post_api") ? c_01.decrypt(obj.getString("upload_post_api")) : "").apply();
                        getEditor().putString(CONFIG_EDITOR_CODE, obj.has("AppConfPass") ? c_01.decrypt(obj.getString("AppConfPass")) : "").apply();

                        if (obj.has("JSONsettings"))
                            getJSONsettings(obj.getJSONArray("JSONsettings").toString());

                        getEditor().putBoolean("isRandom", false).apply();
                        getEditor().putBoolean("isAdminAccept", false).apply();

                        runOnUiThread(() -> {
                            doUpdateLayout();
                            reLoad_Configs();
                            loadServers();
                            loadNetwork();
                            Config_vers.setText(String.format("Config Ver: %s", newVersion));

                            try {
                                JSONObject p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
                                if (p_js.has("payload_type")) {
                                    String payloadType = p_js.getString("payload_type");
                                    int sabrinav2raytype = p_js.optInt("V2rayPayloadType", 0);
                                    int radioIndex = 0;
                                    switch (payloadType) {
                                        case "ovpn" -> radioIndex = 0;
                                        case "udp" -> radioIndex = 1;
                                        case "ssh" -> radioIndex = 2;
                                        case "dnstt" -> radioIndex = 3;
                                        case "v2ray" -> radioIndex = 4 + sabrinav2raytype;
                                    }
                                    getEditor().putInt(manual_tunnel_radio_key, radioIndex).apply();
                                    mTunnelType.setText(mTypeList[radioIndex]);
                                }
                            } catch (Exception ignored) {}

                            inboxNotification(R.drawable.ic_app_icon, "New config release", obj.optString("ReleaseNotes"), 3);
                            submitReloadProfileIntent(getPref().getString(SERVER_TYPE_OVPN, "[]"));
                            showToast("Updated to v" + newVersion, "Update Success");
                        });
                    }
                } catch (Exception e) {
                    isCheckUpdateIsRunning = false;
                    processConfigResponse(config);
                }
            }
        }).start();
    }

    private void autoUpdateSabrina() {
        if (!util.isNetworkAvailable(OpenVPNClient.this)) return;
        isCheckUpdateIsRunning = true;
        String decryptedToken = panelapi_auth.decrypt(c_01.getGitHubToken());
        String decryptedUrl = panelapi_auth.decrypt(c_01.getGitJson());
        new checkUpdateSab(decryptedUrl, decryptedToken, new checkUpdateSab.Listener() {
            @Override
            public void onError(String error) {
                isCheckUpdateIsRunning = false;
                Log.d("autoUpdateSabrina", "Background update via V2Ray proxy failed: " + error);
            }

            @Override
            public void onCompleted(final String config) {
                isCheckUpdateIsRunning = false;
                try {
                    String mData = util.decrypt(util.decrypt(config));
                    JSONObject obj = new JSONObject(mData.replace("Telegram@noob_xman", ""));

                    String newVersion = obj.getString("Version");
                    String currentVersion = getPref().getString(CONFIG_VERSION, "0");

                    if (getConfig().getVersionCompare(newVersion, currentVersion)) {
                        saveSelection();

                        JSONArray sjarr = new JSONArray();
                        JSONArray pjarr = new JSONArray();

                        if (addOrEditedServers().length() != 0) {
                            for (int i = 0; i < addOrEditedServers().length(); i++) {
                                sjarr.put(addOrEditedServers().getJSONObject(i));
                            }
                        }

                        if (obj.has("Servers") && obj.getJSONArray("Servers").length() != 0) {
                            for (int i = 0; i < obj.getJSONArray("Servers").length(); i++) {
                                sjarr.put(obj.getJSONArray("Servers").getJSONObject(i));
                            }
                        }

                        if (addOrEditedNetwork().length() != 0) {
                            for (int i = 0; i < addOrEditedNetwork().length(); i++) {
                                pjarr.put(addOrEditedNetwork().getJSONObject(i));
                            }
                        }

                        if (obj.has("HTTPNetworks") && obj.getJSONArray("HTTPNetworks").length() != 0) {
                            for (int i = 0; i < obj.getJSONArray("HTTPNetworks").length(); i++) {
                                pjarr.put(obj.getJSONArray("HTTPNetworks").getJSONObject(i));
                            }
                        }

                        getServerData().updateData("1", sjarr.toString());
                        getNetworkData().updateData("1", pjarr.toString());

                        loadServerArrayDragaPosition();
                        loadNetworkArrayDragaPosition();
                        restoreSelection();

                        getEditor().putInt(SERVER_POSITION, getPref().getInt(SERVER_POSITION, 0)).apply();
                        getEditor().putInt(NETWORK_POSITION, getPref().getInt(NETWORK_POSITION, 0)).apply();
                        getEditor().putString(CONFIG_VERSION, obj.getString("Version")).apply();
                        getEditor().putString(RELEASE_NOTE, obj.getString("ReleaseNotes")).apply();
                        getEditor().putString(CONTACT_SUPPORT, obj.getString("contactSupport")).apply();
                        getEditor().putString(OPEN_VPN_CERT, obj.getString("Ovpn_Cert")).apply();
                        getEditor().putString(CONFIG_URL, c_01.decrypt(obj.getString("config_url"))).apply();
                        getEditor().putString(CONFIG_API, obj.has("account_api") ? c_01.decrypt(obj.getString("account_api")) : "").apply();
                        getEditor().putString(UPLOAD_GET_API, obj.has("upload_get_api") ? c_01.decrypt(obj.getString("upload_get_api")) : "").apply();
                        getEditor().putString(UPLOAD_POST_API, obj.has("upload_post_api") ? c_01.decrypt(obj.getString("upload_post_api")) : "").apply();
                        getEditor().putString(CONFIG_EDITOR_CODE, obj.has("AppConfPass") ? c_01.decrypt(obj.getString("AppConfPass")) : "").apply();

                        if (obj.has("JSONsettings"))
                            getJSONsettings(obj.getJSONArray("JSONsettings").toString());

                        getEditor().putBoolean("isRandom", false).apply();

                        runOnUiThread(() -> {
                            doUpdateLayout();
                            reLoad_Configs();
                            loadServers();
                            loadNetwork();
                            Config_vers.setText(String.format("Config Ver: %s", newVersion));

                            try {
                                JSONObject p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
                                if (p_js.has("payload_type")) {
                                    String payloadType = p_js.getString("payload_type");
                                    int v2rayType = p_js.optInt("V2rayPayloadType", 0);
                                    int radioIndex = 0;
                                    switch (payloadType) {
                                        case "ovpn" -> radioIndex = 0;
                                        case "udp"  -> radioIndex = 1;
                                        case "ssh"  -> radioIndex = 2;
                                        case "dnstt"-> radioIndex = 3;
                                        case "v2ray" -> radioIndex = 4 + v2rayType;
                                    }
                                    getEditor().putInt(manual_tunnel_radio_key, radioIndex).apply();
                                    mTunnelType.setText(mTypeList[radioIndex]);
                                }
                            } catch (Exception ignored) {}

                            inboxNotification(R.drawable.ic_app_icon, "Sabrina Config Update", "Updated to version " + newVersion, 3);
                            submitReloadProfileIntent(getPref().getString(SERVER_TYPE_OVPN, "[]"));
                            showToast("Sabrina Auto-Updated: v" + newVersion, "Update Success");
                        });
                    }
                } catch (Exception e) {
                    isCheckUpdateIsRunning = false;
                    runOnUiThread(() -> processConfigResponse(config));
                }
            }
        }).start();
    }

    private void hideProgrss() {    if (mPoint != null) mPoint.clearAnimation();
        View progSheet = findViewById(R.id.update_progress_layout);
        if (progSheet != null) {
            progSheet.setVisibility(View.GONE);
        }
    }

    private void showProgrss() {
        ((TextView) findViewById(R.id.progTv)).setText(R.string.checking_please_wait);
        View progSheet = findViewById(R.id.update_progress_layout);
        if (progSheet != null) {
            progSheet.setVisibility(View.VISIBLE);
        }
        RotateAnimation ra = new RotateAnimation(0, 360, Animation.RELATIVE_TO_PARENT, 0.37f, Animation.RELATIVE_TO_PARENT, 0.37f);
        ra.setDuration(2000);
        ra.setRepeatCount(Animation.INFINITE);
        ra.setRepeatMode(Animation.RESTART);
        if (mPoint != null) mPoint.startAnimation(ra);
    }

    private void mUpdate() {
        new util(OpenVPNClient.this);
        isCheckUpdateIsRunning = true;
        String decryptedToken = panelapi_auth.decrypt(c_01.getGitHubToken());
        String decryptedUrl = panelapi_auth.decrypt(c_01.getGitJson());
        new checkUpdate(decryptedUrl, decryptedToken, new checkUpdate.Listener() {
            @Override
            public void onError(String error) {
                isCheckUpdateIsRunning = false;
                runOnUiThread(() -> {
                    showToast("Config Loading Failed", "Please check your internet connection.");
                });
            }

            @Override
            public void onCompleted(final String config) {
                isCheckUpdateIsRunning = false;
                if (config == null || config.isEmpty()) return;

                try {
                    String mData = util.decrypt(util.decrypt(config));
                    JSONObject obj = new JSONObject(mData.replace("Telegram@noob_xman", ""));

                    if (getConfig().getVersionCompare(obj.getString("Version"), getPref().getString(CONFIG_VERSION, "0"))) {
                        saveSelection();

                        JSONArray sjarr = new JSONArray();
                        JSONArray pjarr = new JSONArray();

                        if (addOrEditedServers().length() != 0)
                            for (int i = 0; i < addOrEditedServers().length(); i++)
                                sjarr.put(addOrEditedServers().getJSONObject(i));

                        if (obj.has("Servers")) {
                            JSONArray servers = obj.getJSONArray("Servers");
                            for (int i = 0; i < servers.length(); i++)
                                sjarr.put(servers.getJSONObject(i));
                        }

                        if (addOrEditedNetwork().length() != 0)
                            for (int i = 0; i < addOrEditedNetwork().length(); i++)
                                pjarr.put(addOrEditedNetwork().getJSONObject(i));

                        if (obj.has("HTTPNetworks")) {
                            JSONArray networks = obj.getJSONArray("HTTPNetworks");
                            for (int i = 0; i < networks.length(); i++)
                                pjarr.put(networks.getJSONObject(i));
                        }

                        getServerData().updateData("1", sjarr.toString());
                        getNetworkData().updateData("1", pjarr.toString());

                        getEditor().putInt(SERVER_POSITION, getPref().getInt(SERVER_POSITION, 0)).apply();
                        getEditor().putInt(NETWORK_POSITION, getPref().getInt(NETWORK_POSITION, 0)).apply();
                        getEditor().putString(CONFIG_VERSION, obj.getString("Version")).apply();
                        getEditor().putString(RELEASE_NOTE, obj.getString("ReleaseNotes")).apply();
                        getEditor().putString(CONTACT_SUPPORT, obj.getString("contactSupport")).apply();
                        getEditor().putString(OPEN_VPN_CERT, obj.getString("Ovpn_Cert")).apply();
                        getEditor().putString(CONFIG_URL, c_01.decrypt(obj.getString("config_url"))).apply();
                        getEditor().putString(CONFIG_API, obj.has("account_api") ? c_01.decrypt(obj.getString("account_api")) : "").apply();
                        getEditor().putString(UPLOAD_GET_API, obj.has("upload_get_api") ? c_01.decrypt(obj.getString("upload_get_api")) : "").apply();
                        getEditor().putString(UPLOAD_POST_API, obj.has("upload_post_api") ? c_01.decrypt(obj.getString("upload_post_api")) : "").apply();
                        getEditor().putString(CONFIG_EDITOR_CODE, obj.has("AppConfPass") ? c_01.decrypt(obj.getString("AppConfPass")) : "").apply();

                        if (obj.has("JSONsettings"))
                            getJSONsettings(obj.getJSONArray("JSONsettings").toString());

                        getEditor().putBoolean("isRandom", false).apply();
                        getEditor().putBoolean("isAdminAccept", false).apply();

                        runOnUiThread(() -> {
                            loadServerArrayDragaPosition();
                            loadNetworkArrayDragaPosition();
                            doUpdateLayout();
                            reLoad_Configs();
                            loadServers();
                            loadNetwork();
                            Config_vers.setText(String.format("Config Ver: %s", obj.optString("Version")));
                            showDialog("Update Success", "New configuration has been loaded.");
                        });
                    } else {
                        runOnUiThread(() -> showDialog("Up to Date", "Your config is up to date."));
                    }
                } catch (Exception e) {
                    runOnUiThread(() -> showToast("Error...!", e.getMessage()));
                }
            }
        }).start();
    }

    private void mUpdateSabrina() {
        new util(OpenVPNClient.this);
        isCheckUpdateIsRunning = true;
        String decryptedToken = panelapi_auth.decrypt(c_01.getGitHubToken());
        String decryptedUrl = panelapi_auth.decrypt(c_01.getGitJson());
        new checkUpdateSab(decryptedUrl, decryptedToken, new checkUpdateSab.Listener() {
            @Override
            public void onError(String error) {
                isCheckUpdateIsRunning = false;
                runOnUiThread(() -> {
                    showToast("Config Loading Failed", "Please check your internet connection.");
                });
            }

            @Override
            public void onCompleted(final String config) {
                isCheckUpdateIsRunning = false;
                if (config == null || config.isEmpty()) return;

                try {
                    String mData = util.decrypt(util.decrypt(config));
                    JSONArray sjarr = new JSONArray();
                    JSONArray pjarr = new JSONArray();
                    JSONObject obj = new JSONObject(mData.replace("Telegram@noob_xman",""));

                    if (getConfig().getVersionCompare(obj.getString("Version"), getPref().getString(CONFIG_VERSION, "0"))) {
                        if (addOrEditedServers().length() != 0)
                            for (int i = 0; i < addOrEditedServers().length(); i++) {
                                sjarr.put(addOrEditedServers().getJSONObject(i));
                            }
                        if (obj.getJSONArray("Servers").length() != 0)
                            for (int i = 0; i < obj.getJSONArray("Servers").length(); i++) {
                                sjarr.put(obj.getJSONArray("Servers").getJSONObject(i));
                            }
                        if (addOrEditedNetwork().length() != 0)
                            for (int i = 0; i < addOrEditedNetwork().length(); i++) {
                                pjarr.put(addOrEditedNetwork().getJSONObject(i));
                            }
                        if (obj.getJSONArray("HTTPNetworks").length() != 0)
                            for (int i = 0; i < obj.getJSONArray("HTTPNetworks").length(); i++) {
                                pjarr.put(obj.getJSONArray("HTTPNetworks").getJSONObject(i));
                            }

                        getServerData().updateData("1", sjarr.toString());
                        getNetworkData().updateData("1", pjarr.toString());

                        getEditor().putInt(SERVER_POSITION, getPref().getInt(SERVER_POSITION, 0)).apply();
                        getEditor().putInt(NETWORK_POSITION, getPref().getInt(NETWORK_POSITION, 0)).apply();
                        getEditor().putString(CONFIG_VERSION, obj.getString("Version")).apply();
                        getEditor().putString(RELEASE_NOTE, obj.getString("ReleaseNotes")).apply();
                        getEditor().putString(CONTACT_SUPPORT, obj.getString("contactSupport")).apply();
                        getEditor().putString(OPEN_VPN_CERT, obj.getString("Ovpn_Cert")).apply();
                        getEditor().putString(CONFIG_URL, c_01.decrypt(obj.getString("config_url"))).apply();
                        getEditor().putString(CONFIG_API, obj.has("account_api") ? c_01.decrypt(obj.getString("account_api")) : "").apply();
                        getEditor().putString(UPLOAD_GET_API, obj.has("upload_get_api") ? c_01.decrypt(obj.getString("upload_get_api")) : "").apply();
                        getEditor().putString(UPLOAD_POST_API, obj.has("upload_post_api") ? c_01.decrypt(obj.getString("upload_post_api")) : "").apply();
                        getEditor().putString(CONFIG_EDITOR_CODE, obj.has("AppConfPass") ? c_01.decrypt(obj.getString("AppConfPass")) : "").apply();

                        if (obj.has("JSONsettings"))
                            getJSONsettings(obj.getJSONArray("JSONsettings").toString());

                        getEditor().putBoolean("isRandom", false).apply();
                        getEditor().putBoolean("isAdminAccept", false).apply();

                        runOnUiThread(() -> {
                            loadServerArrayDragaPosition();
                            loadNetworkArrayDragaPosition();
                            doUpdateLayout();
                            reLoad_Configs();
                            loadServers();
                            loadNetwork();

                            Config_vers.setText(String.format("Config Ver: %s", obj.optString("Version")));
                            mTunnelType.setText(mTypeList[getPref().getInt(manual_tunnel_radio_key, 0)]);

                            try {
                                JSONObject p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
                                if (p_js.has("payload_type")) {
                                    String password = p_js.getString("payload_type");
                                    int sabrinav2raytype = p_js.optInt("V2rayPayloadType", 0);
                                    switch (password) {
                                        case "ovpn" -> getEditor().putInt(manual_tunnel_radio_key, 0).apply();
                                        case "ssh" -> getEditor().putInt(manual_tunnel_radio_key, 2).apply();
                                        case "udp" -> getEditor().putInt(manual_tunnel_radio_key, 1).apply();
                                        case "dnstt" -> getEditor().putInt(manual_tunnel_radio_key, 3).apply();
                                        case "v2ray" -> {
                                            if (sabrinav2raytype >= 0 && sabrinav2raytype <= 5) {
                                                getEditor().putInt(manual_tunnel_radio_key, 4 + sabrinav2raytype).apply();
                                            }
                                        }
                                    }
                                }
                            } catch (JSONException ignored) {}

                            showDialog("Release Note", obj.optString("ReleaseNotes"));
                            submitReloadProfileIntent(getPref().getString(SERVER_TYPE_OVPN, "[]"));
                        });
                    } else {
                        runOnUiThread(() -> showDialog("Up to Date", "Your config is up to date."));
                    }
                } catch (Exception e) {
                    runOnUiThread(() -> showToast("Error...!", e.getMessage()));
                }
            }
        }).start();
    }

    private void mImport() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_IMPORT_FILE);
    }

    private void startAuthenticationCheck() {
        stopAuthenticationCheck();
        authHandler = new Handler(Looper.getMainLooper());
        authRunnable = new Runnable() {
            @Override
            public void run() {
                if (isV2rayServiceRunning()) {
                    dataAuthenticationV2ray();
                } else if (SabrinaService.isVPNRunning()) {
                    dataAuthentication();
                }
                if (authHandler != null && authRunnable != null) {
                    authHandler.postDelayed(this, AUTH_INTERVAL);
                }
            }
        };
        authHandler.postDelayed(authRunnable, 500);
    }

    private void stopAuthenticationCheck() {
        if (authHandler != null && authRunnable != null) {
            authHandler.removeCallbacks(authRunnable);
        }
        authHandler = null;
        authRunnable = null;
    }


    private boolean isV2rayServiceRunning() {
        return com.v2ray.ang.service.V2RayVpnService.isServiceRunning;
    }

    private boolean dataAuthentication() {
        String api = new panelapi_auth().panelapi_auth;
        String username = getPref().getString("_screenUsername_key", "");
        String password = getPref().getString("_screenPassword_key", "");

        String savedMessage = getPref().getString("_AccountXp", null);
        if ((username.isEmpty() || password.isEmpty()) && savedMessage != null) {
            showSabrina(savedMessage);
            return false;
        }
        if (username.isEmpty() || password.isEmpty()) {
            String message = "Account is empty!";
            getEditor().putString("_AccountXp", message).apply();
            showSabrina(message);
            return false;
        }
        ac_xp.setVisibility(View.VISIBLE);
        String model = Build.MODEL;
        String id = getHWID();
        String jsonUrl = api + "?username=" + username + "&password=" + password + "&device_id=" + id + "&device_model=" + model;

        new ExpireDate(jsonUrl, new ExpireDate.ExpireDateListener() {
            @Override
            public void onExpireDate(String expiry) {
                if (expiry != null && !expiry.equals("none")) {
                    date = "Expiry: " + getDaysLeft(expiry);
                    getEditor().putString("_AccountXp", date).apply();
                    ac_xp.setText(date);
                } else {
                    String savedMessage = getPref().getString("_AccountXp", null);
                    if (savedMessage != null && !savedMessage.contains("failed") && !savedMessage.contains("empty")) {
                        ac_xp.setText(savedMessage);
                    }
                }
            }

            @Override
            public void onDeviceNotMatch() {
                String message = "This account is using another device!";
                handlePersistentMessage(message);
            }

            @Override
            public void onAuthFailed() {
                String message = resString(R.string.state_auth_failed);
                handlePersistentMessage(message);
            }

            @Override
            public void onError() {
                String savedMessage = getPref().getString("_AccountXp", null);
                if (savedMessage != null) {
                    ac_xp.setText(savedMessage);
                } else {
                    String message = "Expiry date failed to load!";
                    ac_xp.setText(message);
                }
            }
        }).start();
        return false;
    }

    private boolean dataAuthenticationV2ray() {
        String api = new panelapi_auth().panelapi_auth;
        String username = getPref().getString("_screenUsername_key", "");
        String password = getPref().getString("_screenPassword_key", "");

        String savedMessage = getPref().getString("_AccountXp", null);
        if ((username.isEmpty() || password.isEmpty()) && savedMessage != null) {
            showSabrina(savedMessage);
            return false;
        }
        if (username.isEmpty() || password.isEmpty()) {
            String message = "Account is empty!";
            getEditor().putString("_AccountXp", message).apply();
            showSabrina(message);
            return false;
        }
        ac_xp.setVisibility(View.VISIBLE);
        String model = Build.MODEL;
        String id = getHWID();
        String jsonUrl = api + "?username=" + username + "&password=" + password + "&device_id=" + id + "&device_model=" + model;

        new ExpireDateV2ray(jsonUrl, new ExpireDateV2ray.ExpireDateListener() {
            @Override
            public void onExpireDate(String expiry) {
                if (expiry != null && !expiry.equals("none")) {
                    date = "Expiry: " + getDaysLeft(expiry);
                    getEditor().putString("_AccountXp", date).apply();
                    ac_xp.setText(date);
                } else {
                    String savedMessage = getPref().getString("_AccountXp", null);
                    if (savedMessage != null && !savedMessage.contains("failed") && !savedMessage.contains("empty")) {
                        ac_xp.setText(savedMessage);
                    }
                }
            }

            @Override
            public void onDeviceNotMatch() {
                String message = "This account is using another device!";
                handlePersistentMessage(message);
            }

            @Override
            public void onAuthFailed() {
                String message = resString(R.string.state_auth_failed);
                handlePersistentMessage(message);
            }

            @Override
            public void onError() {
                String savedMessage = getPref().getString("_AccountXp", null);
                if (savedMessage != null) {
                    ac_xp.setText(savedMessage);
                } else {
                    String message = "Expiry date failed to load!";
                    ac_xp.setText(message);
                }
            }
        }).start();
        return false;
    }

    private void handlePersistentMessage(String message) {
        getEditor().putString("_AccountXp", message).apply();
        showSabrina(message);
    }

    @SuppressLint("HardwareIds")
    public static String getHWID() {
        return Objects.requireNonNull(md5(Build.SERIAL + Build.MODEL + Build.MANUFACTURER)).toUpperCase(Locale.getDefault());
    }

    public static String md5(String str) {
        try {
            MessageDigest instance = MessageDigest.getInstance("MD5");
            instance.update(str.getBytes());
            byte[] digest = instance.digest();
            StringBuilder stringBuilder = new StringBuilder();
            for (byte b : digest) {
                StringBuilder toHexString = new StringBuilder(Integer.toHexString(b & 255));
                while (toHexString.length() < 2) {
                    toHexString.insert(0, "0");
                }
                stringBuilder.append(toHexString);
            }
            return stringBuilder.toString();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    private String getDaysLeft(String thatDate) {
        if (thatDate.contains(" ")) {
            thatDate = thatDate.split(" ")[0];
        }
        String[] split = thatDate.split("-");
        Calendar instance = Calendar.getInstance();
        instance.set(Integer.parseInt(split[0]), Integer.parseInt(split[1]) - 1, Integer.parseInt(split[2]));
        return String.format("%s Days", (instance.getTimeInMillis() - Calendar.getInstance().getTimeInMillis()) / ((long) 86400000));
    }

    @SuppressLint("SimpleDateFormat")
    private String getExpireDate(String date) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
            Date newDate = format.parse(date);
            format = new SimpleDateFormat("MMMM dd, yyyy");
            assert newDate != null;
            return format.format(newDate);
        } catch (ParseException e) {
            return date;
        }
    }

    private void mIphunt() {
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        cBuiler = new AlertDialog.Builder(this).create();
        TextView title = inflate.findViewById(R.id.notiftext1);
        final TextView ms = inflate.findViewById(R.id.confimsg);
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        TextView cancel = inflate.findViewById(R.id.appButton1);
        cancel.setTextColor(Color.BLACK);
        final TextView ok = inflate.findViewById(R.id.appButton2txt);
        ms.setTextColor(getConfig().gettextColor());
        cancel.setTextColor(getConfig().getColorAccent());
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        ok.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setText("GTM IP Hunter");
        ms.setText("To connect to GTM No Load No Blocking, Make sure that you are now in the Magic IP. Click the button to check your IP!");
        ok.setText("Check Now");
        cancel.setText("Close");
        btn.setOnClickListener(p1 -> {
            ms.setText("Please wait while we are checking your IP...");
            ok.setEnabled(false);
            ok.setText("Checking...");
            new Thread(() -> {
                try {
                    int l = 0;
                    URL whatismyip = new URL("http://noloadbalance.globe.com.ph");
                    String magic = "✅ Congrats!! You are now connected to MAGIC IP.";
                    String fail = "🚫 Disconnected. Please Airplane Mode On/Off and Try Again.";
                    boolean isMagic = false;
                    try {
                        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("104.16.213.74", 80));
                        HttpURLConnection connection = (HttpURLConnection) whatismyip.openConnection(proxy);
                        connection.setRequestMethod("GET");
                        connection.setConnectTimeout(3000);
                        connection.setReadTimeout(3000);
                        connection.connect();
                        InputStream in = connection.getInputStream();
                        byte[] buffer = new byte[4096];
                        int countBytesRead;
                        while ((countBytesRead = in.read(buffer)) != -1) {
                            l += countBytesRead;
                        }
                        in.close();
                        if (l == 333 || connection.getResponseCode() == 200) {
                            isMagic = true;
                        }
                    } catch (IOException e) {
                        isMagic = false;
                    }
                    final boolean finalMagic = isMagic;
                    runOnUiThread(() -> {
                        if (finalMagic) {
                            ms.setText(magic);
                        } else {
                            ms.setText(fail);
                        }
                        ok.setText("Check Again");
                        ok.setEnabled(true);
                    });
                } catch (MalformedURLException ignored) {
                    runOnUiThread(() -> {
                        ok.setText("Check Again");
                        ok.setEnabled(true);
                    });
                }
            }).start();
        });
        cancel.setOnClickListener(p1 -> {
            cBuiler.dismiss();
        });
        cBuiler.setView(inflate);
        cBuiler.setCancelable(false);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }


    private void showDialog(String t, final String message) {
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        cBuiler = new AlertDialog.Builder(this).create();
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        TextView title = inflate.findViewById(R.id.notiftext1);
        TextView ms = inflate.findViewById(R.id.confimsg);
        TextView cancel = inflate.findViewById(R.id.appButton2txt);
        ms.setTextColor(getConfig().gettextColor());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));

        int textColor = ContextCompat.getColor(this, R.color.black);
        int subTextColor = getConfig().gettextColor();

        ms.setTextColor(subTextColor);
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        cancel.setTextColor(textColor);
        title.setTextColor(textColor);
        title.setText(t);
        cancel.setText("OKAY");
        inflate.findViewById(R.id.appButton1).setVisibility(View.GONE);
        btn.setOnClickListener(p1 -> cBuiler.dismiss());

        final Handler handler = new Handler();
        new Thread(() -> {
            for (i1 = 0; i1 < message.length(); i1++) {
                handler.post(() -> {
                    try {
                        ms.setText(message.substring(0, i1 + 1));
                    } catch (Exception ignored) {
                    }
                });
                try {
                    Thread.sleep(30);
                } catch (InterruptedException ignored) {
                }
            }
        }).start();
        cBuiler.setView(inflate);
        cBuiler.setCancelable(false);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }

    private boolean LoadDefaultConfig() {
        boolean showFirstTime = getPref().getBoolean("connect_first_time", true);
        if (Boolean.valueOf(showFirstTime).booleanValue()) {
            init_default_preferences(prefs, getDEditor());
            try {
                String data = c_01.readFromAsset(OpenVPNClient.this, "sabconfig.hs");
                JSONObject obj = new JSONObject(data);
                JSONArray jarr = new JSONArray();
                if (obj.getJSONArray("HTTPNetworks").length() != 0)
                    for (int i = 0; i < obj.getJSONArray("HTTPNetworks").length(); i++) {
                        jarr.put(obj.getJSONArray("HTTPNetworks").getJSONObject(i));
                    }
                if (jarr.length() == 0) {
                    getNetworkData().insertData("[]");
                } else if (jarr.length() != 0) {
                    getNetworkData().insertData(jarr.toString());
                }
                getServerData().insertData(obj.getJSONArray("Servers").toString());
                loadServerArrayDragaPosition();
                loadNetworkArrayDragaPosition();
                getEditor().putString(CONFIG_VERSION, obj.getString("Version")).apply();
                getEditor().putString(RELEASE_NOTE, obj.getString("ReleaseNotes")).apply();
                getEditor().putString(CONTACT_SUPPORT, obj.getString("contactSupport")).apply();
                getEditor().putString(OPEN_VPN_CERT, obj.getString("Ovpn_Cert")).apply();
                getEditor().putString(CONFIG_URL, c_01.decrypt(obj.getString("config_url"))).apply();
                getEditor().putString(CONFIG_API, obj.has("account_api") ? c_01.decrypt(obj.getString("account_api")) : "").apply();
                getEditor().putString(UPLOAD_GET_API, obj.has("upload_get_api") ? c_01.decrypt(obj.getString("upload_get_api")) : "").apply();
                getEditor().putString(UPLOAD_POST_API, obj.has("upload_post_api") ? c_01.decrypt(obj.getString("upload_post_api")) : "").apply();
                getEditor().putString(CONFIG_EDITOR_CODE, obj.has("AppConfPass") ? c_01.decrypt(obj.getString("AppConfPass")) : "").apply();
                if (obj.has("JSONsettings"))
                    getJSONsettings(obj.getJSONArray("JSONsettings").toString());
                getEditor().putBoolean("isRandom", true).apply();
                getEditor().putBoolean("isAdminAccept", false).apply();
                reLoad_Configs();
                getEditor().putBoolean("connect_first_time", false).apply();
                return true;
            } catch (Exception e) {
                showToast("LoadDefaultConfig Error!", e.getMessage());
            }
        }
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        mFirstNotes(getPref().getString(RELEASE_NOTE, ""));

        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            SabStepByStep();
        }
    }

    private void mFirstNotes(String message) {
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        AlertDialog alertDialogBuilder = new AlertDialog.Builder(this).create();
        TextView title = inflate.findViewById(R.id.notiftext1);
        final TextView ms = inflate.findViewById(R.id.confimsg);
        TextView cancel = inflate.findViewById(R.id.appButton2txt);
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        ms.setTextColor(getConfig().gettextColor());
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        cancel.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setText("Release Note");
        ms.setText(message);
        cancel.setText("OKA'Y");
        inflate.findViewById(R.id.appButton1).setVisibility(View.GONE);
        btn.setOnClickListener(p1 -> alertDialogBuilder.dismiss());
        alertDialogBuilder.setView(inflate);
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        alertDialogBuilder.show();
    }


    private int i11 = 0;

    private void showRenewServDialog() {
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        cBuiler = new AlertDialog.Builder(this).create();
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        TextView title = inflate.findViewById(R.id.notiftext1);
        TextView ms = inflate.findViewById(R.id.confimsg);
        TextView cancel = inflate.findViewById(R.id.appButton2txt);
        ms.setTextColor(getConfig().gettextColor());
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        cancel.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setText("Server Expired!");
        cancel.setText("RENEW");
        inflate.findViewById(R.id.appButton0).setVisibility(View.GONE);
        btn.setOnClickListener(p1 -> {
            startActivity(new Intent(OpenVPNClient.this, webActivity.class).putExtra("mConfigPanelRenew", getPref().getString(SERVER_WEB_RENEW_KEY, "")));
            cBuiler.dismiss();
        });
        String message = "Your server is now expired,\nclick the renew button to create new server";
        final Handler handler = new Handler();
        new Thread(() -> {
            for (i11 = 0; i11 < message.length(); i11++) {
                handler.post(() -> {
                    try {
                        ms.setText(message.substring(0, i11 + 1));
                    } catch (Exception ignored) {
                    }
                });
                try {
                    Thread.sleep(30);
                } catch (InterruptedException ignored) {
                }
            }
        }).start();
        cBuiler.setView(inflate);
        cBuiler.setCancelable(true);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }

    private boolean containsSpecialCharacter(String input) {
        String AllowedCharacters = "[^a-zA-Z0-9]+";
        return input.matches(".*" + AllowedCharacters + ".*");
    }

    private boolean checkConfiguration() {
        if (!util.isMyApp()) {
            submitDisconnectIntent();
            showToast("Warning...!", new String(new byte[]{80, 108, 97, 101, 115, 101, 32, 105, 110, 115, 116, 97, 108, 108, 32, 116, 104, 101, 32, 111, 114, 105, 103, 105, 110, 97, 108,}) + " " + resString(R.string.app_name));
            addlogInfo("<font color = #d50000>" + new String(new byte[]{80, 108, 97, 101, 115, 101, 32, 105, 110, 115, 116, 97, 108, 108, 32, 116, 104, 101, 32, 111, 114, 105, 103, 105, 110, 97, 108,}) + " " + resString(R.string.app_name));
            return false;
        } else if (!reLoad_Configs()) {
            showToast("Warning...!", "Config load error!");
            return false;
        } else if (!util.isNetworkAvailable(OpenVPNClient.this)) {
            showToast("Warning...!", "Please connect to the internet");
            return false;
        }
        String username = xUser.getText().toString().trim();
        String password = xPass.getText().toString().trim();
        if (username.isEmpty() || password.isEmpty()) {
            showToast( "Warning...!", "Account is empty!....");
            return false;
        }

        if (username.length() < 4) {
            showToast( "Warning...!", "Account must have a minimum of 4 digits!");
            return false;
        }

        if (password.length() < 4) {
            showToast("Warning...!", "Account must have a minimum of 4 digits!");
            return false;
        }
        if (!username.matches("[a-zA-Z0-9]+")) {
            showToast( "Warning...!", "Please enter the correct username and password!");
            return false;
        }
        if (!password.matches("[a-zA-Z0-9]+")) {
            showToast("Warning...!", "Please enter the correct username and password!");
            return false;
        }
        return true;
    }


    private void startOrStopTunnel() {
        isConnected = false;
        doUpdateLayout();

        getEditor().putInt("loadOnce", 0).apply();
        m_SentBytes = 0;
        m_ReceivedBytes = 0;
        clearDataGraph();

        if (hLogStatus.isTunnelActive()) {
            stopTunnelService();
            cancel_stats();
        } else {
            if (getConfig().getAutoClearLog()) mAdapter.clearLog();
            if (checkConfiguration()) {
                boolean isV2Ray = isV2rayType(getConfig().getServerType());
                if (!getPref().getString("Network_info", "").isEmpty() && !isV2Ray) {
                    start_connect();
                } else {
                    start_connect();
                }
            }
        }
    }

    public void stopTunnelService() {
        isConnected = false;
        m_SentBytes = 0;
        m_ReceivedBytes = 0;
        getEditor().putInt("loadOnce", 0).apply();
        stopAuthenticationCheck();
        submitDisconnectIntent();
        doUpdateLayout();
    }

    private void stop_service() {
        hLogStatus.removeStateListener(this);
        hLogStatus.removeByteCountListener(this);
    }

    private void stop() {
        v2rayRegisterUnregisterReceiver(false);
        stop_service();
        doUnbindService();
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    private void clearDataGraph() {
        sampleTxBytes = 0;
        sampleRxBytes = 0;
        NetworkStatus.resetChart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        lastRunningState = !hLogStatus.isTunnelActive();
        hLogStatus.addStateListener(this);
        hLogStatus.addByteCountListener(this);

        if (!hLogStatus.isTunnelActive()) clearDataGraph();
        if (hLogStatus.isTunnelActive()) schedule_stats();
        if (isDrawerOpen()) close();

        startAuthenticationCheck();
        checkAppsSabProtect();
        reLoad_Configs();
        Config_vers.setText(String.format("Config Ver: %s", getPref().getString(CONFIG_VERSION, "1.1")));
        try {
            JSONObject p_js;
            p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
            if (p_js.has("payload_type")) {
                String password = p_js.getString("payload_type");
                int sabrinav2raytype = p_js.optInt("V2rayPayloadType", 0);
                switch (password) {
                    case "ovpn" -> getEditor().putInt(manual_tunnel_radio_key, 0).apply();
                    case "ssh" -> getEditor().putInt(manual_tunnel_radio_key, 2).apply();
                    case "udp" -> getEditor().putInt(manual_tunnel_radio_key, 1).apply();
                    case "dnstt" -> getEditor().putInt(manual_tunnel_radio_key, 3).apply();
                    case "v2ray" -> {
                        if (sabrinav2raytype >= 0 && sabrinav2raytype <= 5) {
                            getEditor().putInt(manual_tunnel_radio_key, 4 + sabrinav2raytype).apply();
                        }
                    }
                }
            }
        } catch (JSONException ignored) {}

        loadServers();
        loadNetwork();
        V2RAY_TYPE();

        mTunnelType.setText(mTypeList[getPref().getInt(manual_tunnel_radio_key, 0)]);
        ac_xp.setText(getPref().getString("_AccountXp", date));

        if (hLogStatus.isTunnelActive()) {
            isConnected = true;

            if (isV2rayType(getConfig().getServerType())) {
                reloadV2RAY();
                String savedStatus = kv.decodeString("v2ray_last_status", "CONNECTED");
                status_view.setText(savedStatus);
            } else {
                status_view.setText(hLogStatus.getLastState());
            }
            status_view.setTextColor(ContextCompat.getColor(this, R.color.connected_color));
            doUpdateLayout();
        } else {
            isConnected = false;
            doUpdateLayout();
        }

        LiveMapView liveMap = findViewById(R.id.liveMap);
        if (liveMap != null) {
            if (hLogStatus.isTunnelActive()) {
                liveMap.setBlinking(true);
                fetchRealCountry(liveMap);
            } else {
                liveMap.setActiveNode(-1);
                liveMap.setBlinking(false);
                liveMap.postInvalidate();
            }
        }

        if (mDrawerLayout != null && mDrawerLayout.isDrawerOpen(GravityCompat.END)) {
            mDrawerLayout.closeDrawer(GravityCompat.END);
        }
    }


    @Override
    protected void onDestroy() {
        stopAuthenticationCheck();
        if (autoUpdateScheduler != null && !autoUpdateScheduler.isShutdown()) {
            try {
                autoUpdateScheduler.shutdownNow();
            } catch (Exception ignored) {}
        }
        try {
            v2rayRegisterUnregisterReceiverShan(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
        cancel_stats();
        stop();
        super.onDestroy();
    }


    public void onClick(View v) {
        int viewid = v.getId();
        if (viewid == R.id.btn_connect) {
            startOrStopTunnel();
        } else if (viewid == R.id.sSpin) {
            startActivity(new Intent(OpenVPNClient.this, ConfigSpinnerAdapter.class).putExtra("mConfigType", "0"));
        } else if (viewid == R.id.pSpin) {
            startActivity(new Intent(OpenVPNClient.this, ConfigSpinnerAdapter.class).putExtra("mConfigType", "1"));
        }
    }

    @Override
    public void startOpenVPN() {
        super.startOpenVPN();
        resolve_epki_alias_then_connect();
    }

    private void start_connect() {
        Intent intent = VpnService.prepare(this);
        if (intent != null) {
            try {
                startActivityForResult(intent, START_BIND_CALLED);
                return;
            } catch (ActivityNotFoundException e) {
                return;
            }
        }
        if (isV2rayType(getConfig().getServerType()) && removeServer()) {startTunnelService();
            return;
        }
        String mhuntInfo = getPref().getString("IPHunter_pName", "");
        if (mhuntInfo.contains("Hunter") || mhuntInfo.contains("hunter") || mhuntInfo.contains("HUNTER") || mhuntInfo.contains("HUNT") || mhuntInfo.contains("hunt") || mhuntInfo.contains("Hunt")) {
            WarnIphunt();
            return;
        }
        startTunnelService();
    }


    private void startTunnelService() {
        if (isV2rayType(getConfig().getServerType())) {
            v2rayRegisterUnregisterReceiverShan(true);
            loadV2rayConfig();
        } else {
            TunnelUtils.restartRotateAndRandom();
        }
        schedule_stats();
        StatisticGraphData.getStatisticData().getDataTransferStats().startConnected();
        startService(new Intent(OpenVPNClient.this, SabrinaService.class).setAction(SabrinaService.START_SERVICE));
        startAuthenticationCheck();

    }

    private void WarnIphunt() {
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        final AlertDialog huntBuiler = new AlertDialog.Builder(this).create();
        TextView title = inflate.findViewById(R.id.notiftext1);
        final TextView ms = inflate.findViewById(R.id.confimsg);
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        TextView cancel = inflate.findViewById(R.id.appButton1);
        final TextView ok = inflate.findViewById(R.id.appButton2txt);
        ms.setTextColor(getConfig().gettextColor());
        cancel.setTextColor(Color.BLACK);
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        ok.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setText("GTM IP Hunter");
        ms.setText("To connect to GTM No Load No Blocking, Make sure that you are now in the Magic IP. Click the button to check your IP!");
        ok.setText("Hunt First");
        cancel.setText("Continue");
        btn.setOnClickListener(p1 -> {
            ms.setText("Please wait while we are checking your IP...");
            ok.setEnabled(false);
            ok.setText("Checking...");
            new Handler().postDelayed(() -> {
                try {
                    int l = 0;
                    URL whatismyip = new URL("http://noloadbalance.globe.com.ph");
                    String fail = "🚫 Disconnected. Please Airplane Mode On/Off and Try Again.";
                    try {
                        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("104.16.213.74", 80));
                        HttpURLConnection connection = (HttpURLConnection) whatismyip.openConnection(proxy);
                        connection.setRequestMethod("GET");
                        connection.connect();
                        connection.getContentLength();
                        connection.setConnectTimeout(3000);
                        InputStream in = connection.getInputStream();
                        byte[] buffer = new byte[4096];
                        int countBytesRead;
                        while ((countBytesRead = in.read(buffer)) != -1) {
                            l += countBytesRead;
                        }
                        in.markSupported();
                        if (l == 333) {
                            huntBuiler.dismiss();
                            startTunnelService();
                            return;
                        }
                        if (connection.getResponseCode() == 200) {
                            huntBuiler.dismiss();
                            startTunnelService();
                            return;
                        }
                        in.close();
                        ms.setText(fail);
                        ok.setText("Check Again");
                        ok.setEnabled(true);
                    } catch (IOException e) {
                        ok.setText("Check Again");
                        ok.setEnabled(true);
                        ms.setText(fail);
                    }
                } catch (MalformedURLException ignored) {
                }
            }, 1000);
        });
        inflate.findViewById(R.id.appButton0).setOnClickListener(p1 -> {
            huntBuiler.dismiss();
            startTunnelService();
        });
        huntBuiler.setView(inflate);
        huntBuiler.setCancelable(true);
        huntBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        huntBuiler.show();
    }


    private OpenVPNService.Profile selected_profile() {
        OpenVPNService.ProfileList proflist = profile_list();
        if (proflist != null) {
            return proflist.get_profile_by_name(getConfig().getServerName());
        }
        return null;
    }

    private void resolve_epki_alias_then_connect() {
        resolveExternalPkiAlias(selected_profile(), OpenVPNClient.this::do_connect);
    }

    private void do_connect(String epki_alias) {
        String app_name = "net.openvpn.connect.android";
        prefs.set_string("n_username", getConfig().getSecureString(USERNAME_KEY));
        String username = getConfig().getSecureString(USERNAME_KEY);
        String password = getConfig().getSecureString(PASSWORD_KEY);
        String proxy_name = null;
        String server = null;
        String pk_password = null;
        String response = null;
        boolean is_auth_pwd_save = false;
        String profile_name = getConfig().getServerName();
        String vpn_proto = prefs.get_string("vpn_proto");
        String conn_timeout = prefs.get_string("conn_timeout");
        String compression_mode = prefs.get_string("compression_mode");
        String ipv6 = this.prefs.get_string("ipv6");
        submitConnectIntent(profile_name, server, vpn_proto, ipv6, conn_timeout, username, password, is_auth_pwd_save, pk_password, response, epki_alias, compression_mode, proxy_name, null, null, true, get_gui_version(app_name));
    }


    protected void onActivityResult(int request, int result, Intent data) {
        switch (request) {
            case START_BIND_CALLED:
                if (result == RESULT_OK) {
                    start_connect();
                    return;
                }
                return;
            case REQUEST_IMPORT_FILE:
                if (result == RESULT_OK) {
                    Uri uri = data.getData();
                    String mData = util.decrypt(util.decrypt(c_01.readTextUri(OpenVPNClient.this, uri).replace("Telegram@noob_xman","")));
                    try {
                        JSONArray sjarr = new JSONArray();
                        JSONArray pjarr = new JSONArray();
                        JSONObject obj = new JSONObject(mData);
                        if (getConfig().getVersionCompare(obj.getString("Version"), getPref().getString(CONFIG_VERSION, "0"))) {
                            if (addOrEditedServers().length() != 0)
                                for (int i = 0; i < addOrEditedServers().length(); i++) {
                                    sjarr.put(addOrEditedServers().getJSONObject(i));
                                }
                            if (obj.getJSONArray("Servers").length() != 0)
                                for (int i = 0; i < obj.getJSONArray("Servers").length(); i++) {
                                    sjarr.put(obj.getJSONArray("Servers").getJSONObject(i));
                                }
                            if (addOrEditedNetwork().length() != 0)
                                for (int i = 0; i < addOrEditedNetwork().length(); i++) {
                                    pjarr.put(addOrEditedNetwork().getJSONObject(i));
                                }
                            if (obj.getJSONArray("HTTPNetworks").length() != 0)
                                for (int i = 0; i < obj.getJSONArray("HTTPNetworks").length(); i++) {
                                    pjarr.put(obj.getJSONArray("HTTPNetworks").getJSONObject(i));
                                }

                            getServerData().updateData("1", sjarr.toString());
                            getNetworkData().updateData("1", pjarr.toString());
                            loadServerArrayDragaPosition();
                            loadNetworkArrayDragaPosition();
                            getEditor().putInt(SERVER_POSITION, getPref().getInt(SERVER_POSITION, 0)).apply();
                            getEditor().putInt(NETWORK_POSITION, getPref().getInt(NETWORK_POSITION, 0)).apply();
                            getEditor().putString(CONFIG_VERSION, obj.getString("Version")).apply();
                            getEditor().putString(RELEASE_NOTE, obj.getString("ReleaseNotes")).apply();
                            getEditor().putString(CONTACT_SUPPORT, obj.getString("contactSupport")).apply();
                            getEditor().putString(OPEN_VPN_CERT, obj.getString("Ovpn_Cert")).apply();
                            getEditor().putString(CONFIG_URL, c_01.decrypt(obj.getString("config_url"))).apply();
                            getEditor().putString(CONFIG_API, obj.has("account_api") ? c_01.decrypt(obj.getString("account_api")) : "").apply();
                            getEditor().putString(UPLOAD_GET_API, obj.has("upload_get_api") ? c_01.decrypt(obj.getString("upload_get_api")) : "").apply();
                            getEditor().putString(UPLOAD_POST_API, obj.has("upload_post_api") ? c_01.decrypt(obj.getString("upload_post_api")) : "").apply();
                            getEditor().putString(CONFIG_EDITOR_CODE, obj.has("AppConfPass") ? c_01.decrypt(obj.getString("AppConfPass")) : "").apply();
                            if (obj.has("JSONsettings"))
                                getJSONsettings(obj.getJSONArray("JSONsettings").toString());
                            getEditor().putBoolean("isRandom", false).apply();
                            getEditor().putBoolean("isAdminAccept", false).apply();
                            Config_vers.setText(String.format("Config Ver: %s", getPref().getString(CONFIG_VERSION, "1.1")));
                            showDialog("Release Note", obj.getString("ReleaseNotes"));
                            reLoad_Configs();
                            loadServers();
                            loadNetwork();
                            mTunnelType.setText(mTypeList[getPref().getInt(manual_tunnel_radio_key, 0)]);
                            submitReloadProfileIntent(getPref().getString(SERVER_TYPE_OVPN, "[]"));
                            if (SabrinaService.isVPNRunning()) stopTunnelService();
                        } else {
                            showDialog("Your config is up to date", getPref().getString(RELEASE_NOTE, ""));
                        }
                    } catch (Exception e) {
                        showToast("Error...!", e.getMessage());
                    }
                    if (SabrinaService.isVPNRunning()) stopTunnelService();
                    return;
                }
                recreate();
                return;
            default:
                super.onActivityResult(request, result, data);
        }
        if (request == REQUEST_MANAGE_STORAGE) {
            SabStepByStep();
        }
    }


    private void mPaste() {
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(OpenVPNClient.this).inflate(R.layout.clip_dialog, null);
        final AlertDialog clipBuilder = new AlertDialog.Builder(OpenVPNClient.this).create();
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        ((TextView) inflate.findViewById(R.id.appButton1)).setTextColor(Color.WHITE);
        ((TextView) inflate.findViewById(R.id.notiftext1)).setTextColor(Color.WHITE);
        ((TextView) inflate.findViewById(R.id.import_tv)).setTextColor(Color.WHITE);
        inflate.findViewById(R.id.appButton2).setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        inflate.findViewById(R.id.appButton0).setOnClickListener(p1 -> {
            clipBuilder.dismiss();
        });
        inflate.findViewById(R.id.appButton2).setOnClickListener(v -> {
            String clipData = c_01.getClipboard(OpenVPNClient.this);
            if (clipData.isEmpty()) {
                showToast("Error!", "Config Clipboard is empty!");
                return;
            }
            String mData = util.decrypt(util.decrypt(clipData));
            try {
                JSONArray sjarr = new JSONArray();
                JSONArray pjarr = new JSONArray();
                JSONObject obj = new JSONObject(mData.replace("Telegram@noob_xman",""));
                if (getConfig().getVersionCompare(obj.getString("Version"), getPref().getString(CONFIG_VERSION, "0"))) {
                    if (addOrEditedServers().length() != 0)
                        for (int i = 0; i < addOrEditedServers().length(); i++) {
                            sjarr.put(addOrEditedServers().getJSONObject(i));
                        }
                    if (obj.getJSONArray("Servers").length() != 0)
                        for (int i = 0; i < obj.getJSONArray("Servers").length(); i++) {
                            sjarr.put(obj.getJSONArray("Servers").getJSONObject(i));
                        }
                    if (addOrEditedNetwork().length() != 0)
                        for (int i = 0; i < addOrEditedNetwork().length(); i++) {
                            pjarr.put(addOrEditedNetwork().getJSONObject(i));
                        }
                    if (obj.getJSONArray("HTTPNetworks").length() != 0)
                        for (int i = 0; i < obj.getJSONArray("HTTPNetworks").length(); i++) {
                            pjarr.put(obj.getJSONArray("HTTPNetworks").getJSONObject(i));
                        }
                    getServerData().updateData("1", sjarr.toString());
                    getNetworkData().updateData("1", pjarr.toString());
                    loadServerArrayDragaPosition();
                    loadNetworkArrayDragaPosition();
                    getEditor().putInt(SERVER_POSITION, getPref().getInt(SERVER_POSITION, 0)).apply();
                    getEditor().putInt(NETWORK_POSITION, getPref().getInt(NETWORK_POSITION, 0)).apply();
                    getEditor().putString(CONFIG_VERSION, obj.getString("Version")).apply();
                    getEditor().putString(RELEASE_NOTE, obj.getString("ReleaseNotes")).apply();
                    getEditor().putString(CONTACT_SUPPORT, obj.getString("contactSupport")).apply();
                    getEditor().putString(OPEN_VPN_CERT, obj.getString("Ovpn_Cert")).apply();
                    getEditor().putString(CONFIG_URL, c_01.decrypt(obj.getString("config_url"))).apply();
                    getEditor().putString(CONFIG_API, obj.has("account_api") ? c_01.decrypt(obj.getString("account_api")) : "").apply();
                    getEditor().putString(UPLOAD_GET_API, obj.has("upload_get_api") ? c_01.decrypt(obj.getString("upload_get_api")) : "").apply();
                    getEditor().putString(UPLOAD_POST_API, obj.has("upload_post_api") ? c_01.decrypt(obj.getString("upload_post_api")) : "").apply();
                    getEditor().putString(CONFIG_EDITOR_CODE, obj.has("AppConfPass") ? c_01.decrypt(obj.getString("AppConfPass")) : "").apply();
                    if (obj.has("JSONsettings"))
                        getJSONsettings(obj.getJSONArray("JSONsettings").toString());
                    getEditor().putBoolean("isRandom", false).apply();
                    getEditor().putBoolean("isAdminAccept", false).apply();
                    showDialog("Release Note", obj.getString("ReleaseNotes"));
                    reLoad_Configs();
                    loadServers();
                    loadNetwork();
                    Config_vers.setText(String.format("Config Ver: %s", getPref().getString(CONFIG_VERSION, "1.1")));
                    try {
                        JSONObject p_js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));

                        if (p_js.has("payload_type")) {
                            String password = p_js.getString("payload_type");
                            int sabrinav2raytype = p_js.optInt("V2rayPayloadType", 0);
                            switch (password) {
                                case "ovpn" -> getEditor().putInt(manual_tunnel_radio_key, 0).apply();
                                case "udp"  -> getEditor().putInt(manual_tunnel_radio_key, 1).apply();
                                case "ssh"  -> getEditor().putInt(manual_tunnel_radio_key, 2).apply();
                                case "dnstt"-> getEditor().putInt(manual_tunnel_radio_key, 3).apply();
                                case "v2ray" -> {
                                    if (sabrinav2raytype == 0) getEditor().putInt(manual_tunnel_radio_key, 4).apply();
                                    else if (sabrinav2raytype == 1) getEditor().putInt(manual_tunnel_radio_key, 5).apply();
                                    else if (sabrinav2raytype == 2) getEditor().putInt(manual_tunnel_radio_key, 6).apply();
                                    else if (sabrinav2raytype == 3) getEditor().putInt(manual_tunnel_radio_key, 7).apply();
                                    else if (sabrinav2raytype == 4) getEditor().putInt(manual_tunnel_radio_key, 8).apply();
                                    else if (sabrinav2raytype == 5) getEditor().putInt(manual_tunnel_radio_key, 9).apply();
                                }
                            }
                            int updatedKey = getPref().getInt(manual_tunnel_radio_key, 0);
                            mTunnelType.setText(mTypeList[updatedKey]);
                        }
                    } catch (Exception ignored) {
                        getEditor().putInt(manual_tunnel_radio_key, 0).apply();
                        mTunnelType.setText(mTypeList[0]);
                    }
                    submitReloadProfileIntent(getPref().getString(SERVER_TYPE_OVPN, "[]"));
                    if (SabrinaService.isVPNRunning()) stopTunnelService();
                    clipBuilder.dismiss();
                } else {
                    showDialog("Your config is up to date", getPref().getString(RELEASE_NOTE, ""));
                    clipBuilder.dismiss();
                }
            } catch (Exception e) {
                showToast("Error...!", e.getMessage());
            }
        });
        clipBuilder.setView(inflate);
        clipBuilder.setCancelable(false);
        clipBuilder.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        clipBuilder.show();
    }


    private void mClear() {
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        cBuiler = new AlertDialog.Builder(this).create();
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        TextView title = inflate.findViewById(R.id.notiftext1);
        TextView ms = inflate.findViewById(R.id.confimsg);
        TextView ok = inflate.findViewById(R.id.appButton2txt);
        TextView cancel = inflate.findViewById(R.id.appButton1);

        int textColor = androidx.core.content.ContextCompat.getColor(this, R.color.black);
        cancel.setTextColor(textColor);
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        title.setTextColor(textColor);
        ms.setTextColor(textColor);
        cancel.setTextColor(textColor);
        ok.setTextColor(textColor);
        title.setText("Clear app data");
        ms.setText("Are you sure you want to clear this app data!");
        ok.setText("Clear");
        cancel.setText("Cancel");
        btn.setOnClickListener(p1 -> {
            try {
                if (Build.VERSION_CODES.KITKAT <= Build.VERSION.SDK_INT) {
                    ((ActivityManager) getSystemService(ACTIVITY_SERVICE)).clearApplicationUserData();
                } else {
                    String packageName = getApplicationContext().getPackageName();
                    Runtime runtime = Runtime.getRuntime();
                    runtime.exec("pm clear " + packageName);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            cBuiler.dismiss();
        });
        inflate.findViewById(R.id.appButton0).setOnClickListener(p1 -> cBuiler.dismiss());
        cBuiler.setView(inflate);
        cBuiler.setCancelable(false);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }

    private void syncTweakWithProtocol(int radioIndex) {
        try {
            String targetPayloadType = switch (radioIndex) {
                case 0 -> "ovpn";
                case 1 -> "udp";
                case 2 -> "ssh";
                case 3 -> "dnstt";
                default -> "v2ray";
            };
            int targetV2rayType = radioIndex >= 4 ? (radioIndex - 4) : 0;

            JSONArray n_arr = networkArrayDragaPosition();
            if (n_arr == null) return;

            int currentNetPos = getPref().getInt(NETWORK_POSITION, 0);
            if (currentNetPos < n_arr.length()) {
                JSONObject currentP = n_arr.getJSONObject(currentNetPos);
                if (currentP.has("payload_type") && currentP.getString("payload_type").equals(targetPayloadType)) {
                    if (!targetPayloadType.equals("v2ray") || currentP.optInt("V2rayPayloadType", 0) == targetV2rayType) {
                        return;
                    }
                }
            }

            for (int i = 0; i < n_arr.length(); i++) {
                JSONObject p = n_arr.getJSONObject(i);
                if (p.has("payload_type") && p.getString("payload_type").equals(targetPayloadType)) {
                    if (!targetPayloadType.equals("v2ray") || p.optInt("V2rayPayloadType", 0) == targetV2rayType) {
                        getEditor().putInt(NETWORK_POSITION, i).apply();
                        break;
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private void loadServers() {
        try {
            JSONArray sArr = serverArrayDragaPosition();
            if (sArr == null || sArr.length() == 0) {
                s_name.setText("No Server Available");
                return;
            }
            int sPos = getPref().getInt(SERVER_POSITION, 0);
            if (sPos >= sArr.length()) {
                sPos = Math.max(0, sArr.length() - 1);
                getEditor().putInt(SERVER_POSITION, sPos).apply();
            }
            JSONObject js = sArr.getJSONObject(sPos);
            getConfig().setServerFlag(js.optString("FLAG", ""));
            s_name.setText(js.getString("Name"));
            TextView tv2 = findViewById(R.id.sname3);
            String serverMsg = js.has("Server_msg") ? js.getString("Server_msg") : "";
            if (serverMsg.isEmpty()){
                tv2.setText(R.string.app);
            } else {
                tv2.setText(serverMsg);
            }

            InputStream open = getAssets().open("flags/" + "flag_" + js.getString("FLAG") + ".png");
            ((ImageView) findViewById(R.id.sicon)).setImageDrawable(Drawable.createFromStream(open, null));
            s_name.setTextSize(11);
            tv2.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 8);
            if (getPref().getBoolean("isRandom", false) && getPref().getBoolean("show_random_layout", false)) {
                s_name.setText("Auto select servers");
                tv2.setText("Random");
                ((ImageView) findViewById(R.id.sicon)).setImageResource(R.drawable.ic_random);
            }
            serverDialog.setVisibility(View.VISIBLE);
            V2RAY_TYPE();
            open.close();
        } catch (Exception e) {
            loadNetwork();
            V2RAY_TYPE();
        }
    }

    private void loadNetwork() {
        try {
            JSONObject js = networkArrayDragaPosition().getJSONObject(getPref().getInt(NETWORK_POSITION, 0));
            p_name.setText(js.getString("Name"));
            TextView payload_info = findViewById(R.id.payload_info);
            if (js.has("Info") && !js.getString("Info").isEmpty()) {
                payload_info.setText(js.getString("Info"));
            } else {
                payload_info.setText(R.string.app_name);
            }
            TextView tv4 = findViewById(R.id.pname3);
            tv4.setText(getNetworkType(js));
            InputStream open = getAssets().open("networks/" + "icon_" + js.getString("FLAG") + ".png");
            ((ImageView) findViewById(R.id.picon)).setImageDrawable(Drawable.createFromStream(open, null));
            p_name.setTextSize(11);
            tv4.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 8);
            networkDialog.setVisibility(View.VISIBLE);
            V2RAY_TYPE();
            open.close();
        } catch (Exception e) {
            V2RAY_TYPE();
        }
    }

    private void V2RAY_TYPE() {
        if (getConfig().getServerType().equals(SERVER_TYPE_OVPN) || getConfig().getServerType().equals(SERVER_TYPE_SSH)) {
            boolean isCustom_prxPort = getConfig().getPayloadType() != PAYLOAD_TYPE_OVPN_UDP && getConfig().getPayloadType() != PAYLOAD_TYPE_DIRECT && getConfig().getPayloadType() != PAYLOAD_TYPE_DIRECT_PAYLOAD && getConfig().getPayloadType() != PAYLOAD_TYPE_SSL && getConfig().getPayloadType() != PAYLOAD_TYPE_SSL_PAYLOAD;
            if (!isCustom_prxPort) {
                getEditor().putInt(CUSTOM_NETWORK_PORT_KEY, 0).apply();

            }
        } else {
            getEditor().putInt(CUSTOM_SERVER_POR_KEY, 0).apply();
            getEditor().putInt(CUSTOM_NETWORK_PORT_KEY, 0).apply();

        }
    }

    private String getNetworkType(JSONObject js) throws JSONException {
        boolean is = (js.getString("Name").contains("Direct") || js.getString("Name").contains("direct"));
        if (js.getInt("proto_spin") == 0) {
            if (is) {
                if (js.getString("NetworkPayload").isEmpty()) {
                    return "Direct";
                } else {
                    return "Direct Payload";
                }
            }
            return "TcpV4/Http/Proxy";
        } else if (js.getInt("proto_spin") == 1) {
            return "Hysteria V2";
        } else if (js.getInt("proto_spin") == 2) {
            return "Slowdns";
        } else if (js.getInt("proto_spin") == 3) {
            return "TcpV4/Direct/Ssl";
        } else if (js.getInt("proto_spin") == 4) {
            return "TcpV4/Ssl/Payload";
        } else if (js.getInt("proto_spin") == 5) {
            return "TcpV4/Ssl/proxy";
        } else if (js.getInt("proto_spin") == 6) {
            return "Xray/Host";
        }
        return "Unknown!";
    }

    private void getJSONsettings(String obj) {
        try {
            JSONArray jarr = new JSONArray(obj.trim());
            for (int i = 0; i < jarr.length(); i++) {
                JSONObject js = jarr.getJSONObject(i);
                getConfig().setLocalPort(js.getString("mLocalPort"));
                getConfig().setAutoClearLog(js.getBoolean("mAutoClearLog"));
                getConfig().setDisabledDelaySSH(js.getBoolean("mIsDisabledDelaySSH"));
                getConfig().setCompression(js.getBoolean("mCompression"));
                getConfig().setVpnDnsForward(js.getBoolean("mVpnDnsForward"));
                getConfig().setVpnDnsResolver(js.getString("mVpnDnsResolver"));
                getConfig().setVpnUdpForward(js.getBoolean("mVpnUdpForward"));
                getConfig().setVpnUdpResolver(js.getString("mVpnUdpResolver"));
                getConfig().setPingThread(Integer.parseInt(js.getString("mSSHPinger").isEmpty() ? "3" : js.getString("mSSHPinger")));
                getConfig().setPingServer(js.getString("mPingServer"));
                getConfig().setProxyAddress(js.getString("mProxyAddress"));
                getConfig().setReconnTime(js.getInt("mReconnTime"));
                getConfig().setTetheringSubnet(js.getBoolean("mIsTetheringSubnet"));
            }
        } catch (JSONException e) {
            showToast("getJSONsettings Error!", e.getMessage());
        }
    }

    private void setupBTNanimation(boolean isRunning) {
        if (btn_connect_text == null || btn_click_area == null || circle_progress == null) return;
        int colorGreen = Color.parseColor("#32CD32");
        int colorRed = Color.parseColor("#FF0000");

        if (isConnected) {
            stopAnimations();
            btn_connect_text.setText("STOP");
            btn_connect_text.setTextColor(colorGreen);
            btn_click_area.setBackgroundResource(R.drawable.button_bg_connected);
            btn_click_area.setSelected(true);
            circle_progress.setColor(colorGreen);
            if (circle_progress.getProgress() < 100) {
                circle_progress.setProgressWithAnimation(100, 600);
            }
        }
        else if (isRunning) {
            btn_connect_text.setText("STOP");
            btn_connect_text.setTextColor(colorRed);
            circle_progress.setColor(colorGreen);
            btn_click_area.setBackgroundResource(R.drawable.button_bg_selector);
            btn_click_area.setSelected(false);
            if (circle_progress.getProgress() < 5) {
                circle_progress.setProgressWithAnimation(90, 4000);
            }
        }
        else {
            stopAnimations();
            btn_connect_text.setText("START");
            btn_connect_text.setTextColor(colorRed);
            circle_progress.setColor(colorRed);
            btn_click_area.setBackgroundResource(R.drawable.button_bg_selector);
            btn_click_area.setSelected(false);
            if (circle_progress.getProgress() > 0) {
                circle_progress.setProgressWithAnimation(0, 800);
            }
        }
    }

    private void stopAnimations() {
        if (btn_click_area != null) {
            btn_click_area.clearAnimation();
        }
        LiveMapView liveMap = findViewById(R.id.liveMap);
        if (liveMap != null) {
            liveMap.setActiveNode(-1);
            liveMap.setBlinking(false);
        }
        if (animation != null) {
            animation.cancel();
        }
    }

    private void clearAllDataAnim(boolean isRunning) {
        if (isRunning) {
            stopAnimations();
            if (circle_progress != null) {
                circle_progress.setProgressWithAnimation(0);
            }
            sampleRxBytes = 0;
            sampleTxBytes = 0;
            NetworkStatus.resetChart();
            clearAllTestDelay();
        }
    }

    public void v2rayRegisterUnregisterReceiverShan(boolean register) {
        if (register) {
            ContextCompat.registerReceiver(
                    this,
                    mMsgReceiver,
                    new IntentFilter(AppConfig.BROADCAST_ACTION_ACTIVITY),
                    ContextCompat.RECEIVER_NOT_EXPORTED
            );
        } else {
            unregisterReceiver(mMsgReceiver);
        }
    }

    private BroadcastReceiver mMsgReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context ctx, Intent intent) {
            if (intent == null || isFinishing() || isDestroyed()) {
                return;
            }
            try {
                int key = intent.getIntExtra("key", 0);

                switch (key) {
                    case AppConfig.MSG_STATE_RUNNING: {
                        if (status_view != null)
                            status_view.setText(getResources().getString(R.string.state_connecting));
                        doUpdateLayout();
                        break;
                    }
                    case AppConfig.MSG_STATE_NOT_RUNNING: {
                        isConnected = false;
                        if (status_view != null)
                            status_view.setText(getResources().getString(R.string.connection_not_connected));
                        doUpdateLayout();
                        try { unregisterReceiver(mMsgReceiver); } catch (Exception e) {}
                        break;
                    }
                    case AppConfig.MSG_STATE_START_SUCCESS: {
                        if (pingTextView != null) pingTextView.setText("Pinging...");
                        if (status_view != null)
                            status_view.setText(getResources().getString(R.string.state_connecting));
                        doUpdateLayout();
                        dataAuthenticationV2ray();
                        break;
                    }
                    case AppConfig.MSG_STATE_START_FAILURE: {
                        isConnected = false;
                        if (status_view != null)
                            status_view.setText(getResources().getString(R.string.connection_not_connected));
                        clearAllDataAnim(true);
                        stopTunnelService();
                        cancel_stats();
                        doUpdateLayout();
                        try { unregisterReceiver(mMsgReceiver); } catch (Exception e) {}
                        break;
                    }
                    case AppConfig.MSG_STATE_STOP_SUCCESS: {
                        isConnected = false;
                        if (status_view != null)
                            status_view.setText(getResources().getString(R.string.state_disconnected));
                        clearAllDataAnim(true);
                        stopTunnelService();
                        cancel_stats();
                        doUpdateLayout();
                        try { unregisterReceiver(mMsgReceiver); } catch (Exception e) {}
                        break;
                    }
                    case AppConfig.MSG_MEASURE_DELAY_SUCCESS: {
                        String content = intent.getStringExtra("content");
                        if (content == null) return;

                        getUpdateTestResultActionShan().setValue(content);
                        String result_value = content;
                        String expectedPrefix = "Success: HTTPS handshake took";

                        if (result_value.startsWith(expectedPrefix)) {
                            isConnected = true;

                            String prefix = "Success: HTTPS handshake took ";
                            String timeValue = result_value.length() > prefix.length() ? result_value.substring(prefix.length()) : "";

                            if (status_view != null)
                                status_view.setText(getResources().getString(R.string.state_connected) + " " + timeValue);
                            setupBTNanimation(false);

                            dataAuthenticationV2ray();
                            doUpdateLayout();
                        } else {
                            isConnected = false;
                            setupBTNanimation(false);
                            doUpdateLayout();
                        }
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    public MutableLiveData<String> getUpdateTestResultActionShan() {
        if (updateTestResultAction == null) {
            updateTestResultAction = new MutableLiveData<>();
        }
        return updateTestResultAction;
    }


    private void showSabrina(String str) {
        if (SabrinaService.isVPNRunning() || isV2rayServiceRunning()) {
            stopTunnelService();
        }

        if (cBuiler != null && cBuiler.isShowing()) {
            cBuiler.dismiss();
        }

        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        cBuiler = new AlertDialog.Builder(this).create();

        TextView title = inflate.findViewById(R.id.notiftext1);
        final TextView ms = inflate.findViewById(R.id.confimsg);
        TextView cancel = inflate.findViewById(R.id.appButton1);
        TextView clear = inflate.findViewById(R.id.appButton2txt);
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        View headerBg = inflate.findViewById(R.id.color_bg);
        headerBg.setBackgroundResource(R.color.window_bg);
        inflate.setBackgroundResource(R.color.window_bg);
        btn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.colorAccent)));
        int dynamicTextColor = ContextCompat.getColor(this, R.color.textColor);
        title.setTextColor(dynamicTextColor);
        ms.setTextColor(dynamicTextColor);
        cancel.setTextColor(dynamicTextColor);
        clear.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        title.setText("Warning...!");
        ms.setText(str);
        cancel.setText("Close");
        clear.setText("OKAY");
        inflate.findViewById(R.id.appButton0).setOnClickListener(p1 -> cBuiler.dismiss());

        btn.setOnClickListener(p1 -> {
            getEditor().putString("user_key","").apply();
            getEditor().putString("pass_key","").apply();
            getConfig().setUser(c_01.encrypt(""));
            getConfig().setUserPass(c_01.encrypt(""));
            getEditor().putString("_AccountXp", date).apply();

            if (ac_xp != null) ac_xp.setText(date);
            cBuiler.dismiss();
        });

        cBuiler.setView(inflate);
        cBuiler.setCancelable(false);

        if (cBuiler.getWindow() != null) {
            cBuiler.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        }

        cBuiler.show();
    }



    private void loadMainDrawer() {
        drawerNavigationView = findViewById(R.id.drawerNavigationView);
        mDrawerLayout = findViewById(R.id.drawer);
        contentView = findViewById(R.id.main_content);
        MenuItem time_notification = drawerNavigationView.getMenu().findItem(R.id.menu_disable_remaining_time_notification).setActionView(new SwitchCompat(OpenVPNClient.this));
        notifSwitch = (SwitchCompat) time_notification.getActionView();
        notifSwitch.setChecked(getPref().getBoolean(KEY_NOTIF_ENABLED, false));
        notifSwitch.setOnCheckedChangeListener((p1, isChecked) -> {
            getEditor().putBoolean(KEY_NOTIF_ENABLED, isChecked).apply();
            if (isChecked) {
                NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                notificationManager.cancel(1001);
            } else {
                NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                notificationManager.cancel(1001);
            }
        });
        MenuItem checkbox = drawerNavigationView.getMenu().findItem(R.id.item01).setActionView(new CheckBox(OpenVPNClient.this));
        pingbox = (CheckBox) checkbox.getActionView();
        pingbox.setChecked(getPref().getBoolean("isAutoPinger", false));
        pingbox.setOnCheckedChangeListener((p1, isChecked) -> {
            if (!hLogStatus.isTunnelActive()) {
                getEditor().putBoolean("isAutoPinger", isChecked).apply();
            } else {
                pingbox.setChecked(getPref().getBoolean("isAutoPinger", false));
            }
        });
        mDrawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
                                            @Override
                                            public void onDrawerSlide(View drawerView, float slideOffset) {
                                                final float diffScaledOffset = slideOffset * (1 - 0.7f);
                                                final float offsetScale = 1 - diffScaledOffset;
                                                contentView.setScaleX(offsetScale);
                                                contentView.setScaleY(offsetScale);
                                                final float xOffset = drawerView.getWidth() * slideOffset;
                                                final float xOffsetDiff = contentView.getWidth() * diffScaledOffset / 2;
                                                final float xTranslation = xOffset - xOffsetDiff;
                                                contentView.setTranslationX(xTranslation);
                                            }

                                            @Override
                                            public void onDrawerOpened(View view) {
                                                try {
                                                    if (mDrawerMenu.getRotation() == 0) {
                                                        mDrawerMenu.animate().setDuration(200).rotation(180);
                                                    } else {
                                                        mDrawerMenu.animate().setDuration(200).rotation(0);
                                                    }
                                                } catch (Exception ignored) {
                                                }
                                            }

                                            @Override
                                            public void onDrawerClosed(View drawerView) {
                                                try {
                                                    if (mDrawerMenu.getRotation() == 0) {
                                                        mDrawerMenu.animate().setDuration(200).rotation(180);
                                                    } else {
                                                        mDrawerMenu.animate().setDuration(200).rotation(0);
                                                    }
                                                } catch (Exception ignored) {
                                                }
                                            }
                                        }
        );
        drawerNavigationView.setNavigationItemSelectedListener(this);
    }

    public boolean isDrawerOpen() {
        return mDrawerLayout != null && (mDrawerLayout.isDrawerOpen(GravityCompat.START) || mDrawerLayout.isDrawerOpen(GravityCompat.END));
    }

    public void close() {
        if (mDrawerLayout != null) {
            if (mDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                mDrawerLayout.closeDrawer(GravityCompat.START);
            }
            if (mDrawerLayout.isDrawerOpen(GravityCompat.END)) {
                mDrawerLayout.closeDrawer(GravityCompat.END);
            }
        }
    }

    public void open() {
        mDrawerLayout.openDrawer(GravityCompat.START);
    }


    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.item0) {
            close();
            if (getConfig().getServerType().equals(SERVER_TYPE_OVPN)) {
                startActivity(new Intent(OpenVPNClient.this, OpenVPNPrefs.class));
                return false;
            }
            if (isV2rayType(getConfig().getServerType())) {
                startActivity(new Intent(OpenVPNClient.this, v2raySettingsActivity.class));
                return false;
            }
            startActivity(new Intent(OpenVPNClient.this, advanceSettings.class));
        } else if (id == R.id.item01) {

            close();
            if (!hLogStatus.isTunnelActive()) {
                pingDislog();
            }
        } else if (id == R.id.item02) {
            close();
            mReleaseNotes();
        } else if (id == R.id.item03) {
            close();
            mImport();
        } else if (id == R.id.item04) {
            close();
            mPaste();
        } else if (id == R.id.item05) {
            close();
            mIphunt();
        } else if (id == R.id.item06) {
            close();
            checkAppsSabProtects();
        } else if (id == R.id.item08) {
            close();
            Intent in = new Intent(Intent.ACTION_MAIN);
            in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                close();
                in.setClassName("com.android.settings", "com.android.settings.RadioInfo");
                startActivity(in);
            } catch (Exception ex) {
                try {
                    close();
                    in.setClassName("com.android.phone", "com.android.phone.settings.RadioInfo");
                    startActivity(in);
                } catch (Exception e) {
                    showToast(resString(R.string.app_name), " Function not supported by your device");
                    return false;
                }
            }
        } else if (id == R.id.item09) {
            close();
            startActivity(new Intent(OpenVPNClient.this, MainActivityWifi.class));
        } else if (id == R.id.item10) {
            close();
            if (!hLogStatus.isTunnelActive()) {
                showDns();
            } else {
                Toast.makeText(OpenVPNClient.this, "Please Disconnect first!!", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.item11) {
            close();
            if (!hLogStatus.isTunnelActive())startActivity(new Intent(OpenVPNClient.this, harliesAppManager.class));
        } else if (id == R.id.menu_item_logs) {
            close();
            if (mDrawerLayout != null) {
                mDrawerLayout.openDrawer(GravityCompat.END);
                if (mAdapter != null) {
                    mAdapter.scrollToLastPosition();
                }
            }
        } else if (id == R.id.menu_clear_date) {
            close();
            mClear();
        } else if (id == R.id.menu_telegeram) {
            close();
            startActivity(new Intent(OpenVPNClient.this, webActivity.class).putExtra("mConfigPanelRenew", getConfig().getContactUrl()));
        } else if (id == R.id.menu_item_privacy) {
            close();
            startActivity(new Intent(OpenVPNClient.this, webActivity.class).putExtra("mConfigPanelRenew", getConfig().getContactUrl()));
        }else if (id == R.id.logout) {
            close();
            logOut();
        } else if (id == R.id.menu_exit) {
            close();
            showExitDialog();
        }
        return true;
    }

    private void logOut() {
        if (SabrinaService.isVPNRunning()) stopTunnelService();
        if (cBuiler != null) if (cBuiler.isShowing()) cBuiler.dismiss();
        View inflate = LayoutInflater.from(this).inflate(R.layout.notif2, null);
        cBuiler = new AlertDialog.Builder(this).create();
        TextView title = inflate.findViewById(R.id.notiftext1);
        final TextView ms = inflate.findViewById(R.id.confimsg);
        TextView cancel = inflate.findViewById(R.id.appButton1);
        TextView clear = inflate.findViewById(R.id.appButton2txt);
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        cancel.setTextColor(Color.BLACK);
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        ms.setTextColor(getConfig().gettextColor());
        title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setText("Warning...!");
        ms.setText("Are you sure to Logout?");
        cancel.setText("Close");
        clear.setText("OKAY");
        inflate.findViewById(R.id.appButton0).setOnClickListener(p1 -> {
            cBuiler.dismiss();
        });
        btn.setOnClickListener(p1 -> {
            getEditor().putString("user_key","").apply();
            getEditor().putString("pass_key","").apply();
            getConfig().setUser(c_01.encrypt(""));
            getConfig().setUserPass(c_01.encrypt(""));
            getEditor().putString("_AccountXp",date).apply();
            if (SabrinaService.isVPNRunning())stopTunnelService();
            ac_xp.setText(date);
            if (SabrinaService.isVPNRunning()) stopTunnelService();
            getEditor().putBoolean("isLogin", false).apply();
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
            cBuiler.dismiss();
        });
        cBuiler.setView(inflate);
        cBuiler.setCancelable(false);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }

    private void showDns() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);
        View lview = getLayoutInflater().inflate(R.layout.fragment_custom_dns, null);
        dialogBuilder.setView(lview);
        AlertDialog dialog = dialogBuilder.create();
        dialog.getWindow().getAttributes().windowAnimations = R.style.AppThemeDialogLight;
        dialog.show();
        final EditText primary = dialog.findViewById(R.id.custom_dns_primary);
        final EditText secondary = dialog.findViewById(R.id.custom_dns_secondary);
        primary.setText(getConfig().getDNSPRIMARY());
        secondary.setText(getConfig().getDNSSECONDARY());
        SwitchCompat dnsforward = dialog.findViewById(R.id.drawer_switch);
        Button save = dialog.findViewById(R.id.custok_server_save);
        boolean isRunning = hLogStatus.isTunnelActive();
        dnsforward.setEnabled(!isRunning);
        boolean isFORWARDER = getConfig().getVpnDnsForward();
        dnsforward.setChecked(isFORWARDER);
        dnsforward.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {

                    getConfig().setVpnDnsForward(true);

                } else {

                    getConfig().setVpnDnsForward(false);

                }
            }
        });
        save.setOnClickListener(p1 -> {
            String name1 = primary.getText().toString();
            String name2 = secondary.getText().toString();
            if (name1.isEmpty() || name2.isEmpty()) {
                Toast.makeText(this, " DNS is empty", Toast.LENGTH_LONG).show();
            } else {
                getConfig().setDNSPRIMARY(name1);
                getConfig().setDNSSECONDARY(name2);
                Toast.makeText(this, " Added DNS Successfully!", Toast.LENGTH_LONG).show();
                dialog.dismiss();
            }

        });
        dialog.show();
    }

    private void pingDislog() {
        View inflate = LayoutInflater.from(OpenVPNClient.this).inflate(R.layout.ping_dialog, null);
        final AlertDialog clipBuilder = new AlertDialog.Builder(OpenVPNClient.this).create();

        // Setup TextInputLayouts
        TextInputLayout destination = inflate.findViewById(R.id.destination);
        destination.setBoxStrokeColor(getConfig().getColorAccent());
        final EditText ed_destination = inflate.findViewById(R.id.ed_destination);
        ed_destination.setTextColor(getConfig().gettextColor());

        TextInputLayout timeout = inflate.findViewById(R.id.timeout);
        timeout.setBoxStrokeColor(getConfig().getColorAccent());
        final EditText ed_timeout = inflate.findViewById(R.id.ed_timeout);
        ed_timeout.setTextColor(getConfig().gettextColor());

        TextInputLayout thread = inflate.findViewById(R.id.thread);
        thread.setBoxStrokeColor(getConfig().getColorAccent());
        final EditText ed_thread = inflate.findViewById(R.id.ed_thread);
        RelativeLayout save = inflate.findViewById(R.id.save);

        int colorBlack = androidx.core.content.ContextCompat.getColor(this, R.color.black);

        TextView title = inflate.findViewById(R.id.notiftext1);
        title.setTextColor(colorBlack);
        title.setText("Pinger Settings");

        TextView cancel = inflate.findViewById(R.id.appButton1);
        cancel.setTextColor(colorBlack);
        TextView saveText = inflate.findViewById(R.id.savetv);
        saveText.setTextColor(colorBlack);

        ed_destination.setText(getPref().getString("ping_destination", "www.google.com"));
        ed_timeout.setText(getPref().getString("ping_timeout", "10"));
        ed_thread.setText(String.valueOf(getConfig().getPingThread()));

        save.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        save.setOnClickListener(p1 -> {
            String p = ed_thread.getText().toString().trim();
            pingbox.setChecked(true);
            getEditor().putBoolean("isAutoPinger", true).apply();
            getEditor().putString("ping_destination", ed_destination.getText().toString().trim()).apply();
            getEditor().putString("ping_timeout", ed_timeout.getText().toString().trim()).apply();
            getConfig().setPingThread(Integer.parseInt(p.isEmpty() ? "3" : p));
            clipBuilder.dismiss();
        });

        inflate.findViewById(R.id.appButton0).setOnClickListener(p1 -> {
            pingbox.setChecked(false);
            getEditor().putBoolean("isAutoPinger", false).apply();
            clipBuilder.dismiss();
        });

        clipBuilder.setView(inflate);
        clipBuilder.setCancelable(false);
        clipBuilder.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        clipBuilder.show();
    }

    private void mReleaseNotes() {
        View inflate = LayoutInflater.from(OpenVPNClient.this).inflate(R.layout.notif2, null);
        final AlertDialog cBuiler = new AlertDialog.Builder(OpenVPNClient.this).create();
        TextView title = inflate.findViewById(R.id.notiftext1);
        final TextView ms = inflate.findViewById(R.id.confimsg);
        TextView cancel = inflate.findViewById(R.id.appButton2txt);
        RelativeLayout btn = inflate.findViewById(R.id.appButton2);
        inflate.findViewById(R.id.color_bg).setBackgroundColor(getConfig().getColorAccent());
        btn.setBackgroundTintList(ColorStateList.valueOf(getConfig().getColorAccent()));
        ms.setTextColor(getConfig().gettextColor());
        cancel.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        title.setText("Release Note");
        cancel.setText("OKA'Y");
        inflate.findViewById(R.id.appButton1).setVisibility(View.GONE);
        btn.setOnClickListener(p1 -> {
            cBuiler.dismiss();
        });
        String message = getPref().getString(RELEASE_NOTE, "");
        new Thread(() -> {
            for (i4 = 0; i4 < message.length(); i4++) {
                mHandler.post(() -> {
                    try {
                        ms.setText(message.substring(0, i4 + 1));
                    } catch (Exception ignored) {
                    }
                });
                try {
                    Thread.sleep(30);
                } catch (InterruptedException ignored) {
                }
            }
        }).start();
        cBuiler.setView(inflate);
        cBuiler.setCancelable(false);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }

    public void setBottomLayout(){
        LinearLayout updatebtn = findViewById(R.id.b_update);
        LinearLayout usagebtn = findViewById(R.id.nav_usage_bottom);
        //LinearLayout clearData = findViewById(R.id.n_clear);
        LinearLayout privacyBtn = findViewById(R.id.c_privacy);
        LinearLayout clogs = findViewById(R.id.c_logs);
        updatebtn.setOnClickListener(v -> {
            checkAppsSabProtects();
        });

        usagebtn.setOnClickListener(v -> {
            showUsageMonitoringDialog();
        });

        //clearData.setOnClickListener(v -> {
       //     showExitDialog();
        //});

        clogs.setOnClickListener(v -> {
            if (mDrawerLayout != null) {
                if (mDrawerLayout.isDrawerOpen(GravityCompat.END)) {
                    mDrawerLayout.closeDrawer(GravityCompat.END);
                } else {
                    mDrawerLayout.openDrawer(GravityCompat.END);
                    if (mAdapter != null) {
                        mAdapter.scrollToLastPosition();
                    }
                }
            }
        });
        privacyBtn.setOnClickListener(v -> PrivacyFix());
    }


    private void showUsageMonitoringDialog() {
        if (cBuiler != null && cBuiler.isShowing()) {
            cBuiler.dismiss();
        }

        View inflate = LayoutInflater.from(this).inflate(R.layout.dialog_usage_monitoring, null);
        ImageView closeBtn = inflate.findViewById(R.id.btn_close_usage);
        if (closeBtn != null) closeBtn.setOnClickListener(v -> cBuiler.dismiss());

        TextView tabDaily = inflate.findViewById(R.id.tab_usage_daily);
        TextView tabWeekly = inflate.findViewById(R.id.tab_usage_weekly);
        TextView tabMonthly = inflate.findViewById(R.id.tab_usage_monthly);
        View periodIndicator = inflate.findViewById(R.id.period_tab_indicator);

        View.OnClickListener periodListener = v -> {
            if (v.getId() == R.id.tab_usage_daily) currentUsagePeriod = 0;
            else if (v.getId() == R.id.tab_usage_weekly) currentUsagePeriod = 1;
            else if (v.getId() == R.id.tab_usage_monthly) currentUsagePeriod = 2;

            updatePeriodTabsUI(tabDaily, tabWeekly, tabMonthly, periodIndicator);
            refreshUsageUI(inflate);
        };

        if (tabDaily != null) tabDaily.setOnClickListener(periodListener);
        if (tabWeekly != null) tabWeekly.setOnClickListener(periodListener);
        if (tabMonthly != null) tabMonthly.setOnClickListener(periodListener);

        TextView tabServer = inflate.findViewById(R.id.tab_breakdown_server);
        TextView tabProtocol = inflate.findViewById(R.id.tab_breakdown_protocol);
        View indicator = inflate.findViewById(R.id.tab_breakdown_indicator);

        View.OnClickListener breakdownListener = v -> {
            isBreakdownByServer = (v.getId() == R.id.tab_breakdown_server);
            updateBreakdownTabsUI(tabServer, tabProtocol, indicator);
            refreshBreakdownChart(inflate);
        };

        if (tabServer != null) tabServer.setOnClickListener(breakdownListener);
        if (tabProtocol != null) tabProtocol.setOnClickListener(breakdownListener);

        updatePeriodTabsUI(tabDaily, tabWeekly, tabMonthly, periodIndicator);
        updateBreakdownTabsUI(tabServer, tabProtocol, indicator);
        refreshUsageUI(inflate);

        cBuiler = new AlertDialog.Builder(this, R.style.TransparentDialog).create();
        cBuiler.setView(inflate);
        cBuiler.setCancelable(true);

        if (!isFinishing() && !isDestroyed()) {
            cBuiler.show();
        }

        if (cBuiler.getWindow() != null) {
            Window window = cBuiler.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(window.getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.MATCH_PARENT;
            window.setAttributes(lp);

            boolean isDarkMode = (window.getContext().getResources().getConfiguration().uiMode &
                    android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                    android.content.res.Configuration.UI_MODE_NIGHT_YES;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController insetsController = window.getInsetsController();
                if (insetsController != null) {
                    if (isDarkMode) {
                        insetsController.setSystemBarsAppearance(
                                0,
                                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        );
                    } else {
                        insetsController.setSystemBarsAppearance(
                                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        );
                    }
                    if (isDarkMode) {
                        insetsController.setSystemBarsAppearance(
                                0,
                                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                        );
                    } else {
                        insetsController.setSystemBarsAppearance(
                                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                        );
                    }
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                View decorView = window.getDecorView();
                int flags = decorView.getSystemUiVisibility();

                if (isDarkMode) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decorView.setSystemUiVisibility(flags);
            }

            DialogAnimationHelper.applyPopInAnimation(window);
        }
    }

    private void updatePeriodTabsUI(TextView daily, TextView weekly, TextView monthly, View indicator) {
        if (daily == null || weekly == null || monthly == null || indicator == null) return;

        int activeColor = R.color.card_bg;
        int inactiveColor = ContextCompat.getColor(this, R.color.textColorDim);

        daily.setTextColor(currentUsagePeriod == 0 ? activeColor : inactiveColor);
        weekly.setTextColor(currentUsagePeriod == 1 ? activeColor : inactiveColor);
        monthly.setTextColor(currentUsagePeriod == 2 ? activeColor : inactiveColor);

        indicator.post(() -> {
            int totalWidth = ((View) indicator.getParent()).getWidth() - ((View) indicator.getParent()).getPaddingLeft() - ((View) indicator.getParent()).getPaddingRight();
            int tabWidth = totalWidth / 3;

            indicator.getLayoutParams().width = tabWidth;
            indicator.requestLayout();

            float targetX = currentUsagePeriod * tabWidth;
            indicator.animate()
                    .translationX(targetX)
                    .setDuration(350)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        });
    }

    private void updateBreakdownTabsUI(TextView server, TextView protocol, View indicator) {
        if (server == null || protocol == null || indicator == null) return;

        int activeColor = ContextCompat.getColor(this, R.color.textColor);
        int inactiveColor = ContextCompat.getColor(this, R.color.textColorDim);

        server.setTextColor(isBreakdownByServer ? activeColor : inactiveColor);
        protocol.setTextColor(!isBreakdownByServer ? activeColor : inactiveColor);

        indicator.animate()
                .translationX(isBreakdownByServer ? 0 : protocol.getLeft() - server.getLeft())
                .setDuration(250)
                .start();
    }

    private void refreshUsageUI(View inflate) {
        if (inflate == null) return;
        final WeakReference<View> viewRef = new WeakReference<>(inflate);

        executor.execute(() -> {
            try {
                long[] range = getTimeRange(currentUsagePeriod);
                Cursor cursor = usageHistoryDB.getSessionsInRange(range[0], range[1]);

                long totalIn = 0, totalOut = 0, totalTime = 0, longestSession = 0;
                double peakDL = 0, peakUL = 0;
                int connections = 0;

                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        connections = cursor.getCount();
                        do {
                            long in = cursor.getLong(cursor.getColumnIndexOrThrow("bytes_in"));
                            long out = cursor.getLong(cursor.getColumnIndexOrThrow("bytes_out"));
                            long duration = cursor.getLong(cursor.getColumnIndexOrThrow("duration"));
                            double pDL = cursor.getDouble(cursor.getColumnIndexOrThrow("peak_dl"));
                            double pUL = cursor.getDouble(cursor.getColumnIndexOrThrow("peak_ul"));

                            totalIn += in;
                            totalOut += out;
                            totalTime += duration;
                            if (duration > longestSession) longestSession = duration;
                            if (pDL > peakDL) peakDL = pDL;
                            if (pUL > peakUL) peakUL = pUL;
                        } while (cursor.moveToNext());
                    }
                    cursor.close();
                }

                if (SabrinaService.isVPNRunning()) {
                    long sessionReceived = SabrinaService.getSessionReceivedBytes();
                    long sessionSent = SabrinaService.getSessionSentBytes();
                    long sessionStart = SabrinaService.getSessionStartTime();

                    if (sessionStart > 0 && sessionStart >= range[0] && sessionStart <= range[1]) {
                        totalIn += sessionReceived;
                        totalOut += sessionSent;
                        long liveDuration = System.currentTimeMillis() - sessionStart;
                        totalTime += liveDuration;
                        if (liveDuration > longestSession) longestSession = liveDuration;

                        double livePeakDL = SabrinaService.getPeakDownload();
                        double livePeakUL = SabrinaService.getPeakUpload();
                        if (livePeakDL > peakDL) peakDL = livePeakDL;
                        if (livePeakUL > peakUL) peakUL = livePeakUL;
                        connections++;
                    }
                }

                final long fTotalIn = totalIn;
                final long fTotalOut = totalOut;
                final long fTotalTime = totalTime;
                final long fLongest = longestSession;
                final double fPeakDL = peakDL;
                final double fPeakUL = peakUL;
                final int fConn = connections;

                runOnUiThread(() -> {
                    View v = viewRef.get();
                    if (v == null || isFinishing() || isDestroyed()) return;

                    TextView tvLongest = v.findViewById(R.id.tv_highlight_longest_session);
                    if (tvLongest != null) tvLongest.setText(formatDuration(fLongest));

                    TextView tvPeakSpeed = v.findViewById(R.id.tv_highlight_peak_speed);
                    if (tvPeakSpeed != null) {
                        String speedStr = ConfigUtil.render_bandwidth((long) Math.max(fPeakDL, fPeakUL), false);
                        tvPeakSpeed.setText(getString(R.string.speed_placeholder, speedStr));
                    }

                    TextView tvSessTime = v.findViewById(R.id.tv_summary_session_time);
                    if (tvSessTime != null) {
                        if (fTotalTime > 0 && fConn > 0) {
                            tvSessTime.setText(formatDuration(fTotalTime / fConn));
                        } else {
                            tvSessTime.setText("--");
                        }
                    }

                    TextView tvConns = v.findViewById(R.id.tv_summary_connections);
                    if (tvConns != null) tvConns.setText(String.valueOf(fConn));

                    TextView tvTotalDl = v.findViewById(R.id.tv_summary_total_download);
                    if (tvTotalDl != null)
                        tvTotalDl.setText(ConfigUtil.render_bandwidth(fTotalIn, false));

                    TextView tvTotalUl = v.findViewById(R.id.tv_summary_total_upload);
                    if (tvTotalUl != null)
                        tvTotalUl.setText(ConfigUtil.render_bandwidth(fTotalOut, false));

                    TextView tvTotalTime = v.findViewById(R.id.tv_summary_total_time);
                    if (tvTotalTime != null) tvTotalTime.setText(formatDuration(fTotalTime));

                    updateComparisonUI(v, fTotalIn + fTotalOut, fTotalTime);

                    populateTrendChart((CombinedChart) v.findViewById(R.id.usage_trend_chart), currentUsagePeriod);
                    refreshBreakdownChart(v);
                });
            } catch (Exception e) {
                Log.e("EliteAnalytics", "UI Refresh Failed", e);
            }
        });
    }

    private String formatDuration(long ms) {
        long sec = ms / 1000;
        long hr = sec / 3600;
        long min = (sec % 3600) / 60;
        long s = sec % 60;

        if (hr > 0) {
            return String.format(Locale.US, "%dh %02dm %02ds", hr, min, s);
        } else if (min > 0) {
            return String.format(Locale.US, "%dm %02ds", min, s);
        } else {
            return s + "s";
        }
    }

    private void updateComparisonUI(View inflate, long currentData, long currentTime) {
        long[] prevRange = getPrevTimeRange(currentUsagePeriod);
        Cursor cursor = usageHistoryDB.getSessionsInRange(prevRange[0], prevRange[1]);
        long prevData = 0, prevTime = 0;
        if (cursor != null && cursor.moveToFirst()) {
            do {
                prevData += cursor.getLong(cursor.getColumnIndexOrThrow("bytes_in")) + cursor.getLong(cursor.getColumnIndexOrThrow("bytes_out"));
                prevTime += cursor.getLong(cursor.getColumnIndexOrThrow("duration"));
            } while (cursor.moveToNext());
            cursor.close();
        }

        TextView tvDataDiff = inflate.findViewById(R.id.tv_summary_data_diff);
        TextView tvTimeDiff = inflate.findViewById(R.id.tv_summary_time_diff);

        if (tvDataDiff == null || tvTimeDiff == null) return;

        tvDataDiff.setText(formatComparison(currentData, prevData, "data"));
        tvTimeDiff.setText(formatComparison(currentTime, prevTime, "time"));

        int greenColor = ContextCompat.getColor(this, R.color.connected_color);
        int redColor = ContextCompat.getColor(this, R.color.dataOut);

        boolean dataBetter = currentData >= prevData;
        boolean timeBetter = currentTime >= prevTime;

        tvDataDiff.setTextColor(dataBetter ? greenColor : redColor);
        tvDataDiff.getBackground().setTint(dataBetter ? 0x1A4CAF50 : 0x1AFF5252);

        tvTimeDiff.setTextColor(timeBetter ? greenColor : redColor);
        tvTimeDiff.getBackground().setTint(timeBetter ? 0x1A4CAF50 : 0x1AFF5252);
    }

    private String formatComparison(long current, long prev, String type) {
        if (prev == 0) return "First Session";
        double diff = ((double) (current - prev) / prev) * 100;
        String arrow = diff >= 0 ? "↑" : "↓";
        return String.format(Locale.US, "%s %.0f%% vs prev %s", arrow, Math.abs(diff), type);
    }

    private long[] getTimeRange(int period) {
        Calendar cal = Calendar.getInstance();
        long end = cal.getTimeInMillis();
        long start;

        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (period == 0) {
            start = cal.getTimeInMillis();
        } else if (period == 1) {
            cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
            start = cal.getTimeInMillis();
        } else {
            cal.set(Calendar.DAY_OF_MONTH, 1);
            start = cal.getTimeInMillis();
        }
        return new long[]{start, end};
    }

    private long[] getPrevTimeRange(int period) {
        long[] current = getTimeRange(period);
        if (period == 0) {
            return new long[]{current[0] - 86400000L, current[0]};
        } else if (period == 1) {
            return new long[]{current[0] - 7 * 86400000L, current[0]};
        } else {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(current[0]);
            cal.add(Calendar.MONTH, -1);
            long start = cal.getTimeInMillis();
            return new long[]{start, current[0]};
        }
    }

    private void populateTrendChart(CombinedChart chart, int period) {
        if (chart == null) return;

        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setPinchZoom(false);
        chart.setDrawGridBackground(false);
        chart.setDrawOrder(new CombinedChart.DrawOrder[]{
                CombinedChart.DrawOrder.BAR, CombinedChart.DrawOrder.LINE
        });

        int labelColor = ContextCompat.getColor(this, R.color.textColorDim);
        int gridColor = ContextCompat.getColor(this, R.color.card_border);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(labelColor);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setAxisMinimum(-0.5f);


        xAxis.setValueFormatter(new IAxisValueFormatter() {
            @Override
            public String getFormattedValue(float value, AxisBase axis) {
                int val = (int) value;
                if (period == 0) {
                    return String.format(Locale.US, "%02d", val);
                } else if (period == 1) {
                    String[] days = {"", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
                    return (val >= 1 && val <= 7) ? days[val] : "";
                } else {
                    return String.valueOf(val);
                }
            }

            @Override
            public int getDecimalDigits() {
                return 0;
            }
        });

        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setTextColor(labelColor);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(gridColor);
        chart.getAxisLeft().setXOffset(8f);

        chart.getAxisLeft().setValueFormatter(new IAxisValueFormatter() {
            @Override
            public String getFormattedValue(float value, AxisBase axis) {
                return ConfigUtil.render_bandwidth((long) value, false);
            }

            @Override
            public int getDecimalDigits() {
                return 1;
            }
        });

        long[] range = getTimeRange(period);
        Cursor cursor = usageHistoryDB.getSessionsInRange(range[0], range[1]);

        List<BarEntry> dlEntries = new ArrayList<>();
        List<BarEntry> ulEntries = new ArrayList<>();
        List<Entry> durEntries = new ArrayList<>();
        List<Entry> dlSpeedEntries = new ArrayList<>();
        List<Entry> ulSpeedEntries = new ArrayList<>();

        java.util.Map<Integer, Double[]> hourlyData = new java.util.TreeMap<>();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long startTime = cursor.getLong(cursor.getColumnIndexOrThrow("start_time"));
                long in = cursor.getLong(cursor.getColumnIndexOrThrow("bytes_in"));
                long out = cursor.getLong(cursor.getColumnIndexOrThrow("bytes_out"));
                long dur = cursor.getLong(cursor.getColumnIndexOrThrow("duration"));
                double pdl = cursor.getDouble(cursor.getColumnIndexOrThrow("peak_dl"));
                double pul = cursor.getDouble(cursor.getColumnIndexOrThrow("peak_ul"));

                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(startTime);
                int key;
                if (period == 0) key = c.get(Calendar.HOUR_OF_DAY);
                else if (period == 1) key = c.get(Calendar.DAY_OF_WEEK);
                else key = c.get(Calendar.DAY_OF_MONTH);

                Double[] data = hourlyData.get(key);
                if (data == null) data = new Double[]{0.0, 0.0, 0.0, 0.0, 0.0};
                data[0] += in;
                data[1] += out;
                data[2] += dur;
                if (pdl > data[3]) data[3] = pdl;
                if (pul > data[4]) data[4] = pul;
                hourlyData.put(key, data);
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (SabrinaService.isVPNRunning()) {
            long startTime = SabrinaService.getSessionStartTime();
            if (startTime > 0 && startTime >= range[0] && startTime <= range[1]) {
                long in = SabrinaService.getSessionReceivedBytes();
                long out = SabrinaService.getSessionSentBytes();
                long dur = System.currentTimeMillis() - startTime;
                double pdl = SabrinaService.getPeakDownload();
                double pul = SabrinaService.getPeakUpload();

                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(startTime);
                int key;
                if (period == 0) key = c.get(Calendar.HOUR_OF_DAY);
                else if (period == 1) key = c.get(Calendar.DAY_OF_WEEK);
                else key = c.get(Calendar.DAY_OF_MONTH);

                Double[] data = hourlyData.get(key);
                if (data == null) data = new Double[]{0.0, 0.0, 0.0, 0.0, 0.0};
                data[0] += in;
                data[1] += out;
                data[2] += dur;
                if (pdl > data[3]) data[3] = pdl;
                if (pul > data[4]) data[4] = pul;
                hourlyData.put(key, data);
            }
        }

        for (java.util.Map.Entry<Integer, Double[]> entry : hourlyData.entrySet()) {
            Double[] d = entry.getValue();
            dlEntries.add(new BarEntry(entry.getKey(), d[0].floatValue()));
            ulEntries.add(new BarEntry(entry.getKey(), d[1].floatValue()));
            durEntries.add(new Entry(entry.getKey(), (float) (d[2] / 60000f)));
            dlSpeedEntries.add(new Entry(entry.getKey(), d[3].floatValue()));
            ulSpeedEntries.add(new Entry(entry.getKey(), d[4].floatValue()));
        }

        CombinedData data = new CombinedData();
        BarDataSet dlBarSet = new BarDataSet(dlEntries, "Download");
        dlBarSet.setColor(Color.parseColor("#4CAF50"));
        dlBarSet.setDrawValues(false);

        BarDataSet ulBarSet = new BarDataSet(ulEntries, "Upload");
        ulBarSet.setColor(Color.parseColor("#2196F3"));
        ulBarSet.setDrawValues(false);

        BarData barData = new BarData(dlBarSet, ulBarSet);
        float groupSpace = 0.06f;
        float barSpace = 0.02f;
        float barWidth = 0.45f;
        barData.setBarWidth(barWidth);
        data.setData(barData);
        if (period != 2) {
            barData.groupBars(xAxis.getAxisMinimum(), groupSpace, barSpace);
        }

        LineDataSet durSet = createTrendSet(durEntries, "Duration", "#FFC107");
        LineDataSet dlSpeedSet = createTrendSet(dlSpeedEntries, "DL Speed", "#FF5252");
        LineDataSet ulSpeedSet = createTrendSet(ulSpeedEntries, "UL Speed", "#9C27B0");

        LineData lineData = new LineData(durSet, dlSpeedSet, ulSpeedSet);
        data.setData(lineData);

        xAxis.setAxisMaximum(data.getXMax() + 0.5f);
        chart.setData(data);
        chart.animateXY(800, 800);
        chart.invalidate();
    }

    private LineDataSet createTrendSet(List<Entry> entries, String label, String colorHex) {
        LineDataSet set = new LineDataSet(entries, label);
        int color = Color.parseColor(colorHex);
        set.setColor(color);
        set.setLineWidth(3f);
        set.setDrawCircles(false);
        set.setDrawValues(false);
        set.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        set.setDrawFilled(true);

        set.setFillDrawable(new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{color, Color.TRANSPARENT}
        ));
        set.setFillAlpha(35);
        return set;
    }

    private void refreshBreakdownChart(View inflate) {
        PieChart chart = inflate.findViewById(R.id.usage_breakdown_chart);
        LinearLayout legendContainer = inflate.findViewById(R.id.container_breakdown_legend);
        if (chart == null || legendContainer == null) return;

        chart.getDescription().setEnabled(false);
        chart.setHoleRadius(65f);
        chart.setTransparentCircleRadius(0f);
        chart.setHoleColor(Color.TRANSPARENT);
        chart.getLegend().setEnabled(false);
        chart.setDrawEntryLabels(false);
        chart.setDrawCenterText(true);
        chart.setRotationEnabled(false);
        chart.setTouchEnabled(false);

        chart.setMaxAngle(180f);
        chart.setRotationAngle(180f);
        chart.setCenterTextOffset(0, -12);
        chart.setCenterTextSize(14f);

        long[] range = getTimeRange(currentUsagePeriod);
        Cursor cursor = usageHistoryDB.getSessionsInRange(range[0], range[1]);

        java.util.Map<String, Long> breakdown = new java.util.HashMap<>();
        long grandTotal = 0;

        if (cursor != null && cursor.moveToFirst()) {
            String col = isBreakdownByServer ? "server_name" : "protocol";
            do {
                String key = cursor.getString(cursor.getColumnIndexOrThrow(col));
                if (!isBreakdownByServer) {
                    key = formatProtocolName(key);
                }
                long val = cursor.getLong(cursor.getColumnIndexOrThrow("bytes_in")) + cursor.getLong(cursor.getColumnIndexOrThrow("bytes_out"));
                breakdown.put(key, breakdown.getOrDefault(key, 0L) + val);
                grandTotal += val;
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (SabrinaService.isVPNRunning()) {
            long activeIn = SabrinaService.getSessionReceivedBytes();
            long activeOut = SabrinaService.getSessionSentBytes();
            long activeTotal = activeIn + activeOut;
            grandTotal += activeTotal;

            String activeKey = isBreakdownByServer ? (getConfig() != null ? getConfig().getServerName() : "Active") : (getConfig() != null && getConfig().getServerType() != null ? formatProtocolName(getConfig().getServerType()) : "VPN Protocol");
            breakdown.put(activeKey, breakdown.getOrDefault(activeKey, 0L) + activeTotal);
        }

        int labelColor = ContextCompat.getColor(this, R.color.textColorDim);
        int mainTextColor = ContextCompat.getColor(this, R.color.textColor);

        String totalLabel = "Total";
        String valText = ConfigUtil.render_bandwidth(grandTotal, false);
        android.text.SpannableString ss = new android.text.SpannableString(totalLabel + "\n" + valText);
        ss.setSpan(new android.text.style.RelativeSizeSpan(0.9f), 0, totalLabel.length(), 0);
        ss.setSpan(new android.text.style.ForegroundColorSpan(labelColor), 0, totalLabel.length(), 0);
        ss.setSpan(new android.text.style.RelativeSizeSpan(1.2f), totalLabel.length() + 1, ss.length(), 0);
        ss.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), totalLabel.length() + 1, ss.length(), 0);
        ss.setSpan(new android.text.style.ForegroundColorSpan(mainTextColor), totalLabel.length() + 1, ss.length(), 0);

        chart.setCenterText(ss);
        chart.setCenterTextColor(mainTextColor);

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        int[] palette = {Color.parseColor("#FF5252"), Color.parseColor("#2196F3"), Color.parseColor("#4CAF50"),
                Color.parseColor("#FFC107"), Color.parseColor("#9C27B0"), Color.parseColor("#00BCD4")};

        legendContainer.removeAllViews();
        int colorIdx = 0;
        for (java.util.Map.Entry<String, Long> entry : breakdown.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            int color = palette[colorIdx % palette.length];
            colors.add(color);
            addLegendItem(legendContainer, entry.getKey(), ConfigUtil.render_bandwidth(entry.getValue(), false), color);
            colorIdx++;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);
        dataSet.setSliceSpace(3f);

        chart.setData(new PieData(dataSet));
        chart.animateY(1000);
        chart.invalidate();
    }

    private void addLegendItem(LinearLayout container, String label, String value, int color) {
        View item = LayoutInflater.from(this).inflate(R.layout.item_breakdown_legend, container, false);
        View dot = item.findViewById(R.id.legend_dot);
        TextView tvLabel = item.findViewById(R.id.tv_legend_label);
        TextView tvValue = item.findViewById(R.id.tv_legend_value);

        if (dot != null) dot.setBackgroundTintList(ColorStateList.valueOf(color));
        if (tvLabel != null) tvLabel.setText(label);
        if (tvValue != null) tvValue.setText(value);

        container.addView(item);
    }

    private void PrivacyFix()
    {
        final AlertDialog.Builder alert = new AlertDialog.Builder(this, R.style.fix_dialog_alert_style);
        View mView = getLayoutInflater().inflate(R.layout.dialog_privacy_layout,  null);
        alert.setView(mView);



        final AlertDialog alertDialog = alert.create();
        alertDialog.setCancelable(true);
        final Button okbtn = mView.findViewById(R.id.update_check_ok_button);
        final TextView build_name = mView.findViewById(R.id.build_name);
        build_name.setText("Sabdevz_Build");

        okbtn.setOnClickListener(mView1 -> alertDialog.dismiss());

        alertDialog.setOnShowListener(dialog -> {
            final Button okbtn1 = (Button) mView.findViewById(R.id.update_check_ok_button);
            new CountDownTimer(10000, 1000) {
                @Override
                public void onTick(long f) {
                }
                @Override
                public void onFinish() {
                    if (alertDialog.isShowing())
                        alertDialog.dismiss();

                }
            }.start();
        });
        alertDialog.show();
    }

}

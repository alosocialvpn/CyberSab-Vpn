package com.cybersabvpn.sabdevz.service;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.StrictMode;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.logger.ConnectionStatus;
import com.cybersabvpn.sabdevz.logger.hLogStatus;
import com.cybersabvpn.sabdevz.thread.SSHTunnelThread;
import com.cybersabvpn.sabdevz.thread.SocketProxyThread;
import com.cybersabvpn.sabdevz.thread.HysteriaTunnelThread;
import com.cybersabvpn.sabdevz.utils.util;
import com.v2ray.ang.handler.SpeedtestManager;
import com.v2ray.ang.util.Utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;

import io.michaelrocks.paranoid.Obfuscate;

@Obfuscate
public class SabrinaService extends Service implements Handler.Callback, SettingsConstants, hLogStatus.StateListener, hLogStatus.ByteCountListener {
    public static final String START_SERVICE = "com.cybersabvpn.sabdevz:startTunnel";
    public static final String STOP_SERVICE = "com.cybersabvpn.sabdevz:stopTunnel";
    public static final String RECONNECT_SERVICE = "com.cybersabvpn.sabdevz:reconnecTunnel";
    public static final String RESTART_SERVICE = "com.cybersabvpn.sabdevz:restartTunnel";
    private final int NOTIFICATION_ID = 123;
    public static final String x = "securepassword99";
    public static final String xs = "securepassword99";
    public int OVPN = 0, SSH_DNS = 1, V2RAY = 2, UDP = 3, PROXY_TUNNEL = 4;
    public static final String NOTIFICATION_CHANNEL_BG_ID = "NOTIFICATION_CHANNEL_ID";
    private NotificationManager nm;
    private NotificationCompat.Builder mNotifyBuilder = null;
    public static boolean isRunning = false;
    private ConfigUtil mConfig;
    private HysteriaTunnelThread mUDPTunnelThread;
    public static boolean mStopping = false;
    private SabrinaService.InjectorListener InjectorListener;
    private static boolean mDisplayBytecount = false;
    private SSHTunnelThread mSSHTunnelThread;

    private DNSTTTService DNSTT_TunnelThread;
    private SharedPreferences mPref;
    public Handler mHandler;
    private static String mServer_type;
    private static String mStateReceiver;

    private static long m_SentBytes = 0;
    private static long m_ReceivedBytes = 0;
    private double currentPeakSpeed = 0;
    private static long m_currentSessionStart = 0;
    private static double m_currentPeakIn = 0;
    private static double m_currentPeakOut = 0;

    public static long getSessionStartTime() {
        return m_currentSessionStart;
    }

    public static double getPeakDownload() {
        return m_currentPeakIn;
    }

    public static double getPeakUpload() {
        return m_currentPeakOut;
    }
    public static long getSessionSentBytes() {
        return m_SentBytes;
    }
    private long lastNotificationUpdate = 0;
    public static long getSessionReceivedBytes() {
        return m_ReceivedBytes;
    }

    private void startDNSTTTunnel() {
        if (DNSTT_TunnelThread != null) {
            DNSTT_TunnelThread.interrupt();
            DNSTT_TunnelThread = null;
        }
        addLogInfo("DNS Socket");
        DNSTT_TunnelThread = new DNSTTTService(SabrinaService.this, this::closeAll);
        DNSTT_TunnelThread.start();
    }

    public static boolean isVPNRunning() {
        return isRunning && hLogStatus.isTunnelActive();
    }

    public interface InjectorListener {
        void startOpenVPN();
    }

    public void setInjectorListener(InjectorListener InjectorListener) {
        this.InjectorListener = InjectorListener;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new MyBinder();
    }


    public class MyBinder extends Binder {
        public SabrinaService getService() {
            return SabrinaService.this;
        }
    }

    private com.cybersabvpn.sabdevz.connectivity.DeviceStateReceiver mDeviceStateReceiver;

    @Override
    public void onCreate() {
        super.onCreate();
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitNetwork().build();
        StrictMode.setThreadPolicy(policy);
        mHandler = new Handler(Looper.getMainLooper(), SabrinaService.this);
        mPref = MainApplication.getPrivateSharedPreferences();
        mConfig = ConfigUtil.getInstance(SabrinaService.this);
        nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        try {
            mDeviceStateReceiver = new com.cybersabvpn.sabdevz.connectivity.DeviceStateReceiver(this);
            mDeviceStateReceiver.register();
        } catch (Exception ignored) {}
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            Log.e(TAG, "Service started with null intent");
            return START_STICKY;
        }

        String action = intent.getAction();
        Bundle bundle = intent.getExtras();
        if (action == null){
            return START_STICKY;
        }
        mConfig = ConfigUtil.getInstance(SabrinaService.this);
        mServer_type = mConfig.getServerType();
        switch (action) {
            case START_SERVICE:
                if (isVPNRunning()) {
                    addLogInfo("Service already running, ignoring start command");
                    return START_STICKY;
                }
                mStateReceiver = "";
                hLogStatus.addStateListener(SabrinaService.this);
                hLogStatus.addByteCountListener(SabrinaService.this);
                start_notification();
                isRunning = true;
                mStopping = false;
                mConfig.initializeStartingMsg();
                startRun();
                break;
            case STOP_SERVICE:
                if (bundle!=null){
                    mStateReceiver = bundle.getString("stateSTOP_SERVICE");
                }
                closeAll();
                break;
            case RECONNECT_SERVICE:
                if (bundle!=null){
                    mStateReceiver = bundle.getString("mStateReceiver");
                    network_reconnect();
                    break;
                }
                if (util.isNetworkAvailable(SabrinaService.this)){
                    if (isVPNRunning()){
                        hLogStatus.clearLog();
                        hLogStatus.updateStateString(hLogStatus.VPN_RECONNECTING, getResources().getString(R.string.state_reconnecting));
                    }
                    if (mServer_type.equals(SERVER_TYPE_OVPN) && isVPNRunning()) {
                        startService(new Intent(SabrinaService.this, OpenVPNService.class).setAction(OpenVPNService.ACTION_RECONNECT));
                        break;
                    }
                    mStateReceiver = getResources().getString(R.string.state_reconnecting);
                    network_reconnect();
                }
                break;
            case "START_PINGER":
                try { startPinger(); } catch (Exception ignored) {}
                break;
            case "CONNECTION_TEST_FAILD":
                util.showToast(getResources().getString(R.string.app_name), getResources().getString(R.string.connection_test_fail));
                if (isV2rayType(mServer_type)){
                    if (bundle != null) {
                        mStateReceiver = bundle.getString("stateSTOP_SERVICE");
                    }
                    closeAll();
                }
                break;
            case RESTART_SERVICE:
                startService(new Intent(SabrinaService.this, OpenVPNService.class).setAction(OpenVPNService.ACTION_DISCONNECT).putExtra(OpenVPNService.INTENT_PREFIX + ".STOP", true));
                addLogInfo(getResources().getString(R.string.state_reconnecting));
                startRun();
                break;
        }
        return START_STICKY;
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

    private String getServerTypeSafe() {
        if (mServer_type != null && !mServer_type.isEmpty()) {
            return mServer_type;
        }
        if (mConfig != null && mConfig.getServerType() != null) {
            mServer_type = mConfig.getServerType();
            return mServer_type;
        }
        return "";
    }

    private void closeAll() {
        try {
            isRunning = false;
            mStopping = true;
            VPNTunnel_handler(false);

            String sType = getServerTypeSafe();
            if (SERVER_TYPE_DNS.equals(sType)) {
                closeAll1();
            }
            if (sType.contains("V2RAY")) {
                Utils.stopV2RayVService(SabrinaService.this);
            }
            if (SERVER_TYPE_OVPN.equals(sType)) {
                try {
                    startService(new Intent(SabrinaService.this, OpenVPNService.class).setAction(OpenVPNService.ACTION_DISCONNECT).putExtra(OpenVPNService.INTENT_PREFIX + ".STOP", true));
                } catch (Exception ignored) {}
            }

            new Thread(SabrinaService.this::stopAll).start();
            if (mStateReceiver == null) mStateReceiver = "";
            if (mStateReceiver.equals(getResources().getString(R.string.state_auth_failed)) || hLogStatus.getLastState().equals(hLogStatus.VPN_AUTH_FAILED)) {
                hLogStatus.updateStateString(hLogStatus.VPN_AUTH_FAILED, getResources().getString(R.string.state_auth_failed));
            } else {
                hLogStatus.updateStateString(hLogStatus.VPN_DISCONNECTED, getResources().getString(R.string.state_disconnected));
            }
            addLogInfo("<b>VPNService Disconnected</b>");
            endTunnelService();
        } catch (Exception e) {
            addLogInfo("Error stopping service: " + e.getMessage());
            endTunnelService();
        }
    }

    private void closeAll1() {
        try {
            if (DNSTT_TunnelThread != null) {
                DNSTT_TunnelThread.interrupt();
                DNSTT_TunnelThread = null;
            }
        } catch (Exception ignored) {

        }
    }


    private void startRun() {
        hLogStatus.updateStateString(hLogStatus.VPN_CONNECTING, getResources().getString(R.string.state_connecting));
        if (mServer_type.equals(SERVER_TYPE_SSH)) {
            addLogInfo(getResources().getString(R.string.state_connecting));
            mHandler.sendEmptyMessage(PROXY_TUNNEL);
        } else if (mServer_type.equals(SERVER_TYPE_DNS)) {
            addLogInfo(getResources().getString(R.string.state_connecting));
            mHandler.sendEmptyMessage(SSH_DNS);
        } else if (mServer_type.equals(SERVER_TYPE_UDP_HYSTERIA_V1)) {
            addLogInfo(getResources().getString(R.string.state_connecting));
            addLogInfo(getResources().getString(R.string.state_get_config));
            addLogInfo(getResources().getString(R.string.state_assign_ip));
            addLogInfo(getResources().getString(R.string.state_wait));
            mHandler.sendEmptyMessage(UDP);
        } else if (isV2rayType(mServer_type)) {
            addLogInfo(getResources().getString(R.string.state_connecting));
            addLogInfo(getResources().getString(R.string.state_get_config));
            addLogInfo(getResources().getString(R.string.state_assign_ip));
            addLogInfo(getResources().getString(R.string.state_wait));
            mHandler.sendEmptyMessage(V2RAY);
        } else {
            mHandler.sendEmptyMessage(mConfig.mUseProxy() ? PROXY_TUNNEL : OVPN);
        }
    }


    @Override
    public boolean handleMessage(@NonNull Message msg) {
        if (msg.what == OVPN) {
            if (InjectorListener != null) InjectorListener.startOpenVPN();
            return false;
        } else if (msg.what == SSH_DNS) {
            String s = mConfig.getServerType();
            if (s.equals(SERVER_TYPE_DNS)) {
                startDNSTTTunnel();
            } else {
                startSSHTunnel();
            }

            return false;
        } else if (msg.what == V2RAY) {
            Utils.startV2RayService(SabrinaService.this);
            return false;
        } else if (msg.what == UDP) {
            startUDPTunnel();
            return false;
        } else if (msg.what == PROXY_TUNNEL) {
            starSocketProxy();
            return false;
        }
        return true;
    }

    private void network_reconnect() {
        if (mStopping || !isVPNRunning()) {
            return;
        }
        VPNTunnel_handler(false);
        Utils.stopV2RayVService(SabrinaService.this);
        if (!util.isNetworkAvailable(SabrinaService.this)) {
            hLogStatus.updateStateString(hLogStatus.VPN_PAUSE, getResources().getString(R.string.state_pause));
            addLogInfo(getResources().getString(R.string.state_pause));
        } else if (util.isNetworkAvailable(SabrinaService.this) && mConfig.getIsScreenOn()) {
            if (mStateReceiver == null) mStateReceiver = "";
            if (mStateReceiver.equals(getResources().getString(R.string.state_pause))) {
                hLogStatus.updateStateString(hLogStatus.VPN_PAUSE, getResources().getString(R.string.state_pause));
            }
            if (mStateReceiver.equals(getResources().getString(R.string.state_resume))) {
                hLogStatus.updateStateString(hLogStatus.VPN_RESUME, getResources().getString(R.string.state_resume));
            }
            if (mStateReceiver.equals(getResources().getString(R.string.state_reconnecting))) {
                hLogStatus.updateStateString(hLogStatus.VPN_RECONNECTING, getResources().getString(R.string.state_reconnecting));
            }
            addLogInfo(mStateReceiver.isEmpty() ? getResources().getString(R.string.state_reconnecting) : mStateReceiver);
            try {
                String sType = getServerTypeSafe();
                if (isV2rayType(sType)) {
                    addLogInfo(getResources().getString(R.string.state_get_config));
                    addLogInfo(getResources().getString(R.string.state_assign_ip));
                    addLogInfo(getResources().getString(R.string.state_wait));
                    mHandler.sendEmptyMessage(V2RAY);
                } else {
                    if (SERVER_TYPE_UDP_HYSTERIA_V1.equals(sType)) {
                        addLogInfo(getResources().getString(R.string.state_get_config));
                        addLogInfo(getResources().getString(R.string.state_assign_ip));
                        addLogInfo(getResources().getString(R.string.state_wait));
                        mHandler.sendEmptyMessage(UDP);
                    } else if (SERVER_TYPE_DNS.equals(sType)) {
                        if (DNSTT_TunnelThread != null) {
                            DNSTT_TunnelThread.reconnectSSH();
                        }
                    } else if (SERVER_TYPE_SSH.equals(sType)) {
                        if (mSSHTunnelThread != null) {
                            mSSHTunnelThread.reconnectSSH();
                        }
                    }
                }
            } catch (Exception e) {
                closeAll();
            }
        }
    }


    private void stopAll() {
        try {
            if (thPing != null) {
                thPing.interrupt();
                thPing = null;
            }
        } catch (Exception ignored) {
        }
        try {
            if (mSSHTunnelThread != null) {
                mSSHTunnelThread.interrupt();
                mSSHTunnelThread = null;
            }
        } catch (Exception ignored) {
        }
        try {
            if (mUDPTunnelThread != null) {
                mUDPTunnelThread.interrupt();
                mUDPTunnelThread = null;
            }
        } catch (Exception ignored) {
        }
        try {
            if (mSocketProxyThread != null) {
                mSocketProxyThread.interrupt();
                mSocketProxyThread = null;
            }
        } catch (Exception ignored) {
        }
        try {
            if (DNSTT_TunnelThread != null) {
                DNSTT_TunnelThread.interrupt();
                DNSTT_TunnelThread = null;
            }
        } catch (Exception ignored) {
        }
    }


    private Thread thPing;
    private int TIMEOUT_TRIES = 0;

    private void startPinger() throws Exception {
        TIMEOUT_TRIES = 0;
        int timePing = mConfig.getPingThread();
        if (!isVPNRunning()) {
            throw new Exception();
        }
        hLogStatus.logInfo("starting pinger");
        thPing = new Thread() {
            @Override
            public void run() {
                while (isVPNRunning()) {
                    TIMEOUT_TRIES++;
                    if (mPref.getBoolean("TIMEOUT_TRIES_KEY", false) && TIMEOUT_TRIES == Integer.parseInt(mPref.getString("ping_timeout", "10"))) {
                        hLogStatus.logInfo("<font color = #FF9600>Ping timeout");
                        thPing.interrupt();
                        thPing = null;
                        break;
                    }
                    try {
                        makePinger();
                    } catch (InterruptedException e) {
                        break;
                    }
                }
                TIMEOUT_TRIES = 0;
                mPref.edit().putBoolean("TIMEOUT_TRIES_KEY", true).apply();
                hLogStatus.logInfo("pinger stopped");
            }

            private synchronized void makePinger() throws InterruptedException {
                try {
                    String newPing;
                    long ping = SpeedtestManager.getPing(mPref.getString("ping_destination", "www.google.com"), String.valueOf(mConfig.getPingThread()));
                    if (ping >= 400 || ping == 0 || ping == 1 || ping == -1) {
                        newPing = "Ping status (<font color = #BA000F>" + ping + "ms</font>)";
                    } else {
                        newPing = "Ping status (<font color = #68B86B>" + ping + "ms</font>)";
                    }
                    mPref.edit().putBoolean("TIMEOUT_TRIES_KEY", false).apply();
                    hLogStatus.logInfo(newPing);
                } catch (Exception e) {
                    Log.e("makePinger", "ping error", e);
                }
                if (timePing == 0)
                    return;
                if (timePing > 0)
                    sleep((long) timePing * 1000);
                else {
                    hLogStatus.logInfo("ping invalid");
                    throw new InterruptedException();
                }
            }
        };
        thPing.start();
    }


    private SocketProxyThread mSocketProxyThread;

    private void starSocketProxy() {
        if (mSocketProxyThread != null) mSocketProxyThread.interrupt();
        mSocketProxyThread = new SocketProxyThread(this, this::closeAll);
        mSocketProxyThread.start();
    }

    private void startSSHTunnel() {
        if (mSSHTunnelThread != null) {
            mSSHTunnelThread.interrupt();
            mSSHTunnelThread = null;
        }
        addLogInfo("Ssh Socket");
        mSSHTunnelThread = new SSHTunnelThread(SabrinaService.this, this::closeAll);
        mSSHTunnelThread.start();
    }

    private void startUDPTunnel() {
        if (mUDPTunnelThread != null) mUDPTunnelThread.interrupt();
        mUDPTunnelThread = new HysteriaTunnelThread(this, new HysteriaTunnelThread.OnUDPListener() {
            @Override public void onReconnect() { network_reconnect(); }
            @Override public void onStop() { closeAll(); }
        });
        mUDPTunnelThread.start();
    }


    public void VPNTunnel_handler(boolean on) {
        try {
            Intent intent = new Intent(SabrinaService.this, VPNTunnelService.class);
            if (on) {
                startService(intent.setAction(VPNTunnelService.START_VPN_SERVICE));
            } else {
                startService(intent.setAction(VPNTunnelService.STOP_VPN_SERVICE));
            }
        } catch (Exception e) {
            addLogInfo("<font color = #d50000>Something wen't wrong in VPNService.");
        }
    }

    @Override
    @SuppressLint("StringFormatMatches")
    public void updateByteCount(long in, long out, long diffIn, long diffOut) {
        m_ReceivedBytes = in;
        m_SentBytes = out;
        if (m_currentSessionStart <= 0) {
            m_currentSessionStart = System.currentTimeMillis();
        }
        double currentSpeed = diffIn + diffOut;
        if (currentSpeed > currentPeakSpeed) {
            currentPeakSpeed = currentSpeed;
        }

        if (diffIn > m_currentPeakIn) m_currentPeakIn = diffIn;
        if (diffOut > m_currentPeakOut) m_currentPeakOut = diffOut;

        if (mDisplayBytecount || hLogStatus.isTunnelActive()) {
            mDisplayBytecount = true;

            long now = System.currentTimeMillis();
            if (now - lastNotificationUpdate < 1000) {
                return;
            }
            lastNotificationUpdate = now;

            update_notification_event(ConnectionStatus.LEVEL_CONNECTED, in, out, diffIn, diffOut);
        }
    }

    private void update_notification_event(ConnectionStatus status, long totalIn, long totalOut, long diffIn, long diffOut) {
        if (mNotifyBuilder != null) {
            String serverName = mConfig != null ? mConfig.getServerName() : "Server";
            mNotifyBuilder.setSubText("Connected · now");
            mNotifyBuilder.setContentTitle(serverName);
            String dlSpeed = "0b";
            String ulSpeed = "0b";
            if (status == ConnectionStatus.LEVEL_CONNECTED) {
                dlSpeed = ConfigUtil.render_bandwidth(diffIn, true).replace(" ", "").replace("bit", "b");
                ulSpeed = ConfigUtil.render_bandwidth(diffOut, true).replace(" ", "").replace("bit", "b");
            }
            String totalInStr = ConfigUtil.render_bandwidth(totalIn, false).replace(" ", "");
            String totalOutStr = ConfigUtil.render_bandwidth(totalOut, false).replace(" ", "");

            mNotifyBuilder.setContentText("↓" + dlSpeed + "(" + totalInStr + ")  ↑" + ulSpeed + "(" + totalOutStr + ")");
            mNotifyBuilder.setSmallIcon(R.drawable.ic_app_icon);
            mNotifyBuilder.setStyle(null);
            mNotifyBuilder.setColor(Color.parseColor("#757575"));
            try {
                String flagName = mConfig.getServerFlag();
                if (flagName != null && !flagName.isEmpty()) {
                    android.graphics.drawable.Drawable flagDrawable = android.graphics.drawable.Drawable.createFromStream(
                            getAssets().open("flags/flag_" + flagName + ".png"), null);
                    if (flagDrawable instanceof android.graphics.drawable.BitmapDrawable) {
                        mNotifyBuilder.setLargeIcon(((android.graphics.drawable.BitmapDrawable) flagDrawable).getBitmap());
                    }
                }
            } catch (Exception ignored) {}

            try {
                nm.notify(NOTIFICATION_ID, mNotifyBuilder.build());
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    startForeground(NOTIFICATION_ID, mNotifyBuilder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
                } else {
                    startForeground(NOTIFICATION_ID, mNotifyBuilder.build());
                }
            } catch (Exception e) {
                Log.e("SabrinaService", "Failed to update notification", e);
            }
        }
    }


    @Override
    public void updateState(String state, String logMessage, int localizedResId, ConnectionStatus level) {
        mDisplayBytecount = (level == ConnectionStatus.LEVEL_CONNECTED);
        update_notification_event(level, 0, 0, 0, 0);

        if (level == ConnectionStatus.LEVEL_CONNECTED) {
            m_currentSessionStart = System.currentTimeMillis();
            m_SentBytes = 0;
            m_ReceivedBytes = 0;
            m_currentPeakIn = 0;
            m_currentPeakOut = 0;
            currentPeakSpeed = 0;
        }
    }



    private String getConnection_name() {
        if (mServer_type.contains("V2RAY")) {
            return mConfig.getServerName() + " • " + "V2Ray/Xray";
        }
        return mConfig.getServerName() + " • " + mConfig.getPayloadName();
    }


    private void start_notification() {
        mNotifyBuilder = new NotificationCompat.Builder(SabrinaService.this, NOTIFICATION_CHANNEL_BG_ID);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_LOW;
            NotificationChannel notificationChannel = new NotificationChannel(NOTIFICATION_CHANNEL_BG_ID, getResources().getString(R.string.channel_name_background), importance);
            notificationChannel.setDescription(getResources().getString(R.string.channel_description_background));
            notificationChannel.enableVibration(false);
            notificationChannel.setSound(null, null);
            notificationChannel.setLightColor(Color.CYAN);
            nm.createNotificationChannel(notificationChannel);
            mNotifyBuilder.setChannelId(NOTIFICATION_CHANNEL_BG_ID);
        }
        Bitmap largeIcon = BitmapFactory.decodeResource(getResources(), R.drawable.ic_app_icon);
        mNotifyBuilder.setContentIntent(ConfigUtil.getPendingIntent(this)).
                setSmallIcon(R.drawable.cloud_off).
                setLargeIcon(largeIcon).
                setContentTitle(getConnection_name()).
                setContentText("Status: " + getResources().getString(R.string.state_connecting)).
                setOnlyAlertOnce(true).
                setOngoing(true).
                setWhen(new Date().getTime()).
                setColor(mConfig.getColorAccent()).
                setPriority(NotificationCompat.PRIORITY_DEFAULT);
        addVpnActionsToNotification(mNotifyBuilder);
        jbNotificationExtras(mNotifyBuilder);
        lpNotificationExtras(mNotifyBuilder);
        nm.notify(NOTIFICATION_ID, mNotifyBuilder.build());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, mNotifyBuilder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, mNotifyBuilder.build());
        }
    }

    private void addVpnActionsToNotification(NotificationCompat.Builder nbuilder) {
        int flags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
        PendingIntent reconnectSSHService = PendingIntent.getService(SabrinaService.this, 0, new Intent(SabrinaService.this, SabrinaService.class).setAction(RECONNECT_SERVICE), flags);
        PendingIntent disconnectSSHService = PendingIntent.getService(SabrinaService.this, 0, new Intent(SabrinaService.this, SabrinaService.class).setAction(STOP_SERVICE), flags);
        nbuilder.addAction(R.drawable.cloud_on, "Reconnect", reconnectSSHService);
        nbuilder.addAction(R.drawable.cloud_off, "Disconnect", disconnectSSHService);
    }


    private void lpNotificationExtras(NotificationCompat.Builder nbuilder) {
        nbuilder.setCategory(Notification.CATEGORY_SERVICE);
        nbuilder.setLocalOnly(true);
    }

    private void jbNotificationExtras(NotificationCompat.Builder nbuilder) {
        try {
            if (NotificationManager.IMPORTANCE_LOW != 0) {
                Method setpriority = nbuilder.getClass().getMethod("setPriority", int.class);
                setpriority.invoke(nbuilder, NotificationManager.IMPORTANCE_LOW);
                Method setUsesChronometer = nbuilder.getClass().getMethod("setUsesChronometer", boolean.class);
                setUsesChronometer.invoke(nbuilder, true);
            }
        } catch (NoSuchMethodException | IllegalArgumentException | InvocationTargetException |
                 IllegalAccessException ignored) {
        }
    }

    private void endTunnelService() {
        new Thread(() -> {
            try {
                stopForeground(STOP_FOREGROUND_REMOVE);
            } catch (Exception ignored) {}
            if (nm != null) {
                try { nm.cancel(NOTIFICATION_ID); } catch (Exception ignored) {}
            }
            hLogStatus.removeStateListener(SabrinaService.this);
            hLogStatus.removeByteCountListener(SabrinaService.this);
            try {
                stopSelf();
            } catch (Exception ignored) {}
        }).start();
    }


    @Override
    public void onDestroy() {
        closeAll();
        hLogStatus.removeStateListener(SabrinaService.this);
        hLogStatus.removeByteCountListener(SabrinaService.this);
        if (mDeviceStateReceiver != null) {
            try {
                mDeviceStateReceiver.unregister();
            } catch (Exception ignored) {}
        }
        if (nm != null) {
            try { nm.cancel(NOTIFICATION_ID); } catch (Exception ignored) {}
        }
        try {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } catch (Exception ignored) {}
        super.onDestroy();
    }

    public void addLogInfo(String msg) {
        String hst = mConfig.getSecureString(SERVER_KEY);
        String prx = mConfig.getSecureString(PROXY_IP_KEY);
        if (msg == null) msg = "";
        if (!msg.contains("Socket close") || !msg.contains(hst) || !msg.contains(prx)) {
            hLogStatus.logInfo(msg.trim());
        }
    }


}
